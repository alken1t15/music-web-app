package kz.alken1t.backend.exception;

public class ErrorImgFile extends RuntimeException {
    public ErrorImgFile(String message) {
        super(message);
    }
}