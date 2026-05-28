package by.vladislav.authentication.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

  @Value("${app.user-service.url}")
  private String userServiceUrl;

  @Bean
  public RestClient userServiceRestClient() {
    return RestClient.builder()
        .baseUrl(userServiceUrl)
        .build();
  }
}
