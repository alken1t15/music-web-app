package kz.alken1t.backend.dto;

import java.util.List;

public record BulkPlaylistTracksResponse(List<Result> results) {
    public enum Status { ADDED, DUPLICATE, UNAVAILABLE }
    public record Result(Long trackId, Status status, Integer position) {}
}
