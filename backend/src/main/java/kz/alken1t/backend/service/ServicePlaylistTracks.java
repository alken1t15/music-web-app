package kz.alken1t.backend.service;


import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import kz.alken1t.backend.dto.DuplicateTrackResponse;
import kz.alken1t.backend.dto.PlayListTrackAddMusicDTO;
import kz.alken1t.backend.dto.BulkPlaylistTracksResponse;
import kz.alken1t.backend.dto.BulkPlaylistTracksResponse.Result;
import kz.alken1t.backend.dto.BulkPlaylistTracksResponse.Status;
import kz.alken1t.backend.dto.PlaylistTracksAddDT0;
import kz.alken1t.backend.entity.PlaylistTracks;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.Tracks;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.exception.ErrorImgFile;
import kz.alken1t.backend.exception.ErrorMusicFile;
import kz.alken1t.backend.exception.ErrorMusicTime;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryPlaylistTracks;
import kz.alken1t.backend.repository.RepositoryTracks;
import kz.alken1t.backend.repository.RepositoryUser;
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
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;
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
    @Resource
    private RepositoryUser users;
    @Resource
    private ServiceFile files;
    @Value("${file.path.music}")
    private String music;
    private final String defaultImg = "default.png";

    private final Logger LOGGER = LoggerFactory.getLogger(ServicePlaylistTracks.class);

    /**
     * Creates a user-uploaded track and immediately attaches it to one of the user's playlists.
     * Apache Tika is used to read mp3 metadata and calculate track duration.
     */
    @Transactional
    public ResponseEntity<?> addNewTrack(@Valid PlaylistTracksAddDT0 dto, User user) {
        Playlists playlist = repositoryPlaylist.lockOwnedPlaylist(dto.getId(), user.getId()).orElse(null);
        if (playlist == null) {
            LOGGER.warn("Не найден плейлист {} для добавления трека", dto.getId());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не удалось найти плейлист в который нужно добавить трек");
        }

        String filename = dto.getAudio().getOriginalFilename();
        if (dto.getAudio().isEmpty() || filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".mp3")
                || filename.contains("/") || filename.contains("\\") || filename.contains(":")) {
            throw new ErrorMusicFile("Не удалось сохранить музыку");
        }
        String hash;
        try (var audio = dto.getAudio().getInputStream()) {
            hash = sha256(audio);
        } catch (IOException ex) {
            LOGGER.warn("Не удалось прочитать загруженный MP3", ex);
            throw new ErrorMusicFile("Не удалось прочитать музыку");
        }

        // The same uploader can submit requests for different playlists at the same time.
        users.lockById(user.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var duplicate = repositoryTracks.findByUploadedByIdAndAudioSha256(user.getId(), hash)
                .orElseGet(() -> findLegacyUpload(user.getId(), hash, dto.getAudio().getSize()));
        if (duplicate != null) {
            boolean linked = repositoryPlaylistTracks.findByPlaylistIdAndTrackId(playlist.getId(), duplicate.getId())
                    .isPresent();
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new DuplicateTrackResponse("DUPLICATE_TRACK", duplicate.getId(), linked));
        }

        var audio = files.uploadFile(dto.getAudio());
        if (!audio.getFirst()) {
            throw new ErrorMusicFile("Не удалось сохранить музыку");
        }
        files.deleteOnRollback(audio.getSecond());
        String cover = defaultImg;
        if (dto.getImage() != null && !dto.getImage().isEmpty()) {
            var image = files.uploadFile(dto.getImage());
            if (!image.getFirst()) {
                throw new ErrorImgFile("Не удалось сохранить изображение");
            }
            cover = image.getSecond();
            files.deleteOnRollback(cover);
        }

        double duration = readDuration(audio.getSecond());
        Tracks track = new Tracks(dto.getTitle(), duration, audio.getSecond(), cover, true);
        track.setUploadedBy(user);
        track.setAudioSha256(hash);
        appendTrack(playlist, repositoryTracks.save(track));
        return ResponseEntity.ok().build();
    }

    private Tracks findLegacyUpload(Long userId, String hash, long size) {
        Path root = Path.of(music).toAbsolutePath().normalize();
        for (var track : repositoryTracks.findByUploadedByIdAndIsUserUploadedTrueAndAudioSha256IsNullOrderByIdAsc(userId)) {
            if (track.getAudioUrl() == null || !track.getAudioUrl().toLowerCase(Locale.ROOT).endsWith(".mp3")
                    || track.getAudioUrl().contains("/") || track.getAudioUrl().contains("\\")
                    || track.getAudioUrl().contains(":")) {
                continue;
            }
            Path stored = root.resolve(track.getAudioUrl()).normalize();
            try {
                if (!Files.isRegularFile(stored, LinkOption.NOFOLLOW_LINKS) || Files.size(stored) != size) {
                    continue;
                }
                try (var audio = Files.newInputStream(stored)) {
                    if (hash.equals(sha256(audio))) {
                        track.setAudioSha256(hash);
                        return track;
                    }
                }
            } catch (IOException ex) {
                LOGGER.warn("Не удалось проверить содержимое загруженного трека {}", track.getId(), ex);
            }
        }
        return null;
    }

    private static String sha256(InputStream audio) throws IOException {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            var hashing = new DigestInputStream(audio, digest);
            hashing.transferTo(OutputStream.nullOutputStream());
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 недоступен", ex);
        }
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
        if (tracks == null || (tracks.isUserUploaded() && !repositoryTracks.isVisible(tracks.getId(), user.getEmail()))) {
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
    public BulkPlaylistTracksResponse addTracks(Long playlistId, List<Long> trackIds, User user) {
        var playlist = repositoryPlaylist.lockOwnedPlaylist(playlistId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var existing = orderedLinks(playlistId);
        var present = new HashSet<Long>();
        existing.forEach(link -> present.add(link.getTrack().getId()));
        var visible = repositoryTracks.findVisibleByIds(trackIds.stream().distinct().toList(), user.getEmail())
                .stream().collect(Collectors.toMap(Tracks::getId, Function.identity()));

        var newLinks = new ArrayList<PlaylistTracks>();
        var results = new ArrayList<Result>(trackIds.size());
        for (Long id : trackIds) {
            var track = visible.get(id);
            if (track == null) {
                results.add(new Result(id, Status.UNAVAILABLE, null));
            } else if (!present.add(id)) {
                results.add(new Result(id, Status.DUPLICATE, null));
            } else {
                int position = existing.size() + newLinks.size() + 1;
                newLinks.add(newLink(playlist, track, position));
                results.add(new Result(id, Status.ADDED, position));
            }
        }
        if (!newLinks.isEmpty()) {
            setPositions(existing);
            repositoryPlaylistTracks.saveAll(newLinks);
        }
        return new BulkPlaylistTracksResponse(results);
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
        repositoryPlaylistTracks.save(newLink(playlist, track, links.size() + 1));
    }

    private PlaylistTracks newLink(Playlists playlist, Tracks track, int position) {
        var link = new PlaylistTracks(playlist, track, LocalDateTime.now());
        link.setTrackOrder(position);
        return link;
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
