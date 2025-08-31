package kz.alken1t.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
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
        Path path = switch (extension) {
            case "mp3" -> Paths.get(music, filename);
            case "png", "jpg" -> Paths.get(img, filename);
            default -> throw new IllegalArgumentException("Недопустимый тип файла: " + extension);
        };

        if (!Files.exists(path)) {
            throw new IllegalArgumentException("Файл не найден: " + path);
        }

        return path;
    }

    public ResponseEntity<String> uploadFile(MultipartFile file) {
        try {
            // Получаем имя файла и расширение
            String filename = file.getOriginalFilename();
            if (filename == null || filename.isEmpty()) {
                return ResponseEntity.badRequest().body("Имя файла пустое");
            }

            int dotIndex = filename.lastIndexOf(".");
            if (dotIndex == -1) {
                return ResponseEntity.badRequest().body("Файл без расширения");
            }

            String extension = filename.substring(dotIndex + 1).toLowerCase();
            Path uploadPath;

            // Разделяем файлы по папкам
            switch (extension) {
                case "mp3":
                    uploadPath = Paths.get(music);
                    break;
                case "png":
                case "jpg":
                case "jpeg":
                    uploadPath = Paths.get(img);
                    break;
                default:
                    return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                            .body("Недопустимый тип файла: " + extension);
            }

            // Создаем директорию, если её нет
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Путь сохранения файла
            Path filePath = uploadPath.resolve(filename);

            // Сохраняем файл
            file.transferTo(filePath);

            return ResponseEntity.ok("Файл успешно сохранён: " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Ошибка сохранения файла: " + e.getMessage());
        }
    }
}