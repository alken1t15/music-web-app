package kz.alken1t.backend.repository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import kz.alken1t.backend.entity.PlaylistTracks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepositoryPlaylistTracks extends JpaRepository<PlaylistTracks, Long> {

    @Query("select p from PlaylistTracks p join Tracks t on t.id = p.id where p.playlist.id = ?1 and t.title like %?2%")
    List<PlaylistTracks> findByPlaylistIdAndTrackTittle(Long id,String title);

}
