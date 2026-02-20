package kz.alken1t.backend.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ErrorRegistration extends RuntimeException {

    private String message;

    private String field;
    public ErrorRegistration(String message, String field) {
        this.message = message;
        this.field = field;
    }

    public ErrorRegistration(String message) {
        super(message);
    }
}
