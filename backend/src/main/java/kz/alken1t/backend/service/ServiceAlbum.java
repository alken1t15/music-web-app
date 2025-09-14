package kz.alken1t.backend.service;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import kz.alken1t.backend.dto.AlbumDTO;
import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.repository.RepositoryAlbum;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ServiceAlbum {
    @Resource
    private RepositoryAlbum repositoryAlbum;

    public AlbumDTO getAlbum(Long id) {
        Albums album = findById(id);
        if (album == null) return null;
        AlbumDTO albumDTO = new AlbumDTO(album.getId(), album.getTitle(), album.getDescription(), album.getCoverUrl(), album.getReleaseDate());
        album.getTracks().forEach(tracks -> tracks.setAlbum(null));
        albumDTO.setTracks(album.getTracks());
        return albumDTO;
    }

    public AlbumDTO findByAlbumId(Long id) {
        Albums album = findById(id);
        if (album == null) return null;
        return new AlbumDTO(album.getId(), album.getTitle(), album.getDescription(), album.getCoverUrl(), album.getReleaseDate());
    }

    public Albums findById(Long id) {
        return repositoryAlbum.findById(id).orElse(null);
    }
}