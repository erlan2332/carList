package kg.carkg.carkg_main.modules.stats.visits.usecase;

import kg.carkg.carkg_main.modules.stats.visits.domain.enums.VisitType;

public interface VisitUseCases {
    void track(VisitType type, String dealerSlug, String visitorId);
}
