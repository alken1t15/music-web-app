package kz.alken1t.backend.security;

import jakarta.annotation.Resource;
import kz.alken1t.backend.dto.AlbumDTO;
import kz.alken1t.backend.dto.ArtistDTO;
import kz.alken1t.backend.entity.Artists;
import kz.alken1t.backend.repository.RepositoryArtist;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceArtist {
    @Resource
    private RepositoryArtist repositoryArtist;

    public ResponseEntity<?> findById(Long id, List<AlbumDTO> albums) {
        Artists artist = repositoryArtist.findById(id).orElse(null);
        if (artist == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Артист не был найден");
        ArtistDTO artistDTO = new ArtistDTO(artist.getUsername(), artist.getBio(), artist.getImageUrl(), artist.getCreatedAt());
        artistDTO.setAlbums(albums);
        return ResponseEntity.ok(artistDTO);
    }
}
