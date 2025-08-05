package kz.alken1t.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "album_music")
@Getter
@Setter
public class AlbumMusic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "music_id", referencedColumnName = "id")
    private Music music;

    @ManyToOne(optional = false)
    @JoinColumn(name = "album_id", referencedColumnName = "id")
    private Album album;

    @Column(nullable = false)
    private int ord;

}