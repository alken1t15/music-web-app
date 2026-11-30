package kz.alken1t.backend.controllers;

import kz.alken1t.backend.security.JWTUtil;
import kz.alken1t.backend.security.UserDetailsServiceImpl;
import kz.alken1t.backend.service.ServiceFile;
import kz.alken1t.backend.service.ServiceTrackMedia;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.anyList;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ControllerFile.class)
@AutoConfigureMockMvc(addFilters = false)
class ControllerFileWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServiceFile serviceFile;

    @MockitoBean
    private ServiceTrackMedia trackMedia;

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
    void mediaRoutesServeFullAudioRangesAndLegacyImages(@TempDir Path storage) throws Exception {
        byte[] audio = new byte[1024 * 1024 + 10];
        audio[2] = 42;
        Files.write(storage.resolve("track.mp3"), audio);
        Files.writeString(storage.resolve("cover.jpg"), "cover");
        MockMvc mediaMvc = mediaMvc(storage);

        mediaMvc.perform(get("/file/get/track.mp3"))
                .andExpect(status().isOk())
                .andExpect(header().longValue(HttpHeaders.CONTENT_LENGTH, audio.length))
                .andExpect(content().bytes(audio));

        mediaMvc.perform(get("/file/audio/track.mp3").header(HttpHeaders.RANGE, "bytes=2-4"))
                .andExpect(status().isPartialContent())
                .andExpect(header().string(HttpHeaders.CONTENT_RANGE, "bytes 2-4/" + audio.length))
                .andExpect(content().bytes(new byte[]{42, 0, 0}));

        mediaMvc.perform(get("/file/audio/track.mp3").header(HttpHeaders.RANGE, "bytes=0-1,4-5"))
                .andExpect(status().isPartialContent())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, startsWith("multipart/byteranges")));

        mediaMvc.perform(get("/file/get/track.mp3").header(HttpHeaders.RANGE, "bytes=1049999-"))
                .andExpect(status().isRequestedRangeNotSatisfiable())
                .andExpect(header().string(HttpHeaders.CONTENT_RANGE, "bytes */" + audio.length));

        mediaMvc.perform(get("/file/get/cover.jpg"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(content().string("cover"));
    }

    @ParameterizedTest
    @CsvSource({
            "bytes=0-0, bytes 0-0/10, 0",
            "bytes=7-, bytes 7-9/10, 789",
            "bytes=-3, bytes 7-9/10, 789",
            "bytes=8-100, bytes 8-9/10, 89",
            "bytes=-20, bytes 0-9/10, 0123456789"
    })
    void legacyAudioReturnsExactBytesForValidRanges(String range, String contentRange, String body,
                                                    @TempDir Path storage) throws Exception {
        Files.writeString(storage.resolve("track.MP3"), "0123456789");

        mediaMvc(storage).perform(get("/file/get/track.MP3").header(HttpHeaders.RANGE, range))
                .andExpect(status().isPartialContent())
                .andExpect(header().string(HttpHeaders.ACCEPT_RANGES, "bytes"))
                .andExpect(header().string(HttpHeaders.CONTENT_RANGE, contentRange))
                .andExpect(header().longValue(HttpHeaders.CONTENT_LENGTH, body.length()))
                .andExpect(content().string(body));
    }

    @ParameterizedTest
    @ValueSource(strings = {"bytes=10-", "bytes=7-2", "bytes=abc-def", "items=0-2", "bytes="})
    void audioRejectsUnsatisfiableAndMalformedRanges(String range, @TempDir Path storage) throws Exception {
        Files.writeString(storage.resolve("track.mp3"), "0123456789");

        mediaMvc(storage).perform(get("/file/audio/track.mp3").header(HttpHeaders.RANGE, range))
                .andExpect(status().isRequestedRangeNotSatisfiable())
                .andExpect(header().string(HttpHeaders.CONTENT_RANGE, "bytes */10"))
                .andExpect(content().string(""));
    }

    @Test
    void emptyAudioHasZeroLengthAndCannotServeAByteRange(@TempDir Path storage) throws Exception {
        Files.createFile(storage.resolve("empty.mp3"));
        MockMvc mediaMvc = mediaMvc(storage);

        mediaMvc.perform(get("/file/audio/empty.mp3"))
                .andExpect(status().isOk())
                .andExpect(header().longValue(HttpHeaders.CONTENT_LENGTH, 0))
                .andExpect(content().string(""));

        mediaMvc.perform(get("/file/audio/empty.mp3").header(HttpHeaders.RANGE, "bytes=0-0"))
                .andExpect(status().isRequestedRangeNotSatisfiable())
                .andExpect(header().string(HttpHeaders.CONTENT_RANGE, "bytes */0"))
                .andExpect(content().string(""));
    }

    @ParameterizedTest
    @ValueSource(strings = {"missing.mp3", "missing.jpg", "unsupported.txt"})
    void legacyRouteReturnsStructuredFileErrors(String filename, @TempDir Path storage) throws Exception {
        mediaMvc(storage).perform(get("/file/get/{filename}", filename))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].fieldName").value("file"));
    }

    private MockMvc mediaMvc(Path storage) {
        ServiceFile files = new ServiceFile();
        files.setMusic(storage.toString());
        files.setImg(storage.toString());
        return standaloneSetup(new ControllerFile(files, org.mockito.Mockito.mock(ServiceTrackMedia.class)))
                .setControllerAdvice(new ErrorHandlingControllerAdvice())
                .build();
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
