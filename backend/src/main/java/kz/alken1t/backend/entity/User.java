package kz.alken1t.backend.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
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
    private String username;
    private String password;
    private String role;
    private String email;
    private LocalDate birthdate;
    private String country;
    @Column(name = "created_at")
    private LocalDate createdAt;
    @OneToMany(mappedBy = "user")
    private List<Playlists> playlists;
    @Column(name = "image_url")
    private String image;
    @OneToMany(mappedBy = "user")
    private List<SavedPlaylists> savedPlaylists;


    public User(String email, String password, String role) {
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public User(String username, String password, String role, String email, LocalDate birthdate, String country, String image) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
        this.birthdate = birthdate;
        this.country = country;
        this.image = image;
    }

    public User(String username, String password, String role, String email) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
    }


}