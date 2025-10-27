package com.weather.api.domain.model.entity;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * WeatherForecast domain entity following DDD principles. This entity represents a WeatherForecast
 * aggregate in the domain model. Immutable after creation with built-in validation.
 */
public final class WeatherForecast {

  private static final int ABSOLUTE_ZERO_CELSIUS = -273;

  private final UUID id;
  private final String locationId;
  private final String locationName;
  private final LocalDate date;
  private final String summaryForecast;
  private final String summaryWhen;
  private final String forecastMorning;
  private final String forecastAfternoon;
  private final String forecastNight;
  private final Integer minTemp;
  private final Integer maxTemp;

  /** Private constructor for domain entity creation. Use static factory method create() instead. */
  private WeatherForecast(
      UUID id,
      String locationId,
      String locationName,
      LocalDate date,
      String summaryForecast,
      String summaryWhen,
      String forecastMorning,
      String forecastAfternoon,
      String forecastNight,
      Integer minTemp,
      Integer maxTemp) {
    this.id = id;
    this.locationId = locationId;
    this.locationName = locationName;
    this.date = date;
    this.summaryForecast = summaryForecast;
    this.summaryWhen = summaryWhen;
    this.forecastMorning = forecastMorning;
    this.forecastAfternoon = forecastAfternoon;
    this.forecastNight = forecastNight;
    this.minTemp = minTemp;
    this.maxTemp = maxTemp;
  }

  /**
   * Static factory method to create a WeatherForecast with validation. Following DDD principles
   * with domain invariants enforced at creation.
   *
   * @throws IllegalArgumentException if validation fails
   */
  public static WeatherForecast create(
      UUID id,
      String locationId,
      String locationName,
      LocalDate date,
      String summaryForecast,
      String summaryWhen,
      String forecastMorning,
      String forecastAfternoon,
      String forecastNight,
      Integer minTemp,
      Integer maxTemp) {

    // Validate required fields
    if (id == null) {
      throw new IllegalArgumentException("ID is required");
    }
    if (locationId == null || locationId.isBlank()) {
      throw new IllegalArgumentException("Location ID is required");
    }
    if (locationName == null || locationName.isBlank()) {
      throw new IllegalArgumentException("Location name is required");
    }
    if (date == null) {
      throw new IllegalArgumentException("Date is required");
    }
    if (minTemp == null) {
      throw new IllegalArgumentException("Minimum temperature is required");
    }
    if (maxTemp == null) {
      throw new IllegalArgumentException("Maximum temperature is required");
    }

    // Validate temperature constraints
    if (minTemp < ABSOLUTE_ZERO_CELSIUS || maxTemp < ABSOLUTE_ZERO_CELSIUS) {
      throw new IllegalArgumentException("Temperature cannot be below absolute zero (-273°C)");
    }
    if (minTemp > maxTemp) {
      throw new IllegalArgumentException(
          "Minimum temperature cannot be greater than maximum temperature");
    }

    return new WeatherForecast(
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
  }

  public UUID getId() {
    return id;
  }

  public String getLocationId() {
    return locationId;
  }

  public String getLocationName() {
    return locationName;
  }

  public LocalDate getDate() {
    return date;
  }

  public String getSummaryForecast() {
    return summaryForecast;
  }

  public String getSummaryWhen() {
    return summaryWhen;
  }

  public String getForecastMorning() {
    return forecastMorning;
  }

  public String getForecastAfternoon() {
    return forecastAfternoon;
  }

  public String getForecastNight() {
    return forecastNight;
  }

  public Integer getMinTemp() {
    return minTemp;
  }

  public Integer getMaxTemp() {
    return maxTemp;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    WeatherForecast that = (WeatherForecast) o;
    return Objects.equals(id, that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }

  @Override
  public String toString() {
    return "WeatherForecast{"
        + "id="
        + id
        + ", locationId="
        + locationId
        + ", locationName="
        + locationName
        + ", date="
        + date
        + ", summaryForecast="
        + summaryForecast
        + ", summaryWhen="
        + summaryWhen
        + ", forecastMorning="
        + forecastMorning
        + ", forecastAfternoon="
        + forecastAfternoon
        + ", forecastNight="
        + forecastNight
        + ", minTemp="
        + minTemp
        + ", maxTemp="
        + maxTemp
        + '}';
  }
}
