package kz.alken1t.backend.dto;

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
    private String name;
    private List<Playlists> playlists;
}