package kz.alken1t.backend.service;

import kz.alken1t.backend.entity.DeletedTrackFile;
import kz.alken1t.backend.entity.DeletedTrackFile.Failure;
import kz.alken1t.backend.repository.RepositoryAlbum;
import kz.alken1t.backend.repository.RepositoryArtist;
import kz.alken1t.backend.repository.RepositoryDeletedTrackFile;
import kz.alken1t.backend.repository.RepositoryPlaylist;
import kz.alken1t.backend.repository.RepositoryTracks;
import kz.alken1t.backend.repository.RepositoryUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceFileCleanupTest {
    @Mock private RepositoryDeletedTrackFile queue;
    @Mock private RepositoryTracks tracks;
    @Mock private RepositoryPlaylist playlists;
    @Mock private RepositoryAlbum albums;
    @Mock private RepositoryArtist artists;
    @Mock private RepositoryUser users;
    @Mock private ServiceFile files;
    @InjectMocks private ServiceFileCleanup cleanup;

    @Test
    void queuesOriginalFilenameAndDeletesOnlyAfterCommit() {
        when(files.deleteQueuedFile("MixedCase.PNG", false)).thenReturn(true);
        TransactionSynchronizationManager.initSynchronization();
        try {
            cleanup.enqueueIfUnused("MixedCase.PNG");
            verifyNoInteractions(files);
            var job = ArgumentCaptor.forClass(DeletedTrackFile.class);
            verify(queue).save(job.capture());
            assertThat(job.getValue().getFilename()).isEqualTo("mixedcase.png");
            assertThat(job.getValue().getStorageName()).isEqualTo("MixedCase.PNG");
            TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
            verify(files).deleteQueuedFile("MixedCase.PNG", false);
            verify(queue).finishAttempt(eq("mixedcase.png"), any(LocalDateTime.class), any(LocalDateTime.class), isNull());
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void skipsDefaultAndSharedCover() {
        when(users.existsByImageIgnoreCase("Shared.png")).thenReturn(true);
        cleanup.enqueueIfUnused("DEFAULT.PNG");
        cleanup.enqueueIfUnused("Shared.png");
        verifyNoInteractions(queue, files);
    }

    @Test
    void failedJobIsRescheduledAndDoesNotBlockTheRestOfTheBatch() {
        var now = LocalDateTime.now();
        when(queue.findTop100ByCleanedAtIsNullAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAscFilenameAsc(any()))
                .thenReturn(List.of(new DeletedTrackFile("Unavailable.mp3", now), new DeletedTrackFile("Ready.png", now)));
        when(files.deleteQueuedFile("Unavailable.mp3", false)).thenThrow(new IllegalStateException("storage unavailable"));
        when(files.deleteQueuedFile("Ready.png", false)).thenReturn(true);

        cleanup.retryPendingFiles();

        verify(queue).finishAttempt(eq("unavailable.mp3"), isNull(), any(LocalDateTime.class), eq(Failure.UNEXPECTED_ERROR));
        verify(queue).finishAttempt(eq("ready.png"), any(LocalDateTime.class), any(LocalDateTime.class), isNull());
    }

    @Test
    void retryDoesNotDeleteFilesThatAreReferencedAgain() {
        var job = new DeletedTrackFile("Shared.mp3", LocalDateTime.now());
        when(queue.findTop100ByCleanedAtIsNullAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAscFilenameAsc(any()))
                .thenReturn(List.of(job));
        when(tracks.existsByAudioUrlIgnoreCase("Shared.mp3")).thenReturn(true);

        cleanup.retryPendingFiles();

        verifyNoInteractions(files);
        verify(queue).finishAttempt(eq("shared.mp3"), isNull(), any(LocalDateTime.class), eq(Failure.STILL_REFERENCED));
    }
}
