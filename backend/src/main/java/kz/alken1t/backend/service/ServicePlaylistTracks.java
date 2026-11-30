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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        Playlists playlist = repositoryPlaylist.lockOwnedPlaylist(dto.getId(), user.getId()).orElse(null);
        if (playlist == null) {
            LOGGER.warn("Не найден плейлист {} для добавления трека", dto.getId());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не удалось найти плейлист в который нужно добавить трек");
        }

        double durationSeconds = readDuration(audio);
        Tracks track = repositoryTracks.save(new Tracks(
                dto.getTitle(), durationSeconds, audio, image == null ? defaultImg : image, true));
        appendTrack(playlist, track);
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
    @Transactional
    public ResponseEntity<?> addNewTrackInPlayList(@Valid @RequestBody PlayListTrackAddMusicDTO dto, User user) {
        Playlists playlist = repositoryPlaylist.lockOwnedPlaylist(dto.getIdPlayList(), user.getId()).orElse(null);
        if (playlist == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не удалось найти плейлист");
        }
        Tracks tracks = repositoryTracks.findById(dto.getMusicId()).orElse(null);
        if (tracks == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не удалось найти трек");
        }
        PlaylistTracks playlistTracks = repositoryPlaylistTracks.findByPlaylistIdAndTrackId(playlist.getId(), tracks.getId()).orElse(null);
        if (playlistTracks == null) {
            appendTrack(playlist, tracks);
            LOGGER.info("Добавление пользовательского трека в плейлист другого пользователя: {} трек: {} ", user.getUsername() ,tracks.getId());
            return ResponseEntity.ok("Трек добавился в плейлист");
        } else {
            return ResponseEntity.badRequest().body("Не удалось сохранить трек");
        }
    }

    @Transactional
    public ResponseEntity<Void> removeTrack(Long playlistId, Long playlistTrackId, User user) {
        if (repositoryPlaylist.lockOwnedPlaylist(playlistId, user.getId()).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var links = orderedLinks(playlistId);
        PlaylistTracks removed = links.stream()
                .filter(link -> link.getId().equals(playlistTrackId))
                .findFirst().orElse(null);
        if (removed == null) {
            return ResponseEntity.notFound().build();
        }
        repositoryPlaylistTracks.delete(removed);
        setPositions(links.stream().filter(link -> link != removed).toList());
        return ResponseEntity.noContent().build();
    }

    @Transactional
    public ResponseEntity<?> reorderTracks(Long playlistId, List<Long> playlistTrackIds, User user) {
        if (repositoryPlaylist.lockOwnedPlaylist(playlistId, user.getId()).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        List<PlaylistTracks> links = repositoryPlaylistTracks.findAllByPlaylistId(playlistId);
        Map<Long, PlaylistTracks> byId = new HashMap<>();
        links.forEach(link -> byId.put(link.getId(), link));
        // Removing each ID during lookup ensures duplicate IDs fail validation.
        List<PlaylistTracks> reordered = playlistTrackIds.stream().map(byId::remove).toList();
        if (!byId.isEmpty() || reordered.contains(null)) {
            return ResponseEntity.badRequest().body("Укажите все записи треков плейлиста по одному разу");
        }
        setPositions(reordered);
        return ResponseEntity.noContent().build();
    }

    private void appendTrack(Playlists playlist, Tracks track) {
        List<PlaylistTracks> links = orderedLinks(playlist.getId());
        setPositions(links);
        PlaylistTracks newLink = new PlaylistTracks(playlist, track, LocalDateTime.now());
        newLink.setTrackOrder(links.size() + 1);
        repositoryPlaylistTracks.save(newLink);
    }

    private List<PlaylistTracks> orderedLinks(Long playlistId) {
        return repositoryPlaylistTracks.findAllByPlaylistId(playlistId).stream()
                .sorted(PlaylistTracks.BY_POSITION)
                .toList();
    }

    private void setPositions(List<PlaylistTracks> links) {
        for (int i = 0; i < links.size(); i++) {
            links.get(i).setTrackOrder(i + 1);
        }
    }

}
