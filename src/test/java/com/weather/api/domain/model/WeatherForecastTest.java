package com.weather.api.domain.model;

import static org.assertj.core.api.Assertions.*;

import com.weather.api.domain.model.entity.WeatherForecast;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("WeatherForecast Domain Tests")
class WeatherForecastTest {

  @Test
  @DisplayName("Should create valid weather forecast")
  void shouldCreateValidWeatherForecast() {
    // Given
    var id = UUID.randomUUID();
    var locationId = "LOCATION001";
    var locationName = "Kuala Lumpur";
    var date = LocalDate.of(2025, 10, 27);
    var summaryForecast = "Mostly cloudy with afternoon thunderstorms";
    var summaryWhen = "afternoon and evening";
    var forecastMorning = "Partly cloudy";
    var forecastAfternoon = "Thunderstorms expected";
    var forecastNight = "Cloudy with light rain";
    var minTemp = 24;
    var maxTemp = 32;

    // When
    var forecast =
        WeatherForecast.create(
            id,
            locationId,
            locationName,
            date,
            summaryForecast,
            summaryWhen,
            forecastMorning,
            forecastAfternoon,
            forecastNight,
            minTemp,
            maxTemp);

    // Then
    assertThat(forecast).isNotNull();
    assertThat(forecast.getId()).isEqualTo(id);
    assertThat(forecast.getLocationId()).isEqualTo(locationId);
    assertThat(forecast.getLocationName()).isEqualTo(locationName);
    assertThat(forecast.getDate()).isEqualTo(date);
    assertThat(forecast.getSummaryForecast()).isEqualTo(summaryForecast);
    assertThat(forecast.getMinTemp()).isEqualTo(minTemp);
    assertThat(forecast.getMaxTemp()).isEqualTo(maxTemp);
  }

  @Test
  @DisplayName("Should fail when location ID is null")
  void shouldFailWhenLocationIdIsNull() {
    // When/Then
    assertThatThrownBy(
            () ->
                WeatherForecast.create(
                    UUID.randomUUID(),
                    null,
                    "Kuala Lumpur",
                    LocalDate.now(),
                    "Sunny",
                    "all day",
                    "Sunny",
                    "Sunny",
                    "Clear",
                    24,
                    32))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Location ID is required");
  }

  @Test
  @DisplayName("Should fail when location name is null")
  void shouldFailWhenLocationNameIsNull() {
    // When/Then
    assertThatThrownBy(
            () ->
                WeatherForecast.create(
                    UUID.randomUUID(),
                    "LOC001",
                    null,
                    LocalDate.now(),
                    "Sunny",
                    "all day",
                    "Sunny",
                    "Sunny",
                    "Clear",
                    24,
                    32))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Location name is required");
  }

  @Test
  @DisplayName("Should fail when date is null")
  void shouldFailWhenDateIsNull() {
    // When/Then
    assertThatThrownBy(
            () ->
                WeatherForecast.create(
                    UUID.randomUUID(),
                    "LOC001",
                    "Kuala Lumpur",
                    null,
                    "Sunny",
                    "all day",
                    "Sunny",
                    "Sunny",
                    "Clear",
                    24,
                    32))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Date is required");
  }

  @Test
  @DisplayName("Should fail when minimum temperature is greater than maximum")
  void shouldFailWhenMinTempGreaterThanMax() {
    // When/Then
    assertThatThrownBy(
            () ->
                WeatherForecast.create(
                    UUID.randomUUID(),
                    "LOC001",
                    "Kuala Lumpur",
                    LocalDate.now(),
                    "Sunny",
                    "all day",
                    "Sunny",
                    "Sunny",
                    "Clear",
                    35, // min > max
                    30))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Minimum temperature cannot be greater than maximum temperature");
  }

  @Test
  @DisplayName("Should fail when temperature is below absolute zero (-273)")
  void shouldFailWhenTemperatureBelowAbsoluteZero() {
    // When/Then
    assertThatThrownBy(
            () ->
                WeatherForecast.create(
                    UUID.randomUUID(),
                    "LOC001",
                    "Kuala Lumpur",
                    LocalDate.now(),
                    "Sunny",
                    "all day",
                    "Sunny",
                    "Sunny",
                    "Clear",
                    -300,
                    32))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Temperature cannot be below absolute zero");
  }

  @Test
  @DisplayName("Should allow null forecast descriptions")
  void shouldAllowNullForecastDescriptions() {
    // Given
    var id = UUID.randomUUID();

    // When
    var forecast =
        WeatherForecast.create(
            id, "LOC001", "Kuala Lumpur", LocalDate.now(), null, null, null, null, null, 24, 32);

    // Then
    assertThat(forecast).isNotNull();
    assertThat(forecast.getSummaryForecast()).isNull();
  }
}
