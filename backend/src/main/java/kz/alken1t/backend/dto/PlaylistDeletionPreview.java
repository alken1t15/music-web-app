package kz.alken1t.backend.dto;

import java.util.List;

public record PlaylistDeletionPreview(List<Upload> uploads) {
    public record Upload(Long trackId, String title, List<PlaylistUsage> otherPlaylists, long privatePlaylists) {}
    public record PlaylistUsage(Long id, String title) {}
}
