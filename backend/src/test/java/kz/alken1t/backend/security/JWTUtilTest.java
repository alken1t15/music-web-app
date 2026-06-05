package kz.alken1t.backend.security;

import kz.alken1t.backend.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JWTUtilTest {

    @Test
    void generateTokenContainsUsernameAndValidatesForSameUser() {
        JWTUtil jwtUtil = jwtUtil(86_400_000L);
        UserDetails details = new UserDetailsImp(new User("alex@mail.ru", "password", "user"));

        String token = jwtUtil.generateToken(details);

        assertThat(token).isNotBlank();
        assertThat(jwtUtil.getUsernameFromToken(token)).isEqualTo("alex@mail.ru");
        assertThat(jwtUtil.validateToken(token, details)).isTrue();
    }

    @Test
    void validateTokenReturnsFalseForAnotherUser() {
        JWTUtil jwtUtil = jwtUtil(86_400_000L);
        UserDetails owner = new UserDetailsImp(new User("owner@mail.ru", "password", "user"));
        UserDetails another = new UserDetailsImp(new User("another@mail.ru", "password", "user"));

        String token = jwtUtil.generateToken(owner);

        assertThat(jwtUtil.validateToken(token, another)).isFalse();
    }

    @Test
    void validateTokenReturnsFalseForExpiredToken() {
        JWTUtil jwtUtil = jwtUtil(-1L);
        UserDetails details = new UserDetailsImp(new User("owner@mail.ru", "password", "user"));

        String token = jwtUtil.generateToken(details);

        assertThat(jwtUtil.validateToken(token, details)).isFalse();
    }

    private JWTUtil jwtUtil(long expirationTime) {
        JWTUtil jwtUtil = new JWTUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "test-secret-key-for-jwt-tests-which-is-long-enough");
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", expirationTime);
        return jwtUtil;
    }
}
