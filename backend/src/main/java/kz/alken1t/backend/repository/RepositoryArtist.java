package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.Artists;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryArtist extends JpaRepository<Artists, Long> {
    Slice<Artists> findByUsernameContainingIgnoreCase(String query, Pageable pageable);

    boolean existsByImageUrlIgnoreCase(String filename);

}
