package kz.alken1t.backend.repository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import kz.alken1t.backend.entity.PlaylistTracks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepositoryPlaylistTracks extends JpaRepository<PlaylistTracks, Long> {

    @Query("select p from PlaylistTracks p " +
            "where p.playlist.id = :id and p.playlist.user.id = :user and LOWER(p.track.title) like CONCAT('%', LOWER(:title), '%')")
    List<PlaylistTracks> findByPlaylistIdAndTrackTittleIfNotPublic(@Param("id") Long id, @Param("user") Long idUser, @Param("title") String title);

    @Query("select p from PlaylistTracks p " +
            "where p.playlist.id = :id and LOWER(p.track.title) like CONCAT('%', LOWER(:title), '%')")
    List<PlaylistTracks> findByPlaylistIdAndTrackTittle(@Param("id") Long id, @Param("title") String title);

    @Query("select p.playlist.isPublic from PlaylistTracks p join Tracks t on t.id = p.id where p.playlist.id = :id")
    Boolean findByPlaylistIsPublic(@Param("id") Long id);

    Optional<PlaylistTracks> findByPlaylistIdAndTrackId(@Param("id") Long id, @Param("trackId") Long trackId);

}
