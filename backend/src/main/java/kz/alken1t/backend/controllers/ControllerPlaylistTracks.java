package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import kz.alken1t.backend.dto.PlayListTrackAddMusicDTO;
import kz.alken1t.backend.dto.PlaylistTracksAddDT0;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.exception.ErrorImgFile;
import kz.alken1t.backend.exception.ErrorMusicFile;
import kz.alken1t.backend.service.ServiceFile;
import kz.alken1t.backend.service.ServicePlaylistTracks;
import kz.alken1t.backend.service.ServiceUser;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.apache.commons.math3.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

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
        Pair<Boolean, String> audio = CompletableFuture.supplyAsync(() -> serviceFile.uploadFile(dto.getAudio())).join();
        if (!audio.getFirst()) {
            throw new ErrorMusicFile("Не удалось сохранить музыку");
        }
        Pair<Boolean, String> image;
        if (dto.getImage().isEmpty() || dto.getImage()==null) {
            image =  new Pair<>(true,null);
        }
        else {
            image = CompletableFuture.supplyAsync(() -> serviceFile.uploadFile(dto.getImage())).join();
            if (!image.getFirst()) {
                throw new ErrorImgFile("Не удалось сохранить изображение");
            }
        }
        User user = serviceUser.getUserFromAuthentication();
        return servicePlaylistTracks.addNewTrack(dto, audio.getSecond(), image.getSecond(), user);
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

}