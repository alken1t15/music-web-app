package kz.alken1t.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Entity
@Table(name = "likes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TrackLike {
    @EmbeddedId
    private TrackLikeId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("trackId")
    @JoinColumn(name = "track_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Tracks track;

    @Column(name = "liked_at")
    private LocalDateTime likedAt;

    public TrackLike(TrackLikeId id, Tracks track, LocalDateTime likedAt) {
        this.track = track;
        this.id = id;
        this.likedAt = likedAt;
    }
}
