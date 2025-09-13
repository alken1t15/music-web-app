package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import kz.alken1t.backend.dto.PlayListMusicFindDTO;
import kz.alken1t.backend.dto.PlayListTrackAddMusicDTO;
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

    @PostMapping("/custom/add")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Добавление музыки в плейлист",description = "Добавление своей музыки в плейлист")
    @ApiResponse(responseCode = "403",description = "Отказано в доступе")
    public ResponseEntity<?> addCustomTrackPlaylist(@Valid @RequestBody PlaylistTracksAddDT0 dto) {
        Boolean isAdd = servicePlaylistTracks.addNewTrack(dto);
        if (!isAdd) {
            return ResponseEntity.status(400).body("Не удалось добавить песню");
        }
        return ResponseEntity.ok("Песня добавилась");
    }


    @PostMapping("/add")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Поиск добавление песни в плейлист", description = "Добавление песни в плейлист")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    public ResponseEntity<?> findMusicInPlaylist(@Valid @RequestBody PlayListTrackAddMusicDTO dto) {
        return servicePlaylistTracks.addNewTrackInPlayList(dto);
    }

}
