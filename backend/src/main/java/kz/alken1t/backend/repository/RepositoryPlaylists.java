package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.Playlists;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryPlaylists extends JpaRepository<Playlists,Long> {
}
