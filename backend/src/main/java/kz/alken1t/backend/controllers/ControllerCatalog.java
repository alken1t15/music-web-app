package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import kz.alken1t.backend.dto.CatalogSearchResponse;
import kz.alken1t.backend.service.ServiceCatalog;
import kz.alken1t.backend.service.ServiceUser;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequiredArgsConstructor
public class ControllerCatalog {
    private final ServiceCatalog catalog;
    private final ServiceUser users;

    @GetMapping("/catalog/search")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Поиск треков, альбомов или артистов",
            description = "Поиск подстроки без учёта регистра. Нумерация страниц начинается с 0.")
    public CatalogSearchResponse search(@RequestParam @NotBlank @Size(max = 100) String q,
            @RequestParam(defaultValue = "TRACK") CatalogSearchResponse.Type type,
            @RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return catalog.search(q.strip(), type, page, size, users.getUserFromAuthentication().getEmail());
    }
}
