package kz.alken1t.backend.security;

import jakarta.annotation.Resource;
import jakarta.validation.constraints.Min;
import kz.alken1t.backend.dto.ArtistDTO;
import kz.alken1t.backend.entity.Artists;
import kz.alken1t.backend.repository.RepositoryArtist;
import org.springframework.stereotype.Service;

@Service
public class ServiceArtist {
    @Resource
    private RepositoryArtist repositoryArtist;

    public ArtistDTO findById(Long id) {
        Artists artist = repositoryArtist.findById(id).orElse(null);
        if (artist == null) return null;
        ArtistDTO artistDTO = new ArtistDTO(artist.getUsername(), artist.getBio(), artist.getImageUrl(), artist.getCreatedAt());
        artist.getAlbums().forEach(albums -> {
            albums.setArtist(null);
            albums.setTracks(null);
        });
        artistDTO.setAlbums(artist.getAlbums());
        return artistDTO;
    }
}
