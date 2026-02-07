package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import kz.alken1t.backend.dto.AlbumDTO;
import kz.alken1t.backend.dto.PlaylistDTO;
import kz.alken1t.backend.dto.UserDTO;
import kz.alken1t.backend.service.ServicePlaylist;
import kz.alken1t.backend.service.ServiceSavedPlaylists;
import kz.alken1t.backend.service.ServiceUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "Контролер пользователь", description = "Получение пользователя и его данных")
public class ControllerUser {
    private final ServiceUser serviceUser;
    private final ServiceSavedPlaylists serviceSavedPlaylists;
    private final ServicePlaylist servicePlaylist;

    @GetMapping("/{id}")
    @Operation(summary = "Получение пользователя", description = "Получение профиля пользователя")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "200", description = "Пользователь найден")
    public ResponseEntity<?> profile(@PathVariable @NotNull @Min(0) @Parameter(description = "Id пользователя", required = true, example = "1") Long id) {
        var user = serviceUser.getUserFromAuthentication();
        CompletableFuture<List<PlaylistDTO>> futurePlayList = CompletableFuture.supplyAsync(() ->
                serviceSavedPlaylists.findByPlaylist(user)
        );
        CompletableFuture<List<AlbumDTO>> futureAlbum = CompletableFuture.supplyAsync(() ->
             serviceSavedPlaylists.findByAlbum(user)
        );
        CompletableFuture<List<PlaylistDTO>> futurePlaylistCustom = CompletableFuture.supplyAsync(() ->
             servicePlaylist.findByAllPlaylistUser(user)
        );
        UserDTO userDTO = CompletableFuture
                .allOf(futurePlayList, futureAlbum, futurePlaylistCustom)
                .thenApply(v -> serviceUser.findById(
                        id,
                        futurePlayList.join(),
                        futureAlbum.join(),
                        futurePlaylistCustom.join()
                ))
                .join();
        if (userDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не удалось получить данные пользователя");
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
        var user = serviceUser.getUserFromAuthentication();
        CompletableFuture<List<PlaylistDTO>> futurePlayList = CompletableFuture.supplyAsync(() ->  serviceSavedPlaylists.findByPlaylist(user));
        CompletableFuture<List<AlbumDTO>> futureAlbum = CompletableFuture.supplyAsync(() ->serviceSavedPlaylists.findByAlbum(user));
        CompletableFuture<List<PlaylistDTO>> futurePlaylistCustom = CompletableFuture.supplyAsync(() -> servicePlaylist.findByAllPlaylistUser(user));
        UserDTO userDTO = CompletableFuture.allOf(futurePlayList,futureAlbum,futurePlaylistCustom).thenApply(v ->
                serviceUser.findByEmail(user,futurePlayList.join(), futureAlbum.join(), futurePlaylistCustom.join())
                ).join();
        if (userDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не удалось получить свои данные");
        }
        return ResponseEntity.ok(userDTO);
    }
}