ALTER TABLE document
    ADD COLUMN error_message TEXT;

CREATE TABLE document_chunk
(
    id          BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    document_id BIGINT NOT NULL REFERENCES document (id) ON DELETE CASCADE,
    chunk_index INT    NOT NULL CHECK (chunk_index >= 0),
    page_number INT CHECK (page_number >= 1),
    content     TEXT   NOT NULL,
    CONSTRAINT uk_document_chunk_document_index UNIQUE (document_id, chunk_index)
);
