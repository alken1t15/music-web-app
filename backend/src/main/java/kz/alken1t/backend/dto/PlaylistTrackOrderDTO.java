package kz.alken1t.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record PlaylistTrackOrderDTO(@NotNull List<@NotNull @Positive Long> playlistTrackIds) {
}
