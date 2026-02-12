-- Table: public.file_metadata

-- DROP TABLE IF EXISTS public.file_metadata;

CREATE TABLE IF NOT EXISTS file_metadata
(
    id bigint NOT NULL,
    original_file_name character varying(128) NOT NULL,
    stored_file_name character varying(256) NOT NULL,
    file_size bigint NOT NULL,
    mime_type character varying(64) NOT NULL,
    upload_date time without time zone NOT NULL
)
;

ALTER TABLE file_metadata ADD CONSTRAINT "PK_file_metadata"
	PRIMARY KEY (id)
;
