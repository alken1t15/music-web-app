package kz.alken1t.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record PlaylistDeletionRequest(@NotNull List<@NotNull @Positive Long> trackIds) {}
