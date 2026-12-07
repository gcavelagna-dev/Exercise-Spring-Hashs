package com.cavelagna.infra;

import com.cavelagna.exception.BusinessException;
import com.cavelagna.exception.DuplicateResourceException;
import com.cavelagna.exception.InvalidArgumentException;
import com.cavelagna.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<GlobalErrorMessage> handleResourceNotFound(ResourceNotFoundException e){
        return buildResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(InvalidArgumentException.class)
    public ResponseEntity<GlobalErrorMessage> handleInvalidArgument(InvalidArgumentException e){
        return buildResponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<GlobalErrorMessage> handleDuplicateResource(DuplicateResourceException e){
        return buildResponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<GlobalErrorMessage> handleBusiness(BusinessException e){
        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<GlobalErrorMessage> handleDataIntegrity(DataIntegrityViolationException e){
        log.warn("Data integrity violation: {}", e.getMostSpecificCause().getMessage());
        return buildResponse(HttpStatus.CONFLICT, "Data integrity violation");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GlobalErrorMessage> handleValidation(MethodArgumentNotValidException e){
        String errors = e.getBindingResult().getFieldErrors().stream().map(err -> err.getField() + ": " + err.getDefaultMessage()).collect(Collectors.joining("; "));
        return buildResponse(HttpStatus.BAD_REQUEST, errors);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalErrorMessage> handleException(Exception e){
        log.error("Unexpected error.", e);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected internal server error");
    }

    private ResponseEntity<GlobalErrorMessage> buildResponse(HttpStatus status, String message){
        return ResponseEntity.status(status).body(new GlobalErrorMessage(status, message));
    }
}
