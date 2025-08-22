package kz.alken1t.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "Плейлист", description = "Получение определенного плейлиста")
public class PlaylistDTO {
    private String title;
    private String coverUrl;
    private LocalDate createdAt;
    private List<PlaylistTracksDTO> playlists;

    public PlaylistDTO(String title, String coverUrl, LocalDate createdAt) {
        this.title = title;
        this.coverUrl = coverUrl;
        this.createdAt = createdAt;
    }
}