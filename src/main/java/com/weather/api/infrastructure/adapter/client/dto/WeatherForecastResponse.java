package com.weather.api.infrastructure.adapter.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.weather.api.domain.model.entity.WeatherForecast;
import java.time.LocalDate;
import java.util.UUID;

/** DTO for Malaysian Weather API forecast response. Maps external API structure to domain model. */
public class WeatherForecastResponse {

  @JsonProperty("location")
  private LocationDto location;

  @JsonProperty("date")
  private String date;

  @JsonProperty("summary_forecast")
  private String summaryForecast;

  @JsonProperty("summary_when")
  private String summaryWhen;

  @JsonProperty("forecast_morning")
  private String forecastMorning;

  @JsonProperty("forecast_afternoon")
  private String forecastAfternoon;

  @JsonProperty("forecast_night")
  private String forecastNight;

  @JsonProperty("min_temp")
  private Integer minTemp;

  @JsonProperty("max_temp")
  private Integer maxTemp;

  // Default constructor for Jackson
  public WeatherForecastResponse() {}

  /**
   * Convert DTO to domain entity.
   *
   * @return WeatherForecast domain entity
   */
  public WeatherForecast toDomainEntity() {
    return WeatherForecast.create(
        UUID.randomUUID(), // Generate ID for new forecasts
        location.getLocationId(),
        location.getLocationName(),
        LocalDate.parse(date),
        summaryForecast,
        summaryWhen,
        forecastMorning,
        forecastAfternoon,
        forecastNight,
        minTemp,
        maxTemp);
  }

  // Getters for testing
  public String getLocationId() {
    return location != null ? location.getLocationId() : null;
  }

  public String getLocationName() {
    return location != null ? location.getLocationName() : null;
  }

  public LocalDate getDate() {
    return date != null ? LocalDate.parse(date) : null;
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

  // Setters for Jackson
  public void setLocation(LocationDto location) {
    this.location = location;
  }

  public void setDate(String date) {
    this.date = date;
  }

  public void setSummaryForecast(String summaryForecast) {
    this.summaryForecast = summaryForecast;
  }

  public void setSummaryWhen(String summaryWhen) {
    this.summaryWhen = summaryWhen;
  }

  public void setForecastMorning(String forecastMorning) {
    this.forecastMorning = forecastMorning;
  }

  public void setForecastAfternoon(String forecastAfternoon) {
    this.forecastAfternoon = forecastAfternoon;
  }

  public void setForecastNight(String forecastNight) {
    this.forecastNight = forecastNight;
  }

  public void setMinTemp(Integer minTemp) {
    this.minTemp = minTemp;
  }

  public void setMaxTemp(Integer maxTemp) {
    this.maxTemp = maxTemp;
  }

  /** Nested DTO for location. */
  public static class LocationDto {
    @JsonProperty("location_id")
    private String locationId;

    @JsonProperty("location_name")
    private String locationName;

    public LocationDto() {}

    public String getLocationId() {
      return locationId;
    }

    public void setLocationId(String locationId) {
      this.locationId = locationId;
    }

    public String getLocationName() {
      return locationName;
    }

    public void setLocationName(String locationName) {
      this.locationName = locationName;
    }
  }
}
