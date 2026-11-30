ALTER TABLE listening_history ADD COLUMN event_id UUID;
CREATE UNIQUE INDEX listening_history_user_event_idx ON listening_history (user_id, event_id)
    WHERE event_id IS NOT NULL;
CREATE INDEX listening_history_user_played_idx ON listening_history (user_id, played_at DESC, track_id DESC);
