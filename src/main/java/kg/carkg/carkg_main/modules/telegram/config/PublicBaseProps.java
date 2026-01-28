package kg.carkg.carkg_main.modules.telegram.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record PublicBaseProps(String publicBaseUrl) {}

