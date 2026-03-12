package kz.alken1t.backend.service;

import org.apache.commons.math3.util.Pair;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@ExtendWith(SpringExtension.class)
public class ServiceFileTest {

    private static ServiceFile serviceFile;

    @BeforeAll
    public static void setUpClass() {
     serviceFile = new ServiceFile();
        serviceFile.setImg("C:\\project_music\\img\\");
    }

    @Test
    public void testUploadFile() throws IOException {
        Path p1 = Path.of("src/test/resources/files/favorite.jpg");

        MultipartFile f1 = new MockMultipartFile(
                "files",
                p1.getFileName().toString(),
                Files.probeContentType(p1),
                Files.readAllBytes(p1)
        );

        Pair<Boolean, String> temp = serviceFile.uploadFile(f1);

        Assertions.assertTrue(temp.getKey());

        serviceFile.deleteFile(temp.getValue());

    }

    @Test
    public void testUploadFileError() {

        MultipartFile f1 = Mockito.mock(MultipartFile.class);

        Pair<Boolean, String> temp = serviceFile.uploadFile(f1);

        Assertions.assertFalse(temp.getKey());

    }

    @Test
    public void testUploadFileDontSupport() throws IOException {
        Path p1 = Path.of("src/test/resources/files/192444.gif");

        MultipartFile f1 = new MockMultipartFile(
                "files",
                p1.getFileName().toString(),
                Files.probeContentType(p1),
                Files.readAllBytes(p1)
        );

        Pair<Boolean, String> temp = serviceFile.uploadFile(f1);

        Assertions.assertFalse(temp.getKey());

    }

    @Test
    public void testUploadFileEditName() throws IOException {
        Path p1 = Path.of("src/test/resources/files/favorite.jpg");

        MultipartFile f1 = new MockMultipartFile(
                "files",
                p1.getFileName().toString(),
                Files.probeContentType(p1),
                Files.readAllBytes(p1)
        );

        Pair<Boolean, String> temp = serviceFile.uploadFile(f1);

        Assertions.assertNotNull("favorite.jpg",temp.getValue());

        serviceFile.deleteFile(temp.getValue());

    }

    @Test
    public void testDeleteFile() throws IOException {
        Path p1 = Path.of("src/test/resources/files/favorite.jpg");

        MultipartFile f1 = new MockMultipartFile(
                "files",
                p1.getFileName().toString(),
                Files.probeContentType(p1),
                Files.readAllBytes(p1)
        );

        Pair<Boolean, String> temp = serviceFile.uploadFile(f1);

        serviceFile.deleteFile(temp.getValue());

        boolean exists = Files.exists(Path.of("C:\\project_music\\img\\"+temp.getValue()));

        Assertions.assertFalse(exists);

    }

}
