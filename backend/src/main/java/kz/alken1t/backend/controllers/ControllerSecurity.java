package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import kz.alken1t.backend.dto.UserAuthDTO;
import kz.alken1t.backend.security.JWTUtil;
import kz.alken1t.backend.security.UserDetailsServiceImpl;
import kz.alken1t.backend.service.ServiceAuth;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@Tag(name = "Контролер токена",description = "Авторизация или регистрация пользователя")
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
    @Operation(summary = "Регистрация пользователя",description = "Позволяет зарегистрировать пользователя")
    public ResponseEntity<String> registerUser(@RequestBody UserAuthDTO user) {
        serviceAuth.register(user);
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/authenticate")
    @Operation(summary = "Авторизация пользователя",description = "Позволяет получить токен")
    public ResponseEntity<String> createJwtToken(@RequestBody UserAuthDTO user) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword())
        );
        return ResponseEntity.ok(jwtUtil.generateToken(userDetailsService.loadUserByUsername(user.getEmail())));
    }

}