package kz.alken1t.backend.dto;

import jakarta.persistence.Column;
import kz.alken1t.backend.entity.Tracks;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class AlbumDTO {
    private String title;
    private String description;
    private String coverUrl;
    private LocalDate releaseDate;
    private List<Tracks> tracks;

    public AlbumDTO(String title, String description, String coverUrl, LocalDate releaseDate) {
        this.title = title;
        this.description = description;
        this.coverUrl = coverUrl;
        this.releaseDate = releaseDate;
    }
}