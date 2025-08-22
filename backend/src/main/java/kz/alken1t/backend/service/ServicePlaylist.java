package kz.alken1t.backend.service;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import kz.alken1t.backend.dto.PlaylistDTO;
import kz.alken1t.backend.dto.PlaylistTracksDTO;
import kz.alken1t.backend.dto.TracksDTO;
import kz.alken1t.backend.entity.PlaylistTracks;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ServicePlaylist {
    @Resource
    private RepositoryPlaylist repositoryplaylist;

    public PlaylistDTO findById(@Valid @NotNull @Min(0) Long id) {
        Playlists playlist = repositoryplaylist.findById(id).orElse(null);
        if (playlist == null) {
            return null;
        }
        PlaylistDTO playlistDTO = new PlaylistDTO(playlist.getTitle(), playlist.getCoverUrl(), playlist.getCreatedAt());
        List<PlaylistTracksDTO> playlistTracks = new ArrayList<>();
        for (PlaylistTracks playlistTrack : playlist.getPlaylistTracks()) {
            PlaylistTracksDTO playlistTracksDTO = new PlaylistTracksDTO(playlistTrack.getAddedAt(), playlistTrack.getTrackOrder());
            playlistTracksDTO.setTrack(new TracksDTO(playlistTrack.getTrack().getTitle(), playlistTrack.getTrack().getDurationSec(), playlistTrack.getTrack().getAudioUrl(), playlistTrack.getTrack().getCoverUrl()));
            playlistTracks.add(playlistTracksDTO);
        }
        playlistDTO.setPlaylists(playlistTracks);
        return playlistDTO;
    }
}
