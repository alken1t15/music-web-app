package kz.alken1t.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import kz.alken1t.backend.dto.UserAuthDTO;
import kz.alken1t.backend.dto.UserRegisterDTO;
import kz.alken1t.backend.security.JWTUtil;
import kz.alken1t.backend.security.UserDetailsServiceImpl;
import kz.alken1t.backend.service.ServiceAuth;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ControllerSecurity.class)
@AutoConfigureMockMvc(addFilters = false)
class ControllerSecurityWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ServiceAuth serviceAuth;

    @MockitoBean
    private JWTUtil jwtUtil;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void registerDelegatesValidRequestToService() throws Exception {
        UserRegisterDTO dto = new UserRegisterDTO("alex", "password", "alex@mail.ru", LocalDate.of(2000, 1, 1), "Kazakhstan");
        when(serviceAuth.register(any(UserRegisterDTO.class))).thenReturn(org.springframework.http.ResponseEntity.ok("Пользователь зарегистрирован"));

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Пользователь зарегистрирован"));

        var captor = forClass(UserRegisterDTO.class);
        verify(serviceAuth).register(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo("alex");
        assertThat(captor.getValue().getEmail()).isEqualTo("alex@mail.ru");
        assertThat(captor.getValue().getBirthdate()).isEqualTo(LocalDate.of(2000, 1, 1));
    }

    @Test
    void registerReturnsBadRequestForInvalidPayload() throws Exception {
        UserRegisterDTO dto = new UserRegisterDTO("", "", "not-email", null, "");

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations").isArray());
    }

    @Test
    void authenticateReturnsGeneratedJwtToken() throws Exception {
        UserAuthDTO dto = new UserAuthDTO("alex@mail.ru", "password");
        UserDetails details = new User("alex@mail.ru", "password", List.of());
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new TestingAuthenticationToken("alex@mail.ru", "password"));
        when(userDetailsService.loadUserByUsername("alex@mail.ru")).thenReturn(details);
        when(jwtUtil.generateToken(details)).thenReturn("jwt-token");

        mockMvc.perform(post("/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("jwt-token"));

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtil).generateToken(details);
    }
}
