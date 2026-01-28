package kg.carkg.carkg_main.modules.stats.controller;

import kg.carkg.carkg_main.modules.stats.dto.DealerCardStatsDto;
import kg.carkg.carkg_main.modules.stats.dto.DealerStatsResponse;
import kg.carkg.carkg_main.modules.stats.dto.HomeStatsResponse;
import kg.carkg.carkg_main.modules.stats.usecase.StatsDashboardUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsDashboardUseCases stats;

    // Главная: “сколько объявлений / сколько посетили / сколько акций”
    @GetMapping("/home")
    public HomeStatsResponse home(@RequestParam(defaultValue = "30") int days) {
        return stats.home(days);
    }

    // Карточки дилеров на главной: visitors + cars + promoCars
    @GetMapping("/dealers")
    public List<DealerCardStatsDto> dealers(@RequestParam(defaultValue = "30") int days) {
        return stats.dealerCards(days);
    }

    // Статистика конкретного дилера для его страницы
    @GetMapping("/dealers/{slug}")
    public DealerStatsResponse dealer(@PathVariable String slug, @RequestParam(defaultValue = "30") int days) {
        return stats.dealer(slug, days);
    }
}
