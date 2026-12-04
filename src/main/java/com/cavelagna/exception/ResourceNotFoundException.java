package com.cavelagna.exception;
//404
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

  public ResourceNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }
}
