package kg.carkg.carkg_main.modules.stats.dto;

public record HomeStatsResponse(
        long totalAds,
        long promoAds,
        long totalDealers,
        long siteVisitors
) {}
