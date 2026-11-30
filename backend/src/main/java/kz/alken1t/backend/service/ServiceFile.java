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
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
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
    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceFile.class);

    public ResponseEntity<Resource> streamAudio(String filename, HttpHeaders requestHeaders) throws IOException {
        Path path = resolveMusicPath(filename);
        Resource resource = new FileSystemResource(path);
        long contentLength = resource.contentLength();
        String detectedType = Files.probeContentType(path);
        MediaType mediaType = detectedType == null
                ? MediaType.parseMediaType("audio/mpeg")
                : MediaType.parseMediaType(detectedType);

        if (!requestHeaders.containsKey(HttpHeaders.RANGE)) {
            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .contentLength(contentLength)
                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                    .body(resource);
        }

        try {
            List<HttpRange> ranges = requestHeaders.getRange();
            if (ranges.isEmpty()) {
                throw new IllegalArgumentException("Empty byte range");
            }
            HttpRange.toResourceRegions(ranges, resource);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                    .header(HttpHeaders.CONTENT_RANGE, "bytes */" + contentLength)
                    .build();
        }

        // Spring MVC converts the resource to a single or multipart 206 response.
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .body(resource);
    }

    /**
     * Returns image files from the configured image directory.
     * Path validation is delegated to resolveImagePath to prevent directory traversal.
     */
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

    /**
     * Builds a normalized path inside the expected storage directory.
     * The startsWith check blocks filenames such as ../secret.txt from escaping baseDir.
     */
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

    /**
     * Uploads several files and returns a human-readable report with successful
     * and failed files. Used for endpoints where partial success is acceptable.
     */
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


    /**
     * Uploads one file and returns Pair(success, savedFilename).
     * Services use the saved filename to store links in database entities.
     */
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
            if (filename == null || filename.isEmpty() || filename.contains("/") || filename.contains("\\")) {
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

            Files.createDirectories(uploadPath);
            Path filePath = uploadPath.resolve(filename);
            Path stagedFile = Files.createTempFile(uploadPath, ".upload-", ".tmp");
            try {
                file.transferTo(stagedFile);
                Files.move(stagedFile, filePath);
            } finally {
                Files.deleteIfExists(stagedFile);
            }
            LOGGER.info("Файл успешно сохранён {} ", filename);
            return new Pair<>(true, filename);

        } catch (IOException e) {
            LOGGER.warn("Не удалось сохранить файл по причине: {} ", e.getMessage());
            return new Pair<>(false, "");
        }
    }

    void deleteOnRollback(String filename) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    deleteFile(filename);
                }
            }
        });
    }

    /**
     * Deletes a previously uploaded image or audio file.
     * Unsupported extensions are rejected before touching the filesystem.
     */
    public Boolean deleteFile(String filename) {
        return deleteFile(filename, false, false);
    }

    boolean deleteQueuedFile(String filename, boolean legacy) {
        return deleteFile(filename, true, legacy);
    }

    private boolean deleteFile(String filename, boolean queued, boolean legacy) {
        if (filename.contains("/") || filename.contains("\\") || filename.contains(":")) {
            return false;
        }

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
            if (queued && !Files.isDirectory(uploadPath)) {
                return false;
            }
            if (Files.isDirectory(filePath, java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                return false;
            }
            if (!queued) {
                Files.delete(filePath);
                return true;
            }
            if (Files.deleteIfExists(filePath)) {
                LOGGER.info("Файл успешно удален {}", filename);
            } else if (legacy && Files.isDirectory(uploadPath)) {
                // The original tombstones stored only a lower-case filename.
                try (var paths = Files.list(uploadPath)) {
                    var matches = paths.filter(path -> path.getFileName().toString().equalsIgnoreCase(filename))
                            .limit(2).toList();
                    if (matches.size() > 1) {
                        LOGGER.warn("Неоднозначное имя файла для удаления: {}", filename);
                        return false;
                    }
                    if (!matches.isEmpty()) {
                        if (Files.isDirectory(matches.getFirst(), java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                            return false;
                        }
                        Files.deleteIfExists(matches.getFirst());
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.warn("Не удалось удалить файл по причине: {} ", e.getMessage());
            return false;
        }
        return true;
    }

}
