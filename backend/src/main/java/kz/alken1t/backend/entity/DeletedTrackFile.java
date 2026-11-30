package kz.alken1t.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Table(name = "deleted_track_files")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeletedTrackFile {
    @Id
    private String filename;
    private String storageName;
    private LocalDateTime enqueuedAt;
    private LocalDateTime nextAttemptAt;
    @Enumerated(EnumType.STRING)
    private Failure lastFailure;

    public enum Failure { STILL_REFERENCED, STORAGE_ERROR, UNEXPECTED_ERROR }
    private LocalDateTime cleanedAt;

    public DeletedTrackFile(String storageName, LocalDateTime nextAttemptAt) {
        this.filename = storageName.toLowerCase(Locale.ROOT);
        this.storageName = storageName;
        this.enqueuedAt = nextAttemptAt;
        this.nextAttemptAt = nextAttemptAt;
    }
}
