package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.ListeningEventRequest;
import kz.alken1t.backend.dto.ListeningHistoryResponse;
import kz.alken1t.backend.dto.TracksDTO;
import kz.alken1t.backend.dto.ListeningStatisticsResponse;
import java.util.List;
import java.util.Objects;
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

import java.io.IOException;
import java.io.Writer;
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
        var listener = users.lockById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!tracks.isVisible(event.trackId(), listener.getEmail())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (event.eventId() != null) {
            var existing = history.findByIdUserIdAndEventId(userId, event.eventId());
            if (existing.isPresent()) {
                var saved = existing.get();
                if (!saved.getId().getTrackId().equals(event.trackId())
                        || !Objects.equals(saved.getDevice(), event.device())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT);
                }
                return;
            }
        }
        // PostgreSQL timestamps have microsecond precision. The user lock serializes writes
        // so two plays of the same track cannot overwrite one another at that precision.
        LocalDateTime playedAt = LocalDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MICROS);
        LocalDateTime latest = history.findLatestPlayedAt(userId, event.trackId());
        if (latest != null && !playedAt.isAfter(latest)) {
            playedAt = latest.plus(1, ChronoUnit.MICROS);
        }
        history.save(new ListeningHistory(new ListeningHistoryId(userId, event.trackId(), playedAt), event.device(), event.eventId()));
    }

    @Transactional(readOnly = true)
    public void exportCsv(Long userId, LocalDateTime from, LocalDateTime until, Writer writer) throws IOException {
        try (var rows = history.streamForExport(userId, from, until)) {
            writer.write("played_at_utc,track_id,title,device\r\n");
            var iterator = rows.iterator();
            while (iterator.hasNext()) {
                var row = iterator.next();
                writer.write(row.getPlayedAt().toInstant(ZoneOffset.UTC) + "," + row.getTrackId() + ","
                        + csvText(row.getTitle()) + "," + csvText(row.getDevice()) + "\r\n");
            }
        }
        writer.flush();
    }

    private String csvText(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.stripLeading();
        if (value.startsWith("\t") || value.startsWith("\r") || value.startsWith("\n")
                || (!trimmed.isEmpty() && "=+-@".indexOf(trimmed.charAt(0)) >= 0)) {
            value = "'" + value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    @Transactional(readOnly = true)
    public ListeningStatisticsResponse statistics(Long userId, int days, int limit) {
        var since = LocalDateTime.now(ZoneOffset.UTC).minusDays(days);
        return new ListeningStatisticsResponse(days, rankedItems(history.topTracks(userId, since, limit)),
                rankedItems(history.topArtists(userId, since, limit)));
    }

    private List<ListeningStatisticsResponse.RankedItem> rankedItems(List<RepositoryListeningHistory.Ranking> rows) {
        return rows.stream().map(row -> new ListeningStatisticsResponse.RankedItem(
                row.getId(), row.getName(), row.getPlays())).toList();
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
