package kz.alken1t.backend.service;

import jakarta.annotation.Resource;
import kz.alken1t.backend.dto.UserAuthDTO;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryAlbum;
import kz.alken1t.backend.repository.RepositoryPlaylists;
import kz.alken1t.backend.repository.RepositoryUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class ServiceAuth {
    @Resource
    private RepositoryUser repositoryUser;

    @Resource
    private RepositoryPlaylists repositoryPlaylists;

    @Resource
    private PasswordEncoder passwordEncoder;

    public void register(UserAuthDTO userAuthDTO) {
        userAuthDTO.setPassword(passwordEncoder.encode(userAuthDTO.getPassword()));
        User user = new User(userAuthDTO.getUsername(), userAuthDTO.getPassword(), "user", userAuthDTO.getEmail(), userAuthDTO.getBirthdate(), userAuthDTO.getCountry());
        user.setCreatedAt(LocalDate.now());
        repositoryUser.save(user);
        Playlists playlist = new Playlists("Favorite", false, "favorite.png", LocalDate.now(), user);
        repositoryPlaylists.save(playlist);
    }
}