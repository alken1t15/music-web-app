package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Min;
import kz.alken1t.backend.dto.ArtistDTO;
import kz.alken1t.backend.security.ServiceArtist;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/artist")
@Tag(name = "Контроллер артист",description = "Работа с артистами")
@Validated
public class ControllerArtist {
    @Resource
    private ServiceArtist serviceArtist;

    @GetMapping("/{id}")
    @Operation(summary = "Получение артиста",description = "Получение данных артиста")
    @SecurityRequirement(name = "JWT")
    public ResponseEntity<?> getArtistById(@PathVariable @Parameter(example = "1") @Min(0) Long id) {
        ArtistDTO artist = serviceArtist.findById(id);
        if (artist == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(artist);
    }
}
