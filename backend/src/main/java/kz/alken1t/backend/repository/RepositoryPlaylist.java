package kz.alken1t.backend.repository;

import jakarta.persistence.LockModeType;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepositoryPlaylist extends JpaRepository<Playlists, Long> {
    boolean existsByCoverUrlIgnoreCase(String filename);

    Playlists findByUserIdAndTitle(Long userId, String title);

    Optional<Playlists> findByUserIdAndId(Long userId, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Playlists p where p.id = :id and p.user.id = :userId")
    Optional<Playlists> lockOwnedPlaylist(@Param("id") Long id, @Param("userId") Long userId);

    Playlists findByTitleAndUser(String title, User user);

    List<Playlists> findAllByUserId(Long userId);
}
