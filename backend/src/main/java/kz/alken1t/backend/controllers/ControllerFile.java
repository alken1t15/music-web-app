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
import kz.alken1t.backend.service.ServiceTrackMedia;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Tag(name = "Контроллер файлов", description = "Отвечает за работу с файлами")
@Validated
public class ControllerFile {
    private final ServiceFile serviceFile;
    private final ServiceTrackMedia trackMedia;

    /**
     * Streams mp3 files in byte ranges so the frontend player can seek inside audio.
     */
    @GetMapping("/audio/{filename:.+}")
    @Operation(summary = "Получение музыки", description = "Получение музыки")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Файл не найден")
    @ApiResponse(responseCode = "206", description = "Кусок файла")
    @ApiResponse(responseCode = "200", description = "Полный файл")
    @ApiResponse(responseCode = "416", description = "Недопустимый диапазон")
    public ResponseEntity<?> streamAudio(
            @Valid @NotBlank @PathVariable String filename,
            @RequestHeader HttpHeaders requestHeaders
    ) throws IOException {
        trackMedia.checkAudio(filename);
        return serviceFile.streamAudio(filename, requestHeaders);
    }

    @GetMapping("/get/{filename:.+}")
    @Operation(summary = "Получение аудио или изображения по имени файла")
    @SecurityRequirement(name = "JWT")
    public ResponseEntity<?> getFile(@NotBlank @PathVariable String filename,
                                     @RequestHeader HttpHeaders requestHeaders) throws IOException {
        if (filename.toLowerCase(Locale.ROOT).endsWith(".mp3")) {
            return streamAudio(filename, requestHeaders);
        }
        return getImage(filename);
    }

    /**
     * Returns stored cover/user images by filename.
     */
    @GetMapping("/image/{filename:.+}")
    @Operation(summary = "Получение фотографии", description = "Получение фотографии")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Файл не найден")
    @ApiResponse(responseCode = "200", description = "Файл найден")
    public ResponseEntity<Resource> getImage(@Valid @PathVariable @NotBlank @Parameter(description = "Название файла с расширением", required = true, example = "favorite.png") String filename) throws IOException {
        trackMedia.checkImage(filename);
        return serviceFile.getImage(filename);
    }

    /**
     * Uploads one or more files through multipart/form-data.
     */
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
