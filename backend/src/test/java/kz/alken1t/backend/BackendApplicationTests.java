package kz.alken1t.backend;

import kz.alken1t.backend.controllers.ControllerPlaylistTracks;
import kz.alken1t.backend.dto.PlaylistTracksAddDT0;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryPlaylistTracks;
import kz.alken1t.backend.repository.RepositoryTracks;
import kz.alken1t.backend.repository.RepositoryUser;
import kz.alken1t.backend.security.JWTFilter;
import kz.alken1t.backend.security.JWTUtil;
import kz.alken1t.backend.security.UserDetailsServiceImpl;
import kz.alken1t.backend.service.ServiceAuth;
import kz.alken1t.backend.service.ServiceFile;
import kz.alken1t.backend.service.ServicePlaylist;
import kz.alken1t.backend.service.ServicePlaylistTracks;
import kz.alken1t.backend.service.ServiceUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static kz.alken1t.backend.TestFixtures.playlist;
import static kz.alken1t.backend.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BackendApplicationTests {

    @TempDir
    static Path storage;

    @DynamicPropertySource
    static void storageProperties(DynamicPropertyRegistry properties) {
        properties.add("file.path.music", () -> storage.resolve("music").toString());
        properties.add("file.path.img", () -> storage.resolve("images").toString());
    }

    @MockitoSpyBean
    private RepositoryPlaylistTracks playlistTracks;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void applicationContextStartsWithCoreBeans() {
        assertThat(applicationContext).isNotNull();
        assertThat(applicationContext.getBean(ServiceAuth.class)).isNotNull();
        assertThat(applicationContext.getBean(ServicePlaylist.class)).isNotNull();
        assertThat(applicationContext.getBean(ServiceFile.class)).isNotNull();
        assertThat(applicationContext.getBean(RepositoryUser.class)).isNotNull();
        assertThat(applicationContext.getBean(RepositoryPlaylist.class)).isNotNull();
        assertThat(applicationContext.getBean(RepositoryTracks.class)).isNotNull();
    }

    @Test
    void securityInfrastructureStarts() {
        assertThat(applicationContext.getBean(SecurityFilterChain.class)).isNotNull();
        assertThat(applicationContext.getBean(JWTFilter.class)).isNotNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/file/get/track.mp3", "/file/audio/track.mp3", "/file/image/cover.jpg"})
    void mediaRequiresAuthentication(String path) throws Exception {
        mockMvc.perform(get(path)).andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedUserUploadsTrackWithoutCoverAndCanReadItsAudio() throws Exception {
        var users = applicationContext.getBean(RepositoryUser.class);
        var playlists = applicationContext.getBean(RepositoryPlaylist.class);
        var tracks = applicationContext.getBean(RepositoryTracks.class);
        var owner = users.save(user(null, "upload@example.com", "upload-test"));
        var playlist = playlists.save(playlist(null, "Uploads", false, owner));
        String authorization = authorizationFor(owner.getEmail());

        byte[] audio;
        try (InputStream input = getClass().getResourceAsStream("/files/get_lucky.mp3")) {
            audio = input.readAllBytes();
        }
        var upload = new MockMultipartFile("audio", "track.mp3", "audio/mpeg", audio);

        mockMvc.perform(multipart("/playlist/tracks/custom/add")
                        .file(upload)
                        .param("id", playlist.getId().toString())
                        .param("title", "Uploaded without cover")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk());

        var links = playlistTracks.findByPlaylistIdAndTrackTittle(playlist.getId(), "Uploaded without cover");
        assertThat(links).hasSize(1);
        var link = links.getFirst();
        var track = link.getTrack();
        Path audioPath = storage.resolve("music").resolve(track.getAudioUrl());
        try {
            assertThat(track.getCoverUrl()).isEqualTo("default.png");
            assertThat(track.getDurationSec()).isPositive();
            assertThat(audioPath).isRegularFile();
            mockMvc.perform(get("/file/get/{filename}", track.getAudioUrl())
                            .header(HttpHeaders.AUTHORIZATION, authorization)
                            .header(HttpHeaders.RANGE, "bytes=0-1"))
                    .andExpect(status().isPartialContent())
                    .andExpect(header().string(HttpHeaders.CONTENT_RANGE, "bytes 0-1/" + audio.length))
                    .andExpect(content().bytes(new byte[]{audio[0], audio[1]}));
        } finally {
            playlistTracks.deleteById(link.getId());
            tracks.deleteById(track.getId());
            playlists.deleteById(playlist.getId());
            users.deleteById(owner.getId());
            Files.deleteIfExists(audioPath);
        }
    }

    @Test
    void authenticatedUserCannotUploadToAnotherUsersPlaylist() throws Exception {
        var users = applicationContext.getBean(RepositoryUser.class);
        var playlists = applicationContext.getBean(RepositoryPlaylist.class);
        var tracks = applicationContext.getBean(RepositoryTracks.class);
        var owner = users.save(user(null, "owner@example.com", "private-owner"));
        var otherUser = users.save(user(null, "other@example.com", "other-user"));
        var playlist = playlists.save(playlist(null, "Private", false, owner));
        long trackCount = tracks.count();

        try {
            mockMvc.perform(multipart("/playlist/tracks/custom/add")
                            .file(new MockMultipartFile("audio", "track.mp3", "audio/mpeg", new byte[]{1}))
                            .file(new MockMultipartFile("image", "cover.jpg", "image/jpeg", new byte[]{1}))
                            .param("id", playlist.getId().toString())
                            .param("title", "Unauthorized upload")
                            .header(HttpHeaders.AUTHORIZATION, authorizationFor(otherUser.getEmail())))
                    .andExpect(status().isNotFound());

            assertThat(tracks.count()).isEqualTo(trackCount);
            assertThat(playlistTracks.findByPlaylistIdAndTrackTittle(playlist.getId(), "Unauthorized upload"))
                    .isEmpty();
            assertThat(storage.resolve("music")).isEmptyDirectory();
            assertThat(storage.resolve("images")).isEmptyDirectory();
        } finally {
            playlists.deleteById(playlist.getId());
            users.deleteById(otherUser.getId());
            users.deleteById(owner.getId());
        }
    }

    private String authorizationFor(String email) {
        var details = applicationContext.getBean(UserDetailsServiceImpl.class).loadUserByUsername(email);
        return "Bearer " + applicationContext.getBean(JWTUtil.class).generateToken(details);
    }

    @Test
    void customTrackRollsBackDatabaseAndRemovesFilesWhenAddingLinkFails() throws Exception {
        var users = applicationContext.getBean(RepositoryUser.class);
        var playlists = applicationContext.getBean(RepositoryPlaylist.class);
        var tracks = applicationContext.getBean(RepositoryTracks.class);
        var owner = users.save(user(null, "rollback@example.com", "rollback-test"));
        var playlist = playlists.save(playlist(null, "Rollback", false, owner));
        long trackCount = tracks.count();
        var serviceUser = mock(ServiceUser.class);
        when(serviceUser.getUserFromAuthentication()).thenReturn(owner);
        var controller = new ControllerPlaylistTracks(applicationContext.getBean(ServicePlaylistTracks.class),
                applicationContext.getBean(ServiceFile.class), serviceUser);
        doThrow(new DataIntegrityViolationException("Playlist link rejected"))
                .when(playlistTracks).save(any());

        try (InputStream input = getClass().getResourceAsStream("/files/get_lucky.mp3")) {
            var audio = new MockMultipartFile("audio", "track.mp3", "audio/mpeg", input);
            var cover = new MockMultipartFile("image", "cover.jpg", "image/jpeg", new byte[]{1});
            var upload = new PlaylistTracksAddDT0(playlist.getId(), "Rollback track", audio, cover);

            assertThatThrownBy(() -> controller.addCustomTrackPlaylist(upload))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        assertThat(tracks.count()).isEqualTo(trackCount);
        assertThat(storage.resolve("music")).isEmptyDirectory();
        assertThat(storage.resolve("images")).isEmptyDirectory();
    }
}
