package kz.alken1t.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "playlist_tracks")
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistTracks {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "playlist_id", nullable = false)
    private Playlists playlist;

    @ManyToOne
    @JoinColumn(name = "track_id", nullable = false)
    private Tracks track;

    @Column(name = "added_at", nullable = false)
    private LocalDateTime addedAt;

    @Column(name = "track_order")
    private Integer trackOrder;

    public PlaylistTracks(Playlists playlist, Tracks track, LocalDateTime addedAt) {
        this.playlist = playlist;
        this.track = track;
        this.addedAt = addedAt;
    }
}
