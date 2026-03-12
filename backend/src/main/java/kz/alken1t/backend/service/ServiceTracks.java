package kz.alken1t.backend.service;

import jakarta.annotation.Resource;
import kz.alken1t.backend.dto.TracksDTO;
import kz.alken1t.backend.entity.Tracks;
import kz.alken1t.backend.repository.RepositoryTracks;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ServiceTracks {
    @Resource
    private RepositoryTracks repositoryTracks;

    public List<TracksDTO> findAllTrackByAlbumId(Long albumId) {
        List<Tracks> tracks = repositoryTracks.findAllByAlbumId(albumId);
        if (tracks.isEmpty()) {
            return new ArrayList<>();
        }
        List<TracksDTO> tracksDTO = new ArrayList<>();
        for (Tracks track : tracks) {
            tracksDTO.add(new TracksDTO(track.getId(), track.getTitle(), track.getDurationSec(), track.getAudioUrl(), track.getCoverUrl()));
        }
        return tracksDTO;
    }

    public TracksDTO getRandomMusic() {
        Tracks track = repositoryTracks.findRandomTrackWithAlbum().orElse(null);
        return new TracksDTO(track.getId(), track.getTitle(), track.getDurationSec(), track.getAudioUrl(), track.getCoverUrl());
    }
}