create database music_web_app;

create table "user"
(
    id       serial primary key unique,
    name     varchar not null default ('Anonymous') unique,
    login    varchar not null,
    password varchar not null,
    role     varchar not null,
    email    varchar not null
);

create table album
(
    id   serial primary key unique,
    user_id int not null,
    name varchar not null,
    img  varchar not null,
    year date    not null,
    description varchar,
    foreign key (user_id) references "user" (id)
);

create table artist_album(
                             id   serial primary key unique,
                             user_id int not null,
                             album_id int not null,
                             foreign key (user_id) references "user" (id),
                             foreign key (album_id) references album (id)
);

create table user_album
(
    id       serial primary key unique,
    user_id int not null,
    album_id int not null,
    foreign key (user_id) references "user" (id),
    foreign key (album_id) references album (id)
);

create table music
(
    id serial primary key unique,
    user_id int not null,
    album_id int not null,
    name varchar not null,
    img  varchar not null,
    foreign key (user_id) references "user" (id),
    foreign key (album_id) references album (id)

);

create table artist_music(
                             id   serial primary key unique,
                             user_id int not null,
                             music_id int not null,
                             foreign key (user_id) references "user" (id),
                             foreign key (music_id) references album (id)
);