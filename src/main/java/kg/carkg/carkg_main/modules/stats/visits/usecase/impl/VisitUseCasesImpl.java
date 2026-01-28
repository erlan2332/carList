package kg.carkg.carkg_main.modules.stats.visits.usecase.impl;

import kg.carkg.carkg_main.shared.common.BadRequestException;
import kg.carkg.carkg_main.modules.stats.visits.domain.entity.VisitEvent;
import kg.carkg.carkg_main.modules.stats.visits.domain.enums.VisitType;
import kg.carkg.carkg_main.modules.stats.visits.repository.VisitEventRepository;
import kg.carkg.carkg_main.modules.stats.visits.usecase.VisitUseCases;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class VisitUseCasesImpl implements VisitUseCases {

    private final VisitEventRepository repo;

    public VisitUseCasesImpl(VisitEventRepository repo) {
        this.repo = repo;
    }

    @Override
    public void track(VisitType type, String dealerSlug, String visitorId) {
        if (type == null) throw new BadRequestException("type is required");
        if (visitorId == null || visitorId.isBlank()) throw new BadRequestException("visitorId is required");

        if (type == VisitType.DEALER_PAGE && (dealerSlug == null || dealerSlug.isBlank())) {
            throw new BadRequestException("dealerSlug is required for DEALER_PAGE");
        }

        repo.save(VisitEvent.builder()
                .type(type)
                .dealerSlug(type == VisitType.DEALER_PAGE ? dealerSlug : null)
                .visitorId(visitorId.trim())
                .createdAt(Instant.now())
                .build());
    }
}
