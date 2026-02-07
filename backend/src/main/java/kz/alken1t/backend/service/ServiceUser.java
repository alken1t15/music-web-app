package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.AlbumDTO;
import kz.alken1t.backend.dto.PlaylistDTO;
import kz.alken1t.backend.dto.UserDTO;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryUser;
import lombok.AllArgsConstructor;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.modelmapper.internal.bytebuddy.build.HashCodeAndEqualsPlugin;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@AllArgsConstructor
public class ServiceUser {
    private RepositoryUser repositoryUser;

    public UserDTO findById(Long id, List<PlaylistDTO> playlistDTOs, List<AlbumDTO> albumDTOs, List<PlaylistDTO> playlistCustom) {
        User user = repositoryUser.findById(id).orElse(null);
        if (user == null) return null;
        return returnUserDto(user, playlistDTOs, albumDTOs,playlistCustom);
    }

    public UserDTO findByEmail(List<PlaylistDTO> playlistDTOs, List<AlbumDTO> albumDTOs, List<PlaylistDTO> playlistCustom) {
        User user = getUserFromAuthentication();
        if (user == null) return null;
        return returnUserDto(user, playlistDTOs, albumDTOs,playlistCustom);
    }

    public UserDTO findByEmail(User user, List<PlaylistDTO> playlistDTOs, List<AlbumDTO> albumDTOs, List<PlaylistDTO> playlistCustom) {
        if (user == null) return null;
        return returnUserDto(user, playlistDTOs, albumDTOs,playlistCustom);
    }


    public UserDTO returnUserDto(User user, List<PlaylistDTO> playlistDTOs, List<AlbumDTO> albumDTOs, List<PlaylistDTO> playlistCustom) {
        return new UserDTO(user.getId(), user.getUsername(), user.getImage(), playlistCustom, albumDTOs, playlistDTOs);
    }

    public User getUserFromAuthentication() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        String email = securityContext.getAuthentication().getName();
        return repositoryUser.findByEmail(email).orElseThrow();
    }
}