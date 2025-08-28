package kz.alken1t.backend.controllers;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import kz.alken1t.backend.dto.UserDTO;
import kz.alken1t.backend.service.ServiceUser;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@AllArgsConstructor
@Tag(name = "Контролер пользователь", description = "Получение пользователя и его данных")
public class ControllerUser {
    private ServiceUser serviceUser;

    @GetMapping("/{id}")
    @Operation(summary = "Получение пользователя", description = "Получение профиля пользователя")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    public ResponseEntity<?> profile(@PathVariable @NotNull @Min(0) @Parameter(description = "айди пользователя", required = true, example = "1") Long id) {
        UserDTO userDTO = serviceUser.findById(id);
        if (userDTO == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(userDTO);
    }

    @GetMapping("/me")
    @Operation(summary = "Получение свои данные", description = "Получение своего профиля")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    @ApiResponse(responseCode = "403", description = "Отказано в доступе")
    public ResponseEntity<?> profile() {
        SecurityContext context = SecurityContextHolder.getContext();
        UserDTO userDTO = serviceUser.findByName(context.getAuthentication().getName());
        if (userDTO == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(userDTO);
    }
}