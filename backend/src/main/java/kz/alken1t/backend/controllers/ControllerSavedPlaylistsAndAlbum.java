package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import kz.alken1t.backend.dto.SavedAlbumUserDTO;
import kz.alken1t.backend.dto.SavedPlaylistUserDTO;
import kz.alken1t.backend.service.ServiceSavedPlaylists;
import kz.alken1t.backend.service.ServiceUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/collection")
@Tag(name = "Контроллер добавление коллекции", description = "Добавление к себе чужого плейлиста или альбома")
public class ControllerSavedPlaylistsAndAlbum {
    private final ServiceSavedPlaylists serviceSavedPlaylists;
    private final ServiceUser serviceUser;

    @PostMapping("/playlist/add")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Добавление пользовательского плейлиста к себе", description = "Добавление пользовательского плейлиста к себе")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Не найден плейлист")
    @ApiResponse(responseCode = "409", description = "Такой плейлист уже есть в своей коллекции")
    @ApiResponse(responseCode = "200", description = "Плейлист добавился")
    ResponseEntity<?> addPlaylist(@Valid @RequestBody SavedPlaylistUserDTO savedPlaylistUserDTO) {
        return serviceSavedPlaylists.addNewPlaylist(savedPlaylistUserDTO, serviceUser.getUserFromAuthentication());
    }

    @PostMapping("/album/add")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Добавление альбома к себе", description = "Добавление альбома к себе")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Не найден альбом")
    @ApiResponse(responseCode = "409", description = "Такой альбом уже есть в своей коллекции")
    @ApiResponse(responseCode = "200", description = "Альбом добавился")
    ResponseEntity<?> addAlbum(@Valid @RequestBody SavedAlbumUserDTO savedAlbumUserDTO) {
        return serviceSavedPlaylists.addNewAlbum(savedAlbumUserDTO, serviceUser.getUserFromAuthentication());
    }
}