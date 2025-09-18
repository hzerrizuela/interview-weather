package com.interview.weather.api.model;

import lombok.Data;

@Data
public class OpenWeatherMapResponse {

  private Weather[] weather;
  private Main main;

  @Data
  public static class Weather {
    private Integer id;
    private String main;
    private String description;

  }

  @Data
  public static class Main {
    private double temp;
    private int humidity;

  }
}