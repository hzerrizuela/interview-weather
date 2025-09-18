package com.interview.weather.api.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

@Getter
@JsonInclude(Include.NON_EMPTY)
public class JsonErrorResponse {
  private List<Object> errors;

  public void addError(Object error) {
    if (errors == null) {
      this.errors = new ArrayList<>();
    }
    this.errors.add(error);
  }
}
