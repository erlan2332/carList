package kg.carkg.carkg_main.modules.telegram.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.telegram.publisher")
public record TelegramChannelProps(
        String token,
        String channelId
) {}
