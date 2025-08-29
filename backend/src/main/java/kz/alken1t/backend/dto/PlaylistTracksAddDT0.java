package kz.alken1t.backend.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "Добавление своего трека", description = "Добавление своего трека")
public class PlaylistTracksAddDT0 {
    @NotEmpty
    @Schema(description = "Название плейлиста", example = "Лалипомп")
    private String title;
    @NotEmpty
    @Schema(description = "Название музыки", example = "lazarev1.mp3")
    private String audioUrl;
    @Schema(description = "Название обложки", example = "favorite.png")
    private String coverUrl;
}