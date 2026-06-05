package kz.alken1t.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class ServiceIdenticonTest {

    @TempDir
    private Path imageDir;

    @Test
    void createUserIdenticonCreatesDeterministicPngFile() throws Exception {
        ServiceIdenticon serviceIdenticon = new ServiceIdenticon();
        ReflectionTestUtils.setField(serviceIdenticon, "img", imageDir.toString());

        String firstFilename = serviceIdenticon.createUserIdenticon("alex", "alex@mail.ru");
        String secondFilename = serviceIdenticon.createUserIdenticon("alex", "alex@mail.ru");

        assertThat(firstFilename).isEqualTo(secondFilename);
        assertThat(firstFilename).startsWith("identicon-").endsWith(".png");

        Path avatar = imageDir.resolve(firstFilename);
        assertThat(Files.exists(avatar)).isTrue();

        BufferedImage image = ImageIO.read(avatar.toFile());
        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(240);
        assertThat(image.getHeight()).isEqualTo(240);
    }
}
