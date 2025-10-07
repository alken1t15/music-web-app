package kz.alken1t.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Добавление пользовательской песни в плейлист")
@NoArgsConstructor
@AllArgsConstructor
public class PlayListTrackAddMusicDTO {
    @Min(0)
    @NotNull
    private Long idPlayList;
    @Min(0)
    @NotNull
    private Long musicId;
}