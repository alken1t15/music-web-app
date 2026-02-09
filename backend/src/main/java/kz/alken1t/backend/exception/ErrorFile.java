package kz.alken1t.backend.exception;

public class ErrorFile extends RuntimeException {
    public ErrorFile(String message) {
        super(message);
    }
}
