package kz.alken1t.backend;

import kz.alken1t.backend.controllers.ControllerPlaylistTracks;
import kz.alken1t.backend.dto.ListeningEventRequest;
import kz.alken1t.backend.dto.DuplicateTrackResponse;
import kz.alken1t.backend.dto.PlayListTrackAddMusicDTO;
import kz.alken1t.backend.dto.PlaybackProgressRequest;
import kz.alken1t.backend.dto.BulkPlaylistTracksResponse.Status;
import kz.alken1t.backend.dto.TracksDTO;
import kz.alken1t.backend.entity.DeletedTrackFile.Failure;
import kz.alken1t.backend.repository.RepositoryAlbum;
import kz.alken1t.backend.service.ServicePlaybackProgress;
import kz.alken1t.backend.dto.PlaylistTracksAddDT0;
import kz.alken1t.backend.entity.PlaylistTracks;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryPlaylistTracks;
import kz.alken1t.backend.repository.RepositoryTracks;
import kz.alken1t.backend.repository.RepositoryUser;
import kz.alken1t.backend.service.ServiceFileCleanup;
import kz.alken1t.backend.service.ServicePlaylist;
import kz.alken1t.backend.security.JWTUtil;
import kz.alken1t.backend.security.UserDetailsServiceImpl;
import kz.alken1t.backend.service.ServiceListeningHistory;
import kz.alken1t.backend.service.ServicePlaylistTracks;
import kz.alken1t.backend.service.ServiceUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Files;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@EnabledIfEnvironmentVariable(named = "POSTGRES_TEST_URL", matches = "jdbc:postgresql:.*")
@AutoConfigureMockMvc
@SpringBootTest(properties = {
        "spring.datasource.url=${POSTGRES_TEST_URL}",
        "spring.datasource.username=${POSTGRES_TEST_USER}",
        "spring.datasource.password=${POSTGRES_TEST_PASSWORD}",
        "spring.datasource.driver-class-name=org.postgresql.Driver",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect",
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.flyway.enabled=true"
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
    private JdbcTemplate jdbc;
    @Autowired
    private kz.alken1t.backend.service.ServiceTracks trackService;
    @Autowired
    private kz.alken1t.backend.service.ServiceSavedPlaylists collections;
    @Autowired
    private ServiceFileCleanup cleanup;
    @Autowired
    private ServicePlaybackProgress playback;
    @Autowired
    private RepositoryAlbum albums;
    @Autowired
    private PlatformTransactionManager transactions;
    @Autowired
    private ServicePlaylist playlistService;
    @Autowired
    private MockMvc mvc;
    @Autowired
    private JWTUtil jwt;
    @Autowired
    private UserDetailsServiceImpl userDetails;

    @Test
    void ownUploadsIncludeLegacyTracksWithoutAlbumTrackNumber() {
        var owner = newOwner();
        var other = newOwner();
        Long id = jdbc.queryForObject("""
                insert into tracks (title, duration_sec, is_user_uploaded, uploaded_by)
                values ('Legacy detached upload', 12, true, ?) returning id
                """, Long.class, owner.getId());

        assertThat(trackService.ownUploads(owner, "DETACHED", 0, 10).items())
                .extracting(TracksDTO::getId).containsExactly(id);
        assertThat(trackService.ownUploads(other, "", 0, 10).items()).isEmpty();
    }

    @Test
    void editingUploadPreservesReferencesAndCleansUpTheRightCoverOnRollbackAndCommit() throws Exception {
        var owner = newOwner();
        var playlist = playlists.save(playlist(null, "Track edits", false, owner));
        var upload = track(null, "Before track edit");
        upload.setUserUploaded(true);
        upload.setUploadedBy(owner);
        upload.setAudioSha256("a".repeat(64));
        upload.setCoverUrl("original-edit-" + UUID.randomUUID() + ".png");
        tracks.save(upload);
        var link = links.save(new PlaylistTracks(playlist, upload, LocalDateTime.now()));
        trackService.like(upload.getId(), owner);
        history.record(owner.getId(), new ListeningEventRequest(upload.getId(), "web"));
        var images = Files.createDirectories(storage.resolve("images"));
        var oldCover = Files.write(images.resolve(upload.getCoverUrl()), new byte[]{1});
        var replacement = new MockMultipartFile("cover", "replacement.png", "image/png", new byte[]{2, 3});

        try {
            var rolledBack = new TransactionTemplate(transactions).execute(transaction -> {
                var edited = trackService.editUpload(upload.getId(), "Rolled back title", replacement, owner);
                assertThat(images.resolve(edited.getCoverUrl())).exists();
                assertThat(oldCover).exists();
                transaction.setRollbackOnly();
                return edited;
            });
            assertThat(images.resolve(rolledBack.getCoverUrl())).doesNotExist();
            assertThat(oldCover).hasBinaryContent(new byte[]{1});
            assertThat(tracks.findById(upload.getId()).orElseThrow().getTitle()).isEqualTo("Before track edit");
            assertThat(jdbc.queryForObject("select count(*) from deleted_track_files where filename = ?",
                    Long.class, upload.getCoverUrl())).isZero();

            var edited = trackService.editUpload(upload.getId(), "New track title", replacement, owner);
            assertThat(edited.getId()).isEqualTo(upload.getId());
            assertThat(edited.getAudioUrl()).isEqualTo(upload.getAudioUrl());
            assertThat(tracks.findById(upload.getId()).orElseThrow().getAudioSha256()).isEqualTo(upload.getAudioSha256());
            assertThat(images.resolve(edited.getCoverUrl())).hasBinaryContent(new byte[]{2, 3});
            assertThat(oldCover).doesNotExist();
            assertThat(jdbc.queryForObject("select count(*) from deleted_track_files where filename = ? and cleaned_at is not null",
                    Long.class, upload.getCoverUrl())).isEqualTo(1);
            assertThat(links.findById(link.getId())).isPresent();
            assertThat(trackService.liked(owner, 0, 10).items()).singleElement()
                    .satisfies(entry -> assertThat(entry.track().getTitle()).isEqualTo("New track title"));
            assertThat(history.recent(owner.getId(), 0, 10).items()).singleElement()
                    .satisfies(entry -> assertThat(entry.track().getTitle()).isEqualTo("New track title"));
        } finally {
            trackService.deleteUpload(upload.getId(), owner);
            Files.deleteIfExists(oldCover);
        }
    }

    @Test
    void concurrentIdenticalUploadsAcrossPlaylistsCreateOneTrackAndOneSetOfFiles() throws Exception {
        var owner = newOwner();
        var first = playlists.save(playlist(null, "First upload target", false, owner));
        var second = playlists.save(playlist(null, "Second upload target", false, owner));
        byte[] bytes;
        try (var input = getClass().getResourceAsStream("/files/get_lucky.mp3")) {
            bytes = input.readAllBytes();
        }

        var results = runConcurrently(
                () -> playlistTracks.addNewTrack(mp3Upload(first.getId(), "original.mp3", bytes), owner),
                () -> playlistTracks.addNewTrack(mp3Upload(second.getId(), "renamed.mp3", bytes), owner));

        assertThat(results.stream().map(response -> response.getStatusCode().value()).toList())
                .containsExactlyInAnyOrder(200, 409);
        boolean firstWon = results.getFirst().getStatusCode().is2xxSuccessful();
        var winner = firstWon ? first : second;
        var loser = firstWon ? second : first;
        var duplicate = (DuplicateTrackResponse) results.get(firstWon ? 1 : 0).getBody();
        var track = tracks.findById(duplicate.trackId()).orElseThrow();
        try {
            assertThat(duplicate.alreadyInPlaylist()).isFalse();
            assertThat(track.getAudioSha256()).hasSize(64);
            assertThat(links.findAllByPlaylistId(winner.getId())).hasSize(1);
            assertThat(links.findAllByPlaylistId(loser.getId())).isEmpty();
            assertThat(jdbc.queryForObject("select count(*) from tracks where uploaded_by = ?", Long.class, owner.getId()))
                    .isEqualTo(1);
            try (var stored = Files.list(storage.resolve("music"))) {
                assertThat(stored.map(path -> path.getFileName().toString()).toList()).containsExactly(track.getAudioUrl());
            }
            try (var stored = Files.list(storage.resolve("images"))) {
                assertThat(stored.map(path -> path.getFileName().toString()).toList()).containsExactly(track.getCoverUrl());
            }
            assertThat(playlistTracks.addNewTrackInPlayList(new PlayListTrackAddMusicDTO(loser.getId(), track.getId()), owner)
                    .getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(playlistTracks.addNewTrack(mp3Upload(loser.getId(), "again.mp3", bytes), owner).getBody())
                    .isEqualTo(new DuplicateTrackResponse("DUPLICATE_TRACK", track.getId(), true));
        } finally {
            trackService.deleteUpload(track.getId(), owner);
        }
    }

    private PlaylistTracksAddDT0 mp3Upload(Long playlistId, String filename, byte[] bytes) {
        return new PlaylistTracksAddDT0(playlistId, "Uploaded track",
                new MockMultipartFile("audio", filename, "audio/mpeg", bytes),
                new MockMultipartFile("image", "cover.png", "image/png", new byte[]{1}));
    }

    @Test
    void concurrentPlaybackUpdatesAcceptOneRevisionAndPreserveItAfterTrackDeletion() throws Exception {
        var owner = newOwner();
        var upload = track(null, "Progress track");
        upload.setUserUploaded(true);
        upload.setUploadedBy(owner);
        tracks.save(upload);
        var first = new PlaybackProgressRequest(upload.getId(), 1500L, 0L);
        var second = new PlaybackProgressRequest(upload.getId(), 2500L, 0L);
        var results = runConcurrently(() -> progressStatus(owner, first), () -> progressStatus(owner, second));

        assertThat(results).containsExactlyInAnyOrder(200, 409);
        assertThat(playback.current(owner).revision()).isEqualTo(1);
        assertThat(playback.current(owner).position().positionMs())
                .isEqualTo(results.getFirst() == 200 ? first.positionMs() : second.positionMs());
        trackService.deleteUpload(upload.getId(), owner);
        assertThat(playback.current(owner).revision()).isEqualTo(1);
        assertThat(playback.current(owner).position()).isNull();
        var next = tracks.save(track(null, "Next progress track"));
        assertThat(playback.update(owner, new PlaybackProgressRequest(next.getId(), 0L, 1L)).revision())
                .isEqualTo(2);
    }

    private int progressStatus(User owner, PlaybackProgressRequest request) {
        try {
            playback.update(owner, request);
            return 200;
        } catch (org.springframework.web.server.ResponseStatusException ex) {
            return ex.getStatusCode().value();
        }
    }

    @Test
    void concurrentBulkAddsKeepUniqueTracksAndContiguousPositions() throws Exception {
        var owner = newOwner();
        var playlist = playlists.save(playlist(null, "Concurrent bulk", false, owner));
        var a = tracks.save(track(null, "Bulk A"));
        var b = tracks.save(track(null, "Bulk B"));
        var c = tracks.save(track(null, "Bulk C"));

        var result = runConcurrently(
                () -> playlistTracks.addTracks(playlist.getId(), List.of(a.getId(), b.getId()), owner),
                () -> playlistTracks.addTracks(playlist.getId(), List.of(b.getId(), c.getId()), owner));

        assertThat(result.stream().flatMap(response -> response.results().stream()).map(entry -> entry.status()).toList())
                .containsExactlyInAnyOrder(Status.ADDED, Status.ADDED, Status.ADDED, Status.DUPLICATE);
        var ordered = links.findAllByPlaylistId(playlist.getId()).stream().sorted(PlaylistTracks.BY_POSITION).toList();
        assertThat(ordered).extracting(PlaylistTracks::getTrackOrder).containsExactly(1, 2, 3);
        var firstBatchWon = result.getFirst().results().getLast().status() == Status.ADDED;
        assertThat(ordered.stream().map(link -> link.getTrack().getId()).toList()).containsExactlyElementsOf(
                firstBatchWon ? List.of(a.getId(), b.getId(), c.getId()) : List.of(b.getId(), c.getId(), a.getId()));
    }

    @Test
    void recommendationsCombineHistoryAndLikesWithoutReturningKnownOrUploadedTracks() {
        var listener = newOwner();
        var other = newOwner();
        Long listenedAlbum = newRecommendationAlbum();
        Long likedAlbum = newRecommendationAlbum();
        var listened = catalogTrack(listenedAlbum, "Signal from history", false);
        var liked = catalogTrack(likedAlbum, "Signal from likes", false);
        var historyCandidate = catalogTrack(listenedAlbum, "History candidate", false);
        var likeCandidate = catalogTrack(likedAlbum, "Like candidate", false);
        catalogTrack(likedAlbum, "Private upload candidate", true);
        var guestCredit = tracks.save(track(null, "Track with an explicit artist credit"));
        jdbc.update("""
                insert into track_artists (track_id, artist_id)
                select ?, artist_id from albums where id = ?
                """, guestCredit.getId(), listenedAlbum);

        history.record(listener.getId(), new ListeningEventRequest(listened.getId(), null));
        trackService.like(liked.getId(), listener);

        assertThat(trackService.recommendations(listener.getId(), 10)).extracting(TracksDTO::getId)
                .containsExactly(likeCandidate.getId(), historyCandidate.getId(), guestCredit.getId());
        assertThat(trackService.recommendations(listener.getId(), 1)).extracting(TracksDTO::getId)
                .containsExactly(likeCandidate.getId());
        assertThat(trackService.recommendations(other.getId(), 10)).isEmpty();
    }

    private Long newRecommendationAlbum() {
        Long artistId = jdbc.queryForObject("insert into artists (username, image_url) values (?, ?) returning id",
                Long.class, "rec-" + UUID.randomUUID(), "artist.png");
        return jdbc.queryForObject("""
                insert into albums (artist_id, title, release_date, cover_url) values (?, ?, current_date, ?) returning id
                """, Long.class, artistId, "Recommendation album", "album.png");
    }

    private kz.alken1t.backend.entity.Tracks catalogTrack(Long albumId, String title, boolean uploaded) {
        var track = track(null, title);
        track.setAlbum(albums.findById(albumId).orElseThrow());
        track.setUserUploaded(uploaded);
        return tracks.save(track);
    }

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
        var controller = new ControllerPlaylistTracks(playlistTracks, serviceUser);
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

    @Test
    void concurrentRetriesCountOnceAndStatisticsUseOnlyRecentOwnPlays() throws Exception {
        var owner = newOwner();
        var other = newOwner();
        Long trackId = jdbc.queryForObject("select min(id) from tracks where album_id is not null", Long.class);
        var event = new ListeningEventRequest(trackId, "web", UUID.randomUUID());
        Callable<Boolean> retry = () -> {
            history.record(owner.getId(), event);
            return true;
        };
        runConcurrently(retry, retry);
        history.record(owner.getId(), new ListeningEventRequest(trackId, "web", UUID.randomUUID()));
        history.record(other.getId(), event);
        jdbc.update("insert into listening_history (user_id, track_id, played_at) values (?, ?, ?)",
                owner.getId(), trackId, LocalDateTime.of(2024, 1, 1, 0, 0));

        assertThat(history.recent(owner.getId(), 0, 10).items()).hasSize(3);
        assertThat(history.statistics(owner.getId(), 7, 10).tracks()).singleElement()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(trackId);
                    assertThat(item.plays()).isEqualTo(2);
                });
        assertThat(history.statistics(owner.getId(), 30, 10).artists()).isNotEmpty()
                .allSatisfy(item -> assertThat(item.plays()).isEqualTo(2));
        assertThatThrownBy(() -> history.record(owner.getId(), new ListeningEventRequest(trackId, "mobile", event.eventId())))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class)
                .hasMessageContaining("409");
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "SPRING_FLYWAY_BASELINE_ON_MIGRATE", matches = "true")
    void migrationPreservesExistingUserPlaylistAndHistory() {
        Long userId = jdbc.queryForObject("select id from users where username = 'legacy-user'", Long.class);
        assertThat(jdbc.queryForObject("select title from playlists where user_id = ?", String.class, userId))
                .isEqualTo("Legacy playlist");
        assertThat(jdbc.queryForObject("select count(*) from saved_playlists where user_id = ?", Long.class, userId))
                .isEqualTo(1);
        assertThat(history.recent(userId, 0, 10).items()).singleElement()
                .satisfies(entry -> assertThat(entry.device()).isEqualTo("legacy"));
        assertThat(jdbc.queryForObject("select event_id from listening_history where user_id = ?", UUID.class, userId))
                .isNull();
    }

    @Test
    void concurrentCollectionSavesLeaveOnePlaylistAndOneAlbum() throws Exception {
        var listener = newOwner();
        var owner = newOwner();
        var playlist = playlists.save(playlist(null, "Public collection", true, owner));
        Long albumId = jdbc.queryForObject("select min(id) from albums", Long.class);
        Callable<Integer> savePlaylist = () -> collections.addNewPlaylist(
                new kz.alken1t.backend.dto.SavedPlaylistUserDTO(playlist.getId()), listener).getStatusCode().value();
        Callable<Integer> saveAlbum = () -> collections.addNewAlbum(
                new kz.alken1t.backend.dto.SavedAlbumUserDTO(albumId), listener).getStatusCode().value();

        assertThat(runConcurrently(savePlaylist, savePlaylist)).containsExactlyInAnyOrder(200, 409);
        assertThat(runConcurrently(saveAlbum, saveAlbum)).containsExactlyInAnyOrder(200, 409);
        assertThat(jdbc.queryForObject("select count(*) from saved_playlists where user_id = ?", Long.class,
                listener.getId())).isEqualTo(2);
    }

    @Test
    void ownerDeletionCascadesAndCleansUpFilesAfterCommit() throws Exception {
        var owner = newOwner();
        var other = newOwner();
        var playlist = playlists.save(playlist(null, "Private upload", false, owner));
        var upload = track(null, "Uploaded track");
        upload.setUserUploaded(true);
        upload.setUploadedBy(owner);
        upload.setAudioUrl("delete-upload.mp3");
        upload.setCoverUrl("delete-upload.png");
        var audio = java.nio.file.Files.write(
                java.nio.file.Files.createDirectories(storage.resolve("music")).resolve(upload.getAudioUrl()),
                new byte[]{1});
        var cover = java.nio.file.Files.write(
                java.nio.file.Files.createDirectories(storage.resolve("images")).resolve(upload.getCoverUrl()),
                new byte[]{2});
        tracks.save(upload);
        links.save(new PlaylistTracks(playlist, upload, LocalDateTime.now()));
        Callable<Boolean> like = () -> {
            trackService.like(upload.getId(), owner);
            return true;
        };
        runConcurrently(like, like);
        assertThat(trackService.liked(owner, 0, 10).items()).hasSize(1);
        history.record(owner.getId(), new ListeningEventRequest(upload.getId(), null));

        assertThatThrownBy(() -> trackService.deleteUpload(upload.getId(), other))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class)
                .hasMessageContaining("404");
        assertThat(audio).exists();
        assertThat(cover).exists();
        trackService.deleteUpload(upload.getId(), owner);
        trackService.deleteUpload(upload.getId(), owner);

        assertThat(tracks.findById(upload.getId())).isEmpty();
        assertThat(links.findAllByPlaylistId(playlist.getId())).isEmpty();
        assertThat(jdbc.queryForObject("select count(*) from likes where track_id = ?", Long.class,
                upload.getId())).isZero();
        assertThat(history.recent(owner.getId(), 0, 10).items()).isEmpty();
        assertThat(audio).doesNotExist();
        assertThat(cover).doesNotExist();
    }

    @Test
    void rollingBackPlaylistDeletionRestoresRowsAndNeverRemovesFiles() throws Exception {
        var owner = newOwner();
        var playlist = playlist(null, "Rollback deletion", false, owner);
        playlist.setCoverUrl("rollback-" + UUID.randomUUID() + ".png");
        playlists.save(playlist);
        var images = Files.createDirectories(storage.resolve("images"));
        var cover = Files.write(images.resolve(playlist.getCoverUrl()), new byte[]{1, 2});
        var track = track(null, "Rollback upload");
        track.setAudioUrl("rollback-" + UUID.randomUUID() + ".mp3");
        track.setCoverUrl("default.png");
        track.setUserUploaded(true);
        track.setUploadedBy(owner);
        tracks.save(track);
        var audio = Files.write(Files.createDirectories(storage.resolve("music")).resolve(track.getAudioUrl()),
                new byte[]{3, 4});
        links.save(new PlaylistTracks(playlist, track, LocalDateTime.now()));

        try {
            new TransactionTemplate(transactions).executeWithoutResult(transaction -> {
                assertThat(playlistService.deletePlayList(playlist.getId(), owner, List.of(track.getId())).getStatusCode())
                        .isEqualTo(HttpStatus.OK);
                assertThat(tracks.existsById(track.getId())).isFalse();
                assertThat(cover).exists();
                assertThat(audio).exists();
                transaction.setRollbackOnly();
            });

            assertThat(playlists.existsById(playlist.getId())).isTrue();
            assertThat(tracks.existsById(track.getId())).isTrue();
            assertThat(links.findAllByPlaylistId(playlist.getId())).hasSize(1);
            assertThat(jdbc.queryForObject("select count(*) from deleted_track_files where filename in (?, ?)",
                    Long.class, playlist.getCoverUrl(), track.getAudioUrl())).isZero();
            assertThat(cover).hasBinaryContent(new byte[]{1, 2});
            assertThat(audio).hasBinaryContent(new byte[]{3, 4});
        } finally {
            Files.deleteIfExists(cover);
            Files.deleteIfExists(audio);
        }
    }

    @Test
    void deletingOnePlaylistPreservesCoverSharedWithAnotherPlaylist() throws Exception {
        var owner = newOwner();
        var first = playlist(null, "First cover", false, owner);
        var second = playlist(null, "Second cover", false, owner);
        String filename = "shared-" + UUID.randomUUID() + ".png";
        first.setCoverUrl(filename);
        second.setCoverUrl(filename);
        playlists.save(first);
        playlists.save(second);
        var cover = Files.write(Files.createDirectories(storage.resolve("images")).resolve(filename), new byte[]{1});

        playlistService.deletePlayList(first.getId(), owner, List.of());
        assertThat(cover).hasBinaryContent(new byte[]{1});
        assertThat(jdbc.queryForObject("select count(*) from deleted_track_files where filename = ?",
                Long.class, filename)).isZero();

        playlistService.deletePlayList(second.getId(), owner, List.of());
        assertThat(cover).doesNotExist();
        assertThat(jdbc.queryForObject("select count(*) from deleted_track_files where filename = ? and cleaned_at is not null",
                Long.class, filename)).isEqualTo(1);
    }

    @Test
    void fileCleanupRetriesPersistedJobsAndKeepsCasePreservingFilename() throws Exception {
        var path = Files.createDirectories(storage.resolve("images")).resolve("Retry-Cover.PNG");
        Files.createDirectory(path);
        jdbc.update("""
                insert into deleted_track_files (filename, storage_name, next_attempt_at)
                values ('retry-cover.png', 'Retry-Cover.PNG', '2020-01-01')
                """);

        cleanup.retryPendingFiles();
        assertThat(path).isDirectory();
        var summary = cleanup.summary();
        assertThat(summary.pendingByLastFailure().getOrDefault(Failure.STORAGE_ERROR, 0L)).isGreaterThanOrEqualTo(1);
        assertThat(summary.oldestAgeSeconds()).isNotNegative();
        assertThat(jdbc.queryForObject("select last_failure from deleted_track_files where filename = 'retry-cover.png'",
                String.class)).isEqualTo(Failure.STORAGE_ERROR.name());
        assertThat(jdbc.queryForObject("select cleaned_at from deleted_track_files where filename = 'retry-cover.png'",
                LocalDateTime.class)).isNull();
        assertThat(jdbc.queryForObject("select next_attempt_at from deleted_track_files where filename = 'retry-cover.png'",
                LocalDateTime.class)).isAfter(LocalDateTime.of(2020, 1, 1, 0, 0));

        Files.delete(path);
        Files.write(path, new byte[]{1});
        jdbc.update("update deleted_track_files set next_attempt_at = '2020-01-01' where filename = 'retry-cover.png'");
        cleanup.retryPendingFiles();
        assertThat(path).doesNotExist();
        assertThat(jdbc.queryForObject("select last_failure from deleted_track_files where filename = 'retry-cover.png'",
                String.class)).isNull();
        assertThat(jdbc.queryForObject("select cleaned_at from deleted_track_files where filename = 'retry-cover.png'",
                LocalDateTime.class)).isNotNull();
    }

    @Test
    void playlistDeletionRevalidatesSelectionAndOnlyDeletesSelectedUploads() throws Exception {
        var owner = newOwner();
        var other = newOwner();
        var source = playlist(null, "Source", false, owner);
        source.setCoverUrl("playlist-delete-test.png");
        playlists.save(source);
        var cover = Files.write(Files.createDirectories(storage.resolve("images")).resolve(source.getCoverUrl()), new byte[]{1});
        var shared = playlists.save(playlist(null, "Shared", true, other));
        var hidden = playlists.save(playlist(null, "Hidden", false, other));
        var selected = track(null, "Selected upload");
        selected.setUserUploaded(true);
        selected.setUploadedBy(owner);
        tracks.save(selected);
        var kept = track(null, "Kept upload");
        kept.setUserUploaded(true);
        kept.setUploadedBy(owner);
        tracks.save(kept);
        var unrelated = tracks.save(track(null, "Catalog track"));
        links.save(new PlaylistTracks(source, selected, LocalDateTime.now()));
        links.save(new PlaylistTracks(source, kept, LocalDateTime.now()));
        links.save(new PlaylistTracks(shared, selected, LocalDateTime.now()));
        links.save(new PlaylistTracks(hidden, selected, LocalDateTime.now()));

        assertThatThrownBy(() -> playlistService.deletionPreview(source.getId(), other))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class).hasMessageContaining("404");
        var preview = playlistService.deletionPreview(source.getId(), owner);
        assertThat(preview.uploads()).hasSize(2);
        assertThat(preview.uploads()).filteredOn(upload -> upload.trackId().equals(selected.getId()))
                .singleElement().satisfies(upload -> {
                    assertThat(upload.otherPlaylists()).singleElement().satisfies(usage ->
                            assertThat(usage.id()).isEqualTo(shared.getId()));
                    assertThat(upload.privatePlaylists()).isEqualTo(1);
                });
        assertThatThrownBy(() -> playlistService.deletePlayList(source.getId(), owner,
                List.of(selected.getId(), unrelated.getId())))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class).hasMessageContaining("400");
        assertThat(tracks.existsById(selected.getId())).isTrue();
        assertThat(playlistService.deletePlayList(source.getId(), owner, List.of(selected.getId())).getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(playlists.existsById(source.getId())).isFalse();
        assertThat(cover).doesNotExist();
        assertThat(tracks.existsById(selected.getId())).isFalse();
        assertThat(tracks.existsById(kept.getId())).isTrue();
        assertThat(links.findAllByPlaylistId(shared.getId())).isEmpty();
        assertThat(links.findAllByPlaylistId(hidden.getId())).isEmpty();
    }

    @Test
    void csvExportIncludesOnlyOwnEventsWithinInclusiveUtcDates() throws Exception {
        var listener = newOwner();
        var other = newOwner();
        var title = "=SUM(1,2) \"тест\"";
        var track = tracks.save(track(null, title));
        jdbc.update("""
                insert into listening_history (user_id, track_id, played_at, device) values
                (?, ?, '2024-01-01 00:00:00', 'first'),
                (?, ?, '2024-01-01 23:59:59.999999', 'web,player'),
                (?, ?, '2024-01-02 00:00:00', 'exclude-next-day'),
                (?, ?, '2024-01-01 12:00:00', 'exclude-other-user')
                """, listener.getId(), track.getId(), listener.getId(), track.getId(),
                listener.getId(), track.getId(), other.getId(), track.getId());

        var auth = "Bearer " + jwt.generateToken(userDetails.loadUserByUsername(listener.getEmail()));
        mvc.perform(get("/history/export").param("from", "2024-01-01").param("to", "2024-01-01"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/history/export").param("from", "2024-01-02").param("to", "2024-01-01")
                        .header(HttpHeaders.AUTHORIZATION, auth)).andExpect(status().isBadRequest());
        var download = mvc.perform(get("/history/export").param("from", "2024-01-01").param("to", "2024-01-01")
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(request().asyncStarted()).andReturn();
        mvc.perform(asyncDispatch(download)).andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=listening-history.csv"))
                .andExpect(content().contentType("text/csv;charset=UTF-8"))
                .andExpect(content().string("played_at_utc,track_id,title,device\r\n"
                        + "2024-01-01T23:59:59.999999Z," + track.getId() + ",\"'=SUM(1,2) \"\"тест\"\"\",\"web,player\"\r\n"
                        + "2024-01-01T00:00:00Z," + track.getId() + ",\"'=SUM(1,2) \"\"тест\"\"\",\"first\"\r\n"));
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
