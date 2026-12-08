package cat.itacademy.s04.t02.n01.fruit_api_h2.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.context.request.WebRequest;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // 400 - Invalid JSON
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ApiError response = new ApiError(
                LocalDateTime.now(),
                status.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "INVALID_JSON",
                getRequestUri(request),
                null
        );

        return handleExceptionInternal(
                ex, response, headers, status, request
        );
    }

    // 405 - HTTP method not supported
    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ApiError response = new ApiError(
                LocalDateTime.now(),
                status.value(),
                HttpStatus.METHOD_NOT_ALLOWED.getReasonPhrase(),
                "METHOD_NOT_ALLOWED: " + ex.getMessage(),
                getRequestUri(request),
                null
        );

        return handleExceptionInternal(
                ex, response, headers, status, request
        );
    }

    // 400 - Spring MVC validation
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        ApiError response = new ApiError(
                LocalDateTime.now(),
                status.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "SPRING_MVC_VALIDATION_FAILED",
                getRequestUri(request),
                errors
        );

        return handleExceptionInternal(
                ex, response, headers, status, request
        );
    }

    // 400 - Jakarta validation
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleJakartaValidationException(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new HashMap<>();

        ex.getConstraintViolations().forEach(violation ->
                errors.put(
                        violation.getPropertyPath().toString(),
                        violation.getMessage()
                )
        );

        HttpStatus status = HttpStatus.BAD_REQUEST;

        ApiError response = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                "JAKARTA_VALIDATION_FAILED",
                request.getRequestURI(),
                errors
        );

        return ResponseEntity.status(status).body(response);
    }

    // 404 - Resource not found
    @ExceptionHandler(FruitNotFound.class)
    public ResponseEntity<ApiError> handleResourceNotFoundException(
            FruitNotFound ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.NOT_FOUND;

        ApiError response = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                "FRUIT_NOT_FOUND",
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(status).body(response);
    }

    // 400 - Illegal argument
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgumentException(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.BAD_REQUEST;

        ApiError response = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                "ILLEGAL_ARGUMENT: " + ex.getMessage(),
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(status).body(response);
    }

    // 409 - Resource already exists
    @ExceptionHandler(FruitAlreadyExists.class)
    public ResponseEntity<ApiError> handleResourceAlreadyExists(
            FruitAlreadyExists ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.CONFLICT;

        ApiError response = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                "FRUIT_ALREADY_EXISTS: " + ex.getMessage(),
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(status).body(response);
    }

    // 500 - Generic unexpected exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        ApiError response = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                "AN_UNEXPECTED_ERROR_OCCURRED",
                request.getRequestURI(),
                null
        );

        return ResponseEntity.status(status).body(response);
    }

    // Extract request URI from WebRequest
    private String getRequestUri(WebRequest request) {
        return request.getDescription(false).replace("uri=", "");
    }
}
