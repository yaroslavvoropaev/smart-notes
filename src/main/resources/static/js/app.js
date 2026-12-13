'use strict';

// ---------- состояние ----------

const state = {
    collections: [],
    current: null,      // id выбранной коллекции или null = «Все материалы»
    lastQuery: null,    // текст последнего поиска, чтобы повторить его при смене коллекции
    pollTimer: null,
};

const $ = (selector) => document.querySelector(selector);

const STATUS_LABELS = {
    PENDING: 'в очереди',
    PROCESSING: 'обработка…',
    READY: 'готов к поиску',
    FAILED: 'ошибка',
};

// ---------- запросы к API ----------

async function api(path, options = {}) {
    const response = await fetch(path, options);
    if (!response.ok) {
        throw new Error(await errorMessage(response));
    }
    return response.status === 204 ? null : response.json();
}

// Бэкенд отвечает ProblemDetail: { detail, status, errors? }
async function errorMessage(response) {
    if (response.status === 413) {
        return 'Файл больше 50 МБ';
    }
    try {
        const problem = await response.json();
        if (problem.errors) {
            return Object.entries(problem.errors).map(([field, msg]) => `${field}: ${msg}`).join('; ');
        }
        if (problem.detail) {
            return problem.detail;
        }
    } catch {
        // тело не JSON — вернём просто код
    }
    return `Ошибка ${response.status}`;
}

function withCollection(path, extra = {}) {
    const params = new URLSearchParams(extra);
    if (state.current !== null) {
        params.set('collectionId', state.current);
    }
    const query = params.toString();
    return query ? `${path}?${query}` : path;
}

// ---------- утилиты ----------

function escapeHtml(text) {
    return String(text ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#39;');
}

// Сниппет приходит с <mark> от ts_headline, но сам текст — из документа пользователя.
// Экранируем всё, потом возвращаем только наши <mark>.
function safeSnippet(snippet) {
    return escapeHtml(snippet)
        .replaceAll('&lt;mark&gt;', '<mark>')
        .replaceAll('&lt;/mark&gt;', '</mark>');
}

function formatSize(bytes) {
    if (bytes < 1024) return `${bytes} Б`;
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} КБ`;
    return `${(bytes / 1024 / 1024).toFixed(1)} МБ`;
}

function formatDate(iso) {
    return new Date(iso).toLocaleString('ru-RU', {
        day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit',
    });
}

function collectionName(id) {
    return state.collections.find((c) => c.id === id)?.name;
}

function toast(message, isError = false) {
    const element = document.createElement('div');
    element.className = isError ? 'toast error' : 'toast';
    element.textContent = message;
    $('#toasts').append(element);
    setTimeout(() => element.remove(), isError ? 6000 : 3500);
}

function contentUrl(documentId, pageNumber) {
    const url = `/api/documents/${documentId}/content`;
    // встроенный просмотрщик PDF в браузере понимает #page=N
    return pageNumber ? `${url}#page=${pageNumber}` : url;
}

// ---------- коллекции ----------

async function loadCollections() {
    state.collections = await api('/api/collections');
    if (state.current !== null && !collectionName(state.current)) {
        state.current = null;
    }
    renderCollections();
}

function renderCollections() {
    const nav = $('#collections');
    nav.innerHTML = '';

    const items = [{ id: null, name: 'Все материалы' }, ...state.collections];
    for (const collection of items) {
        const button = document.createElement('button');
        button.type = 'button';
        button.textContent = collection.name;
        button.title = collection.description || collection.name;
        button.classList.toggle('active', collection.id === state.current);
        button.addEventListener('click', () => selectCollection(collection.id));
        nav.append(button);
    }

    const name = state.current === null ? 'Все материалы' : collectionName(state.current);
    $('#docs-title').textContent = name;
    $('#collection-delete').hidden = state.current === null;
    $('#dropzone-hint').textContent = state.current === null
        ? 'PDF, DOCX, TXT, MD · до 50 МБ · без коллекции'
        : `PDF, DOCX, TXT, MD · до 50 МБ · в коллекцию «${name}»`;
}

async function selectCollection(id) {
    state.current = id;
    renderCollections();
    await loadDocuments();
    if (state.lastQuery) {
        await search(state.lastQuery);
    }
}

async function createCollection(event) {
    event.preventDefault();
    const input = $('#collection-name');
    const name = input.value.trim();
    if (!name) return;

    try {
        const created = await api('/api/collections', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name }),
        });
        input.value = '';
        await loadCollections();
        await selectCollection(created.id);
    } catch (error) {
        toast(error.message, true);
    }
}

async function deleteCurrentCollection() {
    const name = collectionName(state.current);
    if (!confirm(`Удалить коллекцию «${name}»?\nДокументы останутся — без коллекции.`)) return;

    try {
        await api(`/api/collections/${state.current}`, { method: 'DELETE' });
        toast(`Коллекция «${name}» удалена`);
        state.current = null;
        await loadCollections();
        await loadDocuments();
    } catch (error) {
        toast(error.message, true);
    }
}

// ---------- документы ----------

async function loadDocuments() {
    clearTimeout(state.pollTimer);
    try {
        const documents = await api(withCollection('/api/documents'));
        renderDocuments(documents);

        // пока что-то обрабатывается в фоне — обновляем список
        if (documents.some((d) => d.status === 'PENDING' || d.status === 'PROCESSING')) {
            state.pollTimer = setTimeout(loadDocuments, 1500);
        }
    } catch (error) {
        toast(error.message, true);
    }
}

function renderDocuments(documents) {
    const list = $('#documents');
    if (documents.length === 0) {
        list.innerHTML = '<li class="empty">Здесь пока пусто — загрузите первый файл</li>';
        return;
    }

    list.innerHTML = documents.map((d) => {
        const collection = state.current === null && d.collectionId !== null
            ? ` · ${escapeHtml(collectionName(d.collectionId) ?? '')}`
            : '';
        const error = d.status === 'FAILED' && d.errorMessage
            ? `<div class="error-text">${escapeHtml(d.errorMessage)}</div>`
            : '';
        return `
            <li>
                <span class="type">${d.fileType}</span>
                <div>
                    <a class="doc-name" href="${contentUrl(d.id)}" target="_blank" rel="noopener">${escapeHtml(d.originalFilename)}</a>
                    <div class="meta">${formatSize(d.sizeBytes)} · ${formatDate(d.uploadedAt)}${collection}</div>
                    ${error}
                </div>
                <div class="doc-actions">
                    <span class="status ${d.status}">${STATUS_LABELS[d.status] ?? d.status}</span>
                    <button class="link danger" type="button" data-delete="${d.id}" data-name="${escapeHtml(d.originalFilename)}">Удалить</button>
                </div>
            </li>`;
    }).join('');
}

async function deleteDocument(id, name) {
    if (!confirm(`Удалить «${name}»?`)) return;
    try {
        await api(`/api/documents/${id}`, { method: 'DELETE' });
        toast(`«${name}» удалён`);
        await loadDocuments();
        if (state.lastQuery) await search(state.lastQuery);
    } catch (error) {
        toast(error.message, true);
    }
}

async function uploadFiles(files) {
    for (const file of files) {
        const form = new FormData();
        form.append('file', file);
        try {
            await api(withCollection('/api/documents'), { method: 'POST', body: form });
            toast(`«${file.name}» загружен`);
        } catch (error) {
            toast(`«${file.name}»: ${error.message}`, true);
        }
    }
    await loadDocuments();
}

// ---------- поиск ----------

async function search(query) {
    state.lastQuery = query;
    try {
        const results = await api(withCollection('/api/search', { q: query }));
        renderResults(query, results);
    } catch (error) {
        toast(error.message, true);
    }
}

function renderResults(query, results) {
    const scope = state.current === null ? 'во всех материалах' : `в коллекции «${collectionName(state.current)}»`;
    $('#search-title').textContent = results.length
        ? `Найдено ${scope}: ${results.length}`
        : `Ничего не найдено ${scope}`;

    $('#search-results').innerHTML = results.map((r) => `
        <li>
            <div class="result-head">
                <a class="doc-name" href="${contentUrl(r.documentId, r.pageNumber)}" target="_blank" rel="noopener">${escapeHtml(r.originalFilename)}</a>
                ${r.pageNumber ? `<span class="meta">стр. ${r.pageNumber}</span>` : ''}
            </div>
            <p class="snippet">${safeSnippet(r.snippet)}</p>
        </li>`).join('');

    $('#search-section').hidden = false;
}

function closeSearch() {
    state.lastQuery = null;
    $('#search-input').value = '';
    $('#search-section').hidden = true;
}

// ---------- обработчики ----------

function bindEvents() {
    $('#collection-form').addEventListener('submit', createCollection);
    $('#collection-delete').addEventListener('click', deleteCurrentCollection);

    $('#search-form').addEventListener('submit', (event) => {
        event.preventDefault();
        const query = $('#search-input').value.trim();
        if (query) search(query);
    });
    $('#search-clear').addEventListener('click', closeSearch);

    $('#documents').addEventListener('click', (event) => {
        const button = event.target.closest('[data-delete]');
        if (button) deleteDocument(button.dataset.delete, button.dataset.name);
    });

    const input = $('#file-input');
    input.addEventListener('change', () => {
        uploadFiles([...input.files]);
        input.value = '';
    });

    const dropzone = $('#dropzone');
    dropzone.addEventListener('dragover', (event) => {
        event.preventDefault();
        dropzone.classList.add('over');
    });
    dropzone.addEventListener('dragleave', () => dropzone.classList.remove('over'));
    dropzone.addEventListener('drop', (event) => {
        event.preventDefault();
        dropzone.classList.remove('over');
        uploadFiles([...event.dataTransfer.files]);
    });
}

async function init() {
    bindEvents();
    try {
        await loadCollections();
    } catch (error) {
        toast(`Не удалось загрузить коллекции: ${error.message}`, true);
    }
    await loadDocuments();
}

init();
