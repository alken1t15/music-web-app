package kz.alken1t.backend.dto;

import java.time.Instant;
import java.util.List;

public record LikedTracksResponse(List<Entry> items, int page, int size, boolean hasNext) {
    public record Entry(TracksDTO track, Instant likedAt) {}
}
