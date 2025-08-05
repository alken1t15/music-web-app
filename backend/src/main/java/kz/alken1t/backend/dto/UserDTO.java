package kz.alken1t.backend.dto;

import kz.alken1t.backend.entity.Album;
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
    // Альбомы которые создал пользователь
    private List<Album> albumsCreate;
    // Альбомы которые добавил себе пользователь
    private List<Album> albumsAdd;
}