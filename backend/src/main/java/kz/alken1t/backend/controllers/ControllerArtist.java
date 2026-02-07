package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import kz.alken1t.backend.dto.AlbumDTO;
import kz.alken1t.backend.security.ServiceArtist;
import kz.alken1t.backend.service.ServiceAlbum;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/artist")
@Tag(name = "Контроллер артист", description = "Работа с артистами")
@Validated
@RequiredArgsConstructor
public class ControllerArtist {
    private final ServiceArtist serviceArtist;
    private final ServiceAlbum serviceAlbum;

    @GetMapping("/{id}")
    @Operation(summary = "Получение артиста", description = "Получение данных артиста")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "404", description = "Артист не найден")
    @ApiResponse(responseCode = "200", description = "Артист найден")
    public ResponseEntity<?> getArtistById(@Valid @PathVariable @NotNull @Parameter(example = "1") @Min(0) Long id) {
        List<AlbumDTO> albums = serviceAlbum.findAllAlbumByArtistId(id);
        return serviceArtist.findById(id, albums);
    }
}