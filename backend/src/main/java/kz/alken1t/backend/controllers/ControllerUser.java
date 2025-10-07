package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import kz.alken1t.backend.dto.AlbumDTO;
import kz.alken1t.backend.dto.PlaylistDTO;
import kz.alken1t.backend.dto.UserDTO;
import kz.alken1t.backend.service.ServicePlaylist;
import kz.alken1t.backend.service.ServiceSavedPlaylists;
import kz.alken1t.backend.service.ServiceUser;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@AllArgsConstructor
@Tag(name = "Контролер пользователь", description = "Получение пользователя и его данных")
public class ControllerUser {
    @Resource
    private ServiceUser serviceUser;
    @Resource
    private ServiceSavedPlaylists serviceSavedPlaylists;
    @Resource
    private ServicePlaylist servicePlaylist;

    @GetMapping("/{id}")
    @Operation(summary = "Получение пользователя", description = "Получение профиля пользователя")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "200", description = "Пользователь найден")
    public ResponseEntity<?> profile(@PathVariable @NotNull @Min(0) @Parameter(description = "Id пользователя", required = true, example = "1") Long id) {
        List<PlaylistDTO> playlistDTOS = serviceSavedPlaylists.findByPlaylist(serviceUser.getUserFromAuthentication());
        List<AlbumDTO> albumDTOS = serviceSavedPlaylists.findByAlbum(serviceUser.getUserFromAuthentication());
        List<PlaylistDTO> playlistCustom = servicePlaylist.findByAllPlaylistUser(serviceUser.getUserFromAuthentication());
        UserDTO userDTO = serviceUser.findById(id, playlistDTOS, albumDTOS, playlistCustom);
        if (userDTO == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(userDTO);
    }

    @GetMapping("/me")
    @Operation(summary = "Получение свои данные", description = "Получение своего профиля")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "200", description = "Пользователь найден")
    public ResponseEntity<?> profile() {
        List<PlaylistDTO> playlistDTOS = serviceSavedPlaylists.findByPlaylist(serviceUser.getUserFromAuthentication());
        List<AlbumDTO> albumDTOS = serviceSavedPlaylists.findByAlbum(serviceUser.getUserFromAuthentication());
        List<PlaylistDTO> playlistCustom = servicePlaylist.findByAllPlaylistUser(serviceUser.getUserFromAuthentication());
        UserDTO userDTO = serviceUser.findByEmail(playlistDTOS, albumDTOS, playlistCustom);
        if (userDTO == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(userDTO);
    }
}