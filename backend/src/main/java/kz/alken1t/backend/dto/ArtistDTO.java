package kz.alken1t.backend.dto;

import jakarta.persistence.Column;
import jakarta.persistence.OneToMany;
import kz.alken1t.backend.entity.Albums;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ArtistDTO {
    private String username;
    private String bio;
    private String imageUrl;
    private LocalDate createdAt;
    private List<Albums> albums;

    public ArtistDTO(String username, String bio, String imageUrl, LocalDate createdAt) {
        this.username = username;
        this.bio = bio;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
    }
}