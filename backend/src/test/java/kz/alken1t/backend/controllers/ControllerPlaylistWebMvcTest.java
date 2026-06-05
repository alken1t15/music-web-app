package kz.alken1t.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import kz.alken1t.backend.dto.PlayListMusicFindDTO;
import kz.alken1t.backend.dto.PlaylistCreateDTO;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.security.JWTUtil;
import kz.alken1t.backend.security.UserDetailsServiceImpl;
import kz.alken1t.backend.service.ServiceFile;
import kz.alken1t.backend.service.ServicePlaylist;
import kz.alken1t.backend.service.ServiceUser;
import org.apache.commons.math3.util.Pair;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static kz.alken1t.backend.TestFixtures.playlist;
import static kz.alken1t.backend.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ControllerPlaylist.class)
@AutoConfigureMockMvc(addFilters = false)
class ControllerPlaylistWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ServicePlaylist servicePlaylist;

    @MockitoBean
    private ServiceUser serviceUser;

    @MockitoBean
    private ServiceFile serviceFile;

    @MockitoBean
    private JWTUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void getPlaylistReturnsServiceResponse() throws Exception {
        doReturn(ResponseEntity.ok("playlist"))
                .when(servicePlaylist)
                .getPlayListById(10L);

        mockMvc.perform(get("/playlist/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(content().string("playlist"));

        verify(servicePlaylist).getPlayListById(10L);
    }

    @Test
    void createPlaylistUploadsImageAndDelegatesToService() throws Exception {
        User user = user(1L, "owner@mail.ru", "owner");
        when(serviceUser.getUserFromAuthentication()).thenReturn(user);
        when(serviceFile.uploadFile(isA(org.springframework.web.multipart.MultipartFile.class))).thenReturn(new Pair<>(true, "cover-generated.jpg"));
        doReturn(ResponseEntity.ok("Плейлист создан"))
                .when(servicePlaylist)
                .createPlayList(any(PlaylistCreateDTO.class), eq(user), eq("cover-generated.jpg"));

        mockMvc.perform(multipart("/playlist/create")
                        .file(new MockMultipartFile("image", "cover.jpg", "image/jpeg", "cover".getBytes()))
                        .param("title", "Road")
                        .param("isPublic", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string("Плейлист создан"));

        verify(servicePlaylist).createPlayList(any(PlaylistCreateDTO.class), eq(user), eq("cover-generated.jpg"));
    }

    @Test
    void createPlaylistReturnsConflictWhenImageUploadFails() throws Exception {
        when(serviceUser.getUserFromAuthentication()).thenReturn(user(1L, "owner@mail.ru", "owner"));
        when(serviceFile.uploadFile(isA(org.springframework.web.multipart.MultipartFile.class))).thenReturn(new Pair<>(false, ""));

        mockMvc.perform(multipart("/playlist/create")
                        .file(new MockMultipartFile("image", "cover.jpg", "image/jpeg", "cover".getBytes()))
                        .param("title", "Road")
                        .param("isPublic", "true"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.violations[0].fieldName").value("image"));
    }

    @Test
    void deletePlaylistDeletesCoverBeforeDeletingPlaylist() throws Exception {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Road", true, user);
        when(serviceUser.getUserFromAuthentication()).thenReturn(user);
        when(servicePlaylist.findByIdAndUserId(10L, user)).thenReturn(playlist);
        when(serviceFile.deleteFile("cover.jpg")).thenReturn(true);
        doReturn(ResponseEntity.ok("Плейлист был удален"))
                .when(servicePlaylist)
                .deletePlayList(playlist);

        mockMvc.perform(delete("/playlist/delete/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(content().string("Плейлист был удален"));

        verify(serviceFile).deleteFile("cover.jpg");
        verify(servicePlaylist).deletePlayList(playlist);
    }

    @Test
    void deletePlaylistReturnsBadRequestWhenCoverDeleteFails() throws Exception {
        User user = user(1L, "owner@mail.ru", "owner");
        Playlists playlist = playlist(10L, "Road", true, user);
        when(serviceUser.getUserFromAuthentication()).thenReturn(user);
        when(servicePlaylist.findByIdAndUserId(10L, user)).thenReturn(playlist);
        when(serviceFile.deleteFile("cover.jpg")).thenReturn(false);

        mockMvc.perform(delete("/playlist/delete/{id}", 10L))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Не удалось удалить изображение"));
    }

    @Test
    void findMusicInPlaylistDelegatesAuthenticatedUserAndRequestBody() throws Exception {
        User user = user(1L, "owner@mail.ru", "owner");
        PlayListMusicFindDTO dto = new PlayListMusicFindDTO(10L, "Lucky");
        when(serviceUser.getUserFromAuthentication()).thenReturn(user);
        doReturn(ResponseEntity.status(HttpStatus.NOT_FOUND).body("not found"))
                .when(servicePlaylist)
                .findMusicInPlayList(any(PlayListMusicFindDTO.class), eq(user));

        mockMvc.perform(post("/playlist/find")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("not found"));

        var captor = forClass(PlayListMusicFindDTO.class);
        verify(servicePlaylist).findMusicInPlayList(captor.capture(), eq(user));
        assertThat(captor.getValue().getId()).isEqualTo(10L);
        assertThat(captor.getValue().getTitle()).isEqualTo("Lucky");
    }
}
