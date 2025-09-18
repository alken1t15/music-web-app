package kz.alken1t.backend.dto;


import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(name = "Добавление своего трека", description = "Добавление своего трека")
public class PlaylistTracksAddDT0 {
    @NotNull
    @Schema(description = "Id плейлиста", example = "1")
    private Long id;
    @NotNull
    @Schema(description = "Название трека", example = "Моя лучшая музыка")
    private String title;
    @NotNull
    @Schema(type = "string", format = "binary", description = "Сама музыка")
    private MultipartFile audio;
    @NotNull
    @Schema(type = "string", format = "binary", description = "Фотография для обложки на песни")
    private MultipartFile image;
}