package kz.alken1t.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "Поиск музыки в плейлисте", description = "Поиск музыки в плейлисте")
public class PlayListMusicFindDTO {
    @NotNull
    @Min(0)
    @Schema(name = "Id плейлиста",example = "6")
    private Long id;
    @NotBlank
    @Schema(name = "Название песни")
    private String title;
}