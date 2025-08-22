package kz.alken1t.backend.security;

import jakarta.annotation.Resource;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryUser;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Component
public class UserDetailsServiceImpl implements UserDetailsService
{
    @Resource
    private RepositoryUser repositoryUser;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = repositoryUser.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException(username));
        return new UserDetailsImp(user);
    }
}