package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepositoryPlaylist extends JpaRepository<Playlists, Long> {
    Playlists findByUserIdAndTitle(Long userId, String title);

    Optional<Playlists> findByUserIdAndId(Long userId, Long id);

    Playlists findByTitleAndUser(String title, User user);

    List<Playlists> findAllByUserId(Long userId);
}