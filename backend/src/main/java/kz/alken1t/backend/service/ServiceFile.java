package kz.alken1t.backend.service;

import kz.alken1t.backend.exception.ErrorFile;
import kz.alken1t.backend.exception.ErrorMusicFile;
import org.apache.commons.math3.util.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ServiceFile {
    @Value("${file.path.img}")
    private String img;
    @Value("${file.path.music}")
    private String music;
    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceFile.class);
    public ResponseEntity<?> getFile(String filename) throws IOException {
        int dotIndex = filename.lastIndexOf(".");
        if (dotIndex == -1) {
            LOGGER.error("Не удалось получить файл из-за проблем с расширением файла");
            throw new ErrorFile("Файл без расширения: " + filename);
        }

        String extension = filename.substring(dotIndex + 1).toLowerCase();
        Path path = switch (extension) {
            case "mp3" -> Paths.get(music, filename);
            case "png", "jpg" -> Paths.get(img, filename);
            default -> {
                LOGGER.error("Данный формат не поддерживается " + filename);
                throw new ErrorFile("Данный формат не поддерживается " + filename);
            }
        };

        if (!Files.exists(path)) {
            LOGGER.error("Не найден файл");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не был найден файл");
        }

        Resource resource = new UrlResource(path.toUri());

        return ResponseEntity.ok()
                .contentType(Files.probeContentType(path) != null ?
                        MediaType.parseMediaType(Files.probeContentType(path)) :
                        MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);

    }

    public ResponseEntity<String> uploadFile(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            LOGGER.warn("Не были отправлены файлы для обработки их");
            return ResponseEntity.badRequest().body("Файлы не предоставлены");
        }

        List<String> successMessages = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                if (file.isEmpty()) {
                    errorMessages.add("Файл пустой: " + file.getOriginalFilename());
                    LOGGER.warn("Файл пустой");
                    continue;
                }

                String filename = file.getOriginalFilename();
                if (filename == null || filename.isEmpty()) {
                    errorMessages.add("Имя файла пустое");
                    LOGGER.warn("Имя файла пусто");
                    continue;
                }
                String[] temp = filename.split("\\.");
                filename = temp[0] + (int) (Math.random() * 100000) + 1 + filename.hashCode() + "." + temp[1];

                int dotIndex = filename.lastIndexOf(".");
                if (dotIndex == -1) {
                    errorMessages.add("Файл без расширения: " + filename);
                    LOGGER.error("Не удалось получить файл из-за проблем с расширением файла");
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
                        LOGGER.error("Данный формат не поддерживается " + filename);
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
                LOGGER.info("Файл успешно сохранён " + filename);

            } catch (IOException e) {
                errorMessages.add("Ошибка сохранения файла " + file.getOriginalFilename() + ": " + e.getMessage());
                LOGGER.error("Ошибка сохранения файла");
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


    public Pair<Boolean, String> uploadFile(MultipartFile file) {
        if (file == null) {
            LOGGER.warn("Попытка сохранение пустого файла");
            return new Pair<>(false, "");
        }

        try {
            if (file.isEmpty()) {
                LOGGER.warn("Попытка сохранение пустого файла");
                return new Pair<>(false, "");
            }

            String filename = file.getOriginalFilename();
            if (filename == null || filename.isEmpty()) {
                LOGGER.warn("Попытка сохранение пустого файла");
                return new Pair<>(false, "");
            }
            String[] temp = filename.split("\\.");
            UUID uuid = UUID.randomUUID();
            filename = temp[0] + uuid.toString() + "." + temp[1];

            int dotIndex = filename.lastIndexOf(".");
            if (dotIndex == -1) {
                LOGGER.warn("Отсутствует расширение у файла");
                return new Pair<>(false, "");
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
                    LOGGER.warn("Попытка сохранение не поддерживаемого формата файла {} ",  filename);
                    return new Pair<>(false, "");
            }

            // Создаем директорию, если её нет
            if (!Files.exists(uploadPath)) {
                LOGGER.warn("Отсутствует директория для хранение файлов");
                Files.createDirectories(uploadPath);
            }

            // Путь сохранения файла
            Path filePath = uploadPath.resolve(filename);

            // Сохраняем файл
            file.transferTo(filePath);
            LOGGER.info("Файл успешно сохранён {} ", filename);
            return new Pair<>(true, filename);

        } catch (IOException e) {
            LOGGER.warn("Не удалось сохранить файл по причине: {} ", e.getMessage());
            return new Pair<>(false, "");
        }
    }

    public Boolean deleteFile(String filename) {
        int dotIndex = filename.lastIndexOf(".");
        if (dotIndex == -1) {
            LOGGER.warn("Отсутствует расширение у файла");
            return false;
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
                LOGGER.warn("Попытка удаление не поддерживаемого формата файла {} ",  filename);
                return false;
        }

        // Путь сохранения файла
        Path filePath = uploadPath.resolve(filename);

        try {
            Files.delete(filePath);
            LOGGER.info("Файл успешно удален " + filename);
        } catch (IOException e) {
            LOGGER.warn("Не удалось удалить файл по причине: {} ", e.getMessage());
            return false;
        }
        return true;
    }
}