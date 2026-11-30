package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.PlayListMusicFindDTO;
import kz.alken1t.backend.dto.PlaylistCreateDTO;
import kz.alken1t.backend.dto.PlaylistDTO;
import kz.alken1t.backend.dto.PlaylistEditDTO;
import kz.alken1t.backend.entity.PlaylistTracks;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.Tracks;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryPlaylistTracks;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static kz.alken1t.backend.TestFixtures.playlist;
import static kz.alken1t.backend.TestFixtures.playlistTrack;
import static kz.alken1t.backend.TestFixtures.track;
import static kz.alken1t.backend.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicePlaylistTest {

    @Mock
    private RepositoryPlaylist repositoryPlaylist;

    @Mock
    private RepositoryPlaylistTracks repositoryPlaylistTracks;

    @Mock
    private kz.alken1t.backend.service.ServiceFileCleanup cleanup;

    @InjectMocks
    private ServicePlaylist servicePlaylist;

    @Test
    void getPlayListByIdReturnsNotFoundWhenPlaylistMissing() {
        when(repositoryPlaylist.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = servicePlaylist.getPlayListById(99L, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("Плейлист не был найден по id");
    }

    @Test
    void getPlayListByIdMapsPlaylistWithTracks() {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Favorite", false, user);
        Tracks firstTrack = track(20L, "Get Lucky");
        playlist.setPlaylistTracks(List.of(playlistTrack(playlist, firstTrack, 1)));
        when(repositoryPlaylist.findById(10L)).thenReturn(Optional.of(playlist));

        ResponseEntity<?> response = servicePlaylist.getPlayListById(10L, user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        PlaylistDTO body = (PlaylistDTO) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getTitle()).isEqualTo("Favorite");
        assertThat(body.getInfoTracks()).hasSize(1);
        assertThat(body.getInfoTracks().get(0).getTrack().getTitle()).isEqualTo("Get Lucky");
    }

    @Test
    void createPlayListSavesNewPlaylistWhenTitleIsFree() {
        User user = user(1L, "owner@mail.ru", "owner");
        PlaylistCreateDTO dto = new PlaylistCreateDTO("Road", true, null);
        when(repositoryPlaylist.findByUserIdAndTitle(1L, "Road")).thenReturn(null);

        ResponseEntity<?> response = servicePlaylist.createPlayList(dto, user, "cover.jpg");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("Плейлист создан");
        ArgumentCaptor<Playlists> captor = ArgumentCaptor.forClass(Playlists.class);
        verify(repositoryPlaylist).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("Road");
        assertThat(captor.getValue().getIsPublic()).isTrue();
        assertThat(captor.getValue().getCoverUrl()).isEqualTo("cover.jpg");
    }

    @Test
    void createPlayListReturnsConflictWhenTitleAlreadyExists() {
        User user = user(1L, "owner@mail.ru", "owner");
        PlaylistCreateDTO dto = new PlaylistCreateDTO("Road", true, null);
        when(repositoryPlaylist.findByUserIdAndTitle(1L, "Road")).thenReturn(playlist(10L, "Road", true, user));

        ResponseEntity<?> response = servicePlaylist.createPlayList(dto, user, "cover.jpg");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        verify(repositoryPlaylist, never()).save(any());
    }

    @Test
    void editPlayListUpdatesPlaylistWhenOwnedByUserAndNameIsFree() {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Old", false, user);
        PlaylistEditDTO dto = new PlaylistEditDTO(10L, "New", true, null);
        when(repositoryPlaylist.findByUserIdAndId(1L, 10L)).thenReturn(Optional.of(playlist));
        when(repositoryPlaylist.findByUserIdAndTitle(1L, "New")).thenReturn(null);

        ResponseEntity<?> response = servicePlaylist.editPlayList(dto, user, "new-cover.jpg");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(playlist.getTitle()).isEqualTo("New");
        assertThat(playlist.getIsPublic()).isTrue();
        assertThat(playlist.getCoverUrl()).isEqualTo("new-cover.jpg");
        verify(repositoryPlaylist).save(playlist);
    }

    @Test
    void editPlayListAllowsKeepingSameTitle() {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Road", false, user);
        PlaylistEditDTO dto = new PlaylistEditDTO(10L, "Road", true, null);
        when(repositoryPlaylist.findByUserIdAndId(1L, 10L)).thenReturn(Optional.of(playlist));
        when(repositoryPlaylist.findByUserIdAndTitle(1L, "Road")).thenReturn(playlist);

        ResponseEntity<?> response = servicePlaylist.editPlayList(dto, user, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(playlist.getTitle()).isEqualTo("Road");
        assertThat(playlist.getIsPublic()).isTrue();
        verify(repositoryPlaylist).save(playlist);
    }

    @Test
    void editPlayListReturnsConflictWhenAnotherPlaylistHasRequestedTitle() {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Road", false, user);
        Playlists duplicate = playlist(11L, "Existing", true, user);
        PlaylistEditDTO dto = new PlaylistEditDTO(10L, "Existing", true, null);
        when(repositoryPlaylist.findByUserIdAndId(1L, 10L)).thenReturn(Optional.of(playlist));
        when(repositoryPlaylist.findByUserIdAndTitle(1L, "Existing")).thenReturn(duplicate);

        ResponseEntity<?> response = servicePlaylist.editPlayList(dto, user, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(playlist.getTitle()).isEqualTo("Road");
        verify(repositoryPlaylist, never()).save(any());
    }

    @Test
    void editPlayListReturnsNotFoundWhenPlaylistIsNotOwnedByUser() {
        User user = user(1L, "owner@mail.ru", "owner");
        PlaylistEditDTO dto = new PlaylistEditDTO(10L, "New", true, null);
        when(repositoryPlaylist.findByUserIdAndId(1L, 10L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = servicePlaylist.editPlayList(dto, user, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(repositoryPlaylist, never()).save(any());
    }

    @Test
    void deletePlayListDeletesExistingPlaylist() {
        Playlists playlist = playlist(10L, "Favorite", false, user(1L, "owner@mail.ru", "owner"));

        when(repositoryPlaylist.lockOwnedPlaylist(10L, 1L)).thenReturn(Optional.of(playlist));
        ResponseEntity<?> response = servicePlaylist.deletePlayList(10L, playlist.getUser(), List.of());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(repositoryPlaylist).delete(playlist);
    }

    @Test
    void findMusicInPlayListRejectsPrivatePlaylistOwnedByAnotherUser() {
        User owner = user(1L, "owner@mail.ru", "owner");
        User visitor = user(2L, "visitor@mail.ru", "visitor");
        Playlists playlist = playlist(10L, "Private", false, owner);
        when(repositoryPlaylist.findById(10L)).thenReturn(Optional.of(playlist));

        ResponseEntity<?> response = servicePlaylist.findMusicInPlayList(new PlayListMusicFindDTO(10L, "Lucky"), visitor);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void findMusicInPlayListReturnsNotFoundWhenPlaylistMissing() {
        User user = user(1L, "owner@mail.ru", "owner");
        when(repositoryPlaylist.findById(10L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = servicePlaylist.findMusicInPlayList(new PlayListMusicFindDTO(10L, "Lucky"), user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("Плейлист не был найден по id");
    }

    @Test
    void findMusicInPlayListReturnsTrackDtosWhenFound() {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Public", true, user);
        Tracks track = track(20L, "Get Lucky");
        PlaylistTracks playlistTrack = playlistTrack(playlist, track, 1);
        when(repositoryPlaylist.findById(10L)).thenReturn(Optional.of(playlist));
        when(repositoryPlaylistTracks.findByPlaylistIdAndTrackTittle(10L, "Lucky"))
                .thenReturn(List.of(playlistTrack));

        ResponseEntity<?> response = servicePlaylist.findMusicInPlayList(new PlayListMusicFindDTO(10L, "Lucky"), user);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((List<?>) response.getBody()).hasSize(1);
    }

    @Test
    void findMusicInPublicPlayListAllowsUserWhoDoesNotOwnPlaylist() {
        User owner = user(1L, "owner@mail.ru", "owner");
        User visitor = user(2L, "visitor@mail.ru", "visitor");
        Playlists playlist = playlist(10L, "Public", true, owner);
        Tracks track = track(20L, "Get Lucky");
        when(repositoryPlaylist.findById(10L)).thenReturn(Optional.of(playlist));
        when(repositoryPlaylistTracks.findByPlaylistIdAndTrackTittle(10L, "Lucky"))
                .thenReturn(List.of(playlistTrack(playlist, track, 1)));

        ResponseEntity<?> response = servicePlaylist.findMusicInPlayList(new PlayListMusicFindDTO(10L, "Lucky"), visitor);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((List<?>) response.getBody()).hasSize(1);
    }

    @Test
    void findMusicInPrivatePlayListOwnedByUserUsesOwnerScopedQuery() {
        User owner = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Private", false, owner);
        Tracks track = track(20L, "Get Lucky");
        when(repositoryPlaylist.findById(10L)).thenReturn(Optional.of(playlist));
        when(repositoryPlaylistTracks.findByPlaylistIdAndTrackTittleIfNotPublic(10L, 1L, "Lucky"))
                .thenReturn(List.of(playlistTrack(playlist, track, 1)));

        ResponseEntity<?> response = servicePlaylist.findMusicInPlayList(new PlayListMusicFindDTO(10L, "Lucky"), owner);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((List<?>) response.getBody()).hasSize(1);
    }

    @Test
    void findByAllPlaylistUserReturnsSortedPlaylistDtosOrNull() {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists newer = playlist(1L, "Newer", true, user);
        newer.setCreatedAt(LocalDate.of(2024, 2, 1));
        Playlists older = playlist(2L, "Older", true, user);
        older.setCreatedAt(LocalDate.of(2024, 1, 1));
        when(repositoryPlaylist.findAllByUserId(1L)).thenReturn(List.of(newer, older));

        List<PlaylistDTO> result = servicePlaylist.findByAllPlaylistUser(user);

        assertThat(result).extracting(PlaylistDTO::getTitle).containsExactly("Older", "Newer");
    }

    @Test
    void findByAllPlaylistUserReturnsNullWhenUserHasNoPlaylists() {
        User user = user(1L, "owner@mail.ru", "owner");
        when(repositoryPlaylist.findAllByUserId(1L)).thenReturn(List.of());

        assertThat(servicePlaylist.findByAllPlaylistUser(user)).isNull();
    }
}
