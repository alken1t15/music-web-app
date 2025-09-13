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
import kz.alken1t.backend.repository.RepositoryUser;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.xml.sax.SAXException;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static java.lang.Double.parseDouble;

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
    @Resource
    private ServiceUser serviceUser;

    public Boolean addNewTrack(@Valid PlaylistTracksAddDT0 dto) {
        try (FileInputStream input = new FileInputStream(music + dto.getAudioUrl())) {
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

            Tracks tracks = new Tracks(dto.getTitle(), durationSeconds, dto.getAudioUrl(), dto.getCoverUrl(), true);
            repositoryTracks.save(tracks);
            User user = serviceUser.getUserFromAuthentication();
            Playlists playlist = repositoryPlaylist.findByUserIdAndTitle(user.getId(), "Favorite");
            PlaylistTracks playlistTracks = new PlaylistTracks(playlist, tracks, LocalDateTime.now());
            repositoryPlaylistTracks.save(playlistTracks);
            return true;
        } catch (IOException e) {
            return false;
        } catch (TikaException e) {
            throw new RuntimeException(e);
        } catch (SAXException e) {
            throw new RuntimeException(e);
        }
    }

    public ResponseEntity<?> addNewTrackInPlayList(@Valid @RequestBody PlayListTrackAddMusicDTO dto) {
        User user = serviceUser.getUserFromAuthentication();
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
        }
        else {
            return ResponseEntity.badRequest().build();
        }
    }

}
