package com.cavelagna.infra;

import com.cavelagna.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    private ResponseEntity<GlobalErrorMessage> handleResourceNotFound(ResourceNotFoundException e){
        return buildResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(InvalidArgumentException.class)
    private ResponseEntity<GlobalErrorMessage> handleInvalidArgument(InvalidArgumentException e){
        return buildResponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(DuplicateResourceException.class)
    private ResponseEntity<GlobalErrorMessage> handleDuplicateResource(DuplicateResourceException e){
        return buildResponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    private ResponseEntity<GlobalErrorMessage> handleBusiness(BusinessException e){
        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    private ResponseEntity<GlobalErrorMessage> handleDataIntegrity(DataIntegrityViolationException e){
        log.warn("Data integrity violation: {}", e.getMostSpecificCause().getMessage());
        return buildResponse(HttpStatus.CONFLICT, "Data integrity violation");
    }

    @ExceptionHandler(Exception.class)
    private ResponseEntity<GlobalErrorMessage> handleException(Exception e){
        log.error("Unexpected error.", e);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected internal server error");
    }

    private ResponseEntity<GlobalErrorMessage> buildResponse(HttpStatus status, String message){
        return ResponseEntity.status(status).body(new GlobalErrorMessage(status, message));
    }
}
