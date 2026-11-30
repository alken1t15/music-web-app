package kz.alken1t.backend.dto;

import java.util.List;

public record ListeningStatisticsResponse(int days, List<RankedItem> tracks, List<RankedItem> artists) {
    public record RankedItem(Long id, String name, long plays) {}
}
