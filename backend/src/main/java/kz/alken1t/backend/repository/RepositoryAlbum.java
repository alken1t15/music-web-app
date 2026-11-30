package kz.alken1t.backend.repository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import kz.alken1t.backend.entity.Albums;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Repository
public interface RepositoryAlbum extends JpaRepository<Albums, Long> {
    Slice<Albums> findByTitleContainingIgnoreCase(String query, Pageable pageable);

    boolean existsByCoverUrlIgnoreCase(String filename);


    List<Albums> findAllByArtistId(Long id);

}