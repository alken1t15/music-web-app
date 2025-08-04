package kz.alken1t.backend.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ServiceFile {
    @Value("${file.path.img}")
    private String img;
    @Value("${file.path.music}")
    private String music;

    public Path getFile(String filename) {
        String[] str = filename.split("\\.");
        if (str.length > 1) {
            System.out.println(str[1]);
            if (str[1].equals("mp3")) {
                return Paths.get(music + filename);
            } else if (str[1].equals("png")) {
                return Paths.get(img + filename);
            } else {
                return null;
            }
        } else {
            return null;
        }
    }
}