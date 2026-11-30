package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.SavedPlaylists;
import kz.alken1t.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RepositorySavedPlaylists extends JpaRepository<SavedPlaylists, Long> {
    @Query("select s from SavedPlaylists s where s.user = :user and s.playlist = :playlist and s.album is null")
    Optional<SavedPlaylists> findByUserAndPlaylist(User user, Playlists playlist);

    @Query("select s from SavedPlaylists s where s.user = :user and s.album = :album and s.playlist is null")
    Optional<SavedPlaylists> findByUserAndAlbum(User user, Albums album);

    @Modifying
    @Query("delete from SavedPlaylists s where s.user.id = :userId and s.playlist.id = :playlistId and s.album is null")
    void removeSavedPlaylist(@Param("userId") Long userId, @Param("playlistId") Long playlistId);

    @Modifying
    @Query("delete from SavedPlaylists s where s.user.id = :userId and s.album.id = :albumId and s.playlist is null")
    void removeSavedAlbum(@Param("userId") Long userId, @Param("albumId") Long albumId);

    @Query("select s from SavedPlaylists s where s.user.id=:id and s.playlist is not null and s.album is null ")
    List<SavedPlaylists> findAllByUserIdAndPlaylistNotNull(@Param("id") Long userId);
    @Query("select s from SavedPlaylists s where s.user.id=:id and s.album is not null and s.playlist is null ")
    List<SavedPlaylists> findAllByUserIdAndAlbumNotNull(@Param("id")Long userId);
}
