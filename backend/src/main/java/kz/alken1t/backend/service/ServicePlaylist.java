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
import kz.alken1t.backend.repository.RepositoryTracks;
import kz.alken1t.backend.repository.RepositoryUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ServicePlaylist {
    @Resource
    private ServiceUser serviceUser;
    @Resource
    private RepositoryPlaylist repositoryplaylist;

    @Resource
    private RepositoryPlaylistTracks repositoryplaylisttracks;

    public PlaylistDTO findById(@Valid @NotNull @Min(0) Long id) {
        Playlists playlist = repositoryplaylist.findById(id).orElse(null);
        if (playlist == null) {
            return null;
        }
        PlaylistDTO playlistDTO = new PlaylistDTO(playlist.getId(), playlist.getTitle(), playlist.getCoverUrl(), playlist.getCreatedAt());
        List<PlaylistTracksDTO> playlistTracks = new ArrayList<>();
        for (PlaylistTracks playlistTrack : playlist.getPlaylistTracks()) {
            PlaylistTracksDTO playlistTracksDTO = new PlaylistTracksDTO(playlistTrack.getAddedAt(), playlistTrack.getTrackOrder());
            playlistTracksDTO.setTrack(new TracksDTO(playlistTrack.getTrack().getId(), playlistTrack.getTrack().getTitle(), playlistTrack.getTrack().getDurationSec(), playlistTrack.getTrack().getAudioUrl(), playlistTrack.getTrack().getCoverUrl()));
            playlistTracks.add(playlistTracksDTO);
        }
        playlistDTO.setInfoTracks(playlistTracks);
        return playlistDTO;
    }

    public Boolean createPlayList(@Valid PlaylistCreateDTO dto) {
        User user = serviceUser.getUserFromAuthentication();
        Playlists playlist = repositoryplaylist.findByUserIdAndTitle(user.getId(), dto.getTitle());
        if (playlist == null) {
            playlist = new Playlists(dto.getTitle(), dto.getIsPublic(), dto.getCoverUrl(), LocalDate.now(), user);
            repositoryplaylist.save(playlist);
            return true;
        }
        return false;
    }

    public Boolean editPlayList(@Valid PlaylistEditDTO dto) {
        User user = serviceUser.getUserFromAuthentication();
        Playlists playlist = repositoryplaylist.findByUserIdAndId(user.getId(), dto.getId()).orElse(null);
        if (playlist != null) {
            playlist.setTitle(dto.getTitle());
            playlist.setIsPublic(dto.getIsPublic());
            playlist.setCoverUrl(dto.getCoverUrl());
            playlist.setCreatedAt(LocalDate.now());
            Playlists playlistCheck = repositoryplaylist.findByUserIdAndTitle(user.getId(), dto.getTitle());
            if (playlistCheck != null) {
                return false;
            }
            repositoryplaylist.save(playlist);
            return true;
        }
        return false;
    }

    public Boolean deletePlayList(@Valid @Min(0) @NotNull Long id) {
        User user = serviceUser.getUserFromAuthentication();
        Playlists playlist = repositoryplaylist.findByUserIdAndId(user.getId(), id).orElse(null);
        if (playlist != null) {
            repositoryplaylist.delete(playlist);
            return true;
        }
        return false;
    }

    public ResponseEntity<?> findMusicInPlayList(@Valid PlayListMusicFindDTO dto) {
        User user = serviceUser.getUserFromAuthentication();
        Boolean isPublic = repositoryplaylisttracks.findByPlaylistIsPublic(dto.getId());
        List<PlaylistTracks> tracks;
        if (!isPublic) {
            tracks = repositoryplaylisttracks.findByPlaylistIdAndTrackTittleIfNotPublic(dto.getId(), user.getId(), dto.getTitle());
        } else {
            tracks = repositoryplaylisttracks.findByPlaylistIdAndTrackTittle(dto.getId(), dto.getTitle());
        }
        if (tracks.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        List<TracksDTO> tracksDTO = new ArrayList<>();
        for (PlaylistTracks playlistTracks : tracks) {
            Tracks track = playlistTracks.getTrack();
            tracksDTO.add(new TracksDTO(track.getId(),track.getTitle(), track.getDurationSec(), track.getAudioUrl(), track.getCoverUrl()));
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
        List<Playlists> playlists = repositoryplaylist.findAllByUserId(user.getId());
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
