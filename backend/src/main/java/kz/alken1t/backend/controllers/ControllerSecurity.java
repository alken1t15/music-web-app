package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import kz.alken1t.backend.dto.UserAuthDTO;
import kz.alken1t.backend.dto.UserRegisterDTO;
import kz.alken1t.backend.security.JWTUtil;
import kz.alken1t.backend.security.UserDetailsServiceImpl;
import kz.alken1t.backend.service.ServiceAuth;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@Tag(name = "Контролер авторизация или регистрация пользователя", description = "Авторизация или регистрация пользователя")
public class ControllerSecurity {
    @Resource
    private ServiceAuth serviceAuth;
    @Resource
    private JWTUtil jwtUtil;
    @Resource
    private AuthenticationManager authenticationManager;
    @Resource
    private UserDetailsServiceImpl userDetailsService;


    @PostMapping("/register")
    @Operation(summary = "Регистрация пользователя", description = "Позволяет зарегистрировать пользователя")
    @ApiResponse(responseCode = "403", description = "Были отправлены неверные данные")
    @ApiResponse(responseCode = "409", description = "Email или username уже заняты")
    @ApiResponse(responseCode = "200", description = "Пользователь зарегистрирован")
    public ResponseEntity<String> registerUser(@Valid @RequestBody UserRegisterDTO user) {
        return serviceAuth.register(user);
    }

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