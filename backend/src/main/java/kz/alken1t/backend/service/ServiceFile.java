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
import java.util.ArrayList;
import java.util.List;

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

    public ResponseEntity<String> uploadFile(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return ResponseEntity.badRequest().body("Файлы не предоставлены");
        }

        List<String> successMessages = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                if (file.isEmpty()) {
                    errorMessages.add("Файл пустой: " + file.getOriginalFilename());
                    continue;
                }

                String filename = file.getOriginalFilename();
                if (filename == null || filename.isEmpty()) {
                    errorMessages.add("Имя файла пустое");
                    continue;
                }

                int dotIndex = filename.lastIndexOf(".");
                if (dotIndex == -1) {
                    errorMessages.add("Файл без расширения: " + filename);
                    continue;
                }

                String extension = filename.substring(dotIndex + 1).toLowerCase();
                Path uploadPath;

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
                        errorMessages.add("Недопустимый тип файла: " + filename);
                        continue;
                }

                // Создаем директорию, если её нет
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                // Путь сохранения файла
                Path filePath = uploadPath.resolve(filename);

                // Сохраняем файл
                file.transferTo(filePath);
                successMessages.add("Файл успешно сохранён: " + filePath);

            } catch (IOException e) {
                errorMessages.add("Ошибка сохранения файла " + file.getOriginalFilename() + ": " + e.getMessage());
            }
        }

        // Формируем итоговый ответ
        if (successMessages.isEmpty() && errorMessages.isEmpty()) {
            return ResponseEntity.badRequest().body("Нет файлов для обработки");
        }

        StringBuilder response = new StringBuilder();
        if (!successMessages.isEmpty()) {
            response.append("Успешно: ").append(String.join("; ", successMessages));
        }
        if (!errorMessages.isEmpty()) {
            if (!successMessages.isEmpty()) response.append("\n");
            response.append("Ошибки: ").append(String.join("; ", errorMessages));
        }

        if (!errorMessages.isEmpty() && successMessages.isEmpty()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response.toString());
        }

        return ResponseEntity.ok(response.toString());
    }
}