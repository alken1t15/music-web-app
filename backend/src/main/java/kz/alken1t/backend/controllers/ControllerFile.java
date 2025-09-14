package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import kz.alken1t.backend.service.ServiceFile;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/file")
@AllArgsConstructor
@Tag(name = "Контроллер файлов", description = "Отвечает за работу с файлами")
@Validated
public class ControllerFile {
    private final ServiceFile serviceFile;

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
    public ResponseEntity<String> uploadFile(@RequestParam("files") List<MultipartFile> files) {
        return serviceFile.uploadFile(files);
    }
}