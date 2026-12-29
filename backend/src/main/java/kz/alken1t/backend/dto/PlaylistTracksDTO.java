package kz.alken1t.backend.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class PlaylistTracksDTO {
    private Long playlistTrackId;
    private boolean canEditTrack;
    private TracksDTO track;
    private LocalDateTime addedAt;
    private Integer trackOrder;

    public PlaylistTracksDTO(LocalDateTime addedAt, Integer trackOrder) {
        this.addedAt = addedAt;
        this.trackOrder = trackOrder;
    }
}
