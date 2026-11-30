package kz.alken1t.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "playback_progress")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlaybackProgress {
    @Id
    private Long userId;
    private Long trackId;
    private long positionMs;
    private long revision;
    private LocalDateTime updatedAt;

    public PlaybackProgress(Long userId) {
        this.userId = userId;
    }

    public void update(Long trackId, long positionMs, LocalDateTime updatedAt) {
        this.trackId = trackId;
        this.positionMs = positionMs;
        this.updatedAt = updatedAt;
        revision++;
    }
}
