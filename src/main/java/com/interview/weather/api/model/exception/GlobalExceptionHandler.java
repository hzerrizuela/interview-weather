package com.interview.weather.api.model.exception;

import com.interview.weather.api.model.JsonErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  @ExceptionHandler(
      value = {
          HttpClientErrorException.class,
          ExternalAPIException.class,
          IllegalArgumentException.class,
          HttpServerErrorException.class,
      })
  protected ResponseEntity<JsonErrorResponse> handleDataLayerException(
      RuntimeException ex, WebRequest request) {
    String bodyOfResponse = ex.getLocalizedMessage();
    JsonErrorResponse response = new JsonErrorResponse();
    response.addError(bodyOfResponse);
    return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
  }


  @ExceptionHandler(
      value = {
          CityNotSupportedException.class,
      })
  protected ResponseEntity<JsonErrorResponse> handleNotFound(RuntimeException ex, WebRequest request) {
    String bodyOfResponse = ex.getLocalizedMessage();
    JsonErrorResponse response = new JsonErrorResponse();
    // append generic error message
    response.addError(bodyOfResponse);
    return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
  }

}
