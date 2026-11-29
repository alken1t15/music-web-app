package kz.alken1t.backend.service;


import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import kz.alken1t.backend.dto.PlayListTrackAddMusicDTO;
import kz.alken1t.backend.dto.PlaylistTracksAddDT0;
import kz.alken1t.backend.entity.PlaylistTracks;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.Tracks;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.exception.ErrorMusicTime;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryPlaylistTracks;
import kz.alken1t.backend.repository.RepositoryTracks;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.sax.BodyContentHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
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
    private final String defaultImg = "default.png";

    private final Logger LOGGER = LoggerFactory.getLogger(ServicePlaylistTracks.class);

    /**
     * Creates a user-uploaded track and immediately attaches it to one of the user's playlists.
     * Apache Tika is used to read mp3 metadata and calculate track duration.
     */
    @Transactional
    public ResponseEntity<?> addNewTrack(@Valid PlaylistTracksAddDT0 dto, String audio, String image, User user) {
        Playlists playlist = repositoryPlaylist.findByUserIdAndId(user.getId(), dto.getId()).orElse(null);
        if (playlist == null) {
            LOGGER.warn("Не найден плейлист {} для добавления трека", dto.getId());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не удалось найти плейлист в который нужно добавить трек");
        }

        double durationSeconds = readDuration(audio);
        Tracks track = repositoryTracks.save(new Tracks(
                dto.getTitle(), durationSeconds, audio, image == null ? defaultImg : image, true));
        repositoryPlaylistTracks.save(new PlaylistTracks(playlist, track, LocalDateTime.now()));
        return ResponseEntity.ok().build();
    }

    private double readDuration(String audio) {
        try (InputStream input = Files.newInputStream(Path.of(music).resolve(audio))) {
            Metadata metadata = new Metadata();
            new AutoDetectParser().parse(input, new BodyContentHandler(), metadata);
            String duration = metadata.get("xmpDM:duration");
            if (duration != null) {
                return Math.round(Double.parseDouble(duration));
            }
            LOGGER.warn("Не удалось определить длительность музыки {}", audio);
            return 0;
        } catch (Exception e) {
            LOGGER.warn("Ошибка при обработке времени в музыке {}", audio, e);
            throw new ErrorMusicTime("Не удалось обработать время для музыки");
        }
    }

    /**
     * Adds an existing track to the current user's playlist.
     * Duplicate playlist-track links are rejected to keep the playlist clean.
     */
    public ResponseEntity<?> addNewTrackInPlayList(@Valid @RequestBody PlayListTrackAddMusicDTO dto, User user) {
        Playlists playlist = repositoryPlaylist.findByUserIdAndId(user.getId(), dto.getIdPlayList()).orElse(null);
        if (playlist == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не удалось найти плейлист");
        }
        Tracks tracks = repositoryTracks.findById(dto.getMusicId()).orElse(null);
        if (tracks == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не удалось найти трек");
        }
        PlaylistTracks playlistTracks = repositoryPlaylistTracks.findByPlaylistIdAndTrackId(playlist.getId(), tracks.getId()).orElse(null);
        if (playlistTracks == null) {
            repositoryPlaylistTracks.save(new PlaylistTracks(playlist, tracks, LocalDateTime.now()));
            LOGGER.info("Добавление пользовательского трека в плейлист другого пользователя: {} трек: {} ", user.getUsername() ,tracks.getId());
            return ResponseEntity.ok("Трек добавился в плейлист");
        } else {
            return ResponseEntity.badRequest().body("Не удалось сохранить трек");
        }
    }

}
