package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.UserDTO;
import kz.alken1t.backend.entity.Album;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryUser;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ServiceUser {
    private RepositoryUser repositoryUser;

    public UserDTO findById(Long id) {
        User user = repositoryUser.findById(id).orElse(null);
        if (user == null) return null;
        user.getAlbumsCreate().forEach(album -> {
            album.setUser(null);
            album.setAlbumMusics(null);
            album.setMusics(null);
        });
        return new UserDTO(user.getName(), user.getAlbumsCreate(), user.getAlbumsAdd());
    }
}