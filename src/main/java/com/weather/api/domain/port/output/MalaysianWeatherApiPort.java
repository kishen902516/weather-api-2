package com.weather.api.domain.port.output;

/**
 * Port interface for MalaysianWeatherApi external service.
 *
 * <p>Defines the contract for MalaysianWeatherApi operations. Implementations must handle: -
 * Network failures - Timeouts - Rate limiting - Error responses
 */
public interface MalaysianWeatherApiPort {

  /**
   * Example method - replace with actual operations.
   *
   * @param request the request data
   * @return the response data
   * @throws ServiceUnavailableException if service is unavailable
   */
  String callService(String request);

  // TODO: Add actual service methods
}
