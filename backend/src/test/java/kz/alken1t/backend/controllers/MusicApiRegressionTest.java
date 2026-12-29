package kz.alken1t.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import kz.alken1t.backend.dto.UserAuthDTO;
import kz.alken1t.backend.dto.UserRegisterDTO;
import kz.alken1t.backend.entity.Artists;
import kz.alken1t.backend.entity.PlaylistTracks;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.SavedPlaylists;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryAlbum;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryPlaylistTracks;
import kz.alken1t.backend.repository.RepositorySavedPlaylists;
import kz.alken1t.backend.repository.RepositoryTracks;
import kz.alken1t.backend.repository.RepositoryUser;
import kz.alken1t.backend.security.JWTUtil;
import kz.alken1t.backend.security.UserDetailsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static kz.alken1t.backend.TestFixtures.album;
import static kz.alken1t.backend.TestFixtures.playlist;
import static kz.alken1t.backend.TestFixtures.track;
import static kz.alken1t.backend.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:music_api_regression;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE")
@AutoConfigureMockMvc
@Transactional
class MusicApiRegressionTest {
    @TempDir
    static Path storage;

    @DynamicPropertySource
    static void mediaProperties(DynamicPropertyRegistry properties) {
        properties.add("file.path.music", () -> storage.resolve("music").toString());
        properties.add("file.path.img", () -> storage.resolve("images").toString());
    }

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private RepositoryUser users;
    @Autowired
    private RepositoryPlaylist playlists;
    @Autowired
    private RepositoryTracks tracks;
    @Autowired
    private RepositoryPlaylistTracks playlistTracks;
    @Autowired
    private RepositorySavedPlaylists savedItems;
    @Autowired
    private RepositoryAlbum albums;
    @Autowired
    private kz.alken1t.backend.repository.RepositoryArtist artists;
    @Autowired
    private PasswordEncoder passwords;
    @Autowired
    private JWTUtil jwt;
    @Autowired
    private UserDetailsServiceImpl userDetails;

    @Test
    void registerAndSignInCreatesPrivateFavoritesAndServesAvatar() throws Exception {
        var registration = registration("regression-user", "registration@example.com");
        mvc.perform(jsonPost("/register", registration)).andExpect(status().isOk());

        User account = users.findByEmail(registration.getEmail()).orElseThrow();
        assertThat(passwords.matches(registration.getPassword(), account.getPassword())).isTrue();
        var favorites = playlists.findByTitleAndUser("Понравившиеся", account);
        assertThat(favorites).isNotNull();
        assertThat(favorites.getIsPublic()).isFalse();
        assertThat(storage.resolve("images").resolve(account.getImage())).isRegularFile();

        String token = mvc.perform(jsonPost("/authenticate",
                        new UserAuthDTO(registration.getEmail(), registration.getPassword())))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        mvc.perform(get("/file/get/{filename}", account.getImage())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @ParameterizedTest
    @CsvSource({"different-user, owner@example.com, email", "existing-user, different@example.com, username"})
    void duplicateRegistrationReportsConflictingField(String username, String email, String field) throws Exception {
        users.save(user(null, "owner@example.com", "existing-user"));
        long userCount = users.count();
        long playlistCount = playlists.count();

        mvc.perform(jsonPost("/register", registration(username, email)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.violations[0].fieldName").value(field));

        assertThat(users.count()).isEqualTo(userCount);
        assertThat(playlists.count()).isEqualTo(playlistCount);
    }

    @Test
    void playlistLifecycleKeepsCoverUntilDeletionCommits() throws Exception {
        User owner = users.save(user(null, "playlist@example.com", "playlist-owner"));
        String authorization = authorizationFor(owner);
        byte[] cover = {1, 2, 3};
        mvc.perform(multipart("/playlist/create")
                        .file(new MockMultipartFile("image", "cover.jpg", "image/jpeg", cover))
                        .param("title", "Before edit").param("isPublic", "false")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk());

        var created = playlists.findByTitleAndUser("Before edit", owner);
        assertThat(created).isNotNull();
        String coverName = created.getCoverUrl();
        Path coverPath = storage.resolve("images").resolve(coverName);
        assertThat(coverPath).hasBinaryContent(cover);

        // Reload through JPA on the next request even though this test shares one transaction.
        flushAndClear();
        mvc.perform(multipart(HttpMethod.PUT, "/playlist/edit")
                        .param("id", created.getId().toString()).param("title", "After edit").param("isPublic", "true")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk());
        mvc.perform(get("/playlist/{id}", created.getId()).header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("After edit"))
                .andExpect(jsonPath("$.coverUrl").value(coverName));
        assertThat(coverPath).hasBinaryContent(cover);
        assertThat(playlists.findById(created.getId()).orElseThrow().getIsPublic()).isTrue();

        mvc.perform(delete("/playlist/delete/{id}", created.getId()).header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk());
        assertThat(coverPath).hasBinaryContent(cover);
        mvc.perform(get("/playlist/{id}", created.getId()).header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @CsvSource({"true, false, 200", "false, true, 200", "false, false, 409"})
    void titleSearchRespectsPlaylistVisibility(boolean publicPlaylist, boolean requesterOwnsPlaylist,
                                               int expectedStatus) throws Exception {
        User owner = users.save(user(null, "owner@example.com", "search-owner"));
        User requester = requesterOwnsPlaylist ? owner : users.save(user(null, "guest@example.com", "search-guest"));
        var playlist = playlists.save(playlist(null, "Search", publicPlaylist, owner));
        var matchingTrack = tracks.save(track(null, "Midnight Train"));
        var otherTrack = tracks.save(track(null, "Morning Walk"));
        playlistTracks.save(new PlaylistTracks(playlist, matchingTrack, LocalDateTime.now()));
        playlistTracks.save(new PlaylistTracks(playlist, otherTrack, LocalDateTime.now()));

        var result = mvc.perform(jsonPost("/playlist/find", Map.of("id", playlist.getId(), "title", "nIgHt"))
                        .header(HttpHeaders.AUTHORIZATION, authorizationFor(requester)))
                .andExpect(status().is(expectedStatus));
        if (expectedStatus == 200) {
            result.andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].title").value("Midnight Train"));
        }
    }

    @Test
    void streamTicketSupportsByteRangesAndChecksAccessAgainAfterRevocation() throws Exception {
        var owner = users.save(user(null, "stream-owner@example.com", "stream-owner"));
        var listener = users.save(user(null, "stream-listener@example.com", "stream-listener"));
        var playlist = playlists.save(playlist(null, "Stream sharing", true, owner));
        var upload = track(null, "Stream ticket track");
        upload.setUploadedBy(owner);
        upload.setUserUploaded(true);
        upload.setAudioUrl("stream-ticket-test.mp3");
        tracks.save(upload);
        playlistTracks.save(new PlaylistTracks(playlist, upload, LocalDateTime.now()));
        var file = Files.write(Files.createDirectories(storage.resolve("music")).resolve(upload.getAudioUrl()),
                new byte[]{10, 20, 30, 40, 50});

        try {
            String auth = authorizationFor(listener);
            String ticketPath = "/tracks/" + upload.getId() + "/stream-ticket";
            String streamPath = "/file/stream/" + upload.getId();
            mvc.perform(get(ticketPath)).andExpect(status().isUnauthorized());
            mvc.perform(get(streamPath)).andExpect(status().isUnauthorized());
            var response = mvc.perform(get(ticketPath).header(HttpHeaders.AUTHORIZATION, auth))
                    .andExpect(status().isOk()).andReturn();
            String ticket = json.readTree(response.getResponse().getContentAsByteArray()).path("token").asText();

            mvc.perform(get(streamPath).param("ticket", ticket).header(HttpHeaders.RANGE, "bytes=1-3"))
                    .andExpect(status().isPartialContent())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                            .string(HttpHeaders.CONTENT_RANGE, "bytes 1-3/5"))
                    .andExpect(content().bytes(new byte[]{20, 30, 40}));
            mvc.perform(get("/file/stream/{id}", upload.getId() + 1).param("ticket", ticket))
                    .andExpect(status().isUnauthorized());
            mvc.perform(get(streamPath).param("ticket", "not-a-ticket"))
                    .andExpect(status().isUnauthorized());
            mvc.perform(get(streamPath).param("ticket", ticket).header(HttpHeaders.RANGE, "bytes=9-12"))
                    .andExpect(status().isRequestedRangeNotSatisfiable());

            playlist.setIsPublic(false);
            playlists.saveAndFlush(playlist);
            mvc.perform(get(ticketPath).header(HttpHeaders.AUTHORIZATION, auth)).andExpect(status().isNotFound());
            mvc.perform(get(streamPath).param("ticket", ticket).header(HttpHeaders.RANGE, "bytes=0-1"))
                    .andExpect(status().isNotFound());
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void myUploadsIncludesOrphanedTracksWithPaginationAndOwnerIsolation() throws Exception {
        var owner = users.save(user(null, "uploads-owner@example.com", "uploads-owner"));
        var other = users.save(user(null, "uploads-other@example.com", "uploads-other"));
        var first = track(null, "Personal First");
        first.setUserUploaded(true);
        first.setUploadedBy(owner);
        tracks.save(first);
        var second = track(null, "Personal Second");
        second.setUserUploaded(true);
        second.setUploadedBy(owner);
        tracks.save(second);
        var hidden = track(null, "Personal Other");
        hidden.setUserUploaded(true);
        hidden.setUploadedBy(other);
        tracks.save(hidden);

        String auth = authorizationFor(owner);
        mvc.perform(get("/tracks/uploads").param("size", "1").header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].id").value(second.getId()))
                .andExpect(jsonPath("$.hasNext").value(true));
        mvc.perform(get("/tracks/uploads").param("q", "fIrSt").header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id").value(first.getId()));
        mvc.perform(get("/tracks/uploads").param("page", "1").param("size", "1").header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].id").value(first.getId()))
                .andExpect(jsonPath("$.hasNext").value(false));
        mvc.perform(get("/tracks/{id}", first.getId()).header(HttpHeaders.AUTHORIZATION, authorizationFor(other)))
                .andExpect(status().isNotFound());
    }

    @Test
    void onlyUploadOwnerCanRenameTrackAndChangeItsCover() throws Exception {
        var owner = users.save(user(null, "edit-track-owner@example.com", "edit-track-owner"));
        var other = users.save(user(null, "edit-track-other@example.com", "edit-track-other"));
        var track = track(null, "Original title");
        track.setUserUploaded(true);
        track.setUploadedBy(owner);
        tracks.save(track);
        var catalog = tracks.save(track(null, "Catalog title"));
        String route = "/tracks/uploads/" + track.getId();
        String auth = authorizationFor(owner);
        String oldCover = track.getCoverUrl();

        mvc.perform(multipart(HttpMethod.PATCH, route).param("title", "Blocked"))
                .andExpect(status().isUnauthorized());
        mvc.perform(multipart(HttpMethod.PATCH, route).param("title", "Blocked")
                        .header(HttpHeaders.AUTHORIZATION, authorizationFor(other)))
                .andExpect(status().isNotFound());
        mvc.perform(multipart(HttpMethod.PATCH, "/tracks/uploads/" + catalog.getId()).param("title", "Blocked")
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isNotFound());

        mvc.perform(multipart(HttpMethod.PATCH, route).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart(HttpMethod.PATCH, route).param("title", "    ")
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart(HttpMethod.PATCH, route).param("title", "x".repeat(256))
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart(HttpMethod.PATCH, route)
                        .file(new MockMultipartFile("cover", "not-cover.mp3", "audio/mpeg", new byte[]{1}))
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isConflict());
        assertThat(tracks.findById(track.getId()).orElseThrow().getTitle()).isEqualTo("Original title");

        mvc.perform(multipart(HttpMethod.PATCH, route).param("title", " Corrected title ")
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(track.getId()))
                .andExpect(jsonPath("$.title").value("Corrected title"))
                .andExpect(jsonPath("$.coverUrl").value(oldCover));
        mvc.perform(multipart(HttpMethod.PATCH, route)
                        .file(new MockMultipartFile("cover", "updated.PNG", "image/png", new byte[]{2, 3}))
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(track.getId()))
                .andExpect(jsonPath("$.title").value("Corrected title"));

        var updated = tracks.findById(track.getId()).orElseThrow();
        assertThat(updated.getCoverUrl()).isNotEqualTo(oldCover);
        mvc.perform(get("/file/image/" + updated.getCoverUrl()).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(content().bytes(new byte[]{2, 3}));
        mvc.perform(get("/file/image/" + updated.getCoverUrl())
                        .header(HttpHeaders.AUTHORIZATION, authorizationFor(other)))
                .andExpect(status().isNotFound());
    }

    @Test
    void uploadFindsLegacyTrackByBytesAndDoesNotExposeItToAnotherUser() throws Exception {
        var owner = users.save(user(null, "dedupe-owner@example.com", "dedupe-owner"));
        var other = users.save(user(null, "dedupe-other@example.com", "dedupe-other"));
        var target = playlists.save(playlist(null, "Upload target", false, owner));
        var otherTarget = playlists.save(playlist(null, "Other target", false, other));
        byte[] bytes;
        try (var input = getClass().getResourceAsStream("/files/get_lucky.mp3")) {
            bytes = input.readAllBytes();
        }
        var legacy = track(null, "Old upload");
        legacy.setAudioUrl("legacy-audio.mp3");
        legacy.setUserUploaded(true);
        legacy.setUploadedBy(owner);
        tracks.save(legacy);
        var dir = Files.createDirectories(storage.resolve("music"));
        var legacyFile = Files.write(dir.resolve(legacy.getAudioUrl()), bytes);
        String upload = "/playlist/tracks/custom/add";
        String ownerAuth = authorizationFor(owner);
        String otherAuth = authorizationFor(other);
        try {
            mvc.perform(multipart(upload)
                            .file(new MockMultipartFile("audio", "changed-name.MP3", "audio/mpeg", bytes))
                            .header(HttpHeaders.AUTHORIZATION, ownerAuth)
                            .param("id", target.getId().toString()).param("title", "Changed title"))
                    .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DUPLICATE_TRACK"))
                    .andExpect(jsonPath("$.trackId").value(legacy.getId()))
                    .andExpect(jsonPath("$.alreadyInPlaylist").value(false));
            assertThat(tracks.findById(legacy.getId()).orElseThrow().getAudioSha256()).hasSize(64);
            assertThat(playlistTracks.findAllByPlaylistId(target.getId())).isEmpty();

            mvc.perform(multipart(upload)
                            .file(new MockMultipartFile("audio", "changed-name.mp3", "audio/mpeg", bytes))
                            .header(HttpHeaders.AUTHORIZATION, otherAuth)
                            .param("id", target.getId().toString()).param("title", "Wrong playlist"))
                    .andExpect(status().isNotFound());
            mvc.perform(multipart(upload)
                            .file(new MockMultipartFile("audio", "changed-name.mp3", "audio/mpeg", bytes))
                            .header(HttpHeaders.AUTHORIZATION, otherAuth)
                            .param("id", otherTarget.getId().toString()).param("title", "Independent upload"))
                    .andExpect(status().isOk());
            assertThat(playlistTracks.findAllByPlaylistId(otherTarget.getId())).singleElement()
                    .satisfies(link -> assertThat(link.getTrack().getId()).isNotEqualTo(legacy.getId()));

            byte[] differentBytes = java.util.Arrays.copyOf(bytes, bytes.length + 1);
            mvc.perform(multipart(upload)
                            .file(new MockMultipartFile("audio", "changed-name.mp3", "audio/mpeg", differentBytes))
                            .header(HttpHeaders.AUTHORIZATION, otherAuth)
                            .param("id", otherTarget.getId().toString()).param("title", "Different content"))
                    .andExpect(status().isOk());
            assertThat(playlistTracks.findAllByPlaylistId(otherTarget.getId())).hasSize(2);
        } finally {
            Files.deleteIfExists(legacyFile);
        }
    }

    @Test
    void playbackRejectsStaleUpdatesAndDoesNotExposeAnotherUsersProgress() throws Exception {
        var owner = users.save(user(null, "playback-owner@example.com", "playback-owner"));
        var other = users.save(user(null, "playback-other@example.com", "playback-other"));
        var track = tracks.save(track(null, "Resume track"));
        String auth = authorizationFor(owner);
        String path = "/playback/progress";

        mvc.perform(get(path)).andExpect(status().isUnauthorized());
        mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.revision").value(0))
                .andExpect(jsonPath("$.position").isEmpty());
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).header(HttpHeaders.AUTHORIZATION, auth)
                        .content(json.writeValueAsBytes(Map.of("trackId", track.getId(), "positionMs", 1500, "expectedRevision", 0))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.revision").value(1));
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).header(HttpHeaders.AUTHORIZATION, auth)
                        .content(json.writeValueAsBytes(Map.of("trackId", track.getId(), "positionMs", 500, "expectedRevision", 0))))
                .andExpect(status().isConflict());
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).header(HttpHeaders.AUTHORIZATION, auth)
                        .content(json.writeValueAsBytes(Map.of("trackId", track.getId(), "positionMs", 180001, "expectedRevision", 1))))
                .andExpect(status().isBadRequest());
        mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.revision").value(1))
                .andExpect(jsonPath("$.position.track.id").value(track.getId()))
                .andExpect(jsonPath("$.position.positionMs").value(1500));
        mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, authorizationFor(other)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.revision").value(0))
                .andExpect(jsonPath("$.position").isEmpty());
    }

    @Test
    void bulkPlaylistAddReportsEveryInputInOrderAndHidesPrivateTracks() throws Exception {
        var owner = users.save(user(null, "bulk-owner@example.com", "bulk-owner"));
        var other = users.save(user(null, "bulk-other@example.com", "bulk-other"));
        var playlist = playlists.save(playlist(null, "Bulk target", false, owner));
        var existing = addTrackLink(playlist, "Existing", 3).getTrack();
        var newTrack = tracks.save(track(null, "New bulk track"));
        var secondTrack = tracks.save(track(null, "Second bulk track"));
        var hidden = track(null, "Hidden bulk track");
        hidden.setUserUploaded(true);
        hidden.setUploadedBy(other);
        tracks.save(hidden);
        flushAndClear();
        String path = "/playlist/tracks/" + playlist.getId() + "/bulk";
        var payload = Map.of("trackIds", List.of(newTrack.getId(), existing.getId(), hidden.getId(),
                newTrack.getId(), secondTrack.getId(), Long.MAX_VALUE));

        mvc.perform(jsonPost(path, payload).header(HttpHeaders.AUTHORIZATION, authorizationFor(other)))
                .andExpect(status().isNotFound());
        mvc.perform(jsonPost(path, payload).header(HttpHeaders.AUTHORIZATION, authorizationFor(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[*].status").value(
                        contains("ADDED", "DUPLICATE", "UNAVAILABLE", "DUPLICATE", "ADDED", "UNAVAILABLE")))
                .andExpect(jsonPath("$.results[0].position").value(2))
                .andExpect(jsonPath("$.results[4].position").value(3));
        assertThat(playlistTracks.findAllByPlaylistId(playlist.getId()).stream().sorted(PlaylistTracks.BY_POSITION)
                .map(link -> link.getTrack().getId()).toList())
                .containsExactly(existing.getId(), newTrack.getId(), secondTrack.getId());
    }

    @Test
    void cleanupDiagnosticsRequireAdminRole() throws Exception {
        var listener = users.save(user(null, "diag-user@example.com", "diag-user"));
        var admin = user(null, "diag-admin@example.com", "diag-admin");
        admin.setRole("admin");
        users.save(admin);
        String path = "/admin/files/cleanup";

        mvc.perform(get(path)).andExpect(status().isUnauthorized());
        mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, authorizationFor(listener)))
                .andExpect(status().isForbidden());
        mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, authorizationFor(admin)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.pending").value(0))
                .andExpect(jsonPath("$.oldestAgeSeconds").isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"q, '   '", "type, UNKNOWN", "page, -1", "size, 101"})
    void catalogRejectsInvalidSearchParameters(String parameter, String value) throws Exception {
        var user = users.save(user(null, "invalid-search@example.com", "invalid-search"));
        var search = get("/catalog/search").param(parameter, value)
                .header(HttpHeaders.AUTHORIZATION, authorizationFor(user));
        if (!parameter.equals("q")) {
            search.param("q", "track");
        }
        mvc.perform(search).andExpect(status().isBadRequest());
    }

    @Test
    void playlistDeletionRoutesEnforceOwnershipAndValidateBodyBeforeDeleting() throws Exception {
        var owner = users.save(user(null, "delete-owner@example.com", "delete-owner"));
        var visitor = users.save(user(null, "delete-visitor@example.com", "delete-visitor"));
        var playlist = playlists.save(playlist(null, "Delete test", false, owner));
        String path = "/playlist/" + playlist.getId();
        String ownerAuth = authorizationFor(owner);
        String visitorAuth = authorizationFor(visitor);

        mvc.perform(get(path + "/deletion-preview")).andExpect(status().isUnauthorized());
        mvc.perform(get(path + "/deletion-preview").header(HttpHeaders.AUTHORIZATION, visitorAuth))
                .andExpect(status().isNotFound());
        mvc.perform(get(path + "/deletion-preview").header(HttpHeaders.AUTHORIZATION, ownerAuth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.uploads").isEmpty());
        mvc.perform(jsonPost(path + "/delete", Map.of("trackIds", List.of()))
                        .header(HttpHeaders.AUTHORIZATION, visitorAuth))
                .andExpect(status().isNotFound());
        mvc.perform(jsonPost(path + "/delete", Map.of()).header(HttpHeaders.AUTHORIZATION, ownerAuth))
                .andExpect(status().isBadRequest());
        mvc.perform(jsonPost(path + "/delete", Map.of("trackIds", List.of(-1)))
                        .header(HttpHeaders.AUTHORIZATION, ownerAuth))
                .andExpect(status().isBadRequest());
        assertThat(playlists.existsById(playlist.getId())).isTrue();
        mvc.perform(jsonPost(path + "/delete", Map.of("trackIds", List.of()))
                        .header(HttpHeaders.AUTHORIZATION, ownerAuth))
                .andExpect(status().isOk());
        assertThat(playlists.existsById(playlist.getId())).isFalse();
    }

    @Test
    void catalogSearchIsPaginatedAndHidesPrivateUploads() throws Exception {
        var owner = users.save(user(null, "catalog-owner@example.com", "catalog-owner"));
        var other = users.save(user(null, "catalog-other@example.com", "catalog-other"));
        tracks.save(track(null, "Catalog 100%"));
        var privateTrack = track(null, "Catalog private");
        privateTrack.setUserUploaded(true);
        privateTrack.setUploadedBy(owner);
        tracks.save(privateTrack);
        albums.save(album(null, "Catalog album"));
        var artist = new Artists();
        artist.setUsername("Catalog artist");
        artists.save(artist);
        String ownerAuth = authorizationFor(owner);
        String otherAuth = authorizationFor(other);

        mvc.perform(get("/catalog/search").param("q", "catalog")).andExpect(status().isUnauthorized());
        mvc.perform(get("/catalog/search").param("q", "CATALOG").param("size", "1")
                        .header(HttpHeaders.AUTHORIZATION, ownerAuth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].name").value("Catalog 100%"))
                .andExpect(jsonPath("$.hasNext").value(true));
        mvc.perform(get("/catalog/search").param("q", "catalog").param("page", "1").param("size", "1")
                        .header(HttpHeaders.AUTHORIZATION, ownerAuth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].name").value("Catalog private"));
        mvc.perform(get("/catalog/search").param("q", "catalog")
                        .header(HttpHeaders.AUTHORIZATION, otherAuth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Catalog 100%"));
        mvc.perform(get("/catalog/search").param("q", "%").header(HttpHeaders.AUTHORIZATION, ownerAuth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1));
        for (var entry : Map.of("ALBUM", "Catalog album", "ARTIST", "Catalog artist").entrySet()) {
            mvc.perform(get("/catalog/search").param("q", "catalog").param("type", entry.getKey())
                            .header(HttpHeaders.AUTHORIZATION, otherAuth))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].name").value(entry.getValue()));
        }
    }

    @Test
    void privateUploadChecksAllFileRoutesBeforeServingFullOrPartialContent() throws Exception {
        var owner = users.save(user(null, "audio-owner@example.com", "audio-owner"));
        var other = users.save(user(null, "audio-other@example.com", "audio-other"));
        var playlist = playlists.save(playlist(null, "Private files", false, owner));
        var track = track(null, "Private upload");
        track.setUserUploaded(true);
        track.setUploadedBy(owner);
        track.setAudioUrl("private-upload.mp3");
        track.setCoverUrl("private-upload.png");
        tracks.save(track);
        playlistTracks.save(new PlaylistTracks(playlist, track, LocalDateTime.now()));
        Files.write(Files.createDirectories(storage.resolve("music")).resolve(track.getAudioUrl()), new byte[]{1, 2, 3, 4});
        Files.write(Files.createDirectories(storage.resolve("images")).resolve(track.getCoverUrl()), new byte[]{5, 6});

        String ownerAuth = authorizationFor(owner);
        String otherAuth = authorizationFor(other);
        for (String prefix : List.of("/file/audio/", "/file/get/")) {
            mvc.perform(get(prefix + track.getAudioUrl()).header(HttpHeaders.RANGE, "bytes=1-2"))
                    .andExpect(status().isUnauthorized());
            mvc.perform(get(prefix + track.getAudioUrl()).header(HttpHeaders.AUTHORIZATION, otherAuth)
                            .header(HttpHeaders.RANGE, "bytes=1-2"))
                    .andExpect(status().isNotFound());
            mvc.perform(get(prefix + "PRIVATE-UPLOAD.MP3").header(HttpHeaders.AUTHORIZATION, otherAuth))
                    .andExpect(status().isNotFound());
            mvc.perform(get(prefix + track.getAudioUrl()).header(HttpHeaders.AUTHORIZATION, ownerAuth)
                            .header(HttpHeaders.RANGE, "bytes=1-2"))
                    .andExpect(status().isPartialContent())
                    .andExpect(content().bytes(new byte[]{2, 3}));
        }
        for (String prefix : List.of("/file/image/", "/file/get/")) {
            mvc.perform(get(prefix + track.getCoverUrl())).andExpect(status().isUnauthorized());
            mvc.perform(get(prefix + track.getCoverUrl()).header(HttpHeaders.AUTHORIZATION, otherAuth))
                    .andExpect(status().isNotFound());
            mvc.perform(get(prefix + track.getCoverUrl()).header(HttpHeaders.AUTHORIZATION, ownerAuth))
                    .andExpect(status().isOk()).andExpect(content().bytes(new byte[]{5, 6}));
        }

        playlist.setIsPublic(true);
        playlists.saveAndFlush(playlist);
        mvc.perform(get("/file/audio/" + track.getAudioUrl()).header(HttpHeaders.AUTHORIZATION, otherAuth))
                .andExpect(status().isOk()).andExpect(content().bytes(new byte[]{1, 2, 3, 4}));
    }

    @Test
    void likesArePrivateIdempotentAndPaginated() throws Exception {
        var listener = users.save(user(null, "likes-owner@example.com", "likes-owner"));
        var other = users.save(user(null, "likes-other@example.com", "likes-other"));
        var first = tracks.save(track(null, "First liked"));
        var second = tracks.save(track(null, "Second liked"));
        String auth = authorizationFor(listener);

        mvc.perform(get("/tracks/likes")).andExpect(status().isUnauthorized());
        for (Long id : List.of(first.getId(), first.getId(), second.getId())) {
            mvc.perform(put("/tracks/{id}/like", id).header(HttpHeaders.AUTHORIZATION, auth))
                    .andExpect(status().isNoContent());
        }
        mvc.perform(get("/tracks/{id}/like", first.getId()).header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.liked").value(true));
        mvc.perform(get("/tracks/{id}/like", first.getId()).header(HttpHeaders.AUTHORIZATION, authorizationFor(other)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.liked").value(false));
        mvc.perform(get("/tracks/likes").param("size", "1").header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].track.id").value(second.getId()))
                .andExpect(jsonPath("$.hasNext").value(true));
        mvc.perform(get("/tracks/likes").param("page", "1").param("size", "1").header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].track.id").value(first.getId()))
                .andExpect(jsonPath("$.hasNext").value(false));
        mvc.perform(get("/tracks/likes").header(HttpHeaders.AUTHORIZATION, authorizationFor(other)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items").isEmpty());
        for (int attempt = 0; attempt < 2; attempt++) {
            mvc.perform(delete("/tracks/{id}/like", first.getId()).header(HttpHeaders.AUTHORIZATION, auth))
                    .andExpect(status().isNoContent());
        }
        mvc.perform(get("/tracks/likes").header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void privatePlaylistDetailsSearchAndCollectionRespectVisibility() throws Exception {
        var owner = users.save(user(null, "privacy-owner@example.com", "privacy-owner"));
        var other = users.save(user(null, "privacy-other@example.com", "privacy-other"));
        var playlist = playlists.save(playlist(null, "Private", false, owner));
        var link = addTrackLink(playlist, "Private track", 1);
        link.getTrack().setUploadedBy(owner);
        link.getTrack().setUserUploaded(true);
        flushAndClear();
        String ownerAuth = authorizationFor(owner);
        String otherAuth = authorizationFor(other);
        var query = Map.of("id", playlist.getId(), "title", "Private");

        mvc.perform(get("/playlist/{id}", playlist.getId())).andExpect(status().isUnauthorized());
        mvc.perform(jsonPost("/playlist/find", query)).andExpect(status().isUnauthorized());
        mvc.perform(get("/playlist/{id}", playlist.getId()).header(HttpHeaders.AUTHORIZATION, ownerAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canManage").value(true))
                .andExpect(jsonPath("$.infoTracks[0].canEditTrack").value(true));
        mvc.perform(jsonPost("/playlist/find", query).header(HttpHeaders.AUTHORIZATION, ownerAuth))
                .andExpect(status().isOk());
        mvc.perform(get("/playlist/{id}", playlist.getId()).header(HttpHeaders.AUTHORIZATION, otherAuth))
                .andExpect(status().isNotFound());
        mvc.perform(jsonPost("/playlist/find", query).header(HttpHeaders.AUTHORIZATION, otherAuth))
                .andExpect(status().isConflict());
        var save = Map.of("idPlaylist", playlist.getId());
        mvc.perform(jsonPost("/collection/playlist/add", save)).andExpect(status().isUnauthorized());
        mvc.perform(jsonPost("/collection/playlist/add", save).header(HttpHeaders.AUTHORIZATION, otherAuth))
                .andExpect(status().isNotFound());
    }

    @Test
    void anotherUserCannotEditOrDeletePlaylistOrItsCover() throws Exception {
        User owner = users.save(user(null, "owner@example.com", "private-owner"));
        User requester = users.save(user(null, "guest@example.com", "private-guest"));
        var playlist = playlists.save(playlist(null, "Original", false, owner));
        Path imageDir = Files.createDirectories(storage.resolve("images"));
        Path coverPath = Files.writeString(imageDir.resolve(playlist.getCoverUrl()), "original cover");
        String authorization = authorizationFor(requester);

        mvc.perform(multipart(HttpMethod.PUT, "/playlist/edit")
                        .param("id", playlist.getId().toString()).param("title", "New title").param("isPublic", "true")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/playlist/delete/{id}", playlist.getId()).header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isNotFound());

        var unchanged = playlists.findById(playlist.getId()).orElseThrow();
        assertThat(unchanged.getTitle()).isEqualTo("Original");
        assertThat(unchanged.getIsPublic()).isFalse();
        assertThat(coverPath).hasContent("original cover");
    }

    @Test
    void reorderPersistsPositionsAndNewTracksAppendToTheEnd() throws Exception {
        User owner = users.save(user(null, "owner@example.com", "reorder-owner"));
        var playlist = playlists.save(playlist(null, "Reorder", false, owner));
        var first = addTrackLink(playlist, "First", 3);
        var legacy = addTrackLink(playlist, "Legacy", null);
        var second = addTrackLink(playlist, "Second", 3);
        var newTrack = tracks.save(track(null, "New track"));
        String authorization = authorizationFor(owner);
        flushAndClear();

        mvc.perform(get("/playlist/{id}", playlist.getId()).header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.infoTracks[0].playlistTrackId").value(first.getId()))
                .andExpect(jsonPath("$.infoTracks[1].playlistTrackId").value(second.getId()))
                .andExpect(jsonPath("$.infoTracks[2].playlistTrackId").value(legacy.getId()));

        mvc.perform(reorder(playlist.getId(), List.of(legacy.getId(), second.getId(), first.getId()), authorization))
                .andExpect(status().isNoContent());
        mvc.perform(jsonPost("/playlist/tracks/add", Map.of("idPlayList", playlist.getId(), "musicId", newTrack.getId()))
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk());
        flushAndClear();

        mvc.perform(get("/playlist/{id}", playlist.getId()).header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.infoTracks[*].track.title")
                        .value(contains("Legacy", "Second", "First", "New track")))
                .andExpect(jsonPath("$.infoTracks[*].trackOrder").value(contains(1, 2, 3, 4)));
    }

    @Test
    void removalCompactsPositionsAndLeavesSharedTrackAndOtherPlaylistIntact() throws Exception {
        User owner = users.save(user(null, "owner@example.com", "remove-owner"));
        var playlist = playlists.save(playlist(null, "Remove", false, owner));
        var other = playlists.save(playlist(null, "Other", false, owner));
        var removed = addTrackLink(playlist, "Shared", 1);
        var remaining = addTrackLink(playlist, "Remaining", 2);
        var shared = playlistTracks.save(new PlaylistTracks(other, removed.getTrack(), LocalDateTime.now()));
        String authorization = authorizationFor(owner);

        mvc.perform(removeLink(playlist.getId(), shared.getId(), authorization)).andExpect(status().isNotFound());
        mvc.perform(removeLink(playlist.getId(), removed.getId(), authorization)).andExpect(status().isNoContent());
        mvc.perform(removeLink(playlist.getId(), removed.getId(), authorization)).andExpect(status().isNotFound());
        flushAndClear();

        assertThat(playlistTracks.findAllByPlaylistId(playlist.getId())).singleElement().satisfies(link -> {
            assertThat(link.getId()).isEqualTo(remaining.getId());
            assertThat(link.getTrackOrder()).isEqualTo(1);
        });
        assertThat(playlistTracks.existsById(shared.getId())).isTrue();
        assertThat(tracks.existsById(removed.getTrack().getId())).isTrue();
    }

    @Test
    void anotherUserCannotRemoveOrReorderTracksInPublicPlaylist() throws Exception {
        User owner = users.save(user(null, "owner@example.com", "tracks-owner"));
        User visitor = users.save(user(null, "visitor@example.com", "tracks-visitor"));
        var playlist = playlists.save(playlist(null, "Public", true, owner));
        var first = addTrackLink(playlist, "First", 1);
        var second = addTrackLink(playlist, "Second", 2);
        String authorization = authorizationFor(visitor);

        mvc.perform(removeLink(playlist.getId(), first.getId(), authorization)).andExpect(status().isNotFound());
        mvc.perform(reorder(playlist.getId(), List.of(second.getId(), first.getId()), authorization))
                .andExpect(status().isNotFound());
        flushAndClear();
        assertThat(playlistTracks.findById(first.getId()).orElseThrow().getTrackOrder()).isEqualTo(1);
        assertThat(playlistTracks.findById(second.getId()).orElseThrow().getTrackOrder()).isEqualTo(2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"duplicate", "missing", "foreign", "negative"})
    void invalidReorderLeavesPlaylistUnchanged(String invalidOrder) throws Exception {
        User owner = users.save(user(null, "owner@example.com", "invalid-order-owner"));
        var playlist = playlists.save(playlist(null, "Original", false, owner));
        var unrelated = playlists.save(playlist(null, "Unrelated", false, owner));
        var first = addTrackLink(playlist, "First", 1);
        var second = addTrackLink(playlist, "Second", 2);
        var foreign = addTrackLink(unrelated, "Foreign", 1);
        List<Long> invalidIds = switch (invalidOrder) {
            case "duplicate" -> List.of(second.getId(), second.getId());
            case "missing" -> List.of(second.getId());
            case "foreign" -> List.of(second.getId(), foreign.getId());
            case "negative" -> List.of(second.getId(), -1L);
            default -> throw new IllegalArgumentException(invalidOrder);
        };

        mvc.perform(reorder(playlist.getId(), invalidIds, authorizationFor(owner))).andExpect(status().isBadRequest());
        flushAndClear();
        assertThat(playlistTracks.findById(first.getId()).orElseThrow().getTrackOrder()).isEqualTo(1);
        assertThat(playlistTracks.findById(second.getId()).orElseThrow().getTrackOrder()).isEqualTo(2);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void savingCollectionItemTwiceCreatesJustOneRecord(boolean saveAlbum) throws Exception {
        User listener = users.save(user(null, "listener@example.com", "listener"));
        User owner = users.save(user(null, "owner@example.com", "collection-owner"));
        String route = saveAlbum ? "/collection/album/add" : "/collection/playlist/add";
        String field = saveAlbum ? "idAlbum" : "idPlaylist";
        Long id = saveAlbum ? albums.save(album(null, "Album")).getId()
                : playlists.save(playlist(null, "Public mix", true, owner)).getId();
        String authorization = authorizationFor(listener);
        long count = savedItems.count();

        mvc.perform(jsonPost(route, Map.of(field, id)).header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk());
        mvc.perform(jsonPost(route, Map.of(field, id)).header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isConflict());
        assertThat(savedItems.count()).isEqualTo(count + 1);

        User anotherListener = users.save(user(null, "other@example.com", "other-listener"));
        mvc.perform(jsonPost(route, Map.of(field, id))
                        .header(HttpHeaders.AUTHORIZATION, authorizationFor(anotherListener)))
                .andExpect(status().isOk());
        assertThat(savedItems.count()).isEqualTo(count + 2);
    }

    @ParameterizedTest
    @CsvSource({"/collection/album/add, idAlbum", "/collection/playlist/add, idPlaylist"})
    void collectionRejectsMissingAndNegativeIds(String route, String field) throws Exception {
        User listener = users.save(user(null, "listener@example.com", "listener"));
        String authorization = authorizationFor(listener);

        mvc.perform(jsonPost(route, Map.of()).header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].fieldName").value(field));
        mvc.perform(jsonPost(route, Map.of(field, -1)).header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].fieldName").value(field));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void collectionRemovalIsIdempotentAndScopedToTheCurrentListener(boolean removeAlbum) throws Exception {
        User listener = users.save(user(null, "listener@example.com", "removal-listener"));
        User other = users.save(user(null, "other@example.com", "removal-other"));
        String route;
        Long id;
        if (removeAlbum) {
            route = "/collection/album/{id}";
            var album = albums.save(album(null, "Saved album"));
            id = album.getId();
            savedItems.save(new SavedPlaylists(LocalDateTime.now(), listener, album));
            savedItems.save(new SavedPlaylists(LocalDateTime.now(), listener, album));
            savedItems.save(new SavedPlaylists(LocalDateTime.now(), other, album));
        } else {
            route = "/collection/playlist/{id}";
            var playlist = playlists.save(playlist(null, "Saved playlist", true, other));
            id = playlist.getId();
            savedItems.save(new SavedPlaylists(LocalDateTime.now(), listener, playlist));
            savedItems.save(new SavedPlaylists(LocalDateTime.now(), listener, playlist));
            savedItems.save(new SavedPlaylists(LocalDateTime.now(), other, playlist));
        }
        String authorization = authorizationFor(listener);
        long count = savedItems.count();

        mvc.perform(delete(route, id)).andExpect(status().isUnauthorized());
        mvc.perform(delete(route, id).header(HttpHeaders.AUTHORIZATION, authorization)).andExpect(status().isNoContent());
        mvc.perform(delete(route, id).header(HttpHeaders.AUTHORIZATION, authorization)).andExpect(status().isNoContent());
        mvc.perform(delete(route, 0).header(HttpHeaders.AUTHORIZATION, authorization)).andExpect(status().isBadRequest());
        flushAndClear();

        assertThat(savedItems.count()).isEqualTo(count - 2);
        if (removeAlbum) {
            assertThat(albums.existsById(id)).isTrue();
            assertThat(savedItems.findAllByUserIdAndAlbumNotNull(other.getId())).hasSize(1);
            assertThat(savedItems.findAllByUserIdAndAlbumNotNull(listener.getId())).isEmpty();
        } else {
            assertThat(playlists.existsById(id)).isTrue();
            assertThat(savedItems.findAllByUserIdAndPlaylistNotNull(other.getId())).hasSize(1);
            assertThat(savedItems.findAllByUserIdAndPlaylistNotNull(listener.getId())).isEmpty();
        }
    }

    @Test
    void historyPagesOnlyCurrentUsersEventsAndKeepsRepeatedPlays() throws Exception {
        User listener = users.save(user(null, "listener@example.com", "history-listener"));
        User other = users.save(user(null, "other@example.com", "history-other"));
        var first = tracks.save(track(null, "First listen"));
        var second = tracks.save(track(null, "Second listen"));
        String authorization = authorizationFor(listener);
        String otherAuthorization = authorizationFor(other);

        mvc.perform(jsonPost("/history", Map.of("trackId", first.getId(), "device", "web"))
                        .header(HttpHeaders.AUTHORIZATION, authorization)).andExpect(status().isNoContent());
        mvc.perform(jsonPost("/history", Map.of("trackId", second.getId()))
                        .header(HttpHeaders.AUTHORIZATION, authorization)).andExpect(status().isNoContent());
        mvc.perform(jsonPost("/history", Map.of("trackId", first.getId(), "device", "mobile"))
                        .header(HttpHeaders.AUTHORIZATION, authorization)).andExpect(status().isNoContent());
        mvc.perform(jsonPost("/history", Map.of("trackId", second.getId(), "device", "other"))
                        .header(HttpHeaders.AUTHORIZATION, otherAuthorization)).andExpect(status().isNoContent());
        flushAndClear();

        mvc.perform(get("/history").param("size", "2").header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].track.title").value(contains("First listen", "Second listen")))
                .andExpect(jsonPath("$.items[0].device").value("mobile"))
                .andExpect(jsonPath("$.items[0].playedAt").isString())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.hasNext").value(true));
        mvc.perform(get("/history").param("page", "1").param("size", "2")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].device").value("web"))
                .andExpect(jsonPath("$.hasNext").value(false));
        mvc.perform(get("/history").header(HttpHeaders.AUTHORIZATION, otherAuthorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].device").value("other"));
    }

    @Test
    void historyValidatesAuthenticationTrackAndPageParameters() throws Exception {
        User listener = users.save(user(null, "listener@example.com", "history-validation"));
        var track = tracks.save(track(null, "Track"));
        String authorization = authorizationFor(listener);

        mvc.perform(get("/history")).andExpect(status().isUnauthorized());
        mvc.perform(jsonPost("/history", Map.of("trackId", track.getId()))).andExpect(status().isUnauthorized());
        mvc.perform(jsonPost("/history", Map.of("trackId", Long.MAX_VALUE))
                        .header(HttpHeaders.AUTHORIZATION, authorization)).andExpect(status().isNotFound());
        mvc.perform(jsonPost("/history", Map.of("trackId", track.getId(), "device", "a".repeat(101)))
                        .header(HttpHeaders.AUTHORIZATION, authorization)).andExpect(status().isBadRequest());
        mvc.perform(jsonPost("/history", Map.of("trackId", 0))
                        .header(HttpHeaders.AUTHORIZATION, authorization)).andExpect(status().isBadRequest());
        mvc.perform(get("/history").param("page", "-1").header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/history").param("size", "101").header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/history").header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void openApiIncludesPlaylistCollectionAndHistoryOperations() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/playlist/tracks/{playlistId}/{playlistTrackId}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/playlist/tracks/{playlistId}/order'].put.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/collection/album/{albumId}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/collection/playlist/{playlistId}'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/history'].post.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/history'].get.security[0].JWT").isArray());
    }

    private UserRegisterDTO registration(String username, String email) {
        return new UserRegisterDTO(username, "test-password", email, LocalDate.of(2000, 1, 1), "Kazakhstan");
    }

    private PlaylistTracks addTrackLink(Playlists playlist, String title, Integer position) {
        var link = new PlaylistTracks(playlist, tracks.save(track(null, title)), LocalDateTime.now());
        link.setTrackOrder(position);
        return playlistTracks.save(link);
    }

    private MockHttpServletRequestBuilder reorder(Long playlistId, List<Long> ids, String authorization) throws Exception {
        return put("/playlist/tracks/{playlistId}/order", playlistId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsBytes(Map.of("playlistTrackIds", ids)))
                .header(HttpHeaders.AUTHORIZATION, authorization);
    }

    private MockHttpServletRequestBuilder removeLink(Long playlistId, Long linkId, String authorization) {
        return delete("/playlist/tracks/{playlistId}/{playlistTrackId}", playlistId, linkId)
                .header(HttpHeaders.AUTHORIZATION, authorization);
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private String authorizationFor(User user) {
        return "Bearer " + jwt.generateToken(userDetails.loadUserByUsername(user.getEmail()));
    }

    private MockHttpServletRequestBuilder jsonPost(String path, Object body) throws Exception {
        return post(path).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsBytes(body));
    }
}
