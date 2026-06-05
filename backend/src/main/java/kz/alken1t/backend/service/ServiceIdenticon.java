package kz.alken1t.backend.service;

import kz.alken1t.backend.exception.ErrorImgFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class ServiceIdenticon {
    private static final int GRID_SIZE = 5;
    private static final int CELL_SIZE = 48;
    private static final int IMAGE_SIZE = GRID_SIZE * CELL_SIZE;

    @Value("${file.path.img}")
    private String img;

    /**
     * Generates a unique deterministic PNG avatar for a new user.
     * The same username/email pair produces the same geometric pattern and filename.
     */
    public String createUserIdenticon(String username, String email) {
        byte[] hash = sha256(username + ":" + email);
        String filename = "identicon-" + toHex(hash, 0, 12) + ".png";
        Path outputPath = Paths.get(img).toAbsolutePath().normalize().resolve(filename);

        try {
            Files.createDirectories(outputPath.getParent());
            ImageIO.write(buildImage(hash), "png", outputPath.toFile());
            return filename;
        } catch (IOException e) {
            throw new ErrorImgFile("Не удалось создать аватар пользователя");
        }
    }

    private BufferedImage buildImage(byte[] hash) {
        BufferedImage image = new BufferedImage(IMAGE_SIZE, IMAGE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(245, 245, 245));
            graphics.fillRect(0, 0, IMAGE_SIZE, IMAGE_SIZE);

            Color foreground = Color.getHSBColor((hash[0] & 0xFF) / 255f, 0.65f, 0.75f);
            graphics.setColor(foreground);

            int hashIndex = 3;
            for (int y = 0; y < GRID_SIZE; y++) {
                for (int x = 0; x < (GRID_SIZE + 1) / 2; x++) {
                    if ((hash[hashIndex++] & 1) == 1) {
                        fillMirroredCell(graphics, x, y);
                    }
                }
            }
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private void fillMirroredCell(Graphics2D graphics, int x, int y) {
        int leftX = x * CELL_SIZE;
        int rightX = (GRID_SIZE - 1 - x) * CELL_SIZE;
        int cellY = y * CELL_SIZE;

        graphics.fillRect(leftX, cellY, CELL_SIZE, CELL_SIZE);
        graphics.fillRect(rightX, cellY, CELL_SIZE, CELL_SIZE);
    }

    private byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm is not available", e);
        }
    }

    private String toHex(byte[] bytes, int start, int length) {
        StringBuilder builder = new StringBuilder(length * 2);
        for (int i = start; i < start + length; i++) {
            builder.append(String.format("%02x", bytes[i]));
        }
        return builder.toString();
    }
}
