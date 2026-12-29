ALTER TABLE playlists ADD COLUMN favorites BOOLEAN NOT NULL DEFAULT FALSE;

WITH empty_defaults AS (
    SELECT DISTINCT ON (p.user_id) p.id
    FROM playlists p
    WHERE p.user_id IS NOT NULL AND p.title = 'Favorite' AND p.cover_url = 'favorite.png'
      AND p.is_public IS FALSE
      AND NOT EXISTS (SELECT 1 FROM playlist_tracks pt WHERE pt.playlist_id = p.id)
    ORDER BY p.user_id, p.id
)
UPDATE playlists p
SET title = 'Понравившиеся', cover_url = 'default.png', favorites = TRUE
FROM empty_defaults d
WHERE p.id = d.id;

INSERT INTO playlists (user_id, title, cover_url, is_public, created_at, favorites)
SELECT u.id, 'Понравившиеся', 'default.png', FALSE, CURRENT_DATE, TRUE
FROM users u
WHERE NOT EXISTS (SELECT 1 FROM playlists p WHERE p.user_id = u.id AND p.favorites);

CREATE UNIQUE INDEX playlists_one_favorites_per_user ON playlists (user_id) WHERE favorites;
