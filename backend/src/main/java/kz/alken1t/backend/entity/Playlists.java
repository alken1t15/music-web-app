package kz.alken1t.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "playlists")
@Getter
@Setter
@NoArgsConstructor
public class Playlists implements Comparable<Playlists> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(name = "favorites", nullable = false)
    private boolean favorites;
    @Column(name = "is_public")
    private Boolean isPublic;
    @Column(name = "cover_url")
    private String coverUrl;
    @Column(name = "created_at")
    private LocalDate createdAt;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    @OneToMany(mappedBy = "playlist")
    private List<PlaylistTracks> playlistTracks;
    @OneToMany(mappedBy = "playlist")
    private List<SavedPlaylists> savedPlaylists;

    public Playlists(String title, Boolean isPublic, String coverUrl, LocalDate createdAt, User user) {
        this.title = title;
        this.isPublic = isPublic;
        this.coverUrl = coverUrl;
        this.createdAt = createdAt;
        this.user = user;
    }

    @Override
    public int compareTo(Playlists o) {
        return o.getCreatedAt().compareTo(getCreatedAt());
    }
}