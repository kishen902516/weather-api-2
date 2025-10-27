package com.weather.api.infrastructure.client;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.*;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.weather.api.infrastructure.adapter.client.MalaysianWeatherApiClient;
import com.weather.api.infrastructure.adapter.client.exception.WeatherApiException;
import java.time.LocalDate;
import org.junit.jupiter.api.*;
import org.springframework.web.client.RestTemplate;

@DisplayName("Malaysian Weather API Client Tests")
class MalaysianWeatherApiClientTest {

  private WireMockServer wireMockServer;
  private MalaysianWeatherApiClient client;

  @BeforeEach
  void setUp() {
    wireMockServer = new WireMockServer(WireMockConfiguration.options().dynamicPort());
    wireMockServer.start();
    configureFor("localhost", wireMockServer.port());

    String baseUrl = "http://localhost:" + wireMockServer.port();
    client = new MalaysianWeatherApiClient(new RestTemplate(), baseUrl);
  }

  @AfterEach
  void tearDown() {
    wireMockServer.stop();
  }

  @Test
  @DisplayName("Should fetch weather forecasts successfully")
  void shouldFetchWeatherForecastsSuccessfully() {
    // Given
    String responseJson =
        """
        [
          {
            "location": {
              "location_id": "LOCATION001",
              "location_name": "Kuala Lumpur"
            },
            "date": "2025-10-27",
            "summary_forecast": "Mostly cloudy with afternoon thunderstorms",
            "summary_when": "afternoon and evening",
            "forecast_morning": "Partly cloudy",
            "forecast_afternoon": "Thunderstorms expected",
            "forecast_night": "Cloudy with light rain",
            "min_temp": 24,
            "max_temp": 32
          },
          {
            "location": {
              "location_id": "LOCATION002",
              "location_name": "Penang"
            },
            "date": "2025-10-27",
            "summary_forecast": "Sunny with occasional clouds",
            "summary_when": "throughout the day",
            "forecast_morning": "Clear skies",
            "forecast_afternoon": "Partly cloudy",
            "forecast_night": "Clear",
            "min_temp": 25,
            "max_temp": 33
          }
        ]
        """;

    stubFor(
        get(urlEqualTo("/weather/forecast"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(responseJson)));

    // When
    var forecasts = client.fetchForecasts();

    // Then
    assertThat(forecasts).isNotNull().hasSize(2);

    var firstForecast = forecasts.get(0);
    assertThat(firstForecast.getLocationId()).isEqualTo("LOCATION001");
    assertThat(firstForecast.getLocationName()).isEqualTo("Kuala Lumpur");
    assertThat(firstForecast.getDate()).isEqualTo(LocalDate.of(2025, 10, 27));
    assertThat(firstForecast.getSummaryForecast())
        .isEqualTo("Mostly cloudy with afternoon thunderstorms");
    assertThat(firstForecast.getMinTemp()).isEqualTo(24);
    assertThat(firstForecast.getMaxTemp()).isEqualTo(32);
  }

  @Test
  @DisplayName("Should filter forecasts by location name")
  void shouldFilterForecastsByLocationName() {
    // Given
    String responseJson =
        """
        [
          {
            "location": {
              "location_id": "LOCATION001",
              "location_name": "Kuala Lumpur"
            },
            "date": "2025-10-27",
            "summary_forecast": "Cloudy",
            "summary_when": "all day",
            "forecast_morning": "Cloudy",
            "forecast_afternoon": "Cloudy",
            "forecast_night": "Cloudy",
            "min_temp": 24,
            "max_temp": 32
          }
        ]
        """;

    stubFor(
        get(urlPathEqualTo("/weather/forecast"))
            .withQueryParam("contains", equalTo("Kuala Lumpur@location__location_name"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(responseJson)));

    // When
    var forecasts = client.fetchForecastsByLocation("Kuala Lumpur");

    // Then
    assertThat(forecasts).isNotNull().hasSize(1);
    assertThat(forecasts.get(0).getLocationName()).isEqualTo("Kuala Lumpur");
  }

  @Test
  @DisplayName("Should handle empty response")
  void shouldHandleEmptyResponse() {
    // Given
    stubFor(
        get(urlEqualTo("/weather/forecast"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("[]")));

    // When
    var forecasts = client.fetchForecasts();

    // Then
    assertThat(forecasts).isNotNull().isEmpty();
  }

  @Test
  @DisplayName("Should throw exception on API error")
  void shouldThrowExceptionOnApiError() {
    // Given
    stubFor(
        get(urlEqualTo("/weather/forecast"))
            .willReturn(aResponse().withStatus(500).withBody("Internal Server Error")));

    // When/Then
    assertThatThrownBy(() -> client.fetchForecasts())
        .isInstanceOf(WeatherApiException.class)
        .hasMessageContaining("Failed to fetch weather forecasts");
  }

  @Test
  @DisplayName("Should throw exception on network timeout")
  void shouldThrowExceptionOnNetworkTimeout() {
    // Given
    stubFor(
        get(urlEqualTo("/weather/forecast"))
            .willReturn(aResponse().withFixedDelay(5000).withStatus(200)));

    // When/Then
    assertThatThrownBy(() -> client.fetchForecasts())
        .isInstanceOf(WeatherApiException.class)
        .hasMessageContaining("null or empty response");
  }

  @Test
  @DisplayName("Should handle malformed JSON")
  void shouldHandleMalformedJson() {
    // Given
    stubFor(
        get(urlEqualTo("/weather/forecast"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{ invalid json }")));

    // When/Then
    assertThatThrownBy(() -> client.fetchForecasts())
        .isInstanceOf(WeatherApiException.class)
        .hasMessageContaining("Failed to parse weather forecast response");
  }
}
