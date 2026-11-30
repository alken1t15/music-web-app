package kz.alken1t.backend.dto;

import java.util.List;

public record CatalogSearchResponse(Type type, List<Item> items, int page, int size, boolean hasNext) {
    public enum Type { TRACK, ALBUM, ARTIST }
    public record Item(Long id, String name, String imageUrl) {}
}
