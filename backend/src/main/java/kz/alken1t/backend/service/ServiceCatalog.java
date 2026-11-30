package kz.alken1t.backend.service;

import kz.alken1t.backend.dto.CatalogSearchResponse;
import kz.alken1t.backend.dto.CatalogSearchResponse.Item;
import kz.alken1t.backend.repository.RepositoryAlbum;
import kz.alken1t.backend.repository.RepositoryArtist;
import kz.alken1t.backend.repository.RepositoryTracks;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ServiceCatalog {
    private final RepositoryTracks tracks;
    private final RepositoryAlbum albums;
    private final RepositoryArtist artists;

    @Transactional(readOnly = true)
    public CatalogSearchResponse search(String query, CatalogSearchResponse.Type type, int page, int size, String email) {
        var results = switch (type) {
            case TRACK -> tracks.searchVisible(query, email, PageRequest.of(page, size))
                    .map(track -> new Item(track.getId(), track.getTitle(), track.getCoverUrl()));
            case ALBUM -> albums.findByTitleContainingIgnoreCase(query,
                            PageRequest.of(page, size, Sort.by(Sort.Order.asc("title").ignoreCase(), Sort.Order.asc("id"))))
                    .map(album -> new Item(album.getId(), album.getTitle(), album.getCoverUrl()));
            case ARTIST -> artists.findByUsernameContainingIgnoreCase(query,
                            PageRequest.of(page, size, Sort.by(Sort.Order.asc("username").ignoreCase(), Sort.Order.asc("id"))))
                    .map(artist -> new Item(artist.getId(), artist.getUsername(), artist.getImageUrl()));
        };
        return new CatalogSearchResponse(type, results.getContent(), page, size, results.hasNext());
    }
}
