package kz.alken1t.backend.dto;

import java.time.Instant;

public record PlaybackProgressResponse(long revision, Position position) {
    public record Position(TracksDTO track, long positionMs, Instant updatedAt) {}
}
