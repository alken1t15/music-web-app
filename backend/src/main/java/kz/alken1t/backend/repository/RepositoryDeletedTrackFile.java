package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.DeletedTrackFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface RepositoryDeletedTrackFile extends JpaRepository<DeletedTrackFile, String> {
    List<DeletedTrackFile> findTop100ByCleanedAtIsNullAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAscFilenameAsc(
            LocalDateTime now);

    interface PendingGroup {
        DeletedTrackFile.Failure getFailure();
        long getTotal();
        LocalDateTime getOldest();
    }

    @Query("""
            select f.lastFailure as failure, count(f) as total, min(f.enqueuedAt) as oldest
            from DeletedTrackFile f where f.cleanedAt is null group by f.lastFailure
            """)
    List<PendingGroup> pendingGroups();

    @Modifying
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Query("""
            update DeletedTrackFile f set f.cleanedAt = :cleanedAt, f.nextAttemptAt = :nextAttemptAt,
                f.lastFailure = :failure
            where f.filename = :filename and f.cleanedAt is null
            """)
    void finishAttempt(String filename, LocalDateTime cleanedAt, LocalDateTime nextAttemptAt,
                       DeletedTrackFile.Failure failure);
}
