package kz.alken1t.backend.repository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import kz.alken1t.backend.entity.Albums;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Repository
public interface RepositoryAlbum extends JpaRepository<Albums, Long> {

    List<Albums> findAllByArtistId(Long id);

}