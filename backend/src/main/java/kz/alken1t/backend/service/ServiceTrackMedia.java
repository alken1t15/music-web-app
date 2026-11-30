package kz.alken1t.backend.service;

import kz.alken1t.backend.repository.RepositoryDeletedTrackFile;
import kz.alken1t.backend.repository.RepositoryTracks;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ServiceTrackMedia {
    private final RepositoryTracks tracks;
    private final RepositoryDeletedTrackFile deletedFiles;

    public void checkAudio(String filename) {
        checkFilename(filename);
        if ((tracks.existsByAudioUrlIgnoreCase(filename) && !tracks.canStreamAudio(filename, viewerEmail()))
                || deletedFiles.existsById(filename.toLowerCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    public void checkImage(String filename) {
        checkFilename(filename);
        if ((!filename.equalsIgnoreCase("default.png") && tracks.existsByCoverUrlIgnoreCase(filename)
                && !tracks.canViewCover(filename, viewerEmail()))
                || deletedFiles.existsById(filename.toLowerCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private void checkFilename(String filename) {
        if (filename.contains("/") || filename.contains("\\") || filename.contains(":")
                || filename.endsWith(".") || filename.endsWith(" ") || filename.contains("~")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private String viewerEmail() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? null : authentication.getName();
    }
}
