package kz.alken1t.backend.service;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import kz.alken1t.backend.dto.AlbumDTO;
import kz.alken1t.backend.dto.PlaylistDTO;
import kz.alken1t.backend.dto.SavedAlbumUserDTO;
import kz.alken1t.backend.dto.SavedPlaylistUserDTO;
import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.SavedPlaylists;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryAlbum;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositorySavedPlaylists;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Service
public class ServiceSavedPlaylists {
    @Resource
    private RepositorySavedPlaylists repositorySavedPlaylists;

    @Resource
    private RepositoryPlaylist repositoryPlaylist;

    @Resource
    private RepositoryAlbum repositoryAlbum;

    @Resource
    private ServicePlaylist servicePlaylist;

    @Resource
    private ServiceAlbum serviceAlbum;

    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceSavedPlaylists.class);

    /**
     * Adds another user's playlist to the current user's saved collection.
     * Duplicate saved playlist records are rejected.
     */
    public ResponseEntity<?> addNewPlaylist(@Valid SavedPlaylistUserDTO savedPlaylistUserDTO, User user) {
        Playlists playlists = repositoryPlaylist.findById(savedPlaylistUserDTO.getIdPlaylist()).orElse(null);
        if (playlists == null || !ServicePlaylist.canView(playlists, user)) {
            LOGGER.warn("Попытка добавление несуществующего чужого плейлиста к себе id плейлиста: {}, пользователь: {} ", savedPlaylistUserDTO.getIdPlaylist(),user.getUsername());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не удалось найти плейлист другого пользователя");
        }
        SavedPlaylists checkHave = repositorySavedPlaylists.findByUserAndPlaylist(user, playlists).orElse(null);
        if (checkHave != null) {
            LOGGER.warn("Добавление чужого плейлиста к себе который уже добавлен id плейлиста: {}, пользователь: {} ", savedPlaylistUserDTO.getIdPlaylist(), user.getUsername());
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Добавление чужого плейлиста к себе который уже добавлен");
        }
        SavedPlaylists savedPlaylists = new SavedPlaylists(LocalDateTime.now(), user, playlists);
        if (!saveUnlessDuplicate(savedPlaylists, "saved_playlists_user_playlist_uq")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Добавление чужого плейлиста к себе который уже добавлен");
        }
        LOGGER.info("Плейлист был успешно добавлен к пользователю, плейлист: {}, пользователь: {} ", savedPlaylistUserDTO.getIdPlaylist(), user.getUsername());
        return ResponseEntity.ok().build();
    }

    /**
     * Adds an album to the current user's saved collection.
     * The same album cannot be saved twice by one user.
     */
    public ResponseEntity<?> addNewAlbum(@Valid SavedAlbumUserDTO savedAlbumUserDTO, User user) {
        Albums album = repositoryAlbum.findById(savedAlbumUserDTO.getIdAlbum()).orElse(null);
        if (album == null) {
            LOGGER.warn("Попытка добавление несуществующего альбома к себе id альбома: {}, пользователь: {} ", savedAlbumUserDTO.getIdAlbum(),user.getUsername());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не удалось найти альбом");
        }
        SavedPlaylists checkHave = repositorySavedPlaylists.findByUserAndAlbum(user, album).orElse(null);
        if (checkHave != null) {
            LOGGER.warn("Добавление альбома к себе который уже добавлен id альбома: {}, пользователь: {} ", savedAlbumUserDTO.getIdAlbum(), user.getUsername());
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Добавление альбома к себе, который уже добавлен");
        }
        SavedPlaylists savedPlaylists = new SavedPlaylists(LocalDateTime.now(), user, album);
        if (!saveUnlessDuplicate(savedPlaylists, "saved_playlists_user_album_uq")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Добавление альбома к себе, который уже добавлен");
        }
        LOGGER.info("Альбом был успешно добавлен к пользователю, альбом: {}, пользователь: {} ", savedAlbumUserDTO.getIdAlbum(), user.getUsername());
        return ResponseEntity.ok().build();
    }

    private boolean saveUnlessDuplicate(SavedPlaylists item, String constraint) {
        try {
            repositorySavedPlaylists.save(item);
            return true;
        } catch (DataIntegrityViolationException ex) {
            if (ex.getCause() instanceof ConstraintViolationException violation
                    && constraint.equals(violation.getConstraintName())) {
                return false;
            }
            throw ex;
        }
    }

    @Transactional
    public void removePlaylist(Long playlistId, User user) {
        repositorySavedPlaylists.removeSavedPlaylist(user.getId(), playlistId);
    }

    @Transactional
    public void removeAlbum(Long albumId, User user) {
        repositorySavedPlaylists.removeSavedAlbum(user.getId(), albumId);
    }

    /**
     * Returns saved playlists ordered by the date when the user saved them.
     */
    public List<PlaylistDTO> findByPlaylist(User user) {
        // Sort a mutable copy: mocked repositories and some callers can provide immutable lists.
        List<SavedPlaylists> playlists = new ArrayList<>(repositorySavedPlaylists.findAllByUserIdAndPlaylistNotNull(user.getId()));
        playlists.sort(Comparator.comparing(SavedPlaylists::getCreatedAt));
        if (playlists.isEmpty()) {
            return Collections.emptyList();
        }
        List<PlaylistDTO> playlistDTOList = new ArrayList<>();
        for (SavedPlaylists savedPlaylists : playlists) {
            var playlist = savedPlaylists.getPlaylist();
            if (ServicePlaylist.canView(playlist, user)) {
                playlistDTOList.add(servicePlaylist.findByPlaylistId(playlist.getId()));
            }
        }
        return playlistDTOList;
    }

    /**
     * Returns saved albums ordered by the date when the user saved them.
     */
    public List<AlbumDTO> findByAlbum(User user) {
        // Sort a mutable copy: mocked repositories and some callers can provide immutable lists.
        List<SavedPlaylists> playlists = new ArrayList<>(repositorySavedPlaylists.findAllByUserIdAndAlbumNotNull(user.getId()));
        playlists.sort(Comparator.comparing(SavedPlaylists::getCreatedAt));
        if (playlists.isEmpty()) {
            return Collections.emptyList();
        }
        List<AlbumDTO> albumDTOS = new ArrayList<>();
        for (SavedPlaylists savedPlaylists : playlists) {
            albumDTOS.add(serviceAlbum.findByAlbumId(savedPlaylists.getAlbum().getId()));
        }
        return albumDTOS;
    }
}
