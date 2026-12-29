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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.stream.Collectors;
import java.util.List;

@Service
public class ServicePlaylist {
    @Resource
    private RepositoryPlaylist repositoryplaylist;

    @Resource
    private RepositoryPlaylistTracks repositoryplaylisttracks;

    @Resource
    private ServiceTracks trackService;

    @Resource
    private ServiceFileCleanup cleanup;

    private final Logger LOGGER = LoggerFactory.getLogger(ServicePlaylist.class);

    /**
     * Finds a playlist by id without checking the owner.
     * Use this method for public read operations where ownership is checked separately.
     */
    public Playlists findById(long id) {
        return repositoryplaylist.findById(id).orElse(null);
    }

    /**
     * Finds a playlist that belongs to the given user.
     * This method is used by write operations to prevent editing another user's playlist.
     */
    public Playlists findByIdAndUserId(long id,User user) {
        return repositoryplaylist.findByUserIdAndId(user.getId(),id).orElse(null);
    }

    static boolean canView(Playlists playlist, User viewer) {
        return Boolean.TRUE.equals(playlist.getIsPublic()) || isOwner(playlist, viewer);
    }

    private static boolean isOwner(Playlists playlist, User viewer) {
        return viewer != null && playlist.getUser() != null && playlist.getUser().getId().equals(viewer.getId());
    }

    /**
     * Loads playlist details together with its tracks and maps entities to DTOs.
     */
    public ResponseEntity<?> getPlayListById(@Valid @NotNull @Min(0) Long id, User viewer) {
        Playlists playlist = findById(id);
        if (playlist == null || !canView(playlist, viewer)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Плейлист не был найден по id");
        }
        PlaylistDTO playlistDTO = toPlaylistDto(playlist);
        playlistDTO.setCanManage(isOwner(playlist, viewer));
        List<PlaylistTracksDTO> playlistTracks = new ArrayList<>();
        List<PlaylistTracks> links = playlist.getPlaylistTracks() == null ? List.of() : playlist.getPlaylistTracks();
        for (PlaylistTracks playlistTrack : links.stream().sorted(PlaylistTracks.BY_POSITION).toList()) {
            PlaylistTracksDTO playlistTracksDTO = new PlaylistTracksDTO(playlistTrack.getAddedAt(), playlistTrack.getTrackOrder());
            playlistTracksDTO.setPlaylistTrackId(playlistTrack.getId());
            playlistTracksDTO.setCanEditTrack(ServiceTracks.canManageUpload(playlistTrack.getTrack(), viewer));
            playlistTracksDTO.setTrack(new TracksDTO(playlistTrack.getTrack().getId(), playlistTrack.getTrack().getTitle(), playlistTrack.getTrack().getDurationSec(), playlistTrack.getTrack().getAudioUrl(), playlistTrack.getTrack().getCoverUrl()));
            playlistTracks.add(playlistTracksDTO);
        }
        playlistDTO.setInfoTracks(playlistTracks);
        return ResponseEntity.ok(playlistDTO);
    }

    /**
     * Creates a playlist for the current user.
     * Playlist titles are unique only inside one user's collection.
     */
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

    /**
     * Edits only playlists owned by the current user.
     * If a new cover is not passed, the old cover remains unchanged.
     */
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

    @Transactional(readOnly = true)
    public PlaylistDeletionPreview deletionPreview(Long id, User user) {
        if (findByIdAndUserId(id, user) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        var uploads = repositoryplaylisttracks.findOwnedUploads(id, user.getId());
        if (uploads.isEmpty()) {
            return new PlaylistDeletionPreview(List.of());
        }
        var otherUsages = repositoryplaylisttracks.findOtherUsages(uploads.stream().map(Tracks::getId).toList(), id)
                .stream().collect(Collectors.groupingBy(link -> link.getTrack().getId()));
        return new PlaylistDeletionPreview(uploads.stream().map(track -> {
            var related = otherUsages.getOrDefault(track.getId(), List.of()).stream()
                    .map(PlaylistTracks::getPlaylist).distinct().sorted(Comparator.comparing(Playlists::getId)).toList();
            var visible = related.stream().filter(playlist -> canView(playlist, user))
                    .map(playlist -> new PlaylistDeletionPreview.PlaylistUsage(playlist.getId(), playlist.getTitle()))
                    .toList();
            return new PlaylistDeletionPreview.Upload(track.getId(), track.getTitle(), visible,
                    related.size() - visible.size());
        }).toList());
    }

    @Transactional
    public ResponseEntity<?> deletePlayList(Long id, User user, List<Long> trackIds) {
        var playlist = repositoryplaylist.lockOwnedPlaylist(id, user.getId()).orElse(null);
        if (playlist == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не был найден плейлист у пользователя для удаления");
        }
        if (!trackIds.isEmpty()) {
            var requested = new HashSet<>(trackIds);
            var eligible = repositoryplaylisttracks.findOwnedUploads(id, user.getId()).stream().map(Tracks::getId)
                    .collect(Collectors.toSet());
            if (requested.size() != trackIds.size() || !eligible.containsAll(requested)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некорректный список загрузок");
            }
            requested.stream().sorted().forEach(trackId -> trackService.deleteUpload(trackId, user));
        }

        repositoryplaylist.delete(playlist);
        repositoryplaylist.flush();
        cleanup.enqueueIfUnused(playlist.getCoverUrl());
        return ResponseEntity.ok("Плейлист был удален");
    }

    /**
     * Searches tracks inside a playlist.
     * Private playlists are searchable only by the owner, public playlists are searchable by any authenticated user.
     */
    public ResponseEntity<?> findMusicInPlayList(@Valid PlayListMusicFindDTO dto, User user) {
        Playlists playlists = findById(dto.getId());
        if (playlists == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Плейлист не был найден по id");
        }
        Boolean isPublic = playlists.getIsPublic();
        if (!isPublic && !playlists.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Поиск песни в не публичном плейлисте, который не принадлежит пользователю");
        }

        // Public and private playlists use different repository queries because private search must include owner id.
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
        for (PlaylistTracks playlistTracks : tracks.stream().sorted(PlaylistTracks.BY_POSITION).toList()) {
            if (playlistTracks.getTrack()==null){
                continue;
            }
            Tracks track = playlistTracks.getTrack();
            tracksDTO.add(new TracksDTO(track.getId(), track.getTitle(), track.getDurationSec(), track.getAudioUrl(), track.getCoverUrl()));
        }
        return new ResponseEntity<>(tracksDTO, HttpStatus.OK);
    }

    /**
     * Returns a lightweight playlist DTO by id.
     * Used by saved-playlist mapping to avoid exposing JPA entities outside the service layer.
     */
    private PlaylistDTO toPlaylistDto(Playlists playlist) {
        var dto = new PlaylistDTO(playlist.getId(), playlist.getTitle(), playlist.getCoverUrl(), playlist.getCreatedAt());
        dto.setFavorites(playlist.isFavorites());
        return dto;
    }

    public PlaylistDTO findByPlaylistId(Long id) {
        Playlists playlist = repositoryplaylist.findById(id).orElse(null);
        if (playlist == null) {
            return null;
        }
        return toPlaylistDto(playlist);
    }


    /**
     * Returns all playlists created by the user sorted by creation date.
     */
    public List<PlaylistDTO> findByAllPlaylistUser(User user) {
        // Repository implementations and tests may return immutable lists, so sort a mutable copy.
        List<Playlists> playlists = new ArrayList<>(repositoryplaylist.findAllByUserId(user.getId()));
        if (playlists.isEmpty()) {
            return null;
        }
        playlists.sort((p1, p2) -> p1.getCreatedAt().compareTo(p2.getCreatedAt()));
        List<PlaylistDTO> playlistDTO = new ArrayList<>();
        for (Playlists playlist : playlists) {
            playlistDTO.add(toPlaylistDto(playlist));

        }
        return playlistDTO;
    }

}
