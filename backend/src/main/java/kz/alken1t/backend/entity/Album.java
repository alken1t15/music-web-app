package kz.alken1t.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "album")
@Getter
@Setter
@NoArgsConstructor
public class Album {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private String img;
    @Column(name = "release_date")
    private LocalDate releaseDate;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "artist_album",
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "album_id",
                    referencedColumnName = "id"))
    private List<User> artist;

    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "user_album",
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "album_id",
                    referencedColumnName = "id"))
    private List<User> users;

    @OneToMany(mappedBy = "album")
    private List<Music> musics;


    @OneToMany(mappedBy = "album")
    private List<AlbumMusic> albumMusics;

    public Album(String name, String img, LocalDate releaseDate, User user) {
        this.name = name;
        this.img = img;
        this.releaseDate = releaseDate;
        this.user = user;
    }
}