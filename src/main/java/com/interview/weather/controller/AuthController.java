package com.interview.weather.controller;

import com.interview.weather.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("api/weather")
public class AuthController {

  private final JwtUtil jwtUtil;

  @GetMapping("/token/{username}")
  @ResponseStatus(HttpStatus.OK)
  public String getToken(@PathVariable String username) {
    return jwtUtil.generateToken(username);
  }
}
