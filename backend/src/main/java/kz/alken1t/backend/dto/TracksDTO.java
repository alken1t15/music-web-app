package kz.alken1t.backend.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TracksDTO {
    private String title;
    //Длительность (в секундах)
    private double  durationSec;
    //Ссылка на аудиофайл
    private String audioUrl;
    //Ссылка на обложку музыки
    private String coverUrl;

    public TracksDTO(String title, double durationSec, String audioUrl, String coverUrl) {
        this.title = title;
        this.durationSec = durationSec;
        this.audioUrl = audioUrl;
        this.coverUrl = coverUrl;
    }
}