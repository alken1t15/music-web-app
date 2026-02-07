package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import kz.alken1t.backend.service.ServiceFile;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Tag(name = "Контроллер файлов", description = "Отвечает за работу с файлами")
@Validated
public class ControllerFile {
    private final ServiceFile serviceFile;

    @GetMapping("/get/{filename:.+}")
    @Operation(summary = "Получение файла", description = "Получение музыки или картинки")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Файл не найден")
    @ApiResponse(responseCode = "200", description = "Файл найден")
    public ResponseEntity<?> getImage(@Valid @PathVariable @NotBlank @Parameter(description = "Название файла с расширением", required = true, example = "favorite.png") String filename) throws IOException {
        return serviceFile.getFile(filename);
    }

    @Operation(summary = "Добавление файла", description = "Добавление музыки или картинки")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "400", description = "Нет файлов для обработки")
    @ApiResponse(responseCode = "200", description = "Файл добавлен")
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@Parameter(
            description = "Список файлов для загрузки",
            required = true,
            array = @ArraySchema(
                    schema = @Schema(type = "string", format = "binary")
            )
    ) @RequestParam("files") List<MultipartFile> files) {
        return serviceFile.uploadFile(files);
    }
}