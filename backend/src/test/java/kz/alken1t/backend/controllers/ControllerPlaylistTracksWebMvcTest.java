package kz.alken1t.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import kz.alken1t.backend.dto.PlayListTrackAddMusicDTO;
import kz.alken1t.backend.dto.PlaylistTracksAddDT0;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.security.JWTUtil;
import kz.alken1t.backend.security.UserDetailsServiceImpl;
import kz.alken1t.backend.dto.DuplicateTrackResponse;
import kz.alken1t.backend.exception.ErrorImgFile;
import kz.alken1t.backend.exception.ErrorMusicFile;
import kz.alken1t.backend.service.ServicePlaylistTracks;
import kz.alken1t.backend.service.ServiceUser;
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
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.doReturn;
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
    void addCustomTrackPassesMultipartFieldsAndAuthenticatedUser() throws Exception {
        User user = user(1L, "owner@mail.ru", "owner");
        when(serviceUser.getUserFromAuthentication()).thenReturn(user);
        doReturn(ResponseEntity.ok().build())
                .when(servicePlaylistTracks).addNewTrack(any(PlaylistTracksAddDT0.class), eq(user));

        mockMvc.perform(multipart("/playlist/tracks/custom/add")
                        .file(new MockMultipartFile("audio", "track.mp3", "audio/mpeg", new byte[]{1}))
                        .file(new MockMultipartFile("image", "cover.jpg", "image/jpeg", new byte[]{2}))
                        .param("id", "10").param("title", "My Track"))
                .andExpect(status().isOk());

        var upload = forClass(PlaylistTracksAddDT0.class);
        verify(servicePlaylistTracks).addNewTrack(upload.capture(), eq(user));
        assertThat(upload.getValue().getId()).isEqualTo(10L);
        assertThat(upload.getValue().getAudio().getOriginalFilename()).isEqualTo("track.mp3");
        assertThat(upload.getValue().getImage().getOriginalFilename()).isEqualTo("cover.jpg");
    }

    @Test
    void addCustomTrackReturnsExistingTrackForDuplicate() throws Exception {
        User user = user(1L, "owner@mail.ru", "owner");
        when(serviceUser.getUserFromAuthentication()).thenReturn(user);
        doReturn(ResponseEntity.status(409).body(new DuplicateTrackResponse("DUPLICATE_TRACK", 42L, false)))
                .when(servicePlaylistTracks).addNewTrack(any(PlaylistTracksAddDT0.class), eq(user));
        mockMvc.perform(multipart("/playlist/tracks/custom/add")
                        .file(new MockMultipartFile("audio", "track.mp3", "audio/mpeg", new byte[]{1}))
                        .param("id", "10").param("title", "My Track"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_TRACK"))
                .andExpect(jsonPath("$.trackId").value(42))
                .andExpect(jsonPath("$.alreadyInPlaylist").value(false));
    }

    @Test
    void addCustomTrackPreservesTheUploadValidationErrors() throws Exception {
        User user = user(1L, "owner@mail.ru", "owner");
        when(serviceUser.getUserFromAuthentication()).thenReturn(user);
        when(servicePlaylistTracks.addNewTrack(any(PlaylistTracksAddDT0.class), eq(user)))
                .thenThrow(new ErrorImgFile("Invalid cover"), new ErrorMusicFile("Invalid audio"));

        mockMvc.perform(multipart("/playlist/tracks/custom/add")
                        .file(new MockMultipartFile("audio", "track.mp3", "audio/mpeg", new byte[]{1}))
                        .param("id", "10").param("title", "My Track"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.violations[0].fieldName").value("image"));
        mockMvc.perform(multipart("/playlist/tracks/custom/add")
                        .file(new MockMultipartFile("audio", "track.mp3", "audio/mpeg", new byte[]{1}))
                        .param("id", "10").param("title", "My Track"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.violations[0].fieldName").value("audio"));
    }
}
