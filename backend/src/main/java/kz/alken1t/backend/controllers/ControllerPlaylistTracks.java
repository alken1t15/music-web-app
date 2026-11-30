package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kz.alken1t.backend.dto.DuplicateTrackResponse;
import kz.alken1t.backend.dto.PlayListTrackAddMusicDTO;
import kz.alken1t.backend.dto.BulkPlaylistTracksRequest;
import kz.alken1t.backend.dto.BulkPlaylistTracksResponse;
import kz.alken1t.backend.dto.PlaylistTrackOrderDTO;
import kz.alken1t.backend.dto.PlaylistTracksAddDT0;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.exception.ValidationErrorResponse;
import kz.alken1t.backend.service.ServicePlaylistTracks;
import kz.alken1t.backend.service.ServiceUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/playlist/tracks")
@RequiredArgsConstructor
@Validated
@Tag(name = "Контроллер для работы с внутренностями плейлиста", description = "Контроллер который отвечает за работу с внутренними деталями плейлистов")
public class ControllerPlaylistTracks {
    private final ServicePlaylistTracks servicePlaylistTracks;
    private final ServiceUser serviceUser;

    @PostMapping(path = "/custom/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Загрузить MP3 в свой плейлист",
            description = """
                    При совпадении содержимого с вашей предыдущей загрузкой возвращается DUPLICATE_TRACK
                    с ID трека. Чтобы использовать этот трек, передайте его ID как musicId в POST /playlist/tracks/add.
                    """)
    @ApiResponse(responseCode = "409", description = "Дублирующийся MP3 или ошибка загрузки файла",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(oneOf = {DuplicateTrackResponse.class, ValidationErrorResponse.class})))
    @ApiResponse(responseCode = "404", description = "Плейлист недоступен для загрузки")
    @ApiResponse(responseCode = "200", description = "Трек загружен и добавлен в плейлист")
    public ResponseEntity<?> addCustomTrackPlaylist(@Valid @ModelAttribute PlaylistTracksAddDT0 dto) {
        return servicePlaylistTracks.addNewTrack(dto, serviceUser.getUserFromAuthentication());
    }

    @PostMapping("/{playlistId}/bulk")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Добавить несколько треков в плейлист",
            description = "Порядок новых треков соответствует запросу. Ответ содержит результат для каждого ID.")
    @ApiResponse(responseCode = "404", description = "Плейлист не найден")
    public BulkPlaylistTracksResponse addTracks(@PathVariable @Positive Long playlistId,
                                                @RequestBody @Valid BulkPlaylistTracksRequest request) {
        return servicePlaylistTracks.addTracks(playlistId, request.trackIds(), serviceUser.getUserFromAuthentication());
    }

    @PostMapping("/add")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Добавление пользовательской песни в плейлист", description = "Добавление пользовательской песни в плейлист")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Не найден плейлист или песня")
    @ApiResponse(responseCode = "400", description = "Не удалось добавить песню в плейлист")
    @ApiResponse(responseCode = "200", description = "Песня добавилась в плейлист")
    public ResponseEntity<?> findMusicInPlaylist(@Valid @RequestBody PlayListTrackAddMusicDTO dto) {
        User user = serviceUser.getUserFromAuthentication();
        return servicePlaylistTracks.addNewTrackInPlayList(dto, user);
    }

    @DeleteMapping("/{playlistId}/{playlistTrackId}")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Удаление записи трека из своего плейлиста")
    @ApiResponse(responseCode = "204", description = "Трек удалён из плейлиста")
    @ApiResponse(responseCode = "404", description = "Не найден свой плейлист или запись трека")
    public ResponseEntity<Void> removeTrack(@PathVariable @Positive Long playlistId,
                                            @PathVariable @Positive Long playlistTrackId) {
        return servicePlaylistTracks.removeTrack(playlistId, playlistTrackId, serviceUser.getUserFromAuthentication());
    }

    @PutMapping("/{playlistId}/order")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Изменение порядка записей треков своего плейлиста",
            description = "Передайте идентификаторы всех записей треков плейлиста в новом порядке")
    @ApiResponse(responseCode = "204", description = "Порядок сохранён")
    @ApiResponse(responseCode = "400", description = "Список идентификаторов некорректен")
    @ApiResponse(responseCode = "404", description = "Не найден свой плейлист")
    public ResponseEntity<?> reorderTracks(@PathVariable @Positive Long playlistId,
                                           @Valid @RequestBody PlaylistTrackOrderDTO dto) {
        return servicePlaylistTracks.reorderTracks(playlistId, dto.playlistTrackIds(), serviceUser.getUserFromAuthentication());
    }

}
