package kg.carkg.carkg_main.modules.stats.usecase.impl;

import kg.carkg.carkg_main.modules.dealers.repository.DealerRepository;
import kg.carkg.carkg_main.modules.stats.dto.DealerCardStatsDto;
import kg.carkg.carkg_main.modules.stats.dto.DealerStatsResponse;
import kg.carkg.carkg_main.modules.stats.dto.HomeStatsResponse;
import kg.carkg.carkg_main.modules.stats.visits.repository.VisitEventRepository;
import kg.carkg.carkg_main.modules.wheels.repository.AdRepository;
import kg.carkg.carkg_main.shared.common.NotFoundException;
import kg.carkg.carkg_main.modules.wheels.domain.enums.AdStatus;
import kg.carkg.carkg_main.modules.stats.visits.domain.enums.VisitType;
import kg.carkg.carkg_main.modules.stats.usecase.StatsDashboardUseCases;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class StatsDashboardUseCasesImpl implements StatsDashboardUseCases {

    private final AdRepository adRepository;
    private final DealerRepository dealerRepository;
    private final VisitEventRepository visitRepo;

    public StatsDashboardUseCasesImpl(
            AdRepository adRepository,
            DealerRepository dealerRepository,
            VisitEventRepository visitRepo
    ) {
        this.adRepository = adRepository;
        this.dealerRepository = dealerRepository;
        this.visitRepo = visitRepo;
    }

    private Instant afterDays(int days) {
        int d = Math.max(days, 1);
        return Instant.now().minusSeconds(d * 86400L);
    }

    @Override
    public HomeStatsResponse home(int days) {
        Instant after = afterDays(days);

        long totalAds = adRepository.countByStatus(AdStatus.PUBLISHED);
        long promoAds = adRepository.countPromoPublished();
        long totalDealers = dealerRepository.countByActiveTrue();
        long siteVisitors = visitRepo.countUniqueVisitors(VisitType.SITE, after);

        return new HomeStatsResponse(totalAds, promoAds, totalDealers, siteVisitors);
    }

    @Override
    public List<DealerCardStatsDto> dealerCards(int days) {
        Instant after = afterDays(days);

        // visitors by dealer slug (за N дней)
        Map<String, Long> visitors = new HashMap<>();
        for (var row : visitRepo.countUniqueVisitorsByDealer(after)) {
            visitors.put(row.getSlug(), row.getCnt());
        }

        // берём активных дилеров и считаем авто/акции (можно оптимизировать позже)
        return dealerRepository.findAll().stream()
                .filter(d -> d != null && d.isActive())
                .map(d -> {
                    long cars = adRepository.countPublishedByDealerSlug(d.getSlug());
                    long promoCars = adRepository.countPromoPublishedByDealerSlug(d.getSlug());
                    long v = visitors.getOrDefault(d.getSlug(), 0L);

                    return new DealerCardStatsDto(
                            d.getId(), d.getName(), d.getSlug(), d.getCity(),
                            v, cars, promoCars
                    );
                })
                .toList();
    }

    @Override
    public DealerStatsResponse dealer(String slug, int days) {
        Instant after = afterDays(days);

        var dealer = dealerRepository.findBySlug(slug)
                .filter(d -> d != null && d.isActive())
                .orElseThrow(() -> new NotFoundException("Dealer not found: " + slug));

        long cars = adRepository.countPublishedByDealerSlug(dealer.getSlug());
        long promoCars = adRepository.countPromoPublishedByDealerSlug(dealer.getSlug());

        long visitors = visitRepo.countUniqueVisitorsByDealer(after).stream()
                .filter(x -> dealer.getSlug().equals(x.getSlug()))
                .map(VisitEventRepository.DealerVisitAgg::getCnt)
                .findFirst()
                .orElse(0L);

        return new DealerStatsResponse(dealer.getSlug(), visitors, cars, promoCars);
    }
}
