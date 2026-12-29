package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import kz.alken1t.backend.dto.LikedTracksResponse;
import kz.alken1t.backend.dto.TracksDTO;
import kz.alken1t.backend.dto.UploadsResponse;

import kz.alken1t.backend.service.ServiceTracks;
import kz.alken1t.backend.service.ServiceUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tracks")
@RequiredArgsConstructor
@Validated
@Tag(name = "Треки")
@SecurityRequirement(name = "JWT")
public class ControllerTracks {
    private final ServiceTracks tracks;
    private final ServiceUser users;

    @GetMapping("/{trackId}")
    @Operation(summary = "Получить доступный трек")
    public TracksDTO track(@PathVariable @Positive Long trackId) {
        return tracks.visibleTrack(trackId, users.getUserFromAuthentication());
    }

    @GetMapping("/uploads")
    @Operation(summary = "Мои загруженные треки, включая загрузки вне плейлистов")
    public UploadsResponse uploads(@RequestParam(defaultValue = "") @Size(max = 100) String q,
                                   @RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page,
                                   @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return tracks.ownUploads(users.getUserFromAuthentication(), q.strip(), page, size);
    }

    @PatchMapping(value = "/uploads/{trackId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Изменить название или обложку своей загрузки",
            description = "Передайте title, cover или оба поля. Поддерживаются PNG, JPG и JPEG.")
    @ApiResponse(responseCode = "400", description = "Поля отсутствуют или название некорректно")
    @ApiResponse(responseCode = "404", description = "Трек нельзя изменить от имени текущего пользователя")
    @ApiResponse(responseCode = "409", description = "Обложка не поддерживается или не сохранилась")
    public TracksDTO editUpload(@PathVariable @Positive Long trackId, @RequestParam(required = false) String title,
                                @RequestParam(required = false) MultipartFile cover) {
        return tracks.editUpload(trackId, title, cover, users.getUserFromAuthentication());
    }

    @DeleteMapping("/uploads/{trackId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить свой загруженный трек",
            description = "Также удаляются ссылки в плейлистах, лайки и события в истории.")
    @ApiResponse(responseCode = "404", description = "Трек нельзя удалить от имени текущего пользователя")
    public void deleteUpload(@PathVariable @Positive Long trackId) {
        tracks.deleteUpload(trackId, users.getUserFromAuthentication());
    }

    @GetMapping("/{trackId}/like")
    @Operation(summary = "Проверить, понравился ли трек текущему пользователю")
    public Map<String, Boolean> isLiked(@PathVariable @Positive Long trackId) {
        return Map.of("liked", tracks.isLiked(trackId, users.getUserFromAuthentication()));
    }

    @PutMapping("/{trackId}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Поставить лайк треку")
    @ApiResponse(responseCode = "404", description = "Трек недоступен")
    public void like(@PathVariable @Positive Long trackId) {
        tracks.like(trackId, users.getUserFromAuthentication());
    }

    @DeleteMapping("/{trackId}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Снять лайк с трека")
    public void unlike(@PathVariable @Positive Long trackId) {
        tracks.unlike(trackId, users.getUserFromAuthentication());
    }

    @GetMapping("/recommendations")
    @Operation(summary = "Рекомендации по истории и лайкам",
            description = "Треки каталога от артистов, которых пользователь слушал или лайкал.")
    public List<TracksDTO> recommendations(@RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
        return tracks.recommendations(users.getUserFromAuthentication().getId(), limit);
    }

    @GetMapping("/likes")
    @Operation(summary = "Мои понравившиеся треки", description = "Новые лайки первыми, страницы с 0.")
    public LikedTracksResponse liked(@RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page,
                                     @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return tracks.liked(users.getUserFromAuthentication(), page, size);
    }
}
