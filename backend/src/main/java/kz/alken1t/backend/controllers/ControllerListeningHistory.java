package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import kz.alken1t.backend.dto.ListeningEventRequest;
import kz.alken1t.backend.dto.ListeningHistoryResponse;
import kz.alken1t.backend.service.ServiceListeningHistory;
import kz.alken1t.backend.service.ServiceUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
@Validated
@Tag(name = "История прослушиваний")
@SecurityRequirement(name = "JWT")
public class ControllerListeningHistory {
    private final ServiceListeningHistory history;
    private final ServiceUser users;

    @PostMapping
    @Operation(summary = "Записать событие прослушивания", description = "Вызывается клиентом после прослушивания. Время устанавливает сервер.")
    @ApiResponse(responseCode = "204", description = "Событие записано")
    @ApiResponse(responseCode = "400", description = "Некорректные параметры события")
    @ApiResponse(responseCode = "404", description = "Трек не найден")
    public ResponseEntity<Void> record(@Valid @RequestBody ListeningEventRequest event) {
        history.record(users.getUserFromAuthentication().getId(), event);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Мои последние прослушивания", description = "События от новых к старым. Нумерация страниц начинается с 0.")
    @ApiResponse(responseCode = "400", description = "Некорректные параметры страницы")
    public ListeningHistoryResponse recent(@RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page,
                                          @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return history.recent(users.getUserFromAuthentication().getId(), page, size);
    }
}
