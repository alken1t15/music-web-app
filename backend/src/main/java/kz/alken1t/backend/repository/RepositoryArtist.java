package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.Artists;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryArtist extends JpaRepository<Artists, Long> {
}
