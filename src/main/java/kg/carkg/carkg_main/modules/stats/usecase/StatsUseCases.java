package kg.carkg.carkg_main.modules.stats.usecase;

import kg.carkg.carkg_main.modules.wheels.dto.events.AdStatsResponse;
import kg.carkg.carkg_main.modules.wheels.domain.enums.EventType;

public interface StatsUseCases {
    void trackEvent(Long adId, EventType type, String source);
    AdStatsResponse statsLastDays(Long adId, int days);
}
