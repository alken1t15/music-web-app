package kz.alken1t.backend.repository;

import kz.alken1t.backend.entity.TrackLike;
import kz.alken1t.backend.entity.TrackLikeId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RepositoryTrackLikes extends JpaRepository<TrackLike, TrackLikeId> {
    @Query("""
            select l from TrackLike l join fetch l.track t left join t.uploadedBy u
            where l.id.userId = :userId and
            """ + RepositoryTracks.VISIBLE + " order by l.likedAt desc, l.id.trackId desc")
    Slice<TrackLike> findVisibleLikes(Long userId, String email, Pageable pageable);
}
