package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.PlaylistTracks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepositoryPlaylistTracks extends JpaRepository<PlaylistTracks, Long> {

    List<PlaylistTracks> findAllByPlaylistId(Long playlistId);

    @Query("""
            select distinct t from PlaylistTracks link join link.track t
            where link.playlist.id = :playlistId and t.isUserUploaded = true and t.uploadedBy.id = :userId
            order by t.id
            """)
    List<kz.alken1t.backend.entity.Tracks> findOwnedUploads(Long playlistId, Long userId);

    @Query("""
            select distinct link from PlaylistTracks link join fetch link.playlist
            where link.track.id in :trackIds and link.playlist.id <> :playlistId
            """)
    List<PlaylistTracks> findOtherUsages(List<Long> trackIds, Long playlistId);

    @Query("select p from PlaylistTracks p " +
            "where p.playlist.id = :id and p.playlist.user.id = :user and LOWER(p.track.title) like CONCAT('%', LOWER(:title), '%')")
    List<PlaylistTracks> findByPlaylistIdAndTrackTittleIfNotPublic(@Param("id") Long id, @Param("user") Long idUser, @Param("title") String title);

    @Query("select p from PlaylistTracks p " +
            "where p.playlist.id = :id and LOWER(p.track.title) like CONCAT('%', LOWER(:title), '%')")
    List<PlaylistTracks> findByPlaylistIdAndTrackTittle(@Param("id") Long id, @Param("title") String title);

    @Query("select distinct p.playlist.isPublic from PlaylistTracks p where p.playlist.id = :id")
    Boolean findByPlaylistIsPublic(@Param("id") Long id);

    Optional<PlaylistTracks> findByPlaylistIdAndTrackId(@Param("id") Long id, @Param("trackId") Long trackId);

}
