package kz.alken1t.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "listening_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ListeningHistory {
    @EmbeddedId
    private ListeningHistoryId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "track_id", insertable = false, updatable = false)
    private Tracks track;

    @Column(length = 100)
    private String device;

    public ListeningHistory(ListeningHistoryId id, String device) {
        this.id = id;
        this.device = device;
    }
}
