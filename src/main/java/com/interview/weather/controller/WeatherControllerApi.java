package com.interview.weather.controller;

import com.interview.weather.controller.response.WeatherResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;

public interface WeatherControllerApi {

  @Operation(summary = "Get weather information", description = "Get weather information in japanese cities")
  @ApiResponse(responseCode = "500", description = "Internal Error")
  @ApiResponse(responseCode = "404", description = "Bad request")
  @ApiResponse(responseCode = "403", description = "Forbidden")
  @ApiResponse(responseCode = "200", description = "Success", content = @Content(
      schema = @Schema(implementation = WeatherResponse.class),
      mediaType = MediaType.APPLICATION_JSON_VALUE
  ))
  WeatherResponse getWeather(@PathVariable("city") String city);

}
