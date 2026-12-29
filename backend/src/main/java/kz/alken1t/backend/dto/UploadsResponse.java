package kz.alken1t.backend.dto;

import java.util.List;

public record UploadsResponse(List<TracksDTO> items, int page, int size, boolean hasNext) {}
