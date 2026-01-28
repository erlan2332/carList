package kg.carkg.carkg_main.modules.stats.dto;

public record DealerStatsResponse(
        String slug,
        long visitors,
        long cars,
        long promoCars
) {}
