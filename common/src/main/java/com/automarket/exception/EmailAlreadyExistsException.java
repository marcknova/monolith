package com.automarket.exception;

public class EmailAlreadyExistsException extends RuntimeException {

  public EmailAlreadyExistsException(String email) {
    super("Email '" + email + "' is registered");
  }

  public EmailAlreadyExistsException(String message, Throwable cause) {
    super(message, cause);
  }
}