package kz.alken1t.backend;

import kz.alken1t.backend.entity.Albums;
import kz.alken1t.backend.entity.PlaylistTracks;
import kz.alken1t.backend.entity.Playlists;
import kz.alken1t.backend.entity.Tracks;
import kz.alken1t.backend.entity.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

public final class TestFixtures {
    private TestFixtures() {
    }

    public static User user(Long id, String email, String username) {
        User user = new User(username, "encoded-password", "user", email, LocalDate.of(2000, 1, 1), "Kazakhstan", "favorite.png");
        user.setId(id);
        user.setCreatedAt(LocalDate.of(2024, 1, 1));
        return user;
    }

    public static Playlists playlist(Long id, String title, boolean isPublic, User user) {
        Playlists playlist = new Playlists(title, isPublic, "cover.jpg", LocalDate.of(2024, 1, 1), user);
        playlist.setId(id);
        playlist.setPlaylistTracks(new ArrayList<>());
        return playlist;
    }

    public static Tracks track(Long id, String title) {
        Tracks track = new Tracks(title, 180, title.toLowerCase() + ".mp3", "cover.jpg", false);
        track.setId(id);
        return track;
    }

    public static PlaylistTracks playlistTrack(Playlists playlist, Tracks track, int order) {
        PlaylistTracks playlistTrack = new PlaylistTracks(playlist, track, LocalDateTime.of(2024, 1, 1, 12, 0));
        playlistTrack.setTrackOrder(order);
        return playlistTrack;
    }

    public static Albums album(Long id, String title) {
        Albums album = new Albums(title, "album.jpg", LocalDate.of(2024, 1, 1));
        album.setId(id);
        return album;
    }
}
