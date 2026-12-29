package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.LikedTracksResponse;
import kz.alken1t.backend.dto.TracksDTO;
import kz.alken1t.backend.dto.UploadsResponse;
import kz.alken1t.backend.entity.TrackLike;
import kz.alken1t.backend.entity.TrackLikeId;
import kz.alken1t.backend.entity.Tracks;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.exception.ErrorImgFile;
import kz.alken1t.backend.repository.RepositoryTrackLikes;
import kz.alken1t.backend.repository.RepositoryTracks;
import kz.alken1t.backend.repository.RepositoryUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ServiceTracks {
    private final RepositoryTracks tracks;
    private final RepositoryTrackLikes likes;
    private final RepositoryUser users;
    private static final Set<String> COVER_EXTENSIONS = Set.of("png", "jpg", "jpeg");

    private final ServiceFileCleanup cleanup;
    private final ServiceFile files;

    public List<TracksDTO> findAllTrackByAlbumId(Long albumId) {
        return new ArrayList<>(tracks.findAllByAlbumId(albumId).stream().map(ServiceTracks::toDto).toList());
    }

    public TracksDTO getRandomMusic() {
        return toDto(tracks.findRandomTrackWithAlbum()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    static TracksDTO toDto(Tracks track) {
        return new TracksDTO(track.getId(), track.getTitle(), track.getDurationSec(),
                track.getAudioUrl(), track.getCoverUrl());
    }

    @Transactional(readOnly = true)
    public TracksDTO visibleTrack(Long trackId, User user) {
        return tracks.findVisibleByIds(List.of(trackId), user.getEmail()).stream().findFirst()
                .map(ServiceTracks::toDto).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public UploadsResponse ownUploads(User user, String query, int page, int size) {
        var slice = tracks.findOwnUploads(user.getId(), query, PageRequest.of(page, size));
        return new UploadsResponse(slice.map(ServiceTracks::toDto).getContent(), page, size, slice.hasNext());
    }

    @Transactional(readOnly = true)
    public List<TracksDTO> recommendations(Long userId, int limit) {
        return tracks.recommend(userId, limit).stream().map(ServiceTracks::toDto).toList();
    }

    @Transactional
    public TracksDTO editUpload(Long trackId, String title, MultipartFile cover, User user) {
        var track = tracks.lockById(trackId)
                .filter(upload -> canManageUpload(upload, user))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String newTitle = title == null ? null : title.strip();
        if ((newTitle == null && cover == null)
                || (newTitle != null && (newTitle.isBlank() || newTitle.length() > 255))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите название или обложку");
        }

        if (newTitle != null) {
            track.setTitle(newTitle);
        }
        if (cover != null) {
            replaceCover(track, cover);
        }
        return toDto(track);
    }

    private void replaceCover(Tracks track, MultipartFile cover) {
        String filename = cover.getOriginalFilename();
        String extension = StringUtils.getFilenameExtension(filename);
        if (cover.isEmpty() || extension == null || filename.contains(":")
                || !COVER_EXTENSIONS.contains(extension.toLowerCase(Locale.ROOT))) {
            throw new ErrorImgFile("Поддерживаются обложки PNG, JPG и JPEG");
        }
        var upload = files.uploadFile(cover);
        if (!upload.getFirst()) {
            throw new ErrorImgFile("Не удалось сохранить обложку");
        }
        String previousCover = track.getCoverUrl();
        String newCover = upload.getSecond();
        files.deleteOnRollback(newCover);
        track.setCoverUrl(newCover);
        tracks.flush();
        cleanup.enqueueIfUnused(previousCover);
    }

    static boolean canManageUpload(Tracks track, User user) {
        return user != null && track.isUserUploaded() && track.getUploadedBy() != null
                && track.getUploadedBy().getId().equals(user.getId());
    }

    @Transactional
    public void deleteUpload(Long trackId, User user) {
        var track = tracks.lockById(trackId).orElse(null);
        if (track == null) {
            return;
        }
        if (!canManageUpload(track, user)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        tracks.delete(track);
        tracks.flush();
        cleanup.enqueueIfUnused(track.getAudioUrl());
        cleanup.enqueueIfUnused(track.getCoverUrl());
    }

    @Transactional(readOnly = true)
    public boolean isLiked(Long trackId, User user) {
        return tracks.isVisible(trackId, user.getEmail())
                && likes.existsById(new TrackLikeId(user.getId(), trackId));
    }

    @Transactional
    public void like(Long trackId, User user) {
        lockUser(user);
        if (!tracks.isVisible(trackId, user.getEmail())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        var id = new TrackLikeId(user.getId(), trackId);
        if (!likes.existsById(id)) {
            likes.save(new TrackLike(id, tracks.getReferenceById(trackId), LocalDateTime.now(ZoneOffset.UTC)));
        }
    }

    @Transactional
    public void unlike(Long trackId, User user) {
        lockUser(user);
        likes.deleteById(new TrackLikeId(user.getId(), trackId));
    }

    @Transactional(readOnly = true)
    public LikedTracksResponse liked(User user, int page, int size) {
        var slice = likes.findVisibleLikes(user.getId(), user.getEmail(), PageRequest.of(page, size));
        var entries = slice.getContent().stream().map(like -> new LikedTracksResponse.Entry(
                toDto(like.getTrack()), like.getLikedAt().toInstant(ZoneOffset.UTC))).toList();
        return new LikedTracksResponse(entries, page, size, slice.hasNext());
    }

    private void lockUser(User user) {
        users.lockById(user.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
