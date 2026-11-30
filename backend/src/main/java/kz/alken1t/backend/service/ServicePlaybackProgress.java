package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.PlaybackProgressRequest;
import kz.alken1t.backend.dto.PlaybackProgressResponse;
import kz.alken1t.backend.entity.PlaybackProgress;
import kz.alken1t.backend.entity.Tracks;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryPlaybackProgress;
import kz.alken1t.backend.repository.RepositoryTracks;
import kz.alken1t.backend.repository.RepositoryUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicePlaybackProgress {
    private final RepositoryPlaybackProgress progress;
    private final RepositoryTracks tracks;
    private final RepositoryUser users;

    @Transactional(readOnly = true)
    public PlaybackProgressResponse current(User user) {
        var saved = progress.findById(user.getId()).orElse(null);
        if (saved == null) {
            return new PlaybackProgressResponse(0, null);
        }
        if (saved.getTrackId() != null) {
            var visible = tracks.findVisibleByIds(List.of(saved.getTrackId()), user.getEmail());
            if (!visible.isEmpty()) {
                return response(saved, visible.getFirst());
            }
        }
        return new PlaybackProgressResponse(saved.getRevision(), null);
    }

    @Transactional
    public PlaybackProgressResponse update(User user, PlaybackProgressRequest request) {
        users.lockById(user.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var saved = progress.findById(user.getId()).orElseGet(() -> new PlaybackProgress(user.getId()));
        if (saved.getRevision() != request.expectedRevision()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Позиция изменилась. Запросите текущую ревизию.");
        }
        var visible = tracks.findVisibleByIds(List.of(request.trackId()), user.getEmail());
        if (visible.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        var track = visible.getFirst();
        if (track.getDurationSec() > 0 && request.positionMs() > Math.round(track.getDurationSec() * 1000)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Позиция превышает длительность трека.");
        }
        saved.update(track.getId(), request.positionMs(), LocalDateTime.now(ZoneOffset.UTC));
        return response(progress.save(saved), track);
    }

    private PlaybackProgressResponse response(PlaybackProgress saved, Tracks track) {
        return new PlaybackProgressResponse(saved.getRevision(), new PlaybackProgressResponse.Position(
                ServiceTracks.toDto(track), saved.getPositionMs(), saved.getUpdatedAt().toInstant(ZoneOffset.UTC)));
    }
}
