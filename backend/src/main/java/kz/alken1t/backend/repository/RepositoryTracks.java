package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.Tracks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.sound.midi.Track;
import java.util.List;
import java.util.Optional;

@Repository
public interface RepositoryTracks extends JpaRepository<Tracks, Long> {

    List<Tracks> findAllByAlbumId(Long id);

    @Query(value = """
    SELECT *
    FROM tracks
    WHERE album_id IS NOT NULL
    ORDER BY random()
    LIMIT 1
    """, nativeQuery = true)
    Optional<Tracks> findRandomTrackWithAlbum();

}