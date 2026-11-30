package kz.alken1t.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ListeningEventRequest(
        @Schema(example = "42") @NotNull @Positive Long trackId,
        @Schema(example = "web") @Size(max = 100) String device,
        @Schema(description = "UUID события. При повторной отправке сохраняйте тот же UUID.")
        java.util.UUID eventId) {
    public ListeningEventRequest(Long trackId, String device) {
        this(trackId, device, null);
    }
}
