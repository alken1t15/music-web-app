CREATE INDEX tracks_uploaded_by_idx ON tracks (uploaded_by) WHERE uploaded_by IS NOT NULL;

CREATE INDEX tracks_audio_name_idx ON tracks (lower(audio_url));
CREATE INDEX tracks_cover_name_idx ON tracks (lower(cover_url));

CREATE TABLE deleted_track_files (filename VARCHAR(255) PRIMARY KEY);

DELETE FROM saved_playlists duplicate
USING saved_playlists original
WHERE duplicate.user_id = original.user_id AND duplicate.id > original.id AND (
    (duplicate.playlist_id = original.playlist_id AND duplicate.albums_id IS NULL AND original.albums_id IS NULL)
    OR (duplicate.albums_id = original.albums_id AND duplicate.playlist_id IS NULL AND original.playlist_id IS NULL)
);

CREATE UNIQUE INDEX saved_playlists_user_playlist_uq ON saved_playlists (user_id, playlist_id)
    WHERE playlist_id IS NOT NULL AND albums_id IS NULL;
CREATE UNIQUE INDEX saved_playlists_user_album_uq ON saved_playlists (user_id, albums_id)
    WHERE albums_id IS NOT NULL AND playlist_id IS NULL;
CREATE INDEX likes_user_liked_idx ON likes (user_id, liked_at DESC, track_id DESC);
