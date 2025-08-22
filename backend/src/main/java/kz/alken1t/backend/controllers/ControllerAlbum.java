package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import kz.alken1t.backend.dto.AlbumDTO;
import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.service.ServiceAlbum;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/album")
@Tag(name = "Контроллер альбом",description = "Работа с альбомом")
@Validated
public class ControllerAlbum {
    @Resource
    private ServiceAlbum serviceAlbum;

    @GetMapping("/{id}")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Получение альбома",description = "Вся музыка из альбома")
    @ApiResponse(responseCode = "403",description = "Отказано в доступе")
    @ApiResponse(responseCode = "404",description = "Альбом не найден")
    public ResponseEntity<?> getAlbum(@Valid @PathVariable @NotNull @Parameter(example = "1", required = true) @Min(0) Long id) {
        AlbumDTO album = serviceAlbum.findById(id);
        if (album == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(album);
    }
}
