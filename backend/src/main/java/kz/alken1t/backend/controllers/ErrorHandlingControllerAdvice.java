package kz.alken1t.backend.controllers;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import kz.alken1t.backend.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ControllerAdvice
public class ErrorHandlingControllerAdvice {

    /**
     * Handles validation errors thrown by constraints on request parameters and path variables.
     */
    @ResponseBody
    @ExceptionHandler(ConstraintViolationException.class)
    @ApiResponse(description = "Были отправлены не корректные данные",responseCode = "400")
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationErrorResponse onConstraintValidationException(
            ConstraintViolationException e
    ) {
        final List<Violation> violations = e.getConstraintViolations().stream()
                .map(
                        violation -> new Violation(
                                violation.getPropertyPath().toString(),
                                violation.getMessage()
                        )
                )
                .collect(Collectors.toList());
        return new ValidationErrorResponse(violations);
    }

    /**
     * Handles validation errors from request bodies and form DTOs.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ApiResponse(description = "Были отправлены не корректные данные",responseCode = "400")
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ValidationErrorResponse onMethodArgumentNotValidException(
            MethodArgumentNotValidException e
    ) {
        final List<Violation> violations = e.getBindingResult().getFieldErrors().stream()
                .map(error -> new Violation(error.getField(), error.getDefaultMessage()))
                .collect(Collectors.toList());
        return new ValidationErrorResponse(violations);
    }

    /**
     * Converts image upload errors into a field-level API response.
     */
    @ExceptionHandler(ErrorImgFile.class)
    @ApiResponse(description = "Были отправлены не корректные данные",responseCode = "409")
    @ResponseStatus(HttpStatus.CONFLICT)
    @ResponseBody
    public ValidationErrorResponse errorImgFile(
            ErrorImgFile e
    ) {
        final List<Violation> violations = new ArrayList<>();
        violations.add(new Violation("image",e.getMessage()));
        return new ValidationErrorResponse(violations);
    }

    /**
     * Converts audio upload errors into a field-level API response.
     */
    @ExceptionHandler(ErrorMusicFile.class)
    @ApiResponse(description = "Были отправлены не корректные данные",responseCode = "409")
    @ResponseStatus(HttpStatus.CONFLICT)
    @ResponseBody
    public ValidationErrorResponse errorMusicFile(
            ErrorMusicFile e
    ) {
        final List<Violation> violations = new ArrayList<>();
        violations.add(new Violation("audio",e.getMessage()));
        return new ValidationErrorResponse(violations);
    }

    /**
     * Converts audio metadata processing errors into a field-level API response.
     */
    @ExceptionHandler(ErrorMusicTime.class)
    @ApiResponse(description = "Были отправлены не корректные данные",responseCode = "400")
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ValidationErrorResponse errorMusicTime(
            ErrorMusicTime e
    ) {
        final List<Violation> violations = new ArrayList<>();
        violations.add(new Violation("audio",e.getMessage()));
        return new ValidationErrorResponse(violations);
    }

    /**
     * Converts common file access errors into a field-level API response.
     */
    @ExceptionHandler(ErrorFile.class)
    @ApiResponse(description = "Были отправлены не корректные данные",responseCode = "400")
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ValidationErrorResponse errorFile(
            ErrorFile e
    ) {
        final List<Violation> violations = new ArrayList<>();
        violations.add(new Violation("file",e.getMessage()));
        return new ValidationErrorResponse(violations);
    }

    /**
     * Returns the exact registration field that failed uniqueness checks.
     */
    @ExceptionHandler(ErrorRegistration.class)
    @ApiResponse(description = "Были отправлены данные которые используются",responseCode = "409")
    @ResponseStatus(HttpStatus.CONFLICT)
    @ResponseBody
    public ValidationErrorResponse errorFile(
            ErrorRegistration e
    ) {
        final List<Violation> violations = new ArrayList<>();
        violations.add(new Violation(e.getField(),e.getMessage()));
        return new ValidationErrorResponse(violations);
    }

}
