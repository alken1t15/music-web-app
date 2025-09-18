package kz.alken1t.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "Редактирование плейлиста", description = "Редактирование плейлиста")
public class PlaylistEditDTO {
    @Schema(description = "Id плейлиста", example = "1")
    @NotNull
    private Long id;
    @Schema(description = "Название плейлиста", example = "Рэп")
    @NotBlank
    private String title;
    @Schema(description = "Плейлист публичный или нет", example = "true")
    @NotNull
    private Boolean isPublic;
    @Schema(type = "string", format = "binary", description = "Фотография для альбома", required = false)
    private MultipartFile image;
}
