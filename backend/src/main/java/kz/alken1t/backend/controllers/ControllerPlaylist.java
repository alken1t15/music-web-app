package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import kz.alken1t.backend.dto.PlayListMusicFindDTO;
import kz.alken1t.backend.dto.PlaylistCreateDTO;
import kz.alken1t.backend.dto.PlaylistDTO;
import kz.alken1t.backend.dto.PlaylistEditDTO;
import kz.alken1t.backend.service.ServicePlaylist;
import kz.alken1t.backend.service.ServiceUser;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/playlist")
@AllArgsConstructor
@Validated
@Tag(name = "Контроллер плейлист", description = "Работа с плейлистом")
public class ControllerPlaylist {
    @Resource
    private ServicePlaylist serviceplaylist;
    @Resource
    private ServiceUser serviceUser;

    @GetMapping("/{id}")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Получение плейлиста", description = "Получение всех песен из плейлиста")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Плейлист не найден")
    public ResponseEntity<?> getPlaylist(@Valid @PathVariable @NotNull @Min(0) Long id) {
        PlaylistDTO dto = serviceplaylist.findById(id);
        if (dto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/create")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Создание плейлиста", description = "Создание плейлиста")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    public ResponseEntity<?> createPlaylist(@RequestBody @Valid PlaylistCreateDTO dto) {
        Boolean isCreate = serviceplaylist.createPlayList(dto);
        if (!isCreate) {
            return ResponseEntity.status(400).body("Такой плейлист уже есть");
        }
        return ResponseEntity.ok("Плейлист создан");
    }

    @PutMapping("/edit")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Редактирование плейлиста", description = "Редактирование плейлиста")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    public ResponseEntity<?> editPlaylist(@RequestBody @Valid PlaylistEditDTO dto) {
        Boolean isEdit = serviceplaylist.editPlayList(dto);
        if (!isEdit) {
            return ResponseEntity.status(400).body("Не удалось изменить плейлист");
        }
        return ResponseEntity.ok("Плейлист изменен успешно");
    }

    @DeleteMapping("/delete/{id}")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Удаление плейлиста", description = "Удаление плейлиста")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    public ResponseEntity<?> deletePlaylist(@PathVariable @Valid @Min(0) @NotNull Long id) {
        Boolean isEdit = serviceplaylist.deletePlayList(id);
        if (!isEdit) {
            return ResponseEntity.status(400).body("Не удалось удалить плейлист");
        }
        return ResponseEntity.ok("Плейлист удален успешно");
    }

    @PostMapping("/find")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Поиск песни в плейлисте", description = "Поиск песни в плейлисте")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    public ResponseEntity<?> findMusicInPlaylist(@Valid @RequestBody PlayListMusicFindDTO dto) {
        return serviceplaylist.findMusicInPlayList(dto);
    }

}