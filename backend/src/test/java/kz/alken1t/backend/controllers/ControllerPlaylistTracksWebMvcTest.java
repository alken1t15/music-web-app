package kz.alken1t.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import kz.alken1t.backend.dto.PlayListTrackAddMusicDTO;
import kz.alken1t.backend.dto.PlaylistTracksAddDT0;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.security.JWTUtil;
import kz.alken1t.backend.security.UserDetailsServiceImpl;
import kz.alken1t.backend.service.ServiceFile;
import kz.alken1t.backend.service.ServicePlaylistTracks;
import kz.alken1t.backend.service.ServiceUser;
import org.apache.commons.math3.util.Pair;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static kz.alken1t.backend.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ControllerPlaylistTracks.class)
@AutoConfigureMockMvc(addFilters = false)
class ControllerPlaylistTracksWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ServicePlaylistTracks servicePlaylistTracks;

    @MockitoBean
    private ServiceFile serviceFile;

    @MockitoBean
    private ServiceUser serviceUser;

    @MockitoBean
    private JWTUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void addExistingTrackToPlaylistDelegatesToService() throws Exception {
        User user = user(1L, "owner@mail.ru", "owner");
        PlayListTrackAddMusicDTO dto = new PlayListTrackAddMusicDTO(10L, 20L);
        when(serviceUser.getUserFromAuthentication()).thenReturn(user);
        doReturn(ResponseEntity.ok("added"))
                .when(servicePlaylistTracks)
                .addNewTrackInPlayList(any(PlayListTrackAddMusicDTO.class), eq(user));

        mockMvc.perform(post("/playlist/tracks/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("added"));

        var captor = forClass(PlayListTrackAddMusicDTO.class);
        verify(servicePlaylistTracks).addNewTrackInPlayList(captor.capture(), eq(user));
        assertThat(captor.getValue().getIdPlayList()).isEqualTo(10L);
        assertThat(captor.getValue().getMusicId()).isEqualTo(20L);
    }

    @Test
    void addExistingTrackToPlaylistValidatesBody() throws Exception {
        PlayListTrackAddMusicDTO dto = new PlayListTrackAddMusicDTO(-1L, null);

        mockMvc.perform(post("/playlist/tracks/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations").isArray());
    }

    @Test
    void addCustomTrackUploadsAudioOptionalImageAndDelegatesToService() throws Exception {
        User user = user(1L, "owner@mail.ru", "owner");
        when(serviceFile.uploadFile(isA(org.springframework.web.multipart.MultipartFile.class)))
                .thenReturn(new Pair<>(true, "track.mp3"), new Pair<>(true, "cover.jpg"));
        when(serviceUser.getUserFromAuthentication()).thenReturn(user);
        doReturn(ResponseEntity.ok().build())
                .when(servicePlaylistTracks)
                .addNewTrack(any(PlaylistTracksAddDT0.class), eq("track.mp3"), eq("cover.jpg"), eq(user));

        mockMvc.perform(multipart("/playlist/tracks/custom/add")
                        .file(new MockMultipartFile("audio", "track.mp3", "audio/mpeg", "track".getBytes()))
                        .file(new MockMultipartFile("image", "cover.jpg", "image/jpeg", "cover".getBytes()))
                        .param("id", "10")
                        .param("title", "My Track"))
                .andExpect(status().isOk());

        verify(servicePlaylistTracks).addNewTrack(any(PlaylistTracksAddDT0.class), eq("track.mp3"), eq("cover.jpg"), eq(user));
        verify(serviceFile, never()).deleteFile(any());
    }

    @Test
    void addCustomTrackRemovesAudioWhenCoverUploadFails() throws Exception {
        when(serviceFile.uploadFile(isA(org.springframework.web.multipart.MultipartFile.class)))
                .thenReturn(new Pair<>(true, "track.mp3"), new Pair<>(false, ""));

        mockMvc.perform(multipart("/playlist/tracks/custom/add")
                        .file(new MockMultipartFile("audio", "track.mp3", "audio/mpeg", new byte[]{1}))
                        .file(new MockMultipartFile("image", "cover.jpg", "image/jpeg", new byte[]{1}))
                        .param("id", "10")
                        .param("title", "My Track"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.violations[0].fieldName").value("image"));

        verify(serviceFile).deleteFile("track.mp3");
    }

    @Test
    void addCustomTrackRemovesBothFilesWhenPlaylistIsMissing() throws Exception {
        User user = user(1L, "owner@mail.ru", "owner");
        when(serviceUser.getUserFromAuthentication()).thenReturn(user);
        when(serviceFile.uploadFile(isA(org.springframework.web.multipart.MultipartFile.class)))
                .thenReturn(new Pair<>(true, "track.mp3"), new Pair<>(true, "cover.jpg"));
        doReturn(ResponseEntity.notFound().build()).when(servicePlaylistTracks)
                .addNewTrack(any(PlaylistTracksAddDT0.class), eq("track.mp3"), eq("cover.jpg"), eq(user));

        mockMvc.perform(multipart("/playlist/tracks/custom/add")
                        .file(new MockMultipartFile("audio", "track.mp3", "audio/mpeg", new byte[]{1}))
                        .file(new MockMultipartFile("image", "cover.jpg", "image/jpeg", new byte[]{1}))
                        .param("id", "10")
                        .param("title", "My Track"))
                .andExpect(status().isNotFound());

        verify(serviceFile).deleteFile("track.mp3");
        verify(serviceFile).deleteFile("cover.jpg");
    }

    @Test
    void addCustomTrackReturnsConflictWhenAudioUploadFails() throws Exception {
        when(serviceFile.uploadFile(isA(org.springframework.web.multipart.MultipartFile.class))).thenReturn(new Pair<>(false, ""));

        mockMvc.perform(multipart("/playlist/tracks/custom/add")
                        .file(new MockMultipartFile("audio", "track.mp3", "audio/mpeg", "track".getBytes()))
                        .param("id", "10")
                        .param("title", "My Track"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.violations[0].fieldName").value("audio"));
    }
}
