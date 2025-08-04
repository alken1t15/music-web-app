package kz.alken1t.backend.controllers;

import kz.alken1t.backend.security.ServiceFile;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/file")
@AllArgsConstructor
public class ControllerFile {
    private final ServiceFile serviceFile;

    @GetMapping("/get/{filename:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) throws IOException {

        Path path = serviceFile.getFile(filename);
        if (path == null) {
            return ResponseEntity.notFound().build();
        }
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new UrlResource(path.toUri());

        return ResponseEntity.ok()
                .contentType(Files.probeContentType(path) != null ?
                        MediaType.parseMediaType(Files.probeContentType(path)) :
                        MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}