package kz.alken1t.backend.controllers;

import kz.alken1t.backend.security.JWTUtil;
import kz.alken1t.backend.security.UserDetailsServiceImpl;
import kz.alken1t.backend.service.ServiceFile;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ControllerFile.class)
@AutoConfigureMockMvc(addFilters = false)
class ControllerFileWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServiceFile serviceFile;

    @MockitoBean
    private JWTUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void getImageReturnsResourceFromService() throws Exception {
        ByteArrayResource resource = new ByteArrayResource("cover".getBytes());
        when(serviceFile.getImage("cover.jpg")).thenReturn(ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .contentLength(5)
                .body(resource));

        mockMvc.perform(get("/file/image/{filename}", "cover.jpg"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", MediaType.IMAGE_JPEG_VALUE))
                .andExpect(content().bytes("cover".getBytes()));

        verify(serviceFile).getImage("cover.jpg");
    }

    @Test
    void uploadFileDelegatesMultipartFilesToService() throws Exception {
        when(serviceFile.uploadFile(anyList())).thenReturn(ResponseEntity.ok("uploaded"));

        mockMvc.perform(multipart("/file/upload")
                        .file(new MockMultipartFile("files", "cover.jpg", "image/jpeg", "cover".getBytes()))
                        .file(new MockMultipartFile("files", "track.mp3", "audio/mpeg", "track".getBytes())))
                .andExpect(status().isOk())
                .andExpect(content().string("uploaded"));

        verify(serviceFile).uploadFile(anyList());
    }

}
