package kz.alken1t.backend.service;

import kz.alken1t.backend.exception.ErrorFile;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.math3.util.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Setter
@Getter
@Service
public class ServiceFile {
    @Value("${file.path.img}")
    private String img;
    @Value("${file.path.music}")
    private String music;
    private static final long CHUNK_SIZE = 1024 * 1024;
    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceFile.class);
//    public ResponseEntity<?> getFile(String filename) throws IOException {
//        int dotIndex = filename.lastIndexOf(".");
//        if (dotIndex == -1) {
//            LOGGER.error("Не удалось получить файл из-за проблем с расширением файла");
//            throw new ErrorFile("Файл без расширения: " + filename);
//        }
//
//        String extension = filename.substring(dotIndex + 1).toLowerCase();
//        Path path = switch (extension) {
//            case "mp3" -> Paths.get(music, filename);
//            case "png", "jpg" -> Paths.get(img, filename);
//            default -> {
//                LOGGER.error("Данный формат не поддерживается " + filename);
//                throw new ErrorFile("Данный формат не поддерживается " + filename);
//            }
//        };
//
//        if (!Files.exists(path)) {
//            LOGGER.error("Не найден файл");
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не был найден файл");
//        }
//
//        Resource resource = new UrlResource(path.toUri());
//
//        return ResponseEntity.ok()
//                .contentType(Files.probeContentType(path) != null ?
//                        MediaType.parseMediaType(Files.probeContentType(path)) :
//                        MediaType.APPLICATION_OCTET_STREAM)
//                .body(resource);
//
//    }

    public ResponseEntity<ResourceRegion> streamAudio(String filename, HttpHeaders requestHeaders) throws IOException {
        Path path = resolveMusicPath(filename);

        Resource resource = new FileSystemResource(path);
        long contentLength = resource.contentLength();

        MediaType mediaType = Files.probeContentType(path) != null
                ? MediaType.parseMediaType(Files.probeContentType(path))
                : MediaType.APPLICATION_OCTET_STREAM;

        ResourceRegion region;

        List<HttpRange> ranges = requestHeaders.getRange();

        if (ranges.isEmpty()) {
            long rangeLength = Math.min(CHUNK_SIZE, contentLength);
            region = new ResourceRegion(resource, 0, rangeLength);
        } else {
            HttpRange range = ranges.get(0);
            long start = range.getRangeStart(contentLength);
            long end = range.getRangeEnd(contentLength);
            long rangeLength = Math.min(CHUNK_SIZE, end - start + 1);
            region = new ResourceRegion(resource, start, rangeLength);
        }

        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .contentType(mediaType)
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .body(region);
    }

    public ResponseEntity<Resource> getImage(String filename) throws IOException {
        Path path = resolveImagePath(filename);

        Resource resource = new FileSystemResource(path);

        MediaType mediaType = Files.probeContentType(path) != null
                ? MediaType.parseMediaType(Files.probeContentType(path))
                : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(resource.contentLength())
                .body(resource);
    }

    private Path resolveMusicPath(String filename) {
        return resolveSafePath(filename, music, Set.of("mp3"));
    }

    private Path resolveImagePath(String filename) {
        return resolveSafePath(filename, img, Set.of("png", "jpg", "jpeg"));
    }

    private Path resolveSafePath(String filename, String baseDir, Set<String> allowedExtensions) {
        int dotIndex = filename.lastIndexOf(".");
        if (dotIndex == -1) {
            LOGGER.error("Файл без расширения: {}", filename);
            throw new ErrorFile("Файл без расширения: " + filename);
        }

        String extension = filename.substring(dotIndex + 1).toLowerCase();
        if (!allowedExtensions.contains(extension)) {
            LOGGER.error("Данный формат не поддерживается: {}", filename);
            throw new ErrorFile("Данный формат не поддерживается: " + filename);
        }

        Path basePath = Paths.get(baseDir).toAbsolutePath().normalize();
        Path filePath = basePath.resolve(filename).normalize();

        if (!filePath.startsWith(basePath)) {
            LOGGER.error("Попытка выйти за пределы директории: {}", filename);
            throw new ErrorFile("Некорректный путь к файлу");
        }

        if (!Files.exists(filePath)) {
            LOGGER.error("Не найден файл: {}", filename);
            throw new ErrorFile("Файл не найден: " + filename);
        }

        return filePath;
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
                int dotIndex = filename.lastIndexOf(".");
                if (dotIndex == -1 || dotIndex == filename.length() - 1) {
                    errorMessages.add("Файл без расширения: " + filename);
                    LOGGER.error("Не удалось получить файл из-за проблем с расширением файла");
                    continue;
                }

                String extension = filename.substring(dotIndex + 1).toLowerCase();
                String baseName = filename.substring(0, dotIndex);
                int suffix = (int) (Math.random() * 100000) + 1;
                filename = baseName + suffix + filename.hashCode() + "." + extension;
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

            int dotIndex = filename.lastIndexOf(".");
            if (dotIndex == -1 || dotIndex == filename.length() - 1) {
                LOGGER.warn("Отсутствует расширение у файла");
                return new Pair<>(false, "");
            }

            String extension = filename.substring(dotIndex + 1).toLowerCase();
            String baseName = filename.substring(0, dotIndex);
            UUID uuid = UUID.randomUUID();
            filename = baseName + uuid + "." + extension;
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
