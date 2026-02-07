package kz.alken1t.backend.service;

import jakarta.annotation.Resource;
import kz.alken1t.backend.dto.AlbumDTO;
import kz.alken1t.backend.dto.TracksDTO;
import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.repository.RepositoryAlbum;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ServiceAlbum {
    @Resource
    private RepositoryAlbum repositoryAlbum;

    public ResponseEntity<?> getAlbum(Long id, List<TracksDTO> tracks) {
        Albums album = findById(id);
        if (album == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Альбом не был найден");
        AlbumDTO albumDTO = new AlbumDTO(album.getId(), album.getTitle(), album.getDescription(), album.getCoverUrl(), album.getReleaseDate());
        albumDTO.setTracks(tracks);
        return ResponseEntity.ok(albumDTO);
    }

    public AlbumDTO findByAlbumId(Long id) {
        Albums album = findById(id);
        if (album == null) return null;
        return new AlbumDTO(album.getId(), album.getTitle(), album.getDescription(), album.getCoverUrl(), album.getReleaseDate());
    }

    public Albums findById(Long id) {
        return repositoryAlbum.findById(id).orElse(null);
    }

    public List<AlbumDTO> findAllAlbumByArtistId(Long id) {
        List<Albums> albums = repositoryAlbum.findAllByArtistId(id);
        List<AlbumDTO> albumDTOs = new ArrayList<>();
        if (albums.isEmpty()) return null;
        for (Albums album : albums) {
            albumDTOs.add(new AlbumDTO(album.getId(), album.getTitle(), album.getDescription(), album.getCoverUrl(), album.getReleaseDate()));
        }
        return albumDTOs;
    }
}