package kg.carkg.carkg_main.modules.stats.usecase;

import kg.carkg.carkg_main.modules.stats.dto.DealerCardStatsDto;
import kg.carkg.carkg_main.modules.stats.dto.DealerStatsResponse;
import kg.carkg.carkg_main.modules.stats.dto.HomeStatsResponse;

import java.util.List;

public interface StatsDashboardUseCases {
    HomeStatsResponse home(int days);
    List<DealerCardStatsDto> dealerCards(int days);
    DealerStatsResponse dealer(String slug, int days);
}
