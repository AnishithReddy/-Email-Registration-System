package com.example.registration.exception;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mail.MailException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import com.example.registration.dto.ApiResponse;
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger=LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse> handleIllegalArgument(IllegalArgumentException exception) {
        ApiResponse response=new ApiResponse(false, exception.getMessage(), null);
        return ResponseEntity.badRequest().body(response);
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse> handleResponseStatus(ResponseStatusException exception) {
        String message=exception.getReason()!=null?exception.getReason():"The requested operation could not be completed.";
        ApiResponse response=new ApiResponse(false, message, null);
        return ResponseEntity.status(exception.getStatusCode()).body(response);
    }
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ApiResponse> handleDuplicateEmail(DuplicateEmailException exception) {
        ApiResponse response=new ApiResponse(false, exception.getMessage(), null);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handleValidationException(MethodArgumentNotValidException exception) {
        String message=exception.getBindingResult().getFieldErrors().stream().findFirst().map(error -> error.getDefaultMessage()).orElse("Invalid request data.");
        ApiResponse response=new ApiResponse(false,message,null);
        return ResponseEntity.badRequest().body(response);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse> handleInvalidRequestBody(HttpMessageNotReadableException exception) {
        ApiResponse response=new ApiResponse(false, "Invalid or malformed request body.", null);
        return ResponseEntity.badRequest().body(response);
    }
    @ExceptionHandler(MailException.class)
    public ResponseEntity<ApiResponse> handleMailException(MailException exception) {
        logger.error("Email delivery failed.", exception);
        ApiResponse response=new ApiResponse(false,"Email could not be sent. Please try again later.",null);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleGeneralException(Exception exception) {
        logger.error("An unexpected application error occurred.", exception);
        ApiResponse response=new ApiResponse(false,"An unexpected error occurred. Please try again later.",null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}