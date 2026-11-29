package kz.alken1t.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import kz.alken1t.backend.dto.UserAuthDTO;
import kz.alken1t.backend.dto.UserRegisterDTO;
import kz.alken1t.backend.entity.PlaylistTracks;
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
import java.util.Map;

import static kz.alken1t.backend.TestFixtures.album;
import static kz.alken1t.backend.TestFixtures.playlist;
import static kz.alken1t.backend.TestFixtures.track;
import static kz.alken1t.backend.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
        var favorites = playlists.findByTitleAndUser("Favorite", account);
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
    void playlistLifecycleKeepsExistingCoverOnEditAndRemovesItOnDelete() throws Exception {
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
        entityManager.flush();
        entityManager.clear();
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
        assertThat(coverPath).doesNotExist();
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

    private UserRegisterDTO registration(String username, String email) {
        return new UserRegisterDTO(username, "test-password", email, LocalDate.of(2000, 1, 1), "Kazakhstan");
    }

    private String authorizationFor(User user) {
        return "Bearer " + jwt.generateToken(userDetails.loadUserByUsername(user.getEmail()));
    }

    private MockHttpServletRequestBuilder jsonPost(String path, Object body) throws Exception {
        return post(path).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsBytes(body));
    }
}
