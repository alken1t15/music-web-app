package kz.alken1t.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "saved_playlists")
@Getter
@Setter
@NoArgsConstructor
public class SavedPlaylists {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "saved_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne()
    @JoinColumn(name = "playlist_id")
    @org.hibernate.annotations.OnDelete(action = org.hibernate.annotations.OnDeleteAction.CASCADE)
    private Playlists playlist;

    @ManyToOne()
    @JoinColumn(name = "albums_id")
    private Albums album;

    public SavedPlaylists(LocalDateTime createdAt, User user, Playlists playlist) {
        this.createdAt = createdAt;
        this.user = user;
        this.playlist = playlist;
    }

    public SavedPlaylists(LocalDateTime createdAt, User user, Albums album) {
        this.createdAt = createdAt;
        this.user = user;
        this.album = album;
    }
}