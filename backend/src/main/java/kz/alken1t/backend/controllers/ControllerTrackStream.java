package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.constraints.Positive;
import kz.alken1t.backend.service.ServiceFile;
import kz.alken1t.backend.service.ServiceTrackStream;
import kz.alken1t.backend.service.ServiceUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@Validated
public class ControllerTrackStream {
    private final ServiceTrackStream streams;
    private final ServiceUser users;
    private final ServiceFile files;

    @GetMapping("/tracks/{trackId}/stream-ticket")
    @SecurityRequirement(name = "JWT")
    @Operation(summary = "Выдать временный билет для потокового воспроизведения трека")
    public ResponseEntity<ServiceTrackStream.Ticket> ticket(@PathVariable @Positive Long trackId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(streams.issue(trackId, users.getUserFromAuthentication()));
    }

    @GetMapping("/file/stream/{trackId}")
    @Operation(summary = "Выдать MP3 или его диапазон по временному билету")
    public ResponseEntity<?> stream(@PathVariable @Positive Long trackId,
                                    @RequestParam(required = false) String ticket,
                                    @RequestHeader HttpHeaders headers) throws IOException {
        return files.streamAudio(streams.filename(trackId, ticket), headers);
    }
}
