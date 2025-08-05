package kz.alken1t.backend.controllers;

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
    public ResponseEntity<String> registerUser(@RequestBody UserAuthDTO user) {
        serviceAuth.register(user);
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/authenticate")
    public ResponseEntity<String> createJwtToken(@RequestBody UserAuthDTO user) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword())
        );
        return ResponseEntity.ok(jwtUtil.generateToken(userDetailsService.loadUserByUsername(user.getEmail())));
    }

}