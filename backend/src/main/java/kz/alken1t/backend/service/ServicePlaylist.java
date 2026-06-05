package kz.alken1t.backend.service;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import kz.alken1t.backend.dto.*;
import kz.alken1t.backend.entity.PlaylistTracks;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.Tracks;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryPlaylistTracks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ServicePlaylist {
    @Resource
    private RepositoryPlaylist repositoryplaylist;

    @Resource
    private RepositoryPlaylistTracks repositoryplaylisttracks;

    private final Logger LOGGER = LoggerFactory.getLogger(ServicePlaylist.class);

    public Playlists findById(long id) {
        return repositoryplaylist.findById(id).orElse(null);
    }

    public Playlists findByIdAndUserId(long id,User user) {
        return repositoryplaylist.findByUserIdAndId(user.getId(),id).orElse(null);
    }

    public ResponseEntity<?> getPlayListById(@Valid @NotNull @Min(0) Long id) {
        Playlists playlist = findById(id);
        if (playlist == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Плейлист не был найден по id");
        }
        PlaylistDTO playlistDTO = new PlaylistDTO(playlist.getId(), playlist.getTitle(), playlist.getCoverUrl(), playlist.getCreatedAt());
        List<PlaylistTracksDTO> playlistTracks = new ArrayList<>();
        if (playlist.getPlaylistTracks().isEmpty()) {
            playlistDTO.setInfoTracks(new ArrayList<>());
            return ResponseEntity.ok(playlistDTO);
        }
        for (PlaylistTracks playlistTrack : playlist.getPlaylistTracks()) {
            PlaylistTracksDTO playlistTracksDTO = new PlaylistTracksDTO(playlistTrack.getAddedAt(), playlistTrack.getTrackOrder());
            playlistTracksDTO.setTrack(new TracksDTO(playlistTrack.getTrack().getId(), playlistTrack.getTrack().getTitle(), playlistTrack.getTrack().getDurationSec(), playlistTrack.getTrack().getAudioUrl(), playlistTrack.getTrack().getCoverUrl()));
            playlistTracks.add(playlistTracksDTO);
        }
        playlistDTO.setInfoTracks(playlistTracks);
        return ResponseEntity.ok(playlistDTO);
    }

    public ResponseEntity<?> createPlayList(@Valid PlaylistCreateDTO dto, User user, String second) {
        Playlists playlist = repositoryplaylist.findByUserIdAndTitle(user.getId(), dto.getTitle());
        if (playlist == null) {
            playlist = new Playlists(dto.getTitle(), dto.getIsPublic(), second, LocalDate.now(), user);
            repositoryplaylist.save(playlist);
            LOGGER.info("Был создан новый плейлист: {} у пользователя: {}", playlist.getId(), user.getUsername());
            return ResponseEntity.ok("Плейлист создан");
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Плейлист с таким названием уже есть");
        }
    }

    public ResponseEntity<?> editPlayList(@Valid PlaylistEditDTO dto, User user, String image) {
        Playlists playlist = repositoryplaylist.findByUserIdAndId(user.getId(), dto.getId()).orElse(null);
        if (playlist != null) {
            Playlists playlistCheck = repositoryplaylist.findByUserIdAndTitle(user.getId(), dto.getTitle());
            if (playlistCheck != null && !playlistCheck.getId().equals(playlist.getId())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Плейлист с таким названием уже есть");
            }
            playlist.setTitle(dto.getTitle());
            playlist.setIsPublic(dto.getIsPublic());
            if (image != null) {
                playlist.setCoverUrl(image);
            }
            playlist.setCreatedAt(LocalDate.now());
            repositoryplaylist.save(playlist);
            return ResponseEntity.ok("Плейлист изменен успешно");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не был найден такой плейлист у пользователя");
    }

    public ResponseEntity<?> deletePlayList(Playlists playlist) {
        if (playlist != null) {
            repositoryplaylist.delete(playlist);
            return ResponseEntity.ok("Плейлист был удален");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не был найден плейлист у пользователя для удаления");
    }

    public ResponseEntity<?> findMusicInPlayList(@Valid PlayListMusicFindDTO dto, User user) {
        Playlists playlists = findById(dto.getId());
        if (playlists == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Плейлист не был найден по id");
        }
        Boolean isPublic = playlists.getIsPublic();
        if (!isPublic && !playlists.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Поиск песни в не публичном плейлисте, который не принадлежит пользователю");
        }
        List<PlaylistTracks> tracks;
        if (isPublic) {
            tracks = repositoryplaylisttracks.findByPlaylistIdAndTrackTittle(dto.getId(), dto.getTitle());
        } else {
            tracks = repositoryplaylisttracks.findByPlaylistIdAndTrackTittleIfNotPublic(dto.getId(), user.getId(), dto.getTitle());
        }
        if (tracks.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не был найден трек по названию: " + dto.getTitle());
        }
        List<TracksDTO> tracksDTO = new ArrayList<>();
        for (PlaylistTracks playlistTracks : tracks) {
            if (playlistTracks.getTrack()==null){
                continue;
            }
            Tracks track = playlistTracks.getTrack();
            tracksDTO.add(new TracksDTO(track.getId(), track.getTitle(), track.getDurationSec(), track.getAudioUrl(), track.getCoverUrl()));
        }
        return new ResponseEntity<>(tracksDTO, HttpStatus.OK);
    }

    public PlaylistDTO findByPlaylistId(Long id) {
        Playlists playlist = repositoryplaylist.findById(id).orElse(null);
        if (playlist == null) {
            return null;
        }
        return new PlaylistDTO(playlist.getId(), playlist.getTitle(), playlist.getCoverUrl(), playlist.getCreatedAt());
    }


    public List<PlaylistDTO> findByAllPlaylistUser(User user) {
        List<Playlists> playlists = new ArrayList<>(repositoryplaylist.findAllByUserId(user.getId()));
        if (playlists.isEmpty()) {
            return null;
        }
        playlists.sort((p1, p2) -> p1.getCreatedAt().compareTo(p2.getCreatedAt()));
        List<PlaylistDTO> playlistDTO = new ArrayList<>();
        for (Playlists playlist : playlists) {
            playlistDTO.add(new PlaylistDTO(playlist.getId(), playlist.getTitle(), playlist.getCoverUrl(), playlist.getCreatedAt()));

        }
        return playlistDTO;
    }

}
