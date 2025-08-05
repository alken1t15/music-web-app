package kz.alken1t.backend.service;

import jakarta.annotation.Resource;
import kz.alken1t.backend.dto.UserAuthDTO;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ServiceAuth {
    @Resource
    private RepositoryUser repositoryUser;

    @Resource
    private PasswordEncoder passwordEncoder;

    public void register(UserAuthDTO userAuthDTO) {
        userAuthDTO.setPassword(passwordEncoder.encode(userAuthDTO.getPassword()));
        User user = new User();
        user.setName(userAuthDTO.getName());
        user.setEmail(userAuthDTO.getEmail());
        user.setPassword(userAuthDTO.getPassword());
        user.setRole("USER");
        repositoryUser.save(user);
    }
}
