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
import kz.alken1t.backend.entity.Playlists;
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
        return serviceplaylist.getPlayListById(id);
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

    /**
     * Deletes only playlists owned by the current user and removes the cover file first.
     */
    @DeleteMapping("/delete/{id}")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Удаление плейлиста", description = "Удаление плейлиста")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Нету плейлиста для удаления")
    @ApiResponse(responseCode = "400", description = "Не удалось удалить фотографию")
    @ApiResponse(responseCode = "404", description = "Плейлист удален успешно")
    public ResponseEntity<?> deletePlaylist(@PathVariable @Valid @Min(0) @NotNull Long id) {
        User user = serviceuser.getUserFromAuthentication();
        Playlists playlists = serviceplaylist.findByIdAndUserId(id, user);
        if (playlists != null) {
            Boolean isDelete = servicefile.deleteFile(playlists.getCoverUrl());
            if (!isDelete) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Не удалось удалить изображение");
            }
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не был найден плейлист у пользователя для удаления");
        }
        return serviceplaylist.deletePlayList(playlists);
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
