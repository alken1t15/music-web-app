package kz.alken1t.backend.service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import kz.alken1t.backend.entity.User;
import kz.alken1t.backend.repository.RepositoryUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Service
public class ServiceTrackStream {
    private static final Duration TTL = Duration.ofHours(1);
    private final ServiceTracks tracks;
    private final RepositoryUser users;
    private final SecretKey key;

    public ServiceTrackStream(ServiceTracks tracks, RepositoryUser users, @Value("${jwt_secret}") String secret) {
        this.tracks = tracks;
        this.users = users;
        try {
            // A media ticket must never be accepted as an authentication token.
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(("track-stream:v1:" + secret).getBytes(StandardCharsets.UTF_8));
            this.key = Keys.hmacShaKeyFor(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public record Ticket(String token, Instant expiresAt) {}

    public Ticket issue(Long trackId, User user) {
        tracks.visibleTrack(trackId, user);
        Instant expiresAt = Instant.now().plus(TTL);
        String token = Jwts.builder()
                .subject(trackId.toString())
                .claim("userId", user.getId())
                .expiration(Date.from(expiresAt))
                .signWith(key)
                .compact();
        return new Ticket(token, expiresAt);
    }

    public String filename(Long trackId, String ticket) {
        if (ticket == null || ticket.length() > 1024) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        Long userId;
        try {
            var claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(ticket).getPayload();
            if (!trackId.toString().equals(claims.getSubject())) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
            }
            userId = claims.get("userId", Long.class);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (userId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        var user = users.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        var file = tracks.visibleTrack(trackId, user).getAudioUrl();
        if (file == null || file.isBlank()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return file;
    }
}
