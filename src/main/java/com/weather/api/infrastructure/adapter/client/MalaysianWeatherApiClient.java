package com.weather.api.infrastructure.adapter.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weather.api.infrastructure.adapter.client.dto.WeatherForecastResponse;
import com.weather.api.infrastructure.adapter.client.exception.WeatherApiException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.time.Duration;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Client for Malaysian Weather API (data.gov.my).
 *
 * <p>Implements resilience patterns: - Circuit breaker (prevents cascading failures) - Retry with
 * exponential backoff - Timeout configuration - Structured logging
 */
@Component
public class MalaysianWeatherApiClient {

  private static final Logger logger = LoggerFactory.getLogger(MalaysianWeatherApiClient.class);
  private static final String FORECAST_ENDPOINT = "/weather/forecast";

  private final RestTemplate restTemplate;
  private final ObjectMapper objectMapper;
  private final String baseUrl;

  /**
   * Constructor for production use with Spring configuration.
   *
   * @param restTemplateBuilder Spring's RestTemplateBuilder
   */
  public MalaysianWeatherApiClient(RestTemplateBuilder restTemplateBuilder) {
    this.restTemplate =
        restTemplateBuilder
            .setConnectTimeout(Duration.ofSeconds(3))
            .setReadTimeout(Duration.ofSeconds(3))
            .build();
    this.objectMapper = new ObjectMapper();
    this.baseUrl = "https://api.data.gov.my";
  }

  /**
   * Constructor for testing with custom RestTemplate and base URL.
   *
   * @param restTemplate the RestTemplate to use
   * @param baseUrl the base URL for the API
   */
  public MalaysianWeatherApiClient(RestTemplate restTemplate, String baseUrl) {
    this.restTemplate = restTemplate;
    this.objectMapper = new ObjectMapper();
    this.baseUrl = baseUrl;
  }

  /**
   * Fetch all weather forecasts from the Malaysian Weather API.
   *
   * @return list of weather forecast responses
   * @throws WeatherApiException if the API call fails
   */
  @CircuitBreaker(name = "weatherApi", fallbackMethod = "fetchForecastsFallback")
  @Retry(name = "weatherApi")
  public List<WeatherForecastResponse> fetchForecasts() {
    logger.info("Fetching weather forecasts from Malaysian Weather API");

    try {
      String url = baseUrl + FORECAST_ENDPOINT;
      String response = restTemplate.getForObject(url, String.class);

      return parseResponse(response);

    } catch (RestClientException e) {
      logger.error("Failed to fetch weather forecasts", e);
      throw new WeatherApiException("Failed to fetch weather forecasts", e);
    }
  }

  /**
   * Fetch weather forecasts filtered by location name.
   *
   * @param location the location name to filter by
   * @return list of weather forecast responses
   * @throws WeatherApiException if the API call fails
   */
  @CircuitBreaker(name = "weatherApi", fallbackMethod = "fetchForecastsByLocationFallback")
  @Retry(name = "weatherApi")
  public List<WeatherForecastResponse> fetchForecastsByLocation(String location) {
    logger.info("Fetching weather forecasts for location: {}", location);

    try {
      String url =
          baseUrl + FORECAST_ENDPOINT + "?contains=" + location + "@location__location_name";
      String response = restTemplate.getForObject(url, String.class);

      return parseResponse(response);

    } catch (RestClientException e) {
      logger.error("Failed to fetch weather forecasts for location: {}", location, e);
      throw new WeatherApiException(
          "Failed to fetch weather forecasts for location: " + location, e);
    }
  }

  private List<WeatherForecastResponse> parseResponse(String response) {
    if (response == null || response.isBlank()) {
      throw new WeatherApiException("Received null or empty response from weather API");
    }

    try {
      return objectMapper.readValue(
          response, new TypeReference<List<WeatherForecastResponse>>() {});
    } catch (JsonProcessingException e) {
      logger.error("Failed to parse weather forecast response", e);
      throw new WeatherApiException("Failed to parse weather forecast response", e);
    } catch (IllegalArgumentException e) {
      logger.error("Invalid response format", e);
      throw new WeatherApiException("Invalid response format from weather API", e);
    }
  }

  private List<WeatherForecastResponse> fetchForecastsFallback(Exception ex) {
    logger.warn("Weather API circuit breaker triggered, returning empty list", ex);
    throw new WeatherApiException("Weather API is temporarily unavailable", ex);
  }

  private List<WeatherForecastResponse> fetchForecastsByLocationFallback(
      String location, Exception ex) {
    logger.warn("Weather API circuit breaker triggered for location: {}", location, ex);
    throw new WeatherApiException("Weather API is temporarily unavailable", ex);
  }
}
