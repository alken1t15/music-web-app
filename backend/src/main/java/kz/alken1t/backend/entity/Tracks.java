package kz.alken1t.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "tracks")
@Getter
@Setter
public class Tracks {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    //Название трека
    private String title;
    //Длительность (в секундах)
    @Column(name = "duration_sec")
    private int  durationSec;
    //Номер трека в альбоме
    @Column(name = "track_number")
    private int trackNumber;
    //Ссылка на аудиофайл
    @Column(name = "audio_url")
    private String audioUrl;
    //Ссылка на обложку музыки
    @Column(name = "cover_url")
    private String coverUrl;
    //Загружен пользователем?
    @Column(name = "is_user_uploaded")
    private boolean isUserUploaded;
    @ManyToOne
    @JoinColumn(name = "album_id")
    private Albums album;
    @OneToMany(mappedBy = "track")
    private List<PlaylistTracks> playlistTracks;

}