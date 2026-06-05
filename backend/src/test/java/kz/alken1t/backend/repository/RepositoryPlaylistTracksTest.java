package kz.alken1t.backend.repository;

import jakarta.annotation.Resource;
import kz.alken1t.backend.entity.PlaylistTracks;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.Tracks;
import kz.alken1t.backend.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class RepositoryPlaylistTracksTest {
    @Resource
    private RepositoryPlaylistTracks repositoryPlaylistTracks;
    @Resource
    private RepositoryPlaylist repositoryPlaylists;
    @Resource
    private RepositoryUser repositoryUser;
    @Resource
    private RepositoryTracks repositoryTracks;

    @BeforeEach
    public void initBase() {
        User user = new User("test5", "alex", "user", "test1@mail.ru", LocalDate.now(), "Россия", "favorite.png");
        repositoryUser.save(user);

        User user2 = new User("test2", "alex", "user", "test2@mail.ru", LocalDate.now(), "Россия", "favorite.png");
        repositoryUser.save(user2);

        Playlists playlists = new Playlists("Favorite", false, "favorite.png", LocalDate.now(), user);
        Playlists playlists2 = new Playlists("Fonk", true, "favorite.png", LocalDate.now(), user);
        Playlists playlists3 = new Playlists("Favorite", false, "favorite.png", LocalDate.now(), user2);
        repositoryPlaylists.save(playlists);
        repositoryPlaylists.save(playlists2);
        repositoryPlaylists.save(playlists3);

        Tracks tracks = new Tracks("Taylor", 201, "lazarev1.mp3", "favorite.png", true);
        Tracks tracks2 = new Tracks("Jack", 121, "lazarev2.mp3", "favorite.png", false);
        Tracks tracks3 = new Tracks("Jck", 153, "lazarev3.mp3", "favorite.png", false);

        Tracks tracks4 = new Tracks("Taylore", 175, "lazarev1.mp3", "favorite.png", true);
        Tracks tracks5 = new Tracks("Dave", 165, "lazarev2.mp3", "favorite.png", false);
        Tracks tracks6 = new Tracks("Jmar", 163, "lazarev3.mp3", "favorite.png", false);
        Tracks tracks7 = new Tracks("Jmar", 163, "lazarev3.mp3", "favorite.png", false);

        repositoryTracks.save(tracks);
        repositoryTracks.save(tracks2);
        repositoryTracks.save(tracks3);
        repositoryTracks.save(tracks4);
        repositoryTracks.save(tracks5);
        repositoryTracks.save(tracks6);
        repositoryTracks.save(tracks7);

        PlaylistTracks playlistTracks = new PlaylistTracks(playlists, tracks, LocalDateTime.now());
        PlaylistTracks playlistTracks2 = new PlaylistTracks(playlists, tracks2, LocalDateTime.now());
        PlaylistTracks playlistTracks3 = new PlaylistTracks(playlists, tracks3, LocalDateTime.now());
        PlaylistTracks playlistTracks7 = new PlaylistTracks(playlists3, tracks7, LocalDateTime.now());
        repositoryPlaylistTracks.save(playlistTracks);
        repositoryPlaylistTracks.save(playlistTracks2);
        repositoryPlaylistTracks.save(playlistTracks3);
        repositoryPlaylistTracks.save(playlistTracks7);

        PlaylistTracks playlistTracks4 = new PlaylistTracks(playlists2, tracks4, LocalDateTime.now());
        PlaylistTracks playlistTracks5 = new PlaylistTracks(playlists2, tracks5, LocalDateTime.now());
        PlaylistTracks playlistTracks6 = new PlaylistTracks(playlists2, tracks6, LocalDateTime.now());
        repositoryPlaylistTracks.save(playlistTracks4);
        repositoryPlaylistTracks.save(playlistTracks5);
        repositoryPlaylistTracks.save(playlistTracks6);
    }


    @Test
    public void findByPlaylistIsPublic() {
        User user = repositoryUser.findByEmail("test1@mail.ru").orElseThrow();
        Playlists playlists = repositoryPlaylists.findByTitleAndUser("Favorite", user);
        Boolean isFalse = repositoryPlaylistTracks.findByPlaylistIsPublic(playlists.getId());
        assertThat(isFalse).isFalse();
    }

    @Test
    public void findByPlaylistIsNoPublic() {
        User user = repositoryUser.findByEmail("test1@mail.ru").orElseThrow();
        Playlists playlists = repositoryPlaylists.findByTitleAndUser("Fonk", user);
        Boolean isTrue = repositoryPlaylistTracks.findByPlaylistIsPublic(playlists.getId());
        assertThat(isTrue).isTrue();
    }

    @Test
    public void findByPlaylistIdAndTrackTittleIfNotPublicOneResult() {
        User user = repositoryUser.findByEmail("test1@mail.ru").orElseThrow();
        Playlists playlists = repositoryPlaylists.findByTitleAndUser("Favorite", user);
        List<PlaylistTracks> playlistTracks = repositoryPlaylistTracks.findByPlaylistIdAndTrackTittleIfNotPublic(playlists.getId(), user.getId(), "Taylor");
        assertThat(playlistTracks).hasSize(1);
        assertThat(playlistTracks.get(0).getTrack().getTitle()).isEqualTo("Taylor");
    }

    @Test
    public void findByPlaylistIdAndTrackTittleIfNotPublicNoneResult() {
        User user = repositoryUser.findByEmail("test1@mail.ru").orElseThrow();
        User user2 = repositoryUser.findByEmail("test2@mail.ru").orElseThrow();
        Playlists playlists = repositoryPlaylists.findByTitleAndUser("Favorite", user2);
        List<PlaylistTracks> playlistTracks = repositoryPlaylistTracks.findByPlaylistIdAndTrackTittleIfNotPublic(playlists.getId(), user.getId(), "Taylor");
        assertThat(playlistTracks).isEmpty();
    }

    @Test
    public void findByPlaylistIdAndTrackTittleFindsTracksInPublicPlaylistWithoutUserFilter() {
        User user = repositoryUser.findByEmail("test1@mail.ru").orElseThrow();
        Playlists playlists = repositoryPlaylists.findByTitleAndUser("Fonk", user);

        List<PlaylistTracks> playlistTracks = repositoryPlaylistTracks.findByPlaylistIdAndTrackTittle(playlists.getId(), "jmar");

        assertThat(playlistTracks)
                .hasSize(1)
                .extracting(track -> track.getTrack().getTitle())
                .containsExactly("Jmar");
    }

}
