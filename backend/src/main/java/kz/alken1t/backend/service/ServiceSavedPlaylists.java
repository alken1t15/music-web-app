package kz.alken1t.backend.service;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import kz.alken1t.backend.dto.SavedAlbumUserDTO;
import kz.alken1t.backend.dto.SavedPlaylistUserDTO;
import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.SavedPlaylists;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryAlbum;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositorySavedPlaylists;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ServiceSavedPlaylists {
    @Resource
    private ServiceUser serviceUser;

    @Resource
    private RepositorySavedPlaylists repositorySavedPlaylists;

    @Resource
    private RepositoryPlaylist repositoryPlaylist;

    @Resource
    private RepositoryAlbum repositoryAlbum;

    public ResponseEntity<?> addNewPlaylist(@Valid SavedPlaylistUserDTO savedPlaylistUserDTO) {
        User user = serviceUser.getUserFromAuthentication();
        Playlists playlists = repositoryPlaylist.findById(savedPlaylistUserDTO.getIdPlaylist()).orElse(null);
        if (playlists == null) {
            return ResponseEntity.notFound().build();
        }
        SavedPlaylists checkHave = repositorySavedPlaylists.findByUserAndPlaylist(user, playlists).orElse(null);
        if (checkHave != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        SavedPlaylists savedPlaylists = new SavedPlaylists(LocalDateTime.now(), user, playlists);
        repositorySavedPlaylists.save(savedPlaylists);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<?> addNewAlbum(@Valid SavedAlbumUserDTO savedAlbumUserDTO) {
        User user = serviceUser.getUserFromAuthentication();
        Albums album = repositoryAlbum.findById(savedAlbumUserDTO.getIdAlbum()).orElse(null);
        if (album == null) {
            return ResponseEntity.notFound().build();
        }
        SavedPlaylists checkHave = repositorySavedPlaylists.findByUserAndAlbum(user, album).orElse(null);
        if (checkHave != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        SavedPlaylists savedPlaylists = new SavedPlaylists(LocalDateTime.now(), user, album);
        repositorySavedPlaylists.save(savedPlaylists);
        return ResponseEntity.ok().build();
    }
}