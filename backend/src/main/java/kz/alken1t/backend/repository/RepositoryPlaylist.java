package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.Playlists;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositoryPlaylist extends JpaRepository<Playlists,Long> {
    Playlists findByUserIdAndTitle(Long userId, String title);

    Playlists findByUserIdAndId(Long userId, Long id);
}
