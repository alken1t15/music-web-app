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
import kz.alken1t.backend.dto.ListeningStatisticsResponse;
import kz.alken1t.backend.service.ServiceListeningHistory;
import kz.alken1t.backend.service.ServiceUser;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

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
    @ApiResponse(responseCode = "409", description = "UUID уже использован с другими параметрами")
    public ResponseEntity<Void> record(@Valid @RequestBody ListeningEventRequest event) {
        history.record(users.getUserFromAuthentication().getId(), event);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/export", produces = "text/csv")
    @Operation(summary = "Выгрузить мою историю в CSV",
            description = "Даты from и to входят в период, время UTC.")
    @ApiResponse(responseCode = "200", description = "Файл CSV в UTF-8")
    @ApiResponse(responseCode = "400", description = "Некорректный период")
    public ResponseEntity<StreamingResponseBody> export(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        if (from.isAfter(to) || from.getYear() < 1 || to.getYear() > 9999) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некорректный период");
        }
        Long userId = users.getUserFromAuthentication().getId();
        StreamingResponseBody body = output -> history.exportCsv(userId, from.atStartOfDay(),
                to.plusDays(1).atStartOfDay(), new BufferedWriter(new OutputStreamWriter(output, StandardCharsets.UTF_8)));
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=listening-history.csv")
                .body(body);
    }

    @GetMapping("/stats")
    @Operation(summary = "Моя статистика прослушиваний",
            description = "Топ треков и артистов за указанное число суток по количеству событий.")
    @ApiResponse(responseCode = "400", description = "Некорректный период или лимит")
    public ListeningStatisticsResponse statistics(@RequestParam(defaultValue = "30") @Min(1) @Max(365) int days,
                                                   @RequestParam(defaultValue = "10") @Min(1) @Max(100) int limit) {
        return history.statistics(users.getUserFromAuthentication().getId(), days, limit);
    }

    @GetMapping
    @Operation(summary = "Мои последние прослушивания", description = "События от новых к старым. Нумерация страниц начинается с 0.")
    @ApiResponse(responseCode = "400", description = "Некорректные параметры страницы")
    public ListeningHistoryResponse recent(@RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page,
                                          @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return history.recent(users.getUserFromAuthentication().getId(), page, size);
    }
}
