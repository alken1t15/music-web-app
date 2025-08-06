package kz.alken1t.backend.service;

import jakarta.annotation.Resource;
import kz.alken1t.backend.dto.UserAuthDTO;
import kz.alken1t.backend.entity.Album;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryAlbum;
import kz.alken1t.backend.repository.RepositoryUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class ServiceAuth {
    @Resource
    private RepositoryUser repositoryUser;

    @Resource
    private RepositoryAlbum repositoryAlbum;

    @Resource
    private PasswordEncoder passwordEncoder;

    public void register(UserAuthDTO userAuthDTO) {
        userAuthDTO.setPassword(passwordEncoder.encode(userAuthDTO.getPassword()));
        User user = new User();
        user.setName(userAuthDTO.getName());
        user.setEmail(userAuthDTO.getEmail());
        user.setPassword(userAuthDTO.getPassword());
        user.setRole("user");
        repositoryUser.save(user);
        Album album = new Album("Favorite","favorite.png", LocalDate.now(), user);
        repositoryAlbum.save(album);
    }
}
