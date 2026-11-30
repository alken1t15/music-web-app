package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.ListeningHistory;
import kz.alken1t.backend.entity.ListeningHistoryId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface RepositoryListeningHistory extends JpaRepository<ListeningHistory, ListeningHistoryId> {
    @Query("select max(h.id.playedAt) from ListeningHistory h where h.id.userId = :userId and h.id.trackId = :trackId")
    LocalDateTime findLatestPlayedAt(@Param("userId") Long userId, @Param("trackId") Long trackId);

    @Query("""
            select h from ListeningHistory h join fetch h.track
            where h.id.userId = :userId
            order by h.id.playedAt desc, h.id.trackId desc
            """)
    Slice<ListeningHistory> findRecent(@Param("userId") Long userId, Pageable pageable);
}
