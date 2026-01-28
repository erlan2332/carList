package kg.carkg.carkg_main.modules.stats.dto;

public record HomeStatsDto(
        long totalCars,          // всего опубликованных объявлений
        long visitorsToday,      // уникальные посетители сегодня
        long promoCars           // сколько авто по акции
) {}
