package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import kz.alken1t.backend.dto.TracksDTO;
import kz.alken1t.backend.service.ServiceMain;
import kz.alken1t.backend.service.ServiceTracks;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/main")
@RequiredArgsConstructor
@Tag(name = "Контроллер основного функционала")
@Validated
public class ControllerMain {
    @Resource
    private ServiceMain serviceMain;

    @Resource
    private ServiceTracks serviceTracks;


    @GetMapping("/music")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Получение случайной песни")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    @ApiResponse(responseCode = "200", description = "Получить музыку")
    public ResponseEntity<?> findMusicInPlaylist() {
        TracksDTO tracksDTO = serviceTracks.getRandomMusic();
        return ResponseEntity.ok(tracksDTO);
    }






}
