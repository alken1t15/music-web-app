package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.Album;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositoryAlbum extends JpaRepository<Album, Long> {

}
