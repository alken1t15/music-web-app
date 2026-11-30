-- Optional demo data for a freshly migrated development database.
insert into users (username, password, role, email, birthdate, image_url, country)
values ('alken1t', '$2a$12$zgg7X8ygMSX3K1kY3D03weN5GfKw6aNsHV1RvOr1UrdTP7fKiO5CG', 'user', 'alex.0410@mail.ru',
        '2004-08-12', 'favorite.png', 'Казахстан');
insert into users (username, password, role, email, birthdate, image_url, country)
values ('kramzos', '$2a$12$txMsnAwwR/cYFKGyy676dOrBWKg0O9ABTn/XHYLouXl/IfbUxaFSq', 'user', 'kramzos@mail.ru',
        '2001-02-16', 'favorite.png', 'Россия');
insert into users (username, password, role, email, birthdate, image_url, country)
values ('likesnice', '$2a$12$WOa29z.hoXvsrHN8pw8qMeMCyjIlORc.u3nC/6zaBRR3IEXAWWZVq', 'user', 'likesnice@mail.ru',
        '1988-03-17', 'favorite.png', 'Казахстан');
insert into playlists (user_id, title, is_public, cover_url, created_at)
values ((select s.id from users s where s.username = 'alken1t'), 'Favorite', false, 'favorite.jpg', CURRENT_DATE);
insert into playlists (user_id, title, is_public, cover_url, created_at)
values ((select s.id from users s where s.username = 'kramzos'), 'Favorite', false, 'favorite.jpg', CURRENT_DATE);
insert into playlists (user_id, title, is_public, cover_url, created_at)
values ((select s.id from users s where s.username = 'likesnice'), 'Favorite', false, 'favorite.jpg', CURRENT_DATE);
insert into playlists (user_id, title, is_public, cover_url, created_at)
values ((select s.id from users s where s.username = 'kramzos'), 'Fonk', true, 'bd4c544e5af76494444c0f59c1bb9ef0.jpg', CURRENT_DATE);
insert into playlists (user_id, title, is_public, cover_url, created_at)
values ((select s.id from users s where s.username = 'alken1t'), 'Классика', true, 'a9743984532504a61312c92756e4f29c.jpg', CURRENT_DATE);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (1, 1, current_date, 1);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (1, 2, current_date, 2);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (1, 3, current_date, 3);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (2, 3, current_date, 1);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (3, 5, current_date, 1);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (4, 3, current_date, 1);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (5, 3, current_date, 1);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (5, 4, current_date, 2);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (5, 7, current_date, 1);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (4, 7, current_date, 1);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (4, 8, current_date, 1);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (4, 9, current_date, 1);
insert into playlist_tracks (playlist_id, track_id, added_at, track_order)
values (4, 10, current_date, 1);
insert into saved_playlists (user_id, playlist_id, saved_at)
values ('1', 4, now());
insert into saved_playlists (user_id, albums_id, saved_at)
values ('1', 2, now());
insert into saved_playlists (user_id, albums_id, saved_at)
values ('1', 3, now());
insert into saved_playlists (user_id, albums_id, saved_at)
values ('2', 4, now());
insert into saved_playlists (user_id, albums_id, saved_at)
values ('2', 1, now());
insert into saved_playlists (user_id, playlist_id, saved_at)
values ('2', 5, now());
insert into saved_playlists (user_id, playlist_id, saved_at)
values ('3', 5, now());
insert into saved_playlists (user_id, playlist_id, saved_at)
values ('3', 4, now());
insert into saved_playlists (user_id, albums_id, saved_at)
values ('3', 6, now());
insert into saved_playlists (user_id, albums_id, saved_at)
values ('3', 4, now());