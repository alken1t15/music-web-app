package kz.alken1t.backend.dto;

import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.entity.Playlists;
import lombok.*;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode
public class UserDTO {
    private Long id;
    private String name;
    private String img;
    private List<PlaylistDTO> playlists;
    private List<AlbumDTO> albumCustom;
    private List<PlaylistDTO> playlistCustom;
}