package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.AlbumDTO;
import kz.alken1t.backend.dto.TracksDTO;
import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.repository.RepositoryAlbum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceAlbumTest {

    @InjectMocks
    private ServiceAlbum serviceAlbum;

    @Mock
    private RepositoryAlbum repositoryAlbum;

    @Test
    void findByIdReturnsAlbumWhenPresent() {
        Albums album = album(1L, "Фонк");
        when(repositoryAlbum.findById(1L)).thenReturn(Optional.of(album));

        assertThat(serviceAlbum.findById(1L)).isSameAs(album);
    }

    @Test
    void getAlbumReturnsNotFoundWhenAlbumMissing() {
        when(repositoryAlbum.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = serviceAlbum.getAlbum(99L, List.of());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("Альбом не был найден");
    }

    @Test
    void getAlbumMapsAlbumAndTracksToDto() {
        Albums album = album(1L, "Фонк");
        TracksDTO track = new TracksDTO(10L, "Track", 120, "track.mp3", "cover.jpg");
        when(repositoryAlbum.findById(1L)).thenReturn(Optional.of(album));

        ResponseEntity<?> response = serviceAlbum.getAlbum(1L, List.of(track));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        AlbumDTO body = (AlbumDTO) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getTitle()).isEqualTo("Фонк");
        assertThat(body.getTracks()).containsExactly(track);
    }

    @Test
    void findAllAlbumByArtistIdReturnsNullForEmptyListAndDtosForAlbums() {
        when(repositoryAlbum.findAllByArtistId(1L)).thenReturn(List.of());
        assertThat(serviceAlbum.findAllAlbumByArtistId(1L)).isNull();

        Albums album = album(2L, "Album");
        when(repositoryAlbum.findAllByArtistId(1L)).thenReturn(List.of(album));

        assertThat(serviceAlbum.findAllAlbumByArtistId(1L))
                .extracting(AlbumDTO::getTitle)
                .containsExactly("Album");
    }

    private Albums album(Long id, String title) {
        Albums album = new Albums(title, "cover.jpg", LocalDate.of(2024, 1, 1));
        album.setId(id);
        album.setDescription("description");
        return album;
    }
}
