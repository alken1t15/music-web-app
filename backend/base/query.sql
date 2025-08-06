create database music_web_app;
-- Таблица пользователя
create table users
(
    id       serial primary key unique,
    name     varchar not null default ('Anonymous') unique,
    password varchar not null,
    role     varchar not null,
    email    varchar not null unique ,
    jwt      text
);

insert into users (name, password, role, email)
values ('alken1t', '$2a$12$zKw6Cqc.ng82Vl265A3kouQFEJ.Z6z9XVzjo1J2OVBNpGLd9soo.u', 'user', 'alex.0410@mail.ru');
insert into users (name,  password, role, email)
values ('Сергей Лазарев', '$2a$12$64eCZ1uo25bUDqm0u8pftOF350/OYisfszLn.PVR/7RT04N5K3jcC', 'user',
        'lazarev@gmail.com');
insert into users (name,  password, role, email)
values ('Егор Крид', '$errerewrweggfdrwrwerwerewrwtwerewrew', 'user',
        'krids@gmail.com');
-- Таблица альбом
create table album
(
    id           serial primary key unique,
    user_id      int     not null,
    name         varchar not null,
    img          varchar not null,
    release_date date    not null,
    description  varchar,
    foreign key (user_id) references users (id)
);
insert into album (user_id, name, img, release_date)
values ((select s.id from users s where s.name = 'Сергей Лазарев'), 'Мы и Есть Любовь', 'lazarev1.jpg',
        '11-07-2025');
insert into album (user_id, name, img, release_date)
values ((select s.id from users s where s.name = 'alken1t'), 'Favorite', 'favorite.png', CURRENT_DATE);
insert into album (user_id, name, img, release_date)
values ((select s.id from users s where s.name = 'Егор Крид'), 'Самая-самая', 'krid1.jpg',
        '11-07-2025');
-- Артисты которых указали со авторами в альбоме
create table artist_album
(
    id       serial primary key unique,
    user_id  int not null,
    album_id int not null,
    foreign key (user_id) references users (id),
    foreign key (album_id) references album (id)
);
-- Альбомы которые добавил себе пользователь
create table user_album
(
    id       serial primary key unique,
    user_id  int not null,
    album_id int not null,
    foreign key (user_id) references users (id),
    foreign key (album_id) references album (id)
);

create table music
(
    id       serial primary key unique,
    user_id  int     not null,
    album_id int     not null,
    name     varchar not null,
    img      varchar not null,
    file     varchar not null,
    ord      int     not null,
    foreign key (user_id) references users (id),
    foreign key (album_id) references album (id)
);

insert into music (user_id, album_id, name, img, file, ord)
values ((select s.id from users s where s.name = 'Сергей Лазарев'), 1, 'Мы и Есть Любовь', 'lazarev1.jpg',
        'lazarev1.mp3', 1);
insert into music (user_id, album_id, name, img, file, ord)
values ((select s.id from users s where s.name = 'Сергей Лазарев'), 1, 'Голубоглазая', 'lazarev1.jpg',
        'lazarev2.mp3', 2);
insert into music (user_id, album_id, name, img, file, ord)
values ((select s.id from users s where s.name = 'Сергей Лазарев'), 1, 'Безответно', 'lazarev1.jpg',
        'lazarev3.mp3', 3);
insert into music (user_id, album_id, name, img, file, ord)
values ((select s.id from users s where s.name = 'Сергей Лазарев'), 1, 'Прощай, моя тоска', 'lazarev1.jpg',
        'lazarev4.mp3', 4);
insert into music (user_id, album_id, name, img, file, ord)
values ((select s.id from users s where s.name = 'Сергей Лазарев'), 1, 'Тут или Там', 'lazarev1.jpg',
        'lazarev5.mp3', 5);
insert into music (user_id, album_id, name, img, file, ord)
values ((select s.id from users s where s.name = 'Егор Крид'), 3, 'Самая-самая', 'krid1.jpg',
        'krid1.mp3', 1);

-- Артисты которых указали со авторами в музыке
create table artist_music
(
    id       serial primary key unique,
    user_id  int not null,
    music_id int not null,
    foreign key (user_id) references users (id),
    foreign key (music_id) references album (id)
);
-- Песня которую добавили в альбом
create table album_music
(
    id       serial primary key unique,
    album_id int not null,
    music_id int not null,
    ord      int not null,
    foreign key (album_id) references users (id),
    foreign key (music_id) references album (id)
);

insert into album_music (album_id, music_id, ord) values (2,1,1);