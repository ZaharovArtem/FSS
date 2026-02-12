CREATE SEQUENCE file_metadata_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER TABLE file_metadata
    ALTER COLUMN id SET DEFAULT nextval('file_metadata_seq');
