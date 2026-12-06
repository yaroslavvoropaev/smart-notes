CREATE TABLE document
(
    id                BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    collection_id     BIGINT       REFERENCES collection (id) ON DELETE SET NULL,
    original_filename VARCHAR(255) NOT NULL,
    file_type         VARCHAR(16)  NOT NULL CHECK (file_type IN ('PDF', 'MD', 'TXT', 'DOCX')),
    size_bytes        BIGINT       NOT NULL,
    sha256            CHAR(64)     NOT NULL,
    storage_key       VARCHAR(64)  NOT NULL UNIQUE,
    status            VARCHAR(16)  NOT NULL CHECK (status IN ('PENDING', 'PROCESSING', 'READY', 'FAILED')),
    uploaded_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT uk_document_collection_sha256 UNIQUE (collection_id, sha256)
);
