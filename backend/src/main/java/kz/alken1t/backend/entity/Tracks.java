package kz.alken1t.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "tracks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Tracks {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    //Название трека
    private String title;
    //Длительность (в секундах)
    @Column(name = "duration_sec")
    private double  durationSec;
    //Номер трека в альбоме
    @Column(name = "track_number")
    private Integer trackNumber;
    //Ссылка на аудиофайл
    @Column(name = "audio_url")
    private String audioUrl;
    //Ссылка на обложку музыки
    @Column(name = "cover_url")
    private String coverUrl;
    //Загружен пользователем?
    @Column(name = "is_user_uploaded")
    private boolean isUserUploaded;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    @Column(name = "audio_sha256", length = 64)
    private String audioSha256;

    @ManyToOne
    @JoinColumn(name = "album_id")
    private Albums album;
    @OneToMany(mappedBy = "track")
    private List<PlaylistTracks> playlistTracks;

    public Tracks(String title, double durationSec, String audioUrl, String coverUrl, boolean isUserUploaded) {
        this.title = title;
        this.durationSec = durationSec;
        this.audioUrl = audioUrl;
        this.coverUrl = coverUrl;
        this.isUserUploaded = isUserUploaded;
    }
}