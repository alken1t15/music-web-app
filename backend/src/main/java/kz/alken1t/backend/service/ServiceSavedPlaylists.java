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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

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

    public ResponseEntity<?> addNewPlaylist(@Valid SavedPlaylistUserDTO savedPlaylistUserDTO, User user) {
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

    public ResponseEntity<?> addNewAlbum(@Valid SavedAlbumUserDTO savedAlbumUserDTO, User user) {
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

    public List<PlaylistDTO> findByPlaylist(User user) {
        List<SavedPlaylists> playlists = repositorySavedPlaylists.findAllByUserIdAndPlaylistNotNull(user.getId());
        playlists.sort(Comparator.comparing(SavedPlaylists::getCreatedAt));
        if (playlists.isEmpty()) {
            return Collections.emptyList();
        }
        List<PlaylistDTO> playlistDTOList = new ArrayList<>();
        for (SavedPlaylists savedPlaylists : playlists) {
            playlistDTOList.add(servicePlaylist.findByPlaylistId(savedPlaylists.getPlaylist().getId()));
        }
        return playlistDTOList;
    }

    public List<AlbumDTO> findByAlbum(User user) {
        List<SavedPlaylists> playlists = repositorySavedPlaylists.findAllByUserIdAndAlbumNotNull(user.getId());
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