package kz.alken1t.backend.dto;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TracksDTO {
    private String title;
    //Длительность (в секундах)
    private int  durationSec;
    //Ссылка на аудиофайл
    private String audioUrl;
    //Ссылка на обложку музыки
    private String coverUrl;

    public TracksDTO(String title, int durationSec, String audioUrl, String coverUrl) {
        this.title = title;
        this.durationSec = durationSec;
        this.audioUrl = audioUrl;
        this.coverUrl = coverUrl;
    }
}