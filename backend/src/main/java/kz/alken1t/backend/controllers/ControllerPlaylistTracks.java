package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kz.alken1t.backend.dto.PlayListTrackAddMusicDTO;
import kz.alken1t.backend.dto.PlaylistTrackOrderDTO;
import kz.alken1t.backend.dto.PlaylistTracksAddDT0;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.exception.ErrorImgFile;
import kz.alken1t.backend.exception.ErrorMusicFile;
import kz.alken1t.backend.service.ServiceFile;
import kz.alken1t.backend.service.ServicePlaylistTracks;
import kz.alken1t.backend.service.ServiceUser;
import lombok.RequiredArgsConstructor;
import org.apache.commons.math3.util.Pair;
import org.springframework.http.HttpStatus;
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
    private final ServiceFile serviceFile;
    private final ServiceUser serviceUser;

    @PostMapping(path = "/custom/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Добавление своей музыки с устройства в плейлист", description = "Добавление своей музыки с устройства в плейлист")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "409", description = "Не удалось сохранить фотографию или музыку")
    @ApiResponse(responseCode = "404", description = "Не найден плейлист в который нужно было добавить музыку")
    @ApiResponse(responseCode = "200", description = "Песня добавилась в плейлист")
    public ResponseEntity<?> addCustomTrackPlaylist(@Valid @ModelAttribute PlaylistTracksAddDT0 dto) {
        User user = serviceUser.getUserFromAuthentication();
        String audioFilename = null;
        String imageFilename = null;
        boolean saved = false;

        try {
            Pair<Boolean, String> audio = serviceFile.uploadFile(dto.getAudio());
            if (!audio.getFirst()) {
                throw new ErrorMusicFile("Не удалось сохранить музыку");
            }
            audioFilename = audio.getSecond();

            if (dto.getImage() != null && !dto.getImage().isEmpty()) {
                Pair<Boolean, String> image = serviceFile.uploadFile(dto.getImage());
                if (!image.getFirst()) {
                    throw new ErrorImgFile("Не удалось сохранить изображение");
                }
                imageFilename = image.getSecond();
            }

            ResponseEntity<?> response = servicePlaylistTracks.addNewTrack(dto, audioFilename, imageFilename, user);
            saved = response.getStatusCode().is2xxSuccessful();
            return response;
        } finally {
            if (!saved) {
                try {
                    if (imageFilename != null) {
                        serviceFile.deleteFile(imageFilename);
                    }
                } finally {
                    if (audioFilename != null) {
                        serviceFile.deleteFile(audioFilename);
                    }
                }
            }
        }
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
