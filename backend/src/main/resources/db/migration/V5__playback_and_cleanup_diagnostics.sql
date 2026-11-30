CREATE TABLE playback_progress (
    user_id INT PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    track_id INT REFERENCES tracks (id) ON DELETE SET NULL,
    position_ms BIGINT NOT NULL CHECK (position_ms >= 0),
    revision BIGINT NOT NULL CHECK (revision > 0),
    updated_at TIMESTAMP NOT NULL
);
CREATE INDEX playback_progress_track_idx ON playback_progress (track_id) WHERE track_id IS NOT NULL;

ALTER TABLE deleted_track_files
    ADD COLUMN enqueued_at TIMESTAMP,
    ADD COLUMN last_failure VARCHAR(40);
UPDATE deleted_track_files SET enqueued_at = next_attempt_at;
ALTER TABLE deleted_track_files
    ALTER COLUMN enqueued_at SET NOT NULL,
    ALTER COLUMN enqueued_at SET DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'UTC');
