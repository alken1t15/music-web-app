ALTER TABLE deleted_track_files
    ADD COLUMN storage_name VARCHAR(255),
    ADD COLUMN cleaned_at TIMESTAMP,
    ADD COLUMN next_attempt_at TIMESTAMP NOT NULL DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC');

CREATE INDEX deleted_track_files_pending_idx ON deleted_track_files (next_attempt_at, filename)
    WHERE cleaned_at IS NULL;
