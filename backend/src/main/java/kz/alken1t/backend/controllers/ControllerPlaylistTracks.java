package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import kz.alken1t.backend.dto.PlaylistDTO;
import kz.alken1t.backend.dto.PlaylistTracksAddDT0;
import kz.alken1t.backend.service.ServicePlaylistTracks;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/playlist/tracks")
@AllArgsConstructor
@Validated
@Tag(name = "Контроллер плейлист треков", description = "Работа с музыкой в плейлисте")
public class ControllerPlaylistTracks {
    @Resource
    private ServicePlaylistTracks servicePlaylistTracks;

    @PostMapping("/add")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Добавление музыки в плейлист",description = "Добавление  свое музыки в плейлист")
    @ApiResponse(responseCode = "403",description = "Отказано в доступе")
    public ResponseEntity<?> addCustomTrackPlaylist(@Valid @RequestBody PlaylistTracksAddDT0 dto) {
        Boolean isAdd = servicePlaylistTracks.addNewTrack(dto);
        if (!isAdd) {
            return ResponseEntity.status(400).body("Не удалось добавить песню");
        }
        return ResponseEntity.ok("Песня добавилась");
    }

}
