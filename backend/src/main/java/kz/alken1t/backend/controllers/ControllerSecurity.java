package kz.alken1t.backend.controllers;

import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kz.alken1t.backend.dto.LoginAuth;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryUser;
import kz.alken1t.backend.security.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/login")
public class ControllerSecurity {
    @Autowired
    private JWTUtil jwtUtil;
    @Autowired
    private final AuthenticationManager authenticationManager;
    @Autowired
    private final RepositoryUser repositoryUser;

    public ControllerSecurity(JWTUtil jwtUtil, AuthenticationManager authenticationManager, RepositoryUser repositoryUser) {
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
        this.repositoryUser = repositoryUser;
    }

    @PostMapping("/jwt")
    public Map<String, Object> loginHandler(@RequestBody LoginAuth loginAuth) {
        if (StringUtils.isBlank(loginAuth.getLogin()) || StringUtils.isBlank(loginAuth.getPassword())) {
            throw new BadCredentialsException("Одно из полей пустое");
        }
        Authentication token = UsernamePasswordAuthenticationToken.unauthenticated(loginAuth.getLogin(), loginAuth.getPassword());
        Authentication authenticationResponse;
        try {
            authenticationResponse = this.authenticationManager.authenticate(token);
            System.out.println(authenticationResponse);
        } catch (NullPointerException e) {
            System.out.println("error");
            return null;
        }
        User user = repositoryUser.findByLogin(loginAuth.getLogin()).orElseThrow();
        String jwt = jwtUtil.generateToken(loginAuth.getLogin(), loginAuth.getPassword());
        user.setJwt(jwt);
        repositoryUser.save(user);
        HashMap<String, Object> hashMap = new HashMap<>();
        hashMap.put("jwt-token", jwt);
        hashMap.put("role", user.getRole());
        return hashMap;
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity errorAuthentication(BadCredentialsException ex) {
        return new ResponseEntity(ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }
}