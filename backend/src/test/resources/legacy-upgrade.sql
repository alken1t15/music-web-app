INSERT INTO users (email, username, password, role, birthdate, country, image_url)
VALUES ('legacy@example.com', 'legacy-user', 'fixture', 'user', '2000-01-01', 'test', 'fixture.png');
INSERT INTO playlists (user_id, title, is_public, cover_url, created_at)
SELECT id, 'Legacy playlist', false, 'fixture.png', CURRENT_DATE FROM users WHERE username = 'legacy-user';
INSERT INTO listening_history (user_id, track_id, played_at, device)
SELECT id, (SELECT min(id) FROM tracks), '2024-01-01 12:00:00', 'legacy'
FROM users WHERE username = 'legacy-user';
INSERT INTO saved_playlists (user_id, playlist_id)
SELECT user_id, id FROM playlists WHERE title = 'Legacy playlist'
UNION ALL
SELECT user_id, id FROM playlists WHERE title = 'Legacy playlist';
