package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.UserDTO;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryUser;
import lombok.AllArgsConstructor;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.modelmapper.internal.bytebuddy.build.HashCodeAndEqualsPlugin;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@AllArgsConstructor
public class ServiceUser {
    private RepositoryUser repositoryUser;

    public UserDTO findById(Long id) {
        User user = repositoryUser.findById(id).orElse(null);
        if (user == null) return null;
        return returnUserDto(user);
    }

    public UserDTO findByName(String name) {
        User user = repositoryUser.findByEmail(name).orElse(null);
        if (user == null) return null;
        return returnUserDto(user);
    }


    public UserDTO returnUserDto(User user) {
        user.getPlaylists().forEach(playlist -> {
            playlist.setUser(null);
        });
        Collections.sort(user.getPlaylists());
        user.getPlaylists().forEach(playlist -> {
            playlist.setPlaylistTracks(null);
        });
        return new UserDTO(user.getId(), user.getUsername(), user.getImage(), user.getPlaylists());
    }

    public User getUserFromAuthentication() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        String email = securityContext.getAuthentication().getName();
        return repositoryUser.findByEmail(email).orElseThrow();
    }
}