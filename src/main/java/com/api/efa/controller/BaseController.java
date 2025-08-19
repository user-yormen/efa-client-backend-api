package com.api.efa.controller;

import com.api.efa.domain.BaseEntity;
import com.api.efa.dto.BaseResponse;
import com.api.efa.exception.DuplicateResourceException;
import com.api.efa.exception.NotFoundException;
import com.api.efa.exception.ValidationException;
import com.api.efa.service.common.BaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.Serializable;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Base controller with common functionality for all API endpoints.
 */
@Slf4j
//@RestControllerAdvice
//public abstract class BaseController<T extends BaseEntity<ID>, ID extends Serializable, DTO> {
//public abstract class BaseController<T, ID, DTO> {
//
//
//
//        /**
//     * Get the service instance for this controller.
//     * @return the service instance
//     */
//    protected abstract BaseService<T, ID, ?> getService();
//    /**
//     * Get the mapper instance for converting between entity and DTO.
//     * @return the mapper instance
//     */
//    protected abstract BaseMapper<T, DTO> getMapper();
//
//
//    // Common CRUD endpoints
//
//    @GetMapping("/{id}")
//    public ResponseEntity<BaseResponse<DTO>> getById(@PathVariable ID id) {
//        T entity = getService().findById(id);
//        return success(getMapper().toDto(entity));
//    }
//
//    @GetMapping
//    public ResponseEntity<BaseResponse<Page<DTO>>> getAll(Pageable pageable) {
//        Page<T> page = getService().findAll(pageable);
//        return success(page.map(getMapper()::toDto));
//    }
//
//    @PostMapping
//    public ResponseEntity<BaseResponse<DTO>> create(@Valid @RequestBody DTO dto) {
//        T entity = getMapper().toEntity(dto);
//        T savedEntity = getService().save(entity);
//        return ResponseEntity
//                .created(getLocation(savedEntity.getId()))
//                .body(BaseResponse.success(getMapper().toDto(savedEntity)));
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<BaseResponse<DTO>> update(
//            @PathVariable ID id,
//            @Valid @RequestBody DTO dto) {
//        T entity = getService().findById(id);
//        getMapper().updateEntityFromDto(dto, entity);
//        T updatedEntity = getService().save(entity);
//        return success(getMapper().toDto(updatedEntity));
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> delete(@PathVariable ID id) {
//        getService().deleteById(id);
//        return ResponseEntity.noContent().build();
//    }
public abstract class BaseController<T, ID, DTO> {
    protected abstract BaseService<T, ID, DTO> getService();

    @PostMapping
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Saved Successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Access Denied to resource"),
            @ApiResponse(responseCode = "409", description = "Duplicate request"),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded")})
    public ResponseEntity<DTO> save(@Valid @RequestBody DTO dto) {
        return ResponseEntity.ok(getService().save(dto));
    }

    @PutMapping("/{id}")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Updated Successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Access Denied to resource"),
            @ApiResponse(responseCode = "409", description = "Duplicate request"),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded")})
    public ResponseEntity<DTO> update(@PathVariable ID id, @Valid @RequestBody DTO dto) {
        return ResponseEntity.ok(getService().update(id, dto));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Saved Successfully with files"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Access Denied to resource"),
            @ApiResponse(responseCode = "409", description = "Duplicate request"),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded")})
    public ResponseEntity<DTO> saveWithFiles(
            @RequestPart("dto") @Valid DTO dto,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {

        DTO savedDto = getService().save(dto);

        if (files != null && !files.isEmpty()) {
            savedDto = handleFileUpload(savedDto, files);
        }

        return ResponseEntity.ok(savedDto);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Updated Successfully with files"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Access Denied to resource"),
            @ApiResponse(responseCode = "409", description = "Duplicate request"),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded")})
    public ResponseEntity<DTO> updateWithFiles(
            @PathVariable ID id,
            @RequestPart("dto") @Valid DTO dto,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {

        DTO updatedDto = getService().update(id, dto);

        if (files != null && !files.isEmpty()) {
            updatedDto = handleFileUpload(updatedDto, files);
        }

        return ResponseEntity.ok(updatedDto);
    }

    @Operation(
            summary = "Get by a given ID",
            description = "Load details",
            security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/{id}")
    public ResponseEntity<DTO> findByIdToDTO(@PathVariable ID id) {
        return ResponseEntity.ok(getService().findByIdToDTO(id));
    }

    @GetMapping
    public ResponseEntity<Page<DTO>> list(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(getService().list(pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<DTO>> search(
            @RequestParam String query,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(getService().search(query, pageable));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable ID id) {
        getService().deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> count() {
        return ResponseEntity.ok(getService().count());
    }

    protected DTO handleFileUpload(DTO dto, List<MultipartFile> files) {
        // Default implementation does nothing with files
        // Child controllers can override this to implement specific file handling logic
        return dto;
    }

    // Helper methods

    protected URI getLocation(ID id) {
        return ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
    }

    /**
     * Create a success response with the given data.
     *
     * @param <T>  the type of the data
     * @param data the data to include in the response
     * @return a ResponseEntity with a success response
     */
    protected <T> ResponseEntity<BaseResponse<T>> success(T data) {
        return ResponseEntity.ok(BaseResponse.success(data));
    }

    /**
     * Create a success response with a message and no data.
     *
     * @param message the success message
     * @return a ResponseEntity with a success response
     */
    protected <T> ResponseEntity<BaseResponse<T>> success(String message) {
        return ResponseEntity.ok(BaseResponse.success(message, null));
    }

    /**
     * Create a success response with data and a custom message.
     *
     * @param <T>     the type of the data
     * @param message the success message
     * @param data    the data to include in the response
     * @return a ResponseEntity with a success response
     */
    protected <T> ResponseEntity<BaseResponse<T>> success(String message, T data) {
        return ResponseEntity.ok(BaseResponse.success(message, data));
    }

    /**
     * Create a created (201) response with the given data.
     *
     * @param <T>  the type of the data
     * @param uri  the URI of the created resource
     * @param data the data to include in the response
     * @return a ResponseEntity with a created response
     */
    protected <T> ResponseEntity<BaseResponse<T>> created(String uri, T data) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header("Location", uri)
                .body(BaseResponse.success("Resource created successfully", data));
    }

    /**
     * Create a no content (204) response.
     *
     * @return a ResponseEntity with no content
     */
    protected ResponseEntity<Void> noContent() {
        return ResponseEntity.noContent().build();
    }

    // Exception handlers

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public BaseResponse<Void> handleNotFoundException(NotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return BaseResponse.<Void>builder()
                .success(false)
                .message(ex.getMessage())
                .build();
    }

    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public BaseResponse<Void> handleValidationException(ValidationException ex) {
        log.warn("Validation failed: {}", ex.getMessage());
        return BaseResponse.<Void>builder()
                .success(false)
                .message(ex.getMessage())
                .build();
    }

    @ExceptionHandler(DuplicateResourceException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public BaseResponse<Void> handleDuplicateResourceException(DuplicateResourceException ex) {
        log.warn("Duplicate resource: {}", ex.getMessage());
        return BaseResponse.<Void>builder()
                .success(false)
                .message(ex.getMessage())
                .build();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public BaseResponse<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        log.warn("Method argument validation failed: {}", ex.getMessage());
        
        Map<String, String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() != null ? 
                                fieldError.getDefaultMessage() : "Invalid value"
                ));
        
        return BaseResponse.<Map<String, String>>builder()
                .success(false)
                .message("Validation failed")
                .data(errors)
                .build();
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public BaseResponse<Map<String, String>> handleConstraintViolationException(ConstraintViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMessage());
        
        Map<String, String> errors = new HashMap<>();
        ex.getConstraintViolations().forEach(violation -> {
            String field = violation.getPropertyPath().toString();
            errors.put(field, violation.getMessage());
        });
        
        return BaseResponse.<Map<String, String>>builder()
                .success(false)
                .message("Validation failed")
                .data(errors)
                .build();
    }

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public BaseResponse<Map<String, String>> handleBindException(BindException ex) {
        log.warn("Binding error: {}", ex.getMessage());
        
        Map<String, String> errors = ex.getBindingResult().getAllErrors().stream()
                .filter(error -> error instanceof FieldError)
                .map(error -> (FieldError) error)
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() != null ? fieldError.getDefaultMessage() : ""
                ));
        
        return BaseResponse.<Map<String, String>>builder()
                .success(false)
                .message("Validation failed")
                .data(errors)
                .build();
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public BaseResponse<Void> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.warn("Method argument type mismatch: {}", ex.getMessage());
        String error = String.format("Parameter '%s' has an invalid value: '%s'. %s", 
                ex.getName(), ex.getValue(), ex.getMostSpecificCause().getMessage());
        return BaseResponse.<Void>builder()
                .success(false)
                .message(error)
                .build();
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public BaseResponse<Void> handleMissingServletRequestParameter(MissingServletRequestParameterException ex) {
        log.warn("Missing servlet request parameter: {}", ex.getMessage());
        String error = String.format("Parameter '%s' is missing", ex.getParameterName());
        return BaseResponse.<Void>builder()
                .success(false)
                .message(error)
                .build();
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public BaseResponse<Void> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        log.warn("Message not readable: {}", ex.getMessage());
        return BaseResponse.<Void>builder()
                .success(false)
                .message("Malformed JSON request")
                .build();
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    public BaseResponse<Void> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        log.warn("Media type not supported: {}", ex.getMessage());
        return BaseResponse.<Void>builder()
                .success(false)
                .message("Unsupported media type")
                .build();
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public BaseResponse<Void> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        log.warn("Method not allowed: {}", ex.getMessage());
        return BaseResponse.<Void>builder()
                .success(false)
                .message("Method not allowed")
                .build();
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public BaseResponse<Void> handleAuthenticationException(AuthenticationException ex) {
        log.warn("Authentication failed: {}", ex.getMessage());
        return BaseResponse.<Void>builder()
                .success(false)
                .message("Authentication failed: " + ex.getMessage())
                .build();
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public BaseResponse<Void> handleAccessDeniedException(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        return BaseResponse.<Void>builder()
                .success(false)
                .message("Access denied: " + ex.getMessage())
                .build();
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public BaseResponse<Void> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        log.error("Data integrity violation: {}", ex.getMessage(), ex);
        return BaseResponse.<Void>builder()
                .success(false)
                .message("Data integrity violation")
                .build();
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public BaseResponse<Void> handleAllUncaughtException(Exception ex) {
        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);
        return BaseResponse.<Void>builder()
                .success(false)
                .message("An unexpected error occurred")
                .build();
    }
}
