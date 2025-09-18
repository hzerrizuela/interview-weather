package com.interview.weather.api.model.exception;

public class ExternalAPIException extends RuntimeException {
  private static final long serialVersionUID = 1L;
  public static final String API_EXTERNAL = "Connection issues with external API";

  public ExternalAPIException() {
    super(API_EXTERNAL);
  }
}
