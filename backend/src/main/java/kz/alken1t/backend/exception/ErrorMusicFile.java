package kz.alken1t.backend.exception;

public class ErrorMusicFile extends RuntimeException {
    public ErrorMusicFile(String message) {
        super(message);
    }
}
