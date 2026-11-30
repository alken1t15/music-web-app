package kz.alken1t.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record PlaybackProgressRequest(
        @NotNull @Positive Long trackId,
        @NotNull @PositiveOrZero Long positionMs,
        @NotNull @PositiveOrZero Long expectedRevision) {}
