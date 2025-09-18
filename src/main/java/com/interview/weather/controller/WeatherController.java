package com.interview.weather.controller;

import com.interview.weather.controller.response.WeatherResponse;
import com.interview.weather.service.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("api/weather/v1")
public class WeatherController implements WeatherControllerApi {

  private final WeatherService weatherService;


  @GetMapping("/{city}")
  @ResponseStatus(HttpStatus.OK)
  public WeatherResponse getWeather(@PathVariable("city") String city) {
    return weatherService.getWeather(city);
  }
}