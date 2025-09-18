package com.interview.weather.api.model.exception;

public class CityNotSupportedException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public CityNotSupportedException(String msg) {
    super(msg);
  }
}
