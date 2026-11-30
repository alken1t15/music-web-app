package kz.alken1t.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record DuplicateTrackResponse(
        @Schema(example = "DUPLICATE_TRACK") String code,
        Long trackId,
        boolean alreadyInPlaylist) {}
