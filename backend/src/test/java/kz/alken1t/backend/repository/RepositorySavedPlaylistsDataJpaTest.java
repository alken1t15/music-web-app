package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.SavedPlaylists;
import kz.alken1t.backend.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class RepositorySavedPlaylistsDataJpaTest {

    @Autowired
    private RepositorySavedPlaylists repositorySavedPlaylists;

    @Autowired
    private RepositoryPlaylist repositoryPlaylist;

    @Autowired
    private RepositoryAlbum repositoryAlbum;

    @Autowired
    private RepositoryUser repositoryUser;

    @Test
    void findsSavedPlaylistAndSavedAlbumSeparately() {
        User user = repositoryUser.save(new User("alex", "password", "user", "alex@mail.ru", LocalDate.now(), "Kazakhstan", "favorite.png"));
        Playlists playlist = repositoryPlaylist.save(new Playlists("Public", true, "cover.jpg", LocalDate.now(), user));
        Albums album = repositoryAlbum.save(new Albums("Album", "album.jpg", LocalDate.now()));

        repositorySavedPlaylists.save(new SavedPlaylists(LocalDateTime.now(), user, playlist));
        repositorySavedPlaylists.save(new SavedPlaylists(LocalDateTime.now(), user, album));

        assertThat(repositorySavedPlaylists.findByUserAndPlaylist(user, playlist)).isPresent();
        assertThat(repositorySavedPlaylists.findByUserAndAlbum(user, album)).isPresent();
        assertThat(repositorySavedPlaylists.findAllByUserIdAndPlaylistNotNull(user.getId())).hasSize(1);
        assertThat(repositorySavedPlaylists.findAllByUserIdAndAlbumNotNull(user.getId())).hasSize(1);
    }

    @Test
    void returnsEmptyCollectionsForUserWithoutSavedItems() {
        User user = repositoryUser.save(new User("alex", "password", "user", "alex@mail.ru", LocalDate.now(), "Kazakhstan", "favorite.png"));

        assertThat(repositorySavedPlaylists.findAllByUserIdAndPlaylistNotNull(user.getId())).isEmpty();
        assertThat(repositorySavedPlaylists.findAllByUserIdAndAlbumNotNull(user.getId())).isEmpty();
    }
}
