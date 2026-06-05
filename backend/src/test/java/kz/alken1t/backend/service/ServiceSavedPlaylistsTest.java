package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.AlbumDTO;
import kz.alken1t.backend.dto.PlaylistDTO;
import kz.alken1t.backend.dto.SavedAlbumUserDTO;
import kz.alken1t.backend.dto.SavedPlaylistUserDTO;
import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.SavedPlaylists;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryAlbum;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositorySavedPlaylists;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static kz.alken1t.backend.TestFixtures.album;
import static kz.alken1t.backend.TestFixtures.playlist;
import static kz.alken1t.backend.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceSavedPlaylistsTest {

    @Mock
    private RepositorySavedPlaylists repositorySavedPlaylists;

    @Mock
    private RepositoryPlaylist repositoryPlaylist;

    @Mock
    private RepositoryAlbum repositoryAlbum;

    @Mock
    private ServicePlaylist servicePlaylist;

    @Mock
    private ServiceAlbum serviceAlbum;

    @InjectMocks
    private ServiceSavedPlaylists serviceSavedPlaylists;

    @Test
    void addNewPlaylistReturnsNotFoundWhenPlaylistMissing() {
        User user = user(1L, "owner@mail.ru", "owner");
        when(repositoryPlaylist.findById(10L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = serviceSavedPlaylists.addNewPlaylist(new SavedPlaylistUserDTO(10L), user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(repositorySavedPlaylists, never()).save(any());
    }

    @Test
    void addNewPlaylistReturnsConflictWhenAlreadySaved() {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Public", true, user(2L, "other@mail.ru", "other"));
        when(repositoryPlaylist.findById(10L)).thenReturn(Optional.of(playlist));
        when(repositorySavedPlaylists.findByUserAndPlaylist(user, playlist)).thenReturn(Optional.of(new SavedPlaylists()));

        ResponseEntity<?> response = serviceSavedPlaylists.addNewPlaylist(new SavedPlaylistUserDTO(10L), user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        verify(repositorySavedPlaylists, never()).save(any());
    }

    @Test
    void addNewPlaylistSavesCollectionItem() {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Public", true, user(2L, "other@mail.ru", "other"));
        when(repositoryPlaylist.findById(10L)).thenReturn(Optional.of(playlist));
        when(repositorySavedPlaylists.findByUserAndPlaylist(user, playlist)).thenReturn(Optional.empty());

        ResponseEntity<?> response = serviceSavedPlaylists.addNewPlaylist(new SavedPlaylistUserDTO(10L), user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(repositorySavedPlaylists).save(any(SavedPlaylists.class));
    }

    @Test
    void addNewAlbumReturnsNotFoundConflictAndSuccess() {
        User user = user(1L, "owner@mail.ru", "owner");
        Albums album = album(10L, "Album");

        when(repositoryAlbum.findById(10L)).thenReturn(Optional.empty());
        assertThat(serviceSavedPlaylists.addNewAlbum(new SavedAlbumUserDTO(10L), user).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        when(repositoryAlbum.findById(10L)).thenReturn(Optional.of(album));
        when(repositorySavedPlaylists.findByUserAndAlbum(user, album)).thenReturn(Optional.of(new SavedPlaylists()));
        assertThat(serviceSavedPlaylists.addNewAlbum(new SavedAlbumUserDTO(10L), user).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        when(repositorySavedPlaylists.findByUserAndAlbum(user, album)).thenReturn(Optional.empty());
        assertThat(serviceSavedPlaylists.addNewAlbum(new SavedAlbumUserDTO(10L), user).getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(repositorySavedPlaylists).save(any(SavedPlaylists.class));
    }

    @Test
    void findByPlaylistSortsSavedItemsAndMapsThroughServicePlaylist() {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists first = playlist(10L, "First", true, user);
        Playlists second = playlist(20L, "Second", true, user);
        SavedPlaylists later = new SavedPlaylists(LocalDateTime.of(2024, 2, 1, 10, 0), user, second);
        SavedPlaylists earlier = new SavedPlaylists(LocalDateTime.of(2024, 1, 1, 10, 0), user, first);
        when(repositorySavedPlaylists.findAllByUserIdAndPlaylistNotNull(1L)).thenReturn(List.of(later, earlier));
        when(servicePlaylist.findByPlaylistId(10L)).thenReturn(new PlaylistDTO(10L, "First", "first.jpg", LocalDate.now()));
        when(servicePlaylist.findByPlaylistId(20L)).thenReturn(new PlaylistDTO(20L, "Second", "second.jpg", LocalDate.now()));

        List<PlaylistDTO> result = serviceSavedPlaylists.findByPlaylist(user);

        assertThat(result).extracting(PlaylistDTO::getTitle).containsExactly("First", "Second");
    }

    @Test
    void findByAlbumReturnsEmptyListForEmptyCollectionAndMapsNonEmptyCollection() {
        User user = user(1L, "owner@mail.ru", "owner");
        when(repositorySavedPlaylists.findAllByUserIdAndAlbumNotNull(1L)).thenReturn(List.of());

        assertThat(serviceSavedPlaylists.findByAlbum(user)).isEmpty();

        Albums album = album(10L, "Album");
        when(repositorySavedPlaylists.findAllByUserIdAndAlbumNotNull(1L))
                .thenReturn(List.of(new SavedPlaylists(LocalDateTime.now(), user, album)));
        when(serviceAlbum.findByAlbumId(10L)).thenReturn(new AlbumDTO(10L, "Album", "Description", "album.jpg", LocalDate.now()));

        assertThat(serviceSavedPlaylists.findByAlbum(user)).extracting(AlbumDTO::getTitle).containsExactly("Album");
    }
}
