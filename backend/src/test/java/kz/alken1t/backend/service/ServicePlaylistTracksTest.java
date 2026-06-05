package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.PlayListTrackAddMusicDTO;
import kz.alken1t.backend.entity.PlaylistTracks;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.Tracks;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryPlaylistTracks;
import kz.alken1t.backend.repository.RepositoryTracks;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static kz.alken1t.backend.TestFixtures.playlist;
import static kz.alken1t.backend.TestFixtures.track;
import static kz.alken1t.backend.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicePlaylistTracksTest {

    @Mock
    private RepositoryTracks repositoryTracks;

    @Mock
    private RepositoryPlaylistTracks repositoryPlaylistTracks;

    @Mock
    private RepositoryPlaylist repositoryPlaylist;

    @InjectMocks
    private ServicePlaylistTracks servicePlaylistTracks;

    @Test
    void addNewTrackInPlayListReturnsNotFoundWhenPlaylistMissing() {
        User user = user(1L, "owner@mail.ru", "owner");
        when(repositoryPlaylist.findByUserIdAndId(1L, 10L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = servicePlaylistTracks.addNewTrackInPlayList(new PlayListTrackAddMusicDTO(10L, 20L), user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("Не удалось найти плейлист");
        verify(repositoryPlaylistTracks, never()).save(any());
    }

    @Test
    void addNewTrackInPlayListReturnsNotFoundWhenTrackMissing() {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Favorite", false, user);
        when(repositoryPlaylist.findByUserIdAndId(1L, 10L)).thenReturn(Optional.of(playlist));
        when(repositoryTracks.findById(20L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = servicePlaylistTracks.addNewTrackInPlayList(new PlayListTrackAddMusicDTO(10L, 20L), user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("Не удалось найти трек");
        verify(repositoryPlaylistTracks, never()).save(any());
    }

    @Test
    void addNewTrackInPlayListSavesRelationWhenItDoesNotExist() {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Favorite", false, user);
        Tracks track = track(20L, "Get Lucky");
        when(repositoryPlaylist.findByUserIdAndId(1L, 10L)).thenReturn(Optional.of(playlist));
        when(repositoryTracks.findById(20L)).thenReturn(Optional.of(track));
        when(repositoryPlaylistTracks.findByPlaylistIdAndTrackId(10L, 20L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = servicePlaylistTracks.addNewTrackInPlayList(new PlayListTrackAddMusicDTO(10L, 20L), user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("Трек добавился в плейлист");
        ArgumentCaptor<PlaylistTracks> captor = ArgumentCaptor.forClass(PlaylistTracks.class);
        verify(repositoryPlaylistTracks).save(captor.capture());
        assertThat(captor.getValue().getPlaylist()).isSameAs(playlist);
        assertThat(captor.getValue().getTrack()).isSameAs(track);
    }

    @Test
    void addNewTrackInPlayListReturnsBadRequestWhenRelationAlreadyExists() {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Favorite", false, user);
        Tracks track = track(20L, "Get Lucky");
        when(repositoryPlaylist.findByUserIdAndId(1L, 10L)).thenReturn(Optional.of(playlist));
        when(repositoryTracks.findById(20L)).thenReturn(Optional.of(track));
        when(repositoryPlaylistTracks.findByPlaylistIdAndTrackId(10L, 20L))
                .thenReturn(Optional.of(new PlaylistTracks()));

        ResponseEntity<?> response = servicePlaylistTracks.addNewTrackInPlayList(new PlayListTrackAddMusicDTO(10L, 20L), user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(repositoryPlaylistTracks, never()).save(any());
    }
}
