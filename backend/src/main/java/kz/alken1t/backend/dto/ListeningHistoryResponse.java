package kz.alken1t.backend.dto;

import java.time.Instant;
import java.util.List;

public record ListeningHistoryResponse(List<Entry> items, int page, int size, boolean hasNext) {
    public record Entry(TracksDTO track, Instant playedAt, String device) {
    }
}
