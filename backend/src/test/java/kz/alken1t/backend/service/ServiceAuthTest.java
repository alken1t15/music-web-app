package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.UserRegisterDTO;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.exception.ErrorRegistration;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static kz.alken1t.backend.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceAuthTest {

    @Mock
    private RepositoryUser repositoryUser;

    @Mock
    private RepositoryPlaylist repositoryPlaylist;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ServiceIdenticon serviceIdenticon;

    @InjectMocks
    private ServiceAuth serviceAuth;

    @Test
    void registerCreatesUserWithEncodedPasswordAndFavoritePlaylist() {
        UserRegisterDTO dto = new UserRegisterDTO("alex", "raw-password", "alex@mail.ru", LocalDate.of(2000, 1, 1), "Kazakhstan");
        when(passwordEncoder.encode("raw-password")).thenReturn("encoded-password");
        when(repositoryUser.findByEmail("alex@mail.ru")).thenReturn(Optional.empty());
        when(repositoryUser.findByUsername("alex")).thenReturn(Optional.empty());
        when(serviceIdenticon.createUserIdenticon("alex", "alex@mail.ru")).thenReturn("identicon-alex.png");

        ResponseEntity<String> response = serviceAuth.register(dto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("Пользователь зарегистрирован");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(repositoryUser).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getPassword()).isEqualTo("encoded-password");
        assertThat(userCaptor.getValue().getRole()).isEqualTo("user");
        assertThat(userCaptor.getValue().getImage()).isEqualTo("identicon-alex.png");

        ArgumentCaptor<Playlists> playlistCaptor = ArgumentCaptor.forClass(Playlists.class);
        verify(repositoryPlaylist).save(playlistCaptor.capture());
        assertThat(playlistCaptor.getValue().getTitle()).isEqualTo("Понравившиеся");
        assertThat(playlistCaptor.getValue().getCoverUrl()).isEqualTo("default.png");
        assertThat(playlistCaptor.getValue().isFavorites()).isTrue();
        assertThat(playlistCaptor.getValue().getIsPublic()).isFalse();
        assertThat(playlistCaptor.getValue().getUser()).isSameAs(userCaptor.getValue());
    }

    @Test
    void registerThrowsWhenEmailAlreadyExists() {
        UserRegisterDTO dto = new UserRegisterDTO("alex", "raw-password", "alex@mail.ru", LocalDate.of(2000, 1, 1), "Kazakhstan");
        when(passwordEncoder.encode("raw-password")).thenReturn("encoded-password");
        when(repositoryUser.findByEmail("alex@mail.ru")).thenReturn(Optional.of(user(1L, "alex@mail.ru", "alex")));

        assertThatThrownBy(() -> serviceAuth.register(dto)).isInstanceOf(ErrorRegistration.class);

        verify(repositoryUser, never()).save(org.mockito.ArgumentMatchers.any());
        verify(repositoryPlaylist, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void registerThrowsWhenUsernameAlreadyExists() {
        UserRegisterDTO dto = new UserRegisterDTO("alex", "raw-password", "alex@mail.ru", LocalDate.of(2000, 1, 1), "Kazakhstan");
        when(passwordEncoder.encode("raw-password")).thenReturn("encoded-password");
        when(repositoryUser.findByEmail("alex@mail.ru")).thenReturn(Optional.empty());
        when(repositoryUser.findByUsername("alex")).thenReturn(Optional.of(user(1L, "other@mail.ru", "alex")));

        assertThatThrownBy(() -> serviceAuth.register(dto)).isInstanceOf(ErrorRegistration.class);

        verify(repositoryUser, never()).save(org.mockito.ArgumentMatchers.any());
        verify(repositoryPlaylist, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
