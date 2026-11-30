package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.ListeningHistory;
import kz.alken1t.backend.entity.ListeningHistoryId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.QueryHints;

import java.time.LocalDateTime;
import java.util.stream.Stream;

public interface RepositoryListeningHistory extends JpaRepository<ListeningHistory, ListeningHistoryId> {
    java.util.Optional<ListeningHistory> findByIdUserIdAndEventId(Long userId, java.util.UUID eventId);

    interface Ranking {
        Long getId();
        String getName();
        long getPlays();
    }

    @Query(value = """
            select t.id as id, t.title as name, count(*) as plays
            from listening_history h join tracks t on t.id = h.track_id
            where h.user_id = :userId and h.played_at >= :since
            group by t.id, t.title
            order by count(*) desc, t.id
            limit :limit
            """, nativeQuery = true)
    java.util.List<Ranking> topTracks(Long userId, LocalDateTime since, int limit);

    @Query(value = """
            select a.id as id, a.username as name, count(*) as plays
            from listening_history h
            join tracks t on t.id = h.track_id
            left join track_artists ta on ta.track_id = t.id
            left join albums al on al.id = t.album_id
            join artists a on a.id = coalesce(ta.artist_id, al.artist_id)
            where h.user_id = :userId and h.played_at >= :since
            group by a.id, a.username
            order by count(*) desc, a.id
            limit :limit
            """, nativeQuery = true)
    java.util.List<Ranking> topArtists(Long userId, LocalDateTime since, int limit);

    interface ExportRow {
        Long getTrackId();
        String getTitle();
        LocalDateTime getPlayedAt();
        String getDevice();
    }

    @Query("""
            select h.id.trackId as trackId, t.title as title, h.id.playedAt as playedAt, h.device as device
            from ListeningHistory h join h.track t
            where h.id.userId = :userId and h.id.playedAt >= :from and h.id.playedAt < :until
            order by h.id.playedAt desc, h.id.trackId desc
            """)
    @QueryHints(@QueryHint(name = org.hibernate.jpa.HibernateHints.HINT_FETCH_SIZE, value = "500"))
    Stream<ExportRow> streamForExport(Long userId, LocalDateTime from, LocalDateTime until);

    @Query("select max(h.id.playedAt) from ListeningHistory h where h.id.userId = :userId and h.id.trackId = :trackId")
    LocalDateTime findLatestPlayedAt(@Param("userId") Long userId, @Param("trackId") Long trackId);

    @Query("""
            select h from ListeningHistory h join fetch h.track
            where h.id.userId = :userId
            order by h.id.playedAt desc, h.id.trackId desc
            """)
    Slice<ListeningHistory> findRecent(@Param("userId") Long userId, Pageable pageable);
}
