package kz.alken1t.backend;

import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryTracks;
import kz.alken1t.backend.repository.RepositoryUser;
import kz.alken1t.backend.security.JWTFilter;
import kz.alken1t.backend.service.ServiceAuth;
import kz.alken1t.backend.service.ServiceFile;
import kz.alken1t.backend.service.ServicePlaylist;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.security.web.SecurityFilterChain;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BackendApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void applicationContextStartsWithCoreBeans() {
        assertThat(applicationContext).isNotNull();
        assertThat(applicationContext.getBean(ServiceAuth.class)).isNotNull();
        assertThat(applicationContext.getBean(ServicePlaylist.class)).isNotNull();
        assertThat(applicationContext.getBean(ServiceFile.class)).isNotNull();
        assertThat(applicationContext.getBean(RepositoryUser.class)).isNotNull();
        assertThat(applicationContext.getBean(RepositoryPlaylist.class)).isNotNull();
        assertThat(applicationContext.getBean(RepositoryTracks.class)).isNotNull();
    }

    @Test
    void securityInfrastructureStarts() {
        assertThat(applicationContext.getBean(SecurityFilterChain.class)).isNotNull();
        assertThat(applicationContext.getBean(JWTFilter.class)).isNotNull();
    }
}
