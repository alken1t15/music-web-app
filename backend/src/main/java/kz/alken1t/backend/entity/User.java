package kz.alken1t.backend.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String password;
    private String jwt;
    private String role;
    private String email;
    // Альбомы которые создал пользователь
    @OneToMany(mappedBy = "user",fetch = FetchType.LAZY,cascade = CascadeType.ALL)
    private List<Album> albumsCreate;
    // Артисты которых указали со авторами в альбоме
    @ManyToMany(mappedBy = "artist")
    private List<Album> albumsArtist;
    // Альбомы которые добавил себе пользователь
    @ManyToMany(mappedBy = "users")
    private List<Album> albumsAdd;
    // Музыка которую добавил сам пользователь
    @OneToMany(mappedBy = "user")
    private List<Music> musicsCreate;
    // Артисты которых указали со авторами в музыке
    @ManyToMany(mappedBy = "artists")
    private List<Music> musicsArtist;

    public User(String email, String password, String role) {
        this.email = email;
        this.password = password;
        this.role = role;
    }
}