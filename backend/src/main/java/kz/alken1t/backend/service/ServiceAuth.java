package kz.alken1t.backend.service;

import jakarta.annotation.Resource;
import kz.alken1t.backend.dto.UserRegisterDTO;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.exception.ErrorRegistration;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class ServiceAuth {
    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceAuth.class);
    @Resource
    private RepositoryUser repositoryUser;

    @Resource
    private RepositoryPlaylist repositoryPlaylists;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private ServiceIdenticon serviceIdenticon;

    /**
     * Registers a new user and creates the default "Favorite" playlist.
     * Email and username are checked separately so the API can return field-specific validation errors.
     */
    @Transactional
    public ResponseEntity<String> register(UserRegisterDTO userAuthDTO) {
        userAuthDTO.setPassword(passwordEncoder.encode(userAuthDTO.getPassword()));
        User userIsHave = repositoryUser.findByEmail(userAuthDTO.getEmail()).orElse(null);
        if (userIsHave != null) {
            LOGGER.warn("Попытка регистрации нового пользователя с занятым email {}", userAuthDTO.getEmail());
            throw new ErrorRegistration("Такой email уже занят","email");
        }
        userIsHave = repositoryUser.findByUsername(userAuthDTO.getUsername()).orElse(null);
        if (userIsHave != null) {
            LOGGER.warn("Попытка регистрации нового пользователя с занятым username {}", userAuthDTO.getUsername());
            throw new ErrorRegistration("Такой username уже занят","username");
        }
        String avatar = serviceIdenticon.createUserIdenticon(userAuthDTO.getUsername(), userAuthDTO.getEmail());
        User user = new User(userAuthDTO.getUsername(), userAuthDTO.getPassword(), "user", userAuthDTO.getEmail(), userAuthDTO.getBirthdate(), userAuthDTO.getCountry(), avatar);
        user.setCreatedAt(LocalDate.now());
        repositoryUser.save(user);

        // Every new account starts with a private default playlist for favorite tracks.
        Playlists playlist = new Playlists("Понравившиеся", false, "default.png", LocalDate.now(), user);
        playlist.setFavorites(true);
        repositoryPlaylists.save(playlist);
        LOGGER.info("Зарегистрирован новый пользователь c username: {}", userAuthDTO.getUsername());
        return ResponseEntity.ok("Пользователь зарегистрирован");
    }
}
