package com.interview.weather.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.interview.weather.controller.response.WeatherResponse;
import com.interview.weather.service.WeatherService;
import com.interview.weather.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;

@WebAppConfiguration
@EnableMethodSecurity(proxyTargetClass = true)
@WebMvcTest(value = WeatherController.class)
class WeatherControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private WeatherService weatherService;

  @MockBean
  private JwtUtil jwtUtil;


  @Test
  @WithMockUser
  @DisplayName("Should return weather for a valid city")
  void testGetWeather() throws Exception {
    // given
    String city = "Tokyo";
    WeatherResponse mockResponse = new WeatherResponse(city, 25.0, 8, "Sunny");
    when(weatherService.getWeather(city)).thenReturn(mockResponse);

    // when + then
    mockMvc.perform(get("/api/weather/v1/{city}", city)
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.city").value("Tokyo"))
        .andExpect(jsonPath("$.description").value("Sunny"))
        .andExpect(jsonPath("$.humidity").value(8))
        .andExpect(jsonPath("$.temperatureCelsius").value(25.0));
  }
}
