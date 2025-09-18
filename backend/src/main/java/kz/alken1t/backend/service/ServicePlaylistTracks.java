package kz.alken1t.backend.service;


import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import kz.alken1t.backend.dto.PlayListTrackAddMusicDTO;
import kz.alken1t.backend.dto.PlaylistTracksAddDT0;
import kz.alken1t.backend.entity.PlaylistTracks;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.Tracks;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryPlaylistTracks;
import kz.alken1t.backend.repository.RepositoryTracks;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.FileInputStream;
import java.time.LocalDateTime;

@Service
public class ServicePlaylistTracks {
    @Resource
    private RepositoryTracks repositoryTracks;
    @Resource
    private RepositoryPlaylistTracks repositoryPlaylistTracks;
    @Resource
    private RepositoryPlaylist repositoryPlaylist;
    @Value("${file.path.music}")
    private String music;

    public ResponseEntity<?> addNewTrack(@Valid PlaylistTracksAddDT0 dto, String audio, String image, User user) {
        try (FileInputStream input = new FileInputStream(music + audio)) {
            Metadata md = new Metadata();
            new AutoDetectParser().parse(input, new BodyContentHandler(), md);
            String durationMs = md.get("xmpDM:duration");
            double durationSeconds = 0;
            if (durationMs != null) {
                durationSeconds = Math.round(Double.parseDouble(durationMs));
                System.out.println("Продолжительность: " + durationSeconds + " секунд");
            } else {
                System.out.println("Не удалось определить длительность.");
            }

            Tracks tracks = new Tracks(dto.getTitle(), durationSeconds, audio, image, true);
            repositoryTracks.save(tracks);

            Playlists playlist = repositoryPlaylist.findByUserIdAndId(user.getId(), dto.getId()).orElse(null);
            if (playlist == null) {
                return ResponseEntity.notFound().build();
            }
            PlaylistTracks playlistTracks = new PlaylistTracks(playlist, tracks, LocalDateTime.now());
            repositoryPlaylistTracks.save(playlistTracks);
        } catch (Exception e) {
            ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<?> addNewTrackInPlayList(@Valid @RequestBody PlayListTrackAddMusicDTO dto, User user) {
        Playlists playlist = repositoryPlaylist.findByUserIdAndId(user.getId(), dto.getIdPlayList()).orElse(null);
        if (playlist == null) {
            return ResponseEntity.notFound().build();
        }
        Tracks tracks = repositoryTracks.findById(dto.getMusicId()).orElse(null);
        if (tracks == null) {
            return ResponseEntity.notFound().build();
        }
        PlaylistTracks playlistTracks = repositoryPlaylistTracks.findByPlaylistIdAndTrackId(playlist.getId(), tracks.getId()).orElse(null);
        if (playlistTracks == null) {
            repositoryPlaylistTracks.save(new PlaylistTracks(playlist, tracks, LocalDateTime.now()));
            return ResponseEntity.ok("Песня добавилась в плейлист");
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

}