package kz.alken1t.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ServiceFile {
    @Value("${file.path.img}")
    private String img;
    @Value("${file.path.music}")
    private String music;

    public Path getFile(String filename) {
        int dotIndex = filename.lastIndexOf(".");
        if (dotIndex == -1) {
            throw new IllegalArgumentException("Файл без расширения: " + filename);
        }

        String extension = filename.substring(dotIndex + 1).toLowerCase();
        Path path;

        switch (extension) {
            case "mp3":
                path = Paths.get(music, filename);
                break;
            case "png":
                path = Paths.get(img, filename);
                break;
            default:
                throw new IllegalArgumentException("Недопустимый тип файла: " + extension);
        }

        if (!Files.exists(path)) {
            throw new IllegalArgumentException("Файл не найден: " + path);
        }

        return path;
    }
}