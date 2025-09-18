package com.interview.weather.controller.response;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Getter
public class WeatherResponse {

  private String city;
  private double temperatureCelsius;
  private int humidity;
  private String description;

  public WeatherResponse(String city, double temperatureCelsius, int humidity, String description) {
    this.city = city;
    this.temperatureCelsius = temperatureCelsius;
    this.humidity = humidity;
    this.description = description;
  }

}