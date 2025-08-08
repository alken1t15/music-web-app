package kz.alken1t.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "artists")
@Getter
@Setter
@NoArgsConstructor
public class Artists {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String bio;
    @Column(name = "image_url")
    private String imageUrl;
    @Column(name = "created_at")
    private LocalDate createdAt;
    @OneToMany(mappedBy = "artist")
    private List<Albums> albums;
}