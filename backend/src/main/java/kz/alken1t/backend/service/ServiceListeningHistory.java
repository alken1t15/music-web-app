package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.ListeningEventRequest;
import kz.alken1t.backend.dto.ListeningHistoryResponse;
import kz.alken1t.backend.dto.TracksDTO;
import kz.alken1t.backend.entity.ListeningHistory;
import kz.alken1t.backend.entity.ListeningHistoryId;
import kz.alken1t.backend.repository.RepositoryListeningHistory;
import kz.alken1t.backend.repository.RepositoryTracks;
import kz.alken1t.backend.repository.RepositoryUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class ServiceListeningHistory {
    private final RepositoryListeningHistory history;
    private final RepositoryTracks tracks;
    private final RepositoryUser users;

    @Transactional
    public void record(Long userId, ListeningEventRequest event) {
        if (users.lockById(userId).isEmpty() || !tracks.existsById(event.trackId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        // PostgreSQL timestamps have microsecond precision. The user lock serializes writes
        // so two plays of the same track cannot overwrite one another at that precision.
        LocalDateTime playedAt = LocalDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MICROS);
        LocalDateTime latest = history.findLatestPlayedAt(userId, event.trackId());
        if (latest != null && !playedAt.isAfter(latest)) {
            playedAt = latest.plus(1, ChronoUnit.MICROS);
        }
        history.save(new ListeningHistory(new ListeningHistoryId(userId, event.trackId(), playedAt), event.device()));
    }

    @Transactional(readOnly = true)
    public ListeningHistoryResponse recent(Long userId, int page, int size) {
        var slice = history.findRecent(userId, PageRequest.of(page, size));
        var items = slice.getContent().stream().map(entry -> {
            var track = entry.getTrack();
            var details = new TracksDTO(track.getId(), track.getTitle(), track.getDurationSec(),
                    track.getAudioUrl(), track.getCoverUrl());
            return new ListeningHistoryResponse.Entry(details, entry.getId().getPlayedAt().toInstant(ZoneOffset.UTC),
                    entry.getDevice());
        }).toList();
        return new ListeningHistoryResponse(items, page, size, slice.hasNext());
    }
}
