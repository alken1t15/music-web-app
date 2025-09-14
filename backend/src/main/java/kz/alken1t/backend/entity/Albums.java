package kz.alken1t.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "albums")
@Getter
@Setter
@NoArgsConstructor
public class Albums {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String description;
    @Column(name = "cover_url")
    private String coverUrl;
    @Column(name = "release_date")
    private LocalDate releaseDate;
    @OneToMany(mappedBy = "album")
    private List<Tracks> tracks;
    @ManyToOne
    @JoinColumn(name = "artist_id")
    private Artists artist;
    @OneToMany(mappedBy = "album")
    private List<SavedPlaylists> savedPlaylists;

    public Albums(String title, String coverUrl, LocalDate releaseDate) {
        this.title = title;
        this.coverUrl = coverUrl;
        this.releaseDate = releaseDate;
    }
}