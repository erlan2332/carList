package kg.carkg.carkg_main.modules.stats.usecase.impl;

import kg.carkg.carkg_main.modules.wheels.domain.entity.AdEvent;
import kg.carkg.carkg_main.modules.wheels.domain.enums.EventType;
import kg.carkg.carkg_main.modules.wheels.dto.events.AdStatsResponse;
import kg.carkg.carkg_main.modules.wheels.repository.AdEventRepository;
import kg.carkg.carkg_main.modules.wheels.repository.AdRepository;
import kg.carkg.carkg_main.modules.stats.usecase.StatsUseCases;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class StatsUseCasesImpl implements StatsUseCases {

    private final AdEventRepository repo;
    private final AdRepository adRepository;

    public StatsUseCasesImpl(AdEventRepository repo, AdRepository adRepository) {
        this.repo = repo;
        this.adRepository = adRepository;
    }

    @Override
    @Transactional
    public void trackEvent(Long adId, EventType type, String source) {
        repo.save(AdEvent.builder()
                .adId(adId)
                .type(type)
                .source(source)
                .createdAt(Instant.now())
                .build());

        // атомарные инкременты totals в ads
        if (type == EventType.VIEW) adRepository.incViews(adId);
        else if (type == EventType.CONTACT_CLICK) adRepository.incContact(adId);
        else if (type == EventType.FAVORITE) adRepository.incFav(adId);
    }

    @Override
    @Transactional(readOnly = true)
    public AdStatsResponse statsLastDays(Long adId, int days) {
        Instant after = Instant.now().minusSeconds(Math.max(days, 1) * 86400L);
        long views = repo.countByAdIdAndTypeAndCreatedAtAfter(adId, EventType.VIEW, after);
        long contacts = repo.countByAdIdAndTypeAndCreatedAtAfter(adId, EventType.CONTACT_CLICK, after);
        long fav = repo.countByAdIdAndTypeAndCreatedAtAfter(adId, EventType.FAVORITE, after);
        return new AdStatsResponse(views, contacts, fav);
    }
}
