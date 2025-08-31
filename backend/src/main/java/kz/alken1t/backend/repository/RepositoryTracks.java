package kz.alken1t.backend.repository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import kz.alken1t.backend.entity.Tracks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepositoryTracks extends JpaRepository<Tracks, Long> {


}
