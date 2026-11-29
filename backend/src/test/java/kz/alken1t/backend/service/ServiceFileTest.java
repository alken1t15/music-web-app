package kz.alken1t.backend.service;

import kz.alken1t.backend.exception.ErrorFile;
import org.apache.commons.math3.util.Pair;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ServiceFileTest {

    @TempDir
    Path tempDir;

    @Test
    void uploadFileSavesSupportedImageAndReturnsGeneratedName() throws Exception {
        ServiceFile serviceFile = serviceFile();
        MultipartFile image = multipartFile("favorite.jpg", "image/jpeg", "jpg-content");

        Pair<Boolean, String> result = serviceFile.uploadFile(image);

        assertThat(result.getFirst()).isTrue();
        assertThat(result.getSecond())
                .startsWith("favorite")
                .endsWith(".jpg")
                .isNotEqualTo("favorite.jpg");
        assertThat(Files.exists(tempDir.resolve("img").resolve(result.getSecond()))).isTrue();
    }

    @Test
    void uploadFileReturnsFalseForNullEmptyAndUnsupportedFiles() {
        ServiceFile serviceFile = serviceFile();

        assertThat(serviceFile.uploadFile((MultipartFile) null).getFirst()).isFalse();
        assertThat(serviceFile.uploadFile(new MockMultipartFile("file", new byte[0])).getFirst()).isFalse();
        assertThat(serviceFile.uploadFile(multipartFile("without-extension", "application/octet-stream", "content")).getFirst()).isFalse();
        assertThat(serviceFile.uploadFile(multipartFile("animation.gif", "image/gif", "gif-content")).getFirst()).isFalse();
    }

    @Test
    void uploadFilePreservesLastExtensionForNamesWithMultipleDots() {
        ServiceFile serviceFile = serviceFile();

        Pair<Boolean, String> result = serviceFile.uploadFile(multipartFile("my.favorite.cover.jpg", "image/jpeg", "jpg-content"));

        assertThat(result.getFirst()).isTrue();
        assertThat(result.getSecond()).startsWith("my.favorite.cover");
        assertThat(result.getSecond()).endsWith(".jpg");
        assertThat(Files.exists(tempDir.resolve("img").resolve(result.getSecond()))).isTrue();
    }

    @Test
    void failedTransferRemovesPartialUploadAndKeepsExistingFiles() throws Exception {
        ServiceFile serviceFile = serviceFile();
        Path storage = Files.createDirectory(tempDir.resolve("music"));
        Path existing = Files.writeString(storage.resolve("existing.mp3"), "keep me");
        MultipartFile upload = mock(MultipartFile.class);
        when(upload.getOriginalFilename()).thenReturn("track.mp3");
        doAnswer(invocation -> {
            Path destination = invocation.getArgument(0);
            Files.writeString(destination, "partial audio");
            throw new IOException("Transfer interrupted");
        }).when(upload).transferTo(any(Path.class));

        assertThat(serviceFile.uploadFile(upload).getFirst()).isFalse();

        assertThat(existing).hasContent("keep me");
        try (Stream<Path> files = Files.list(storage)) {
            assertThat(files.toList()).containsExactly(existing);
        }
    }

    @Test
    void uploadFileListSeparatesSuccessAndErrors() throws Exception {
        ServiceFile serviceFile = serviceFile();

        ResponseEntity<String> response = serviceFile.uploadFile(List.of(
                multipartFile("track.mp3", "audio/mpeg", "music"),
                multipartFile("bad.gif", "image/gif", "gif")
        ));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Успешно");
        assertThat(response.getBody()).contains("Ошибки");
        try (Stream<Path> files = Files.list(tempDir.resolve("music"))) {
            assertThat(files.count()).isEqualTo(1);
        }
    }

    @Test
    void uploadFileListReturnsBadRequestForNullOrEmptyList() {
        ServiceFile serviceFile = serviceFile();

        ResponseEntity<String> nullResponse = serviceFile.uploadFile((List<MultipartFile>) null);
        ResponseEntity<String> emptyResponse = serviceFile.uploadFile(List.of());

        assertThat(nullResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(nullResponse.getBody()).isEqualTo("Файлы не предоставлены");
        assertThat(emptyResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(emptyResponse.getBody()).isEqualTo("Файлы не предоставлены");
    }

    @Test
    void uploadFileListReturnsServerErrorWhenAllFilesAreInvalid() {
        ServiceFile serviceFile = serviceFile();

        ResponseEntity<String> response = serviceFile.uploadFile(List.of(
                multipartFile("bad.gif", "image/gif", "gif")
        ));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).contains("Недопустимый тип файла");
    }

    @Test
    void uploadFileListHandlesFilenameWithoutExtensionAsError() {
        ServiceFile serviceFile = serviceFile();

        ResponseEntity<String> response = serviceFile.uploadFile(List.of(
                multipartFile("without-extension", "application/octet-stream", "content")
        ));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).contains("Файл без расширения");
    }

    @Test
    void getImageReturnsResourceWithContentLength() throws Exception {
        ServiceFile serviceFile = serviceFile();
        Path imagePath = tempDir.resolve("img").resolve("cover.jpg");
        Files.createDirectories(imagePath.getParent());
        Files.writeString(imagePath, "cover");

        ResponseEntity<Resource> response = serviceFile.getImage("cover.jpg");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().contentLength()).isEqualTo(5);
    }

    @Test
    void streamAudioWithoutRangeReturnsEntireResource() throws Exception {
        ServiceFile serviceFile = serviceFile();
        Path audioPath = tempDir.resolve("music").resolve("track.mp3");
        Files.createDirectories(audioPath.getParent());
        Files.writeString(audioPath, "0123456789");

        ResponseEntity<Resource> response = serviceFile.streamAudio("track.mp3", new HttpHeaders());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getFirst(HttpHeaders.ACCEPT_RANGES)).isEqualTo("bytes");
        assertThat(response.getHeaders().getContentLength()).isEqualTo(10);
        assertThat(response.getBody()).isInstanceOf(Resource.class);
    }

    @Test
    void safePathRejectsWrongExtensionsTraversalAndMissingFiles() {
        ServiceFile serviceFile = serviceFile();

        assertThatThrownBy(() -> serviceFile.getImage("bad.gif")).isInstanceOf(ErrorFile.class);
        assertThatThrownBy(() -> serviceFile.getImage("../cover.jpg")).isInstanceOf(ErrorFile.class);
        assertThatThrownBy(() -> serviceFile.getImage("missing.jpg")).isInstanceOf(ErrorFile.class);
    }

    @Test
    void deleteFileRemovesExistingFileAndReturnsFalseForUnsupportedExtension() throws Exception {
        ServiceFile serviceFile = serviceFile();
        Path imagePath = tempDir.resolve("img").resolve("cover.jpg");
        Files.createDirectories(imagePath.getParent());
        Files.writeString(imagePath, "cover");

        assertThat(serviceFile.deleteFile("cover.jpg")).isTrue();
        assertThat(Files.exists(imagePath)).isFalse();
        assertThat(serviceFile.deleteFile("cover.gif")).isFalse();
    }

    @Test
    void deleteFileReturnsFalseForMissingFileAndFilenameWithoutExtension() {
        ServiceFile serviceFile = serviceFile();

        assertThat(serviceFile.deleteFile("missing.jpg")).isFalse();
        assertThat(serviceFile.deleteFile("missing")).isFalse();
    }

    private ServiceFile serviceFile() {
        ServiceFile serviceFile = new ServiceFile();
        serviceFile.setImg(tempDir.resolve("img").toString());
        serviceFile.setMusic(tempDir.resolve("music").toString());
        return serviceFile;
    }

    private MockMultipartFile multipartFile(String originalName, String contentType, String content) {
        return new MockMultipartFile("files", originalName, contentType, content.getBytes());
    }
}
