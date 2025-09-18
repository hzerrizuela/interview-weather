package com.interview.weather.util;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "jwt-util")
@Data
public class JwtUtilProperties {

    private Long expirationTime;
    private String secretKey;

}
