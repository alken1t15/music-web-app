package kz.alken1t.backend;

import kz.alken1t.backend.controllers.ControllerPlaylistTracks;
import kz.alken1t.backend.dto.ListeningEventRequest;
import kz.alken1t.backend.dto.PlayListTrackAddMusicDTO;
import kz.alken1t.backend.dto.PlaylistTracksAddDT0;
import kz.alken1t.backend.entity.PlaylistTracks;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryPlaylistTracks;
import kz.alken1t.backend.repository.RepositoryTracks;
import kz.alken1t.backend.repository.RepositoryUser;
import kz.alken1t.backend.service.ServiceFile;
import kz.alken1t.backend.service.ServiceListeningHistory;
import kz.alken1t.backend.service.ServicePlaylistTracks;
import kz.alken1t.backend.service.ServiceUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.InputStream;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static kz.alken1t.backend.TestFixtures.playlist;
import static kz.alken1t.backend.TestFixtures.track;
import static kz.alken1t.backend.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@EnabledIfEnvironmentVariable(named = "POSTGRES_TEST_URL", matches = "jdbc:postgresql:.*")
@SpringBootTest(properties = {
        "spring.datasource.url=${POSTGRES_TEST_URL}",
        "spring.datasource.username=${POSTGRES_TEST_USER}",
        "spring.datasource.password=${POSTGRES_TEST_PASSWORD}",
        "spring.datasource.driver-class-name=org.postgresql.Driver",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect",
        "spring.jpa.hibernate.ddl-auto=none"
})
class PostgresIntegrationTest {
    @TempDir
    static Path storage;

    @DynamicPropertySource
    static void mediaProperties(DynamicPropertyRegistry registry) {
        registry.add("file.path.music", () -> storage.resolve("music").toString());
        registry.add("file.path.img", () -> storage.resolve("images").toString());
    }

    @Autowired
    private RepositoryUser users;
    @Autowired
    private RepositoryPlaylist playlists;
    @Autowired
    private RepositoryPlaylistTracks links;
    @Autowired
    private RepositoryTracks tracks;
    @Autowired
    private ServicePlaylistTracks playlistTracks;
    @Autowired
    private ServiceListeningHistory history;
    @Autowired
    private ServiceFile files;
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void concurrentAppendsOfSameTrackCreateOnlyOneLink() throws Exception {
        User owner = newOwner();
        Playlists playlist = playlists.save(playlist(null, "Concurrent add", false, owner));
        var track = tracks.save(track(null, "Concurrent track"));
        Callable<Integer> append = () -> playlistTracks
                .addNewTrackInPlayList(new PlayListTrackAddMusicDTO(playlist.getId(), track.getId()), owner)
                .getStatusCode().value();

        assertThat(runConcurrently(append, append)).containsExactlyInAnyOrder(200, 400);
        assertThat(links.findAllByPlaylistId(playlist.getId())).singleElement()
                .satisfies(link -> assertThat(link.getTrackOrder()).isEqualTo(1));
    }

    @Test
    void concurrentAppendAndReorderProduceOnlySerializedOutcomes() throws Exception {
        User owner = newOwner();
        Playlists playlist = playlists.save(playlist(null, "Concurrent reorder", false, owner));
        var first = addLink(playlist, "First", 1);
        var second = addLink(playlist, "Second", 2);
        var added = tracks.save(track(null, "Third"));
        List<Integer> statuses = runConcurrently(
                () -> playlistTracks.reorderTracks(playlist.getId(), List.of(second.getId(), first.getId()), owner)
                        .getStatusCode().value(),
                () -> playlistTracks.addNewTrackInPlayList(new PlayListTrackAddMusicDTO(playlist.getId(), added.getId()), owner)
                        .getStatusCode().value());

        assertThat(statuses.get(1)).isEqualTo(200);
        assertThat(statuses.get(0)).isIn(204, 400);
        var ordered = links.findAllByPlaylistId(playlist.getId()).stream().sorted(PlaylistTracks.BY_POSITION).toList();
        assertThat(ordered).extracting(PlaylistTracks::getTrackOrder).containsExactly(1, 2, 3);
        assertThat(ordered.subList(0, 2)).extracting(PlaylistTracks::getId)
                .containsExactlyElementsOf(statuses.get(0) == 204
                        ? List.of(second.getId(), first.getId()) : List.of(first.getId(), second.getId()));
    }

    @Test
    void databaseConstraintFailureRollsBackUploadAndRemovesBothFiles() throws Exception {
        User owner = newOwner();
        Playlists playlist = playlists.save(playlist(null, "Rollback", false, owner));
        long count = tracks.count();
        var serviceUser = mock(ServiceUser.class);
        when(serviceUser.getUserFromAuthentication()).thenReturn(owner);
        var controller = new ControllerPlaylistTracks(playlistTracks, files, serviceUser);
        jdbc.execute("ALTER TABLE playlist_tracks ADD CONSTRAINT ci_reject_upload CHECK (playlist_id <> " + playlist.getId() + ")");
        try (InputStream input = getClass().getResourceAsStream("/files/get_lucky.mp3")) {
            var audio = new MockMultipartFile("audio", "track.mp3", "audio/mpeg", input);
            var cover = new MockMultipartFile("image", "cover.jpg", "image/jpeg", new byte[]{1});
            var upload = new PlaylistTracksAddDT0(playlist.getId(), "Rollback track", audio, cover);

            assertThatThrownBy(() -> controller.addCustomTrackPlaylist(upload))
                    .isInstanceOf(DataIntegrityViolationException.class)
                    .hasStackTraceContaining("ci_reject_upload");
            assertThat(tracks.count()).isEqualTo(count);
            assertThat(links.findAllByPlaylistId(playlist.getId())).isEmpty();
            assertThat(storage.resolve("music")).isEmptyDirectory();
            assertThat(storage.resolve("images")).isEmptyDirectory();
        } finally {
            jdbc.execute("ALTER TABLE playlist_tracks DROP CONSTRAINT ci_reject_upload");
        }
    }

    @Test
    void concurrentPlaysOfSameTrackAreBothRecordedInExistingSchema() throws Exception {
        User owner = newOwner();
        var track = tracks.save(track(null, "Repeated track"));
        Callable<Boolean> play = () -> {
            history.record(owner.getId(), new ListeningEventRequest(track.getId(), "web"));
            return true;
        };
        runConcurrently(play, play);

        var result = history.recent(owner.getId(), 0, 2);
        assertThat(result.items()).hasSize(2);
        assertThat(result.items().getFirst().playedAt()).isAfter(result.items().getLast().playedAt());
    }

    private User newOwner() {
        String name = "ci-" + UUID.randomUUID();
        return users.save(user(null, name + "@example.com", name));
    }

    private PlaylistTracks addLink(Playlists playlist, String title, int position) {
        var link = new PlaylistTracks(playlist, tracks.save(track(null, title)), LocalDateTime.now());
        link.setTrackOrder(position);
        return links.save(link);
    }

    private <T> List<T> runConcurrently(Callable<T> first, Callable<T> second) throws Exception {
        var barrier = new CyclicBarrier(2);
        var executor = Executors.newFixedThreadPool(2);
        try {
            var firstResult = executor.submit(() -> {
                barrier.await(10, TimeUnit.SECONDS);
                return first.call();
            });
            var secondResult = executor.submit(() -> {
                barrier.await(10, TimeUnit.SECONDS);
                return second.call();
            });
            return List.of(firstResult.get(20, TimeUnit.SECONDS), secondResult.get(20, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
        }
    }
}
