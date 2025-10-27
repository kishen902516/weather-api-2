package com.weather.api.infrastructure.adapter.client.exception;

/**
 * Exception thrown when the Malaysian Weather API integration fails. This includes network errors,
 * timeouts, malformed responses, and API errors.
 */
public class WeatherApiException extends RuntimeException {

  public WeatherApiException(String message) {
    super(message);
  }

  public WeatherApiException(String message, Throwable cause) {
    super(message, cause);
  }
}
