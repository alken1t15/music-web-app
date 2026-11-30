package kz.alken1t.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class ListeningHistoryId implements Serializable {
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "track_id")
    private Long trackId;

    @Column(name = "played_at")
    private LocalDateTime playedAt;
}
