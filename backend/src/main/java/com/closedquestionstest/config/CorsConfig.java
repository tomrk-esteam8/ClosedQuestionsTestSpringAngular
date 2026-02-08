package com.closedquestionstest.config;

import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
  private final AppProperties properties;

  public CorsConfig(AppProperties properties) {
    this.properties = properties;
  }

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    List<String> allowed = properties.getCors().getAllowedOrigins();
    registry.addMapping("/api/**")
        .allowedOrigins(allowed.toArray(new String[0]))
        .allowedMethods("GET", "POST", "PUT", "DELETE")
        .allowCredentials(false);
  }
}
