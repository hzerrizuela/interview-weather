package com.interview.weather.util;

import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "open-weather-map")
@Data
public class OpenWeatherMapProperties {

    private Api api;
    private List<String> supportedCities;
    private String country;

    @Data
    public static class Api {
        private String key;
        private String url;
    }
}
