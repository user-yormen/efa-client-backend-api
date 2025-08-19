package com.api.efa.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

/**
 * Generic response wrapper for API responses.
 *
 * @param <T> the type of the data included in the response
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BaseResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private Instant timestamp;

    /**
     * Creates a successful response with default message and provided data.
     * @param data The response data
     * @return A successful response with the provided data
     * @param <T> The type of the response data
     */
    public static <T> BaseResponse<T> success(T data) {
        return success("Success", data);
    }

    /**
     * Creates a successful response with custom message and data.
     * @param message The success message
     * @param data The response data
     * @return A successful response with the provided message and data
     * @param <T> The type of the response data
     */
    public static <T> BaseResponse<T> success(String message, T data) {
        return BaseResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Creates an error response with the provided message.
     * @param message The error message
     * @return An error response with the provided message
     * @param <T> The type of the response data
     */
    public static <T> BaseResponse<T> error(String message) {
        return BaseResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(Instant.now())
                .build();
    }
}
