package com.interview.weather.service;

import com.interview.weather.api.model.OpenWeatherMapResponse;
import com.interview.weather.api.model.exception.CityNotSupportedException;
import com.interview.weather.api.model.exception.ExternalAPIException;
import com.interview.weather.controller.response.WeatherResponse;
import com.interview.weather.util.OpenWeatherMapProperties;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@Slf4j
public class WeatherService {

  private final RestTemplate restTemplate;
  private final String apiKey;
  private final String urlExternal;
  private final List<String> supportedCities;
  private final String country;

  public WeatherService(OpenWeatherMapProperties properties,
                        RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
    this.apiKey = properties.getApi().getKey();
    this.urlExternal = properties.getApi().getUrl();
    this.supportedCities = properties.getSupportedCities();
    this.country = properties.getCountry();
  }

  /**
   *
   * @param city
   * @return
   */
  public WeatherResponse getWeather(String city) {
    if (city == null) {
      throw new IllegalArgumentException("City cannot be null");
    }

    String cityNormalized = city.trim();

    if (supportedCities.stream().noneMatch(c -> c.equalsIgnoreCase(cityNormalized))) {
      log.warn("City not supported: {}", city);
      throw new CityNotSupportedException("City not supported: " + city);
    }

    String url = UriComponentsBuilder
        .fromHttpUrl(urlExternal)
        .queryParam("q", cityNormalized + "," + country)
        .queryParam("appid", apiKey)
        .queryParam("units", "metric")
        .toUriString();

    OpenWeatherMapResponse body = restTemplate.getForObject(url, OpenWeatherMapResponse.class);
    if (body == null) {
      throw new ExternalAPIException();
    }

    double temp = body.getMain().getTemp();
    int humidity = body.getMain().getHumidity();
    String description = body.getWeather() != null && body.getWeather().length > 0
        ? getWeatherDescription(body)
        : "Unknown";

    return new WeatherResponse(cityNormalized, temp, humidity, description);
  }

  /**
   *
   * @param body - Based on body ids return a description
   * @return
   * @see - https://openweathermap.org/weather-conditions
   */
  private String getWeatherDescription(OpenWeatherMapResponse body) {
    final Integer id = body.getWeather()[0].getId();
    return switch (id) {
      case Integer i when (i >= 200 && i < 300) -> "Thunderstorm";
      case Integer i when (i >= 300 && i < 400) -> "Drizzle";
      case Integer i when (i >= 500 && i < 600) -> "Rainy";
      case Integer i when (i >= 600 && i < 700) -> "Snowy";
      case Integer i when (i >= 700 && i < 800) -> "Atmosphere";
      case Integer i when (i == 800) -> "Clear";
      case Integer i when (i > 800 && i < 900) -> "Cloudy";
      default -> body.getWeather()[0].getDescription();
    };
  }

}
