-- create database music_web_app;
-- Таблица пользователя
CREATE TABLE users
(
    id         SERIAL PRIMARY KEY,                 -- Уникальный ID пользователя
    email      VARCHAR(255) UNIQUE NOT NULL,       -- Почта (уникальна)
    username   VARCHAR(100) UNIQUE NOT NULL,       -- Имя пользователя
    password   TEXT                NOT NULL,       -- Пароль
    role       varchar             not null,       -- Роль
    birthdate  DATE                not null,       -- Дата рождения
    country    VARCHAR(50)         not null,       -- Страна
    image_url  TEXT                NOT NULL,       -- Фото профиля
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP -- Дата регистрации
);
--  Пароли alex.0410@mail.ru : alken1t1, kramzos@mail.ru: kramzos1
insert into users (username, password, role, email, birthdate, image_url, country)
values ('alken1t', '$2a$12$zgg7X8ygMSX3K1kY3D03weN5GfKw6aNsHV1RvOr1UrdTP7fKiO5CG', 'user', 'alex.0410@mail.ru',
        '2004-08-12', 'favorite.png', 'Казахстан');
insert into users (username, password, role, email, birthdate, image_url, country)
values ('kramzos', '$2a$12$txMsnAwwR/cYFKGyy676dOrBWKg0O9ABTn/XHYLouXl/IfbUxaFSq', 'user', 'kramzos@mail.ru',
        '2001-02-16', 'favorite.png', 'Россия');
insert into users (username, password, role, email, birthdate, image_url, country)
values ('likesnice', '$2a$12$WOa29z.hoXvsrHN8pw8qMeMCyjIlORc.u3nC/6zaBRR3IEXAWWZVq', 'user', 'likesnice@mail.ru',
        '1988-03-17', 'favorite.png', 'Казахстан');
-- 2. Артисты (только официальные)
CREATE TABLE artists
(
    id         SERIAL PRIMARY KEY,                 -- Уникальный ID артиста
    username   VARCHAR(255) NOT NULL,              -- Имя/название артиста
    bio        TEXT,                               -- Биография
    image_url  TEXT         NOT NULL,              -- Фото/обложка
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP -- Когда добавлен
);
insert into artists (username, bio, image_url)
values ('Сергей Лазарев', 'Я Лазарев', 'lazarev1.jpg');
insert into artists (username, bio, image_url)
values ('Егор Крид', 'Я Крид', 'krid1.jpg');

-- Примеры артистов
INSERT INTO artists (username, bio, image_url)
VALUES
    ('Daft Punk', 'Французский электронный дуэт, один из самых влиятельных в истории электронной музыки.', 'daftpunk.jpg'),
    ('Adele', 'Британская певица и автор песен, обладательница множества премий Grammy.', 'adele.jpg'),
    ('The Weeknd', 'Канадский певец, автор песен и продюсер, известный своим уникальным стилем.', 'theweeknd.jpg'),
    ('Би-2', 'Российская рок-группа, созданная в 1988 году.', 'bi2.jpg'),
    ('Nickelback', 'Канадская рок-группа, основанная в 1995 году в Ханне (Альберта).', 'Nickelback.jpg'),
    ('Агата Кристи', 'Российская рок-группа из Свердловска, основанная в 1988 году братьями Вадимом и Глебом Самойловыми.', 'agata.jpg'),
    ('Imagine Dragons', 'Американская поп-рок-группа, основанная в 2008 году в Лас-Вегасе (Невада).', 'maxresdefault.jpg'),
    ('Macan', 'Российский рэпер. Известен образом «простого пацана» и темой дворовой романтики в своих треках.', 'macan.jpg');


-- 3. Альбомы
CREATE TABLE albums
(
    id           SERIAL PRIMARY KEY,                            -- Уникальный ID альбома
    artist_id    INT REFERENCES artists (id) ON DELETE CASCADE, -- Артист
    title        VARCHAR(255) NOT NULL,                         -- Название альбома
    release_date DATE         NOT NULL,                         -- Дата выпуска
    cover_url    TEXT         NOT NULL,                         -- Обложка альбома
    description  TEXT                                           -- Описание
);

insert into albums (artist_id, title, cover_url, release_date)
values ((select s.id from artists s where s.username = 'Сергей Лазарев'), 'Мы и Есть Любовь', 'lazarev1.jpg',
        '11-07-2025');
insert into albums (artist_id, title, cover_url, release_date)
values ((select s.id from artists s where s.username = 'Егор Крид'), 'Самая-самая', 'krid1.jpg',
        '11-07-2025');
-- Альбом Daft Punk
INSERT INTO albums (artist_id, title, cover_url, release_date, description)
VALUES ((SELECT s.id FROM artists s WHERE s.username = 'Daft Punk'),
        'Random Access Memories',
        'daftpunk_ram.jpg',
        '2013-05-17',
        'Альбом, получивший премию Grammy, с хитом Get Lucky');

-- Альбом Adele
INSERT INTO albums (artist_id, title, cover_url, release_date, description)
VALUES ((SELECT s.id FROM artists s WHERE s.username = 'Adele'),
        '25',
        'adele25.jpg',
        '2015-11-20',
        'Альбом с легендарным синглом Hello');

-- Альбом The Weeknd
INSERT INTO albums (artist_id, title, cover_url, release_date, description)
VALUES ((SELECT s.id FROM artists s WHERE s.username = 'The Weeknd'),
        'After Hours',
        'theweeknd_afterhours.png',
        '2020-03-20',
        'Альбом с хитом Blinding Lights');

-- Альбом Би-2
INSERT INTO albums (artist_id, title, cover_url, release_date, description)
VALUES ((SELECT s.id FROM artists s WHERE s.username = 'Би-2'),
        'Горизонт событий',
        'bi2_gorizont.jpg',
        '2017-09-29',
        'Один из самых популярных альбомов группы');
-- Альбом Nickelback
INSERT INTO albums (artist_id, title, cover_url, release_date, description)
VALUES ((SELECT s.id FROM artists s WHERE s.username = 'Nickelback'),
        'All the Right Reasons',
        'nickelback_all_the_right_reasons.jpg',
        '2005-10-04',
        'Пятый студийный альбом Nickelback, принёсший группе мировую популярность и включающий хиты «Photograph» и «Rockstar».'
       );

-- Album: Агата Кристи
INSERT INTO albums (artist_id, title, cover_url, release_date, description)
VALUES (
           (SELECT s.id FROM artists s WHERE s.username = 'Агата Кристи'),
           'Опиум',
           'agata_opium.jpg',
           '1995-01-01',
           'Один из самых известных альбомов «Агаты Кристи», закрепивший их фирменный мрачный рок-звук 90-х.'
       );

-- Imagine Dragons
INSERT INTO albums (artist_id, title, cover_url, release_date, description)
VALUES (
           (SELECT s.id FROM artists s WHERE s.username = 'Imagine Dragons'),
           'Night Visions',
           'visions.jpg',
           '2012-09-04',
           'Дебютный студийный альбом Imagine Dragons, принёсший группе мировую известность.'
       );

-- Macan
INSERT INTO albums (artist_id, title, cover_url, release_date, description)
VALUES (
           (SELECT s.id FROM artists s WHERE s.username = 'Macan'),
           '12',
           'macan.jpg',
           '2022-12-16',
           'Один из самых узнаваемых релизов Macan: мелодичный рэп про «дворовую» романтику, отношения и личные переживания.'
       );

-- 4. Треки
CREATE TABLE tracks
(
    id               SERIAL PRIMARY KEY,                                     -- Уникальный ID трека
    album_id         INT          REFERENCES albums (id) ON DELETE SET NULL, -- Альбом (может быть null)
    title            VARCHAR(255) NOT NULL,                                  -- Название трека
    duration_sec     decimal      NOT NULL,                                  -- Длительность (в секундах)
    track_number     INT,                                                    -- Номер трека в альбоме
    audio_url        TEXT,                                                   -- Ссылка на аудиофайл
    cover_url        TEXT,                                                   -- Ссылка на обложку музыки
    is_user_uploaded BOOLEAN DEFAULT FALSE,                                  -- Загружен пользователем?
    uploaded_by      INT          REFERENCES users (id) ON DELETE SET NULL   -- Кто загрузил (если пользователь)
);

insert into tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
values (1, 'Мы и Есть Любовь', 241, 'lazarev1.jpg', 'lazarev1.mp3', 1);

insert into tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
values (1, 'Голубоглазая', 226, 'lazarev1.jpg', 'lazarev2.mp3', 2);

insert into tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
values (1, 'Безответно', 252, 'lazarev1.jpg', 'lazarev3.mp3', 3);

insert into tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
values (1, 'Прощай, моя тоска', 233, 'lazarev1.jpg', 'lazarev4.mp3', 4);

insert into tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
values (1, 'Тут или Там', 245, 'lazarev1.jpg', 'lazarev5.mp3', 5);

insert into tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
values (2, 'Самая-самая', 218, 'krid1.jpg', 'krid1.mp3', 1);


-- Daft Punk – Random Access Memories
INSERT INTO tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
VALUES (2, 'Give Life Back to Music', 269, 'daftpunk_ram.jpg', 'give_life.mp3', 1),
       (2, 'Get Lucky', 369, 'daftpunk_ram.jpg', 'get_lucky.mp3', 2);

-- Adele – 25
INSERT INTO tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
VALUES (3, 'Hello', 295, 'adele25.jpg', 'hello.mp3', 1),
       (3, 'Send My Love (To Your New Lover)', 223, 'adele25.jpg', 'send_my_love.mp3', 2);

-- The Weeknd – After Hours
INSERT INTO tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
VALUES (4, 'Blinding Lights', 200, 'theweeknd_afterhours.png', 'blinding_lights.mp3', 1),
       (4, 'In Your Eyes', 240, 'theweeknd_afterhours.png', 'in_your_eyes.mp3', 2);

-- Би-2 – Горизонт событий
INSERT INTO tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
VALUES (5, 'Пекло', 330, 'bi2_gorizont.jpg', 'peklo.mp3', 1),
       (5, 'Лётчик', 278, 'bi2_gorizont.jpg', 'letchik.mp3', 2);

-- Nickelback
INSERT INTO tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
VALUES   ((SELECT a.id FROM albums a WHERE a.title = 'All the Right Reasons'),
          'Follow You Home', 260, 'nickelback_all_the_right_reasons.jpg', 'follow_you_home.mp3', 1),
         ((SELECT a.id FROM albums a WHERE a.title = 'All the Right Reasons'),
          'Photograph', 258, 'nickelback_all_the_right_reasons.jpg', 'photograph.mp3', 2),
         ((SELECT a.id FROM albums a WHERE a.title = 'All the Right Reasons'),
          'Animals', 188, 'nickelback_all_the_right_reasons.jpg', 'animals.mp3', 3),
         ((SELECT a.id FROM albums a WHERE a.title = 'All the Right Reasons'),
          'Rockstar', 252, 'nickelback_all_the_right_reasons.jpg', 'rockstar.mp3', 4);

-- Агата Кристи
INSERT INTO tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
VALUES
    ((SELECT a.id FROM albums a WHERE a.title = 'Опиум'),
     'Опиум для никого', 236, 'agata_opium.jpg', 'opium_dlya_nikogo.mp3', 1),
    ((SELECT a.id FROM albums a WHERE a.title = 'Опиум'),
     'Сказочная тайга', 236, 'agata_opium.jpg', 'skazochnaya_tayga.mp3', 2),
    ((SELECT a.id FROM albums a WHERE a.title = 'Опиум'),
     'Как на войне', 245, 'agata_opium.jpg', 'kak_na_voyne.mp3', 3),
    ((SELECT a.id FROM albums a WHERE a.title = 'Опиум'),
     'Черная луна', 238, 'agata_opium.jpg', 'chernaya_luna.mp3', 4);

-- Imagine Dragons
INSERT INTO tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
VALUES
    ((SELECT a.id FROM albums a WHERE a.title = 'Night Visions'),
     'Radioactive', 186, 'visions.jpg', 'radioactive.mp3', 1),
    ((SELECT a.id FROM albums a WHERE a.title = 'Night Visions'),
     'Demons', 177, 'visions.jpg', 'demons.mp3', 2),
    ((SELECT a.id FROM albums a WHERE a.title = 'Night Visions'),
     'It''s Time', 240, 'visions.jpg', 'its_time.mp3', 3),
    ((SELECT a.id FROM albums a WHERE a.title = 'Night Visions'),
     'On Top of the World', 189, 'visions.jpg', 'on_top_of_the_world.mp3', 4);

-- Macan
INSERT INTO tracks (album_id, title, duration_sec, cover_url, audio_url, track_number)
VALUES
    ((SELECT a.id FROM albums a WHERE a.title = '12'),
     'Пополам', 142, 'macan.jpg', 'popolam.mp3', 1),
    ((SELECT a.id FROM albums a WHERE a.title = '12'),
     'Холод', 187, 'macan.jpg', 'holod.mp3', 2),
    ((SELECT a.id FROM albums a WHERE a.title = '12'),
     'Без тебя', 180, 'macan.jpg', 'bez_tebya.mp3', 3);

-- 5. Связь треков и артистов (многие ко многим)
CREATE TABLE track_artists
(
    track_id  INT REFERENCES tracks (id) ON DELETE CASCADE,  -- Трек
    artist_id INT REFERENCES artists (id) ON DELETE CASCADE, -- Артист
    PRIMARY KEY (track_id, artist_id)
);

-- 6. Жанры
CREATE TABLE genres
(
    id   SERIAL PRIMARY KEY,          -- Уникальный ID жанра
    name VARCHAR(100) UNIQUE NOT NULL -- Название жанра (уникально)
);

INSERT INTO genres (name)
VALUES ('Pop'),
       ('Rock'),
       ('Electronic'),
       ('R&B'),
       ('Hip-Hop'),
       ('Jazz'),
       ('Classical');


-- 7. Связь треков и жанров (многие ко многим)
CREATE TABLE track_genres
(
    track_id INT REFERENCES tracks (id) ON DELETE CASCADE, -- Трек
    genre_id INT REFERENCES genres (id) ON DELETE CASCADE, -- Жанр
    PRIMARY KEY (track_id, genre_id)
);
-- Сергей Лазарев — альбом "Мы и Есть Любовь" (все треки → Pop)
INSERT INTO track_genres (track_id, genre_id)
VALUES
    ((SELECT t.id FROM tracks t JOIN albums a ON a.id=t.album_id
      WHERE t.title='Мы и Есть Любовь' AND a.title='Мы и Есть Любовь'),
     (SELECT id FROM genres WHERE name='Pop')),

    ((SELECT t.id FROM tracks t JOIN albums a ON a.id=t.album_id
      WHERE t.title='Голубоглазая' AND a.title='Мы и Есть Любовь'),
     (SELECT id FROM genres WHERE name='Pop')),

    ((SELECT t.id FROM tracks t JOIN albums a ON a.id=t.album_id
      WHERE t.title='Безответно' AND a.title='Мы и Есть Любовь'),
     (SELECT id FROM genres WHERE name='Pop')),

    ((SELECT t.id FROM tracks t JOIN albums a ON a.id=t.album_id
      WHERE t.title='Прощай, моя тоска' AND a.title='Мы и Есть Любовь'),
     (SELECT id FROM genres WHERE name='Pop')),

    ((SELECT t.id FROM tracks t JOIN albums a ON a.id=t.album_id
      WHERE t.title='Тут или Там' AND a.title='Мы и Есть Любовь'),
     (SELECT id FROM genres WHERE name='Pop'));

-- Егор Крид — "Самая-самая" (Pop)
-- (альбом у тебя не задан явно, поэтому только по названию трека)
INSERT INTO track_genres (track_id, genre_id)
VALUES ((SELECT t.id FROM tracks t WHERE t.title='Самая-самая'),
        (SELECT id FROM genres WHERE name='Pop'));

-- Nickelback
INSERT INTO track_genres (track_id, genre_id)
VALUES   ((SELECT t.id FROM tracks t WHERE t.title='Follow You Home'),
          (SELECT id FROM genres WHERE name='Rock')),
         ((SELECT t.id FROM tracks t WHERE t.title='Photograph'),
          (SELECT id FROM genres WHERE name='Rock')),
         ((SELECT t.id FROM tracks t WHERE t.title='Animals'),
          (SELECT id FROM genres WHERE name='Rock')),
         ((SELECT t.id FROM tracks t WHERE t.title='Rockstar'),
          (SELECT id FROM genres WHERE name='Rock'));

-- Агата Кристи
INSERT INTO track_genres (track_id, genre_id)
VALUES
    ((SELECT t.id FROM tracks t WHERE t.title='Опиум для никого'),
     (SELECT id FROM genres WHERE name='Rock')),
    ((SELECT t.id FROM tracks t WHERE t.title='Сказочная тайга'),
     (SELECT id FROM genres WHERE name='Rock')),
    ((SELECT t.id FROM tracks t WHERE t.title='Как на войне'),
     (SELECT id FROM genres WHERE name='Rock')),
    ((SELECT t.id FROM tracks t WHERE t.title='Черная луна'),
     (SELECT id FROM genres WHERE name='Rock'));

-- Imagine Dragons
INSERT INTO track_genres (track_id, genre_id)
VALUES
    ((SELECT t.id FROM tracks t WHERE t.title='Radioactive'),
     (SELECT id FROM genres WHERE name='Pop')),
    ((SELECT t.id FROM tracks t WHERE t.title='Demons'),
     (SELECT id FROM genres WHERE name='Pop')),
    ((SELECT t.id FROM tracks t WHERE t.title='It''s Time'),
     (SELECT id FROM genres WHERE name='Pop')),
    ((SELECT t.id FROM tracks t WHERE t.title='On Top of the World'),
     (SELECT id FROM genres WHERE name='Pop'));

-- 8. Плейлисты
CREATE TABLE playlists
(
    id         SERIAL PRIMARY KEY,                          -- Уникальный ID плейлиста
    user_id    INT REFERENCES users (id) ON DELETE CASCADE, -- Владелец плейлиста
    title      VARCHAR(255) NOT NULL,                       -- Название плейлиста
    is_public  BOOLEAN   DEFAULT TRUE,                      -- Публичный ли плейлист
    cover_url  TEXT,                                        -- Ссылка на обложку плейлиста
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP          -- Дата создания
);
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
-- 9. Связь треков и плейлистов
CREATE TABLE playlist_tracks
(
    id          SERIAL PRIMARY KEY,                              -- Уникальный ID плейлиста-трэков
    playlist_id INT REFERENCES playlists (id) ON DELETE CASCADE, -- Плейлист
    track_id    INT REFERENCES tracks (id) ON DELETE CASCADE,    -- Трек
    added_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,             -- Когда добавлен в плейлист
    track_order INT                                              -- Порядок трека (опционально)
);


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

-- 10. История прослушивания
CREATE TABLE listening_history
(
    user_id   INT REFERENCES users (id) ON DELETE CASCADE,  -- Кто слушал
    track_id  INT REFERENCES tracks (id) ON DELETE CASCADE, -- Что слушал
    played_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,          -- Когда слушал
    device    VARCHAR(100),                                 -- Устройство
    PRIMARY KEY (user_id, track_id, played_at)
);

-- 11. Лайки
CREATE TABLE likes
(
    user_id  INT REFERENCES users (id) ON DELETE CASCADE,  -- Кто лайкнул
    track_id INT REFERENCES tracks (id) ON DELETE CASCADE, -- Какой трек
    liked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,          -- Когда лайкнул
    PRIMARY KEY (user_id, track_id)
);

-- 12. Подписки
CREATE TABLE subscriptions
(
    user_id        INT PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE, -- Пользователь
    plan_type      VARCHAR(50) DEFAULT 'free',                              -- Тип подписки: free / premium
    started_at     TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,                   -- Когда началась
    expires_at     TIMESTAMP,                                               -- Когда закончится
    payment_method VARCHAR(100)                                             -- Способ оплаты
);

-- Пользовательские плэйлисты
CREATE TABLE saved_playlists
(
    id          SERIAL PRIMARY KEY,                              -- Уникальный ID
    user_id     INT REFERENCES users (id) ON DELETE CASCADE,     -- Кто сохранил
    playlist_id INT REFERENCES playlists (id) ON DELETE CASCADE, -- Какой плейлист
    albums_id   INT REFERENCES albums (id) ON DELETE CASCADE,    -- Какой альбом
    saved_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP             -- Когда сохранил
);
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