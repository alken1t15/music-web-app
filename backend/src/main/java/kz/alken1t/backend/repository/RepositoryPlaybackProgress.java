package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.PlaybackProgress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryPlaybackProgress extends JpaRepository<PlaybackProgress, Long> {}
