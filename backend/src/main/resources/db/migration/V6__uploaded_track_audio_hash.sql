ALTER TABLE tracks ADD COLUMN audio_sha256 VARCHAR(64);

CREATE UNIQUE INDEX tracks_uploaded_by_audio_sha256_uq ON tracks (uploaded_by, audio_sha256)
    WHERE uploaded_by IS NOT NULL AND audio_sha256 IS NOT NULL;
