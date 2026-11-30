package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import kz.alken1t.backend.dto.FileCleanupSummary;
import kz.alken1t.backend.service.ServiceFileCleanup;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "JWT")
public class ControllerFileCleanup {
    private final ServiceFileCleanup cleanup;

    @GetMapping("/admin/files/cleanup")
    @Operation(summary = "Состояние очереди удаления файлов", description = "Доступно роли admin.")
    public FileCleanupSummary summary() {
        return cleanup.summary();
    }
}
