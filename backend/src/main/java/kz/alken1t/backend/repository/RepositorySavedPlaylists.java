package kz.alken1t.backend.repository;

import kz.alken1t.backend.dto.SavedPlaylistUserDTO;
import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.SavedPlaylists;
import kz.alken1t.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RepositorySavedPlaylists extends JpaRepository<SavedPlaylists, Long> {
    Optional<SavedPlaylists> findByUserAndPlaylist(User user, Playlists playlist);

    Optional<SavedPlaylists> findByUserAndAlbum(User user, Albums album);

    List<SavedPlaylists> findAllByUserAndPlaylistNotNull(User user);

    List<SavedPlaylists> findAllByUserAndAlbumNotNull(User user);
}
