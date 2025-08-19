package com.api.efa.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Exception thrown when a validation error occurs.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ValidationException extends RuntimeException {

    private final List<String> errors = new ArrayList<>();

    /**
     * Constructs a new ValidationException with the specified detail message.
     *
     * @param message the detail message
     */
    public ValidationException(String message) {
        super(message);
        this.errors.add(message);
    }

    /**
     * Constructs a new ValidationException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
        this.errors.add(message);
    }

    /**
     * Constructs a new ValidationException with a list of error messages.
     *
     * @param errors the list of error messages
     */
    public ValidationException(List<String> errors) {
        super(String.join(", ", errors));
        this.errors.addAll(errors);
    }

    /**
     * Get the list of validation errors.
     *
     * @return the list of validation errors
     */
    public List<String> getErrors() {
        return errors;
    }

    /**
     * Add a validation error to the list of errors.
     *
     * @param error the error message to add
     */
    public void addError(String error) {
        this.errors.add(error);
    }

    /**
     * Check if there are any validation errors.
     *
     * @return true if there are validation errors, false otherwise
     */
    public boolean hasErrors() {
        return !this.errors.isEmpty();
    }
}
