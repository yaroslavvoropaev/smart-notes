ALTER TABLE document_chunk
    ADD COLUMN search_vector TSVECTOR
        GENERATED ALWAYS AS (to_tsvector('russian', content)) STORED;

CREATE INDEX idx_document_chunk_search_vector ON document_chunk USING GIN (search_vector);