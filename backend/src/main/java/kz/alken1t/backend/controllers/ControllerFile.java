package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kz.alken1t.backend.service.ServiceFile;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/file")
@AllArgsConstructor
@Tag(name = "Контроллер файлов", description = "Отвечает за работу с файлами")
@Validated
public class ControllerFile {
    private final ServiceFile serviceFile;
    private static final String MUSIC_DIR = "C:\\project_music\\music\\";
    private static final String IMG_DIR = "C:\\project_music\\img\\";

    @GetMapping("/get/{filename:.+}")
    @Operation(summary = "Получение файла", description = "Получение музыки или картинки")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Файл не найден")
    public ResponseEntity<Resource> getImage(@Valid @PathVariable @NotBlank @Parameter(description = "Название файла с расширением", required = true, example = "favorite.png") String filename) throws IOException {

        Path path = serviceFile.getFile(filename);
        if (path == null) {
            return ResponseEntity.notFound().build();
        }
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new UrlResource(path.toUri());

        return ResponseEntity.ok()
                .contentType(Files.probeContentType(path) != null ?
                        MediaType.parseMediaType(Files.probeContentType(path)) :
                        MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @Operation(summary = "Добавление файла", description = "Добавление музыки или картинки")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Файл не найден")
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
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
                    uploadPath = Paths.get(MUSIC_DIR);
                    break;
                case "png":
                case "jpg":
                case "jpeg":
                    uploadPath = Paths.get(IMG_DIR);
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