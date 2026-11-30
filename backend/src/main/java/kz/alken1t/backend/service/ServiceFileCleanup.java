package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.FileCleanupSummary;
import kz.alken1t.backend.entity.DeletedTrackFile;
import kz.alken1t.backend.entity.DeletedTrackFile.Failure;
import kz.alken1t.backend.repository.RepositoryAlbum;
import kz.alken1t.backend.repository.RepositoryArtist;
import kz.alken1t.backend.repository.RepositoryDeletedTrackFile;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryTracks;
import kz.alken1t.backend.repository.RepositoryUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceFileCleanup {
    private final RepositoryDeletedTrackFile queue;
    private final RepositoryTracks tracks;
    private final RepositoryPlaylist playlists;
    private final RepositoryAlbum albums;
    private final RepositoryArtist artists;
    private final RepositoryUser users;
    private final ServiceFile files;

    public void enqueueIfUnused(String filename) {
        if (filename == null || filename.equalsIgnoreCase("default.png") || isReferenced(filename)) {
            return;
        }
        var job = new DeletedTrackFile(filename, LocalDateTime.now(ZoneOffset.UTC));
        queue.save(job);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                attempt(job);
            }
        });
    }

    @Scheduled(fixedDelayString = "${file.cleanup.interval-ms:30000}",
            initialDelayString = "${file.cleanup.interval-ms:30000}")
    public void retryPendingFiles() {
        queue.findTop100ByCleanedAtIsNullAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAscFilenameAsc(
                LocalDateTime.now(ZoneOffset.UTC)).forEach(this::attempt);
    }

    public FileCleanupSummary summary() {
        long pending = 0;
        LocalDateTime oldest = null;
        var byFailure = new EnumMap<Failure, Long>(Failure.class);
        for (var group : queue.pendingGroups()) {
            pending += group.getTotal();
            if (group.getFailure() != null) {
                byFailure.put(group.getFailure(), group.getTotal());
            }
            if (group.getOldest() != null && (oldest == null || group.getOldest().isBefore(oldest))) {
                oldest = group.getOldest();
            }
        }
        var now = LocalDateTime.now(ZoneOffset.UTC);
        return new FileCleanupSummary(pending, oldest == null ? null : oldest.toInstant(ZoneOffset.UTC),
                oldest == null ? null : Math.max(0, Duration.between(oldest, now).getSeconds()), byFailure);
    }

    private void attempt(DeletedTrackFile job) {
        var now = LocalDateTime.now(ZoneOffset.UTC);
        var filename = job.getStorageName() == null ? job.getFilename() : job.getStorageName();
        Failure failure = null;
        try {
            if (isReferenced(filename)) {
                failure = Failure.STILL_REFERENCED;
            } else if (!files.deleteQueuedFile(filename, job.getStorageName() == null)) {
                failure = Failure.STORAGE_ERROR;
            }
        } catch (RuntimeException ex) {
            failure = Failure.UNEXPECTED_ERROR;
            log.warn("Не удалось удалить файл {}", filename, ex);
        }
        try {
            queue.finishAttempt(job.getFilename(), failure == null ? now : null, now.plusMinutes(1), failure);
        } catch (RuntimeException ex) {
            log.warn("Не удалось сохранить результат удаления файла {}", filename, ex);
        }
    }

    private boolean isReferenced(String filename) {
        if (filename.toLowerCase(Locale.ROOT).endsWith(".mp3")) {
            return tracks.existsByAudioUrlIgnoreCase(filename);
        }
        return tracks.existsByCoverUrlIgnoreCase(filename) || playlists.existsByCoverUrlIgnoreCase(filename)
                || albums.existsByCoverUrlIgnoreCase(filename) || artists.existsByImageUrlIgnoreCase(filename)
                || users.existsByImageIgnoreCase(filename);
    }
}
