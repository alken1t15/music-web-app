package kz.alken1t.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.Comparator;

@Getter
@Setter
@Entity
@Table(name = "playlist_tracks")
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistTracks {
    public static final Comparator<PlaylistTracks> BY_POSITION = Comparator
            .comparing(PlaylistTracks::getTrackOrder, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(PlaylistTracks::getId, Comparator.nullsLast(Comparator.naturalOrder()));

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "playlist_id", nullable = false)
    @org.hibernate.annotations.OnDelete(action = org.hibernate.annotations.OnDeleteAction.CASCADE)
    private Playlists playlist;

    @ManyToOne
    @JoinColumn(name = "track_id", nullable = false)
    @org.hibernate.annotations.OnDelete(action = org.hibernate.annotations.OnDeleteAction.CASCADE)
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
