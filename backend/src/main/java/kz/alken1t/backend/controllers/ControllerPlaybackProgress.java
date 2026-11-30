package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import kz.alken1t.backend.dto.PlaybackProgressRequest;
import kz.alken1t.backend.dto.PlaybackProgressResponse;
import kz.alken1t.backend.service.ServicePlaybackProgress;
import kz.alken1t.backend.service.ServiceUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/playback/progress")
@RequiredArgsConstructor
@SecurityRequirement(name = "JWT")
public class ControllerPlaybackProgress {
    private final ServicePlaybackProgress progress;
    private final ServiceUser users;

    @GetMapping
    @Operation(summary = "Получить текущую позицию воспроизведения",
            description = "До первой записи ревизия равна 0. Позиция скрывается, если трек больше недоступен.")
    public PlaybackProgressResponse current() {
        return progress.current(users.getUserFromAuthentication());
    }

    @PutMapping
    @Operation(summary = "Обновить позицию воспроизведения", description = "Передайте последнюю полученную ревизию.")
    @ApiResponse(responseCode = "409", description = "Позиция уже обновлена. Загрузите текущую ревизию.")
    public PlaybackProgressResponse update(@Valid @RequestBody PlaybackProgressRequest request) {
        return progress.update(users.getUserFromAuthentication(), request);
    }
}
