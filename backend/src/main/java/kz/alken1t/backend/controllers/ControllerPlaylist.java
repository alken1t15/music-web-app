package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import kz.alken1t.backend.dto.PlayListMusicFindDTO;
import kz.alken1t.backend.dto.PlaylistCreateDTO;
import kz.alken1t.backend.dto.PlaylistEditDTO;
import kz.alken1t.backend.dto.PlaylistDeletionPreview;
import kz.alken1t.backend.dto.PlaylistDeletionRequest;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.exception.ErrorImgFile;
import kz.alken1t.backend.service.ServiceFile;
import kz.alken1t.backend.service.ServicePlaylist;
import kz.alken1t.backend.service.ServiceUser;
import lombok.RequiredArgsConstructor;
import org.apache.commons.math3.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/playlist")
@RequiredArgsConstructor
@Validated
@Tag(name = "Контроллер плейлист", description = "Работа с плейлистом")
public class ControllerPlaylist {
    private final ServicePlaylist serviceplaylist;
    private final ServiceUser serviceuser;
    private final ServiceFile servicefile;

    /**
     * Returns playlist information and track list by playlist id.
     */
    @GetMapping("/{id}")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Получение плейлиста", description = "Получение всех песен из плейлиста")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Плейлист не найден")
    @ApiResponse(responseCode = "200", description = "Плейлист найден")
    public ResponseEntity<?> getPlaylist(@Valid @PathVariable @NotNull @Min(0) Long id) {
        return serviceplaylist.getPlayListById(id, serviceuser.getUserFromAuthentication());
    }

    /**
     * Creates a playlist and stores its cover image before saving playlist metadata.
     */
    @PostMapping(path= "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Создание плейлиста", description = "Создание плейлиста")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "409", description = "Плейлист с таким названием уже есть")
    @ApiResponse(responseCode = "400", description = "Не удалось загрузить фотографию")
    @ApiResponse(responseCode = "200", description = "Плейлист создан")
    public ResponseEntity<?> createPlaylist(@ModelAttribute @Valid PlaylistCreateDTO dto) {
        User user = serviceuser.getUserFromAuthentication();
        Pair<Boolean, String> upload = servicefile.uploadFile(dto.getImage());
        if (!upload.getFirst()) {
            throw new ErrorImgFile("Не удалось сохранить изображение");
        }
        return serviceplaylist.createPlayList(dto, user, upload.getSecond());
    }

    /**
     * Updates playlist metadata owned by the current user.
     * A new cover image is optional.
     */
    @PutMapping(path = "/edit",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Редактирование плейлиста", description = "Редактирование плейлиста")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Не найден плейлист для редактирования")
    @ApiResponse(responseCode = "409", description = "Такое название у плейлиста уже есть")
    @ApiResponse(responseCode = "200", description = "Плейлист успешно изменен")
    public ResponseEntity<?> editPlaylist(@ModelAttribute @Valid PlaylistEditDTO dto) {
        User user = serviceuser.getUserFromAuthentication();
        if (dto.getImage() != null) {
            Pair<Boolean, String> upload = servicefile.uploadFile(dto.getImage());
            if (!upload.getFirst()) {
                throw new ErrorImgFile("Не удалось сохранить изображение");
            }
            return serviceplaylist.editPlayList(dto, user, upload.getSecond());
        } else {
            return serviceplaylist.editPlayList(dto, user, null);
        }
    }

    @DeleteMapping("/delete/{id}")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Удалить плейлист и сохранить загруженные треки")
    @ApiResponse(responseCode = "404", description = "Плейлист не найден")
    public ResponseEntity<?> deletePlaylist(@PathVariable @Min(1) Long id) {
        return serviceplaylist.deletePlayList(id, serviceuser.getUserFromAuthentication(), List.of());
    }

    @GetMapping("/{id}/deletion-preview")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Показать свои загрузки в плейлисте и их использование")
    public PlaylistDeletionPreview previewDeletion(@PathVariable @Min(1) Long id) {
        return serviceplaylist.deletionPreview(id, serviceuser.getUserFromAuthentication());
    }

    @PostMapping("/{id}/delete")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Удалить плейлист и выбранные загрузки",
            description = "Выбранные загрузки удаляются из всех плейлистов, лайков и истории.")
    @ApiResponse(responseCode = "400", description = "Некорректный список загрузок")
    @ApiResponse(responseCode = "404", description = "Плейлист не найден")
    public ResponseEntity<?> deleteWithUploads(@PathVariable @Min(1) Long id,
                                                @Valid @RequestBody PlaylistDeletionRequest request) {
        return serviceplaylist.deletePlayList(id, serviceuser.getUserFromAuthentication(), request.trackIds());
    }

    /**
     * Searches tracks by title inside a playlist while respecting public/private access rules.
     */
    @PostMapping("/find")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Поиск песни в плейлисте по названию", description = "Поиск песни в выбранном плейлисте по названию песни")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "409", description = "Попытка получение песни в закрытом плейлисте, который принадлежит чужому пользователю")
    @ApiResponse(responseCode = "404", description = "Песня не найдена")
    @ApiResponse(responseCode = "200", description = "Песня была найдена")
    public ResponseEntity<?> findMusicInPlaylist(@Valid @RequestBody PlayListMusicFindDTO dto) {
        User user = serviceuser.getUserFromAuthentication();
        return serviceplaylist.findMusicInPlayList(dto, user);
    }

}
