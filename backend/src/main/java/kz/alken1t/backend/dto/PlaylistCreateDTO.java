package kz.alken1t.backend.dto;

import io.swagger.v3.oas.annotations.Parameter;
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
@Schema(name = "Создание плейлиста", description = "Создание нового плейлиста")
public class PlaylistCreateDTO {
    @Schema(description = "Название плейлиста", example = "Рэп")
    @NotBlank
    private String title;
    @Schema(description = "Плейлист публичный или нет",example = "true")
    @NotNull
    private Boolean isPublic;
    @NotNull
    @Schema(type = "string", format = "binary", description = "Фотография для альбома")
    private MultipartFile image;
}