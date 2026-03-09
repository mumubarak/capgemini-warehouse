package com.capgemini.warehouse.exception;

/** Runtime exception thrown when loading data from JSON fails validation or cannot be applied. */
public class DataLoadException extends RuntimeException {
  public DataLoadException(String message) {
    super(message);
  }

  public DataLoadException(String message, Throwable cause) {
    super(message, cause);
  }
}
