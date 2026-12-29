package kz.alken1t.backend.security;

import jakarta.annotation.Resource;
import jakarta.servlet.DispatcherType;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Resource
    private JWTFilter filter;

    /**
     * Configures stateless JWT authentication.
     * Register, login and Swagger endpoints remain public; all application endpoints require authentication.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, CustomAuthEntryPoint entryPoint) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/authenticate","/register","/v3/**","/swagger-ui/**").permitAll()
                        // The original export request authenticates before opening the CSV stream.
                        .requestMatchers(request -> request.getDispatcherType() == DispatcherType.ASYNC
                                && "GET".equals(request.getMethod())
                                && request.getRequestURI().equals(request.getContextPath() + "/history/export")).permitAll()
                        .requestMatchers(HttpMethod.GET, "/file/stream/*").permitAll()
                        .requestMatchers(HttpMethod.HEAD, "/file/stream/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/admin/files/cleanup").hasRole("admin")
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // JWTFilter must run before username/password authentication to fill SecurityContext from token.
                .addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex.authenticationEntryPoint(entryPoint))
                .build();
    }

    /**
     * Password encoder used for registration and login password verification.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Exposes Spring Security AuthenticationManager for the login controller/service.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();

    }
}
