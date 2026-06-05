package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.UserDTO;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static kz.alken1t.backend.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceUserTest {

    @Mock
    private RepositoryUser repositoryUser;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void findByIdReturnsNullWhenUserMissing() {
        ServiceUser serviceUser = new ServiceUser(repositoryUser);
        when(repositoryUser.findById(99L)).thenReturn(Optional.empty());

        assertThat(serviceUser.findById(99L, List.of(), List.of(), List.of())).isNull();
    }

    @Test
    void findByIdMapsUserToDto() {
        ServiceUser serviceUser = new ServiceUser(repositoryUser);
        User user = user(1L, "alex@mail.ru", "alex");
        when(repositoryUser.findById(1L)).thenReturn(Optional.of(user));

        UserDTO dto = serviceUser.findById(1L, List.of(), List.of(), List.of());

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("alex");
        assertThat(dto.getImg()).isEqualTo("favorite.png");
    }

    @Test
    void getUserFromAuthenticationFindsUserByAuthenticatedEmail() {
        ServiceUser serviceUser = new ServiceUser(repositoryUser);
        User user = user(1L, "alex@mail.ru", "alex");
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("alex@mail.ru", "password"));
        when(repositoryUser.findByEmail("alex@mail.ru")).thenReturn(Optional.of(user));

        assertThat(serviceUser.getUserFromAuthentication()).isSameAs(user);
    }

    @Test
    void findByEmailWithExplicitUserReturnsNullForNullUser() {
        ServiceUser serviceUser = new ServiceUser(repositoryUser);

        assertThat(serviceUser.findByEmail(null, List.of(), List.of(), List.of())).isNull();
    }
}
