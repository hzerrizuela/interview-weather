package com.interview.weather.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.interview.weather.api.model.OpenWeatherMapResponse;
import com.interview.weather.api.model.OpenWeatherMapResponse.Main;
import com.interview.weather.api.model.OpenWeatherMapResponse.Weather;
import com.interview.weather.api.model.exception.CityNotSupportedException;
import com.interview.weather.api.model.exception.ExternalAPIException;
import com.interview.weather.controller.response.WeatherResponse;
import com.interview.weather.util.OpenWeatherMapProperties;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WeatherServiceTest {

  @Mock
  private RestTemplate restTemplate;

  @Mock
  private OpenWeatherMapProperties properties;

  @Mock
  private OpenWeatherMapProperties.Api api;

  private WeatherService weatherService;

  private static final String API_KEY = "test-api-key";
  private static final String URL_EXTERNAL = "https://api.openweathermap.org/data/2.5/weather";
  private static final String COUNTRY = "JP";
  private static final List<String> SUPPORTED_CITIES = List.of("Kyoto", "Tokyo", "Fukuoka");

  @BeforeEach
  void setUp() {
    when(properties.getApi()).thenReturn(api);
    when(api.getKey()).thenReturn(API_KEY);
    when(api.getUrl()).thenReturn(URL_EXTERNAL);
    when(properties.getSupportedCities()).thenReturn(SUPPORTED_CITIES);
    when(properties.getCountry()).thenReturn(COUNTRY);

    weatherService = new WeatherService(properties, restTemplate);
  }

  @Test
  void shouldGetWeatherForSupportedCity() {
    
    String city = "Kyoto";
    OpenWeatherMapResponse mockResponse = createMockResponse(25.5, 60, 800);

    when(restTemplate.getForObject(any(String.class), eq(OpenWeatherMapResponse.class)))
        .thenReturn(mockResponse);

    
    WeatherResponse result = weatherService.getWeather(city);

    
    assertAll(
        () -> assertNotNull(result),
        () -> assertEquals("Kyoto", result.getCity()),
        () -> assertEquals(25.5, result.getTemperatureCelsius()),
        () -> assertEquals(60, result.getHumidity()),
        () -> assertEquals("Clear", result.getDescription())
    );

    verify(restTemplate).getForObject(
        contains("q=Kyoto,JP"),
        eq(OpenWeatherMapResponse.class)
    );
  }

  @Test
  void shouldHandleCityNameWithWhitespace() {
    
    String cityWithSpaces = "  Kyoto  ";
    OpenWeatherMapResponse mockResponse = createMockResponse(20.0, 55, 801);

    when(restTemplate.getForObject(any(String.class), eq(OpenWeatherMapResponse.class)))
        .thenReturn(mockResponse);

    
    WeatherResponse result = weatherService.getWeather(cityWithSpaces);

    
    assertEquals("Kyoto", result.getCity());
    verify(restTemplate).getForObject(
        contains("q=Kyoto,JP"),
        eq(OpenWeatherMapResponse.class)
    );
  }

  @Test
  void shouldThrowIllegalArgumentExceptionWhenCityIsNull() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> weatherService.getWeather(null)
    );

    assertEquals("City cannot be null", exception.getMessage());
    verifyNoInteractions(restTemplate);
  }

  @ParameterizedTest
  @ValueSource(strings = {"Paris", "London", "Miami"})
  void shouldThrowCityNotSupportedExceptionForUnsupportedCities(String unsupportedCity) {
    CityNotSupportedException exception = assertThrows(
        CityNotSupportedException.class,
        () -> weatherService.getWeather(unsupportedCity)
    );

    assertEquals("City not supported: " + unsupportedCity, exception.getMessage());
    verifyNoInteractions(restTemplate);
  }

  @Test
  void shouldBeCaseInsensitiveWhenCheckingSupportedCities() {
    String cityLowerCase = "kyoto";
    OpenWeatherMapResponse mockResponse = createMockResponse(15.0, 70, 500);

    when(restTemplate.getForObject(any(String.class), eq(OpenWeatherMapResponse.class)))
        .thenReturn(mockResponse);

    
    WeatherResponse result = weatherService.getWeather(cityLowerCase);

    assertNotNull(result);
    assertEquals("kyoto", result.getCity());
  }

  @ParameterizedTest
  @MethodSource("weatherDescriptionTestCases")
  void shouldReturnCorrectWeatherDescriptionsBasedOnWeatherId(int weatherId, String expectedDescription) {
    String city = "Kyoto";
    OpenWeatherMapResponse mockResponse = createMockResponse(20.0, 50, weatherId);

    when(restTemplate.getForObject(any(String.class), eq(OpenWeatherMapResponse.class)))
        .thenReturn(mockResponse);

    WeatherResponse result = weatherService.getWeather(city);

    assertEquals(expectedDescription, result.getDescription());
  }

  @Test
  void shouldReturnUnknownDescriptionWhenWeatherArrayIsNull() {
    String city = "Kyoto";
    OpenWeatherMapResponse mockResponse = createMockResponseWithNullWeather(20.0, 50);

    when(restTemplate.getForObject(any(String.class), eq(OpenWeatherMapResponse.class)))
        .thenReturn(mockResponse);

    WeatherResponse result = weatherService.getWeather(city);

    assertEquals("Unknown", result.getDescription());
  }

  @Test
  void shouldReturnUnknownDescriptionWhenWeatherArrayIsEmpty() {
    String city = "Kyoto";
    OpenWeatherMapResponse mockResponse = createMockResponseWithEmptyWeatherArray(20.0, 50);

    when(restTemplate.getForObject(any(String.class), eq(OpenWeatherMapResponse.class)))
        .thenReturn(mockResponse);

    
    WeatherResponse result = weatherService.getWeather(city);

    
    assertEquals("Unknown", result.getDescription());
  }

  @Test
  void shouldUseDefaultDescriptionForUnknownWeatherIds() {
    String city = "Kyoto";
    String defaultDescription = "partly cloudy";
    OpenWeatherMapResponse mockResponse = createMockResponseWithCustomDescription(20.0, 50, 999, defaultDescription);

    when(restTemplate.getForObject(any(String.class), eq(OpenWeatherMapResponse.class)))
        .thenReturn(mockResponse);

    WeatherResponse result = weatherService.getWeather(city);
    assertEquals(defaultDescription, result.getDescription());
  }

  @Test
  void shouldThrowExceptionIfServiceIsUnavailable() {
    String city = "Kyoto";

    when(restTemplate.getForObject(any(String.class), eq(OpenWeatherMapResponse.class))).thenReturn(null);

    assertThrows(ExternalAPIException.class, () -> weatherService.getWeather(city));
  }

  // Test data providers and helper methods
  static Stream<Arguments> weatherDescriptionTestCases() {
    return Stream.of(
        Arguments.of(200, "Thunderstorm"),
        Arguments.of(250, "Thunderstorm"),
        Arguments.of(299, "Thunderstorm"),
        Arguments.of(300, "Drizzle"),
        Arguments.of(350, "Drizzle"),
        Arguments.of(399, "Drizzle"),
        Arguments.of(500, "Rainy"),
        Arguments.of(550, "Rainy"),
        Arguments.of(599, "Rainy"),
        Arguments.of(600, "Snowy"),
        Arguments.of(650, "Snowy"),
        Arguments.of(699, "Snowy"),
        Arguments.of(700, "Atmosphere"),
        Arguments.of(750, "Atmosphere"),
        Arguments.of(799, "Atmosphere"),
        Arguments.of(800, "Clear"),
        Arguments.of(801, "Cloudy"),
        Arguments.of(850, "Cloudy"),
        Arguments.of(899, "Cloudy")
    );
  }

  private OpenWeatherMapResponse createMockResponse(double temperature, int humidity, int weatherId) {
    Main main = mock(Main.class);
    when(main.getTemp()).thenReturn(temperature);
    when(main.getHumidity()).thenReturn(humidity);

    Weather weather = mock(Weather.class);
    when(weather.getId()).thenReturn(weatherId);
    when(weather.getDescription()).thenReturn("default description");

    OpenWeatherMapResponse response = mock(OpenWeatherMapResponse.class);
    when(response.getMain()).thenReturn(main);
    when(response.getWeather()).thenReturn(new Weather[]{weather});

    return response;
  }

  private OpenWeatherMapResponse createMockResponseWithNullWeather(double temperature, int humidity) {
    Main main = mock(Main.class);
    when(main.getTemp()).thenReturn(temperature);
    when(main.getHumidity()).thenReturn(humidity);

    OpenWeatherMapResponse response = mock(OpenWeatherMapResponse.class);
    when(response.getMain()).thenReturn(main);
    when(response.getWeather()).thenReturn(null);

    return response;
  }

  private OpenWeatherMapResponse createMockResponseWithEmptyWeatherArray(double temperature, int humidity) {
    Main main = mock(Main.class);
    when(main.getTemp()).thenReturn(temperature);
    when(main.getHumidity()).thenReturn(humidity);

    OpenWeatherMapResponse response = mock(OpenWeatherMapResponse.class);
    when(response.getMain()).thenReturn(main);
    when(response.getWeather()).thenReturn(new Weather[]{});

    return response;
  }

  private OpenWeatherMapResponse createMockResponseWithCustomDescription(
      double temperature, int humidity, int weatherId, String description) {
    Main main = mock(Main.class);
    when(main.getTemp()).thenReturn(temperature);
    when(main.getHumidity()).thenReturn(humidity);

    Weather weather = mock(Weather.class);
    when(weather.getId()).thenReturn(weatherId);
    when(weather.getDescription()).thenReturn(description);

    OpenWeatherMapResponse response = mock(OpenWeatherMapResponse.class);
    when(response.getMain()).thenReturn(main);
    when(response.getWeather()).thenReturn(new Weather[]{weather});

    return response;
  }
}