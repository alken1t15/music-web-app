package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.Tracks;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.List;
import java.util.Optional;

@Repository
public interface RepositoryTracks extends JpaRepository<Tracks, Long> {

    String VISIBLE = """
            (t.isUserUploaded = false or u.email = :email or exists (
                select 1 from PlaylistTracks link join link.playlist playlist left join playlist.user owner
                where link.track = t and (playlist.isPublic = true
                    or (t.uploadedBy is null and owner.email = :email))
            ))
            """;

    @Query("""
            select t from Tracks t left join t.uploadedBy u
            where locate(lower(:query), lower(t.title)) > 0 and
            """ + VISIBLE + " order by lower(t.title), t.id")
    Slice<Tracks> searchVisible(String query, String email, Pageable pageable);

    @Query(value = """
            with track_credits as (
                select track_id, artist_id from track_artists
                union
                select t.id, a.artist_id from tracks t join albums a on a.id = t.album_id
                where a.artist_id is not null
            ), signals as (
                select track_id, 1 as weight from listening_history where user_id = :userId
                union all
                select track_id, 3 as weight from likes where user_id = :userId
            ), preferences as (
                select c.artist_id, sum(s.weight) as weight
                from signals s join track_credits c on c.track_id = s.track_id
                group by c.artist_id
            ), candidates as (
                select c.track_id, sum(p.weight) as score
                from track_credits c join preferences p on p.artist_id = c.artist_id
                group by c.track_id
            )
            select t.* from candidates c join tracks t on t.id = c.track_id
            where t.is_user_uploaded = false
              and not exists (select 1 from signals s where s.track_id = t.id)
            order by c.score desc, t.id
            limit :limit
            """, nativeQuery = true)
    List<Tracks> recommend(Long userId, int limit);

    @Query("""
            select t from Tracks t where t.uploadedBy.id = :userId and t.isUserUploaded = true
                and (:query = '' or locate(lower(:query), lower(t.title)) > 0)
            order by t.id desc
            """)
    Slice<Tracks> findOwnUploads(Long userId, String query, Pageable pageable);

    List<Tracks> findAllByAlbumId(Long id);

    Optional<Tracks> findByUploadedByIdAndAudioSha256(Long userId, String audioSha256);

    List<Tracks> findByUploadedByIdAndIsUserUploadedTrueAndAudioSha256IsNullOrderByIdAsc(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Tracks t where t.id = :id")
    Optional<Tracks> lockById(Long id);

    @Query("select count(t) > 0 from Tracks t left join t.uploadedBy u where t.id = :id and " + VISIBLE)
    boolean isVisible(Long id, String email);

    @Query("select t from Tracks t left join t.uploadedBy u where t.id in :ids and " + VISIBLE)
    List<Tracks> findVisibleByIds(List<Long> ids, String email);

    boolean existsByAudioUrlIgnoreCase(String audioUrl);

    boolean existsByCoverUrlIgnoreCase(String coverUrl);

    @Query("select count(t) > 0 from Tracks t left join t.uploadedBy u where lower(t.audioUrl) = lower(:filename) and " + VISIBLE)
    boolean canStreamAudio(String filename, String email);

    @Query("select count(t) > 0 from Tracks t left join t.uploadedBy u where lower(t.coverUrl) = lower(:filename) and " + VISIBLE)
    boolean canViewCover(String filename, String email);

    @Query(value = """
    SELECT *
    FROM tracks
    WHERE album_id IS NOT NULL
    ORDER BY random()
    LIMIT 1
    """, nativeQuery = true)
    Optional<Tracks> findRandomTrackWithAlbum();

}