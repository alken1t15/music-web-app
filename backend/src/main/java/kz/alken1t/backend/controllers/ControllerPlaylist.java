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
import kz.alken1t.backend.service.ServicePlaylist;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/playlist")
@AllArgsConstructor
@Validated
@Tag(name = "Контроллер плейлист", description = "Работа с плейлистом")
public class ControllerPlaylist {
    @Resource
    private ServicePlaylist serviceplaylist;

    @GetMapping("/{id}")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Получение плейлиста",description = "Получение всех песен из плейлиста")
    @ApiResponse(responseCode = "403",description = "Отказано в доступе")
    @ApiResponse(responseCode = "404",description = "Плейлист не найден")
    public ResponseEntity<?> getPlaylist(@Valid @PathVariable @NotNull @Min(0) Long id) {
        PlaylistDTO dto = serviceplaylist.findById(id);
        if (dto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

}