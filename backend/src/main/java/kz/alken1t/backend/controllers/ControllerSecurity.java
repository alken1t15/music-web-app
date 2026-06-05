package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import kz.alken1t.backend.dto.UserAuthDTO;
import kz.alken1t.backend.dto.UserRegisterDTO;
import kz.alken1t.backend.security.JWTUtil;
import kz.alken1t.backend.security.UserDetailsServiceImpl;
import kz.alken1t.backend.service.ServiceAuth;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
@Tag(name = "Контролер авторизация или регистрация пользователя", description = "Авторизация или регистрация пользователя")
public class ControllerSecurity {
    private final ServiceAuth serviceAuth;
    private final JWTUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsServiceImpl userDetailsService;


    /**
     * Public endpoint for account creation.
     * Validation errors and duplicate email/username errors are formatted by ControllerAdvice.
     */
    @PostMapping("/register")
    @Operation(summary = "Регистрация пользователя", description = "Позволяет зарегистрировать пользователя")
    @ApiResponse(responseCode = "403", description = "Были отправлены неверные данные")
    @ApiResponse(responseCode = "409", description = "Email или username уже заняты")
    @ApiResponse(responseCode = "200", description = "Пользователь зарегистрирован")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegisterDTO user) {
        return serviceAuth.register(user);
    }

    /**
     * Public login endpoint.
     * Spring Security verifies credentials first; JWT is generated only after successful authentication.
     */
    @PostMapping("/authenticate")
    @Operation(summary = "Авторизация пользователя", description = "Позволяет получить токен")
    @ApiResponse(responseCode = "403", description = "Были отправлены неверные данные")
    @ApiResponse(responseCode = "200", description = "Пользователь был авторизован")
    public ResponseEntity<String> createJwtToken(@Valid @RequestBody UserAuthDTO user) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword())
        );
        return ResponseEntity.ok(jwtUtil.generateToken(userDetailsService.loadUserByUsername(user.getEmail())));
    }

}
