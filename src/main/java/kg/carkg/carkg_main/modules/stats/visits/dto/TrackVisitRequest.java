package kg.carkg.carkg_main.modules.stats.visits.dto;

import kg.carkg.carkg_main.modules.stats.visits.domain.enums.VisitType;

public record TrackVisitRequest(
        @jakarta.validation.constraints.NotNull VisitType type,
        String dealerSlug,
        @jakarta.validation.constraints.NotBlank String visitorId
) {}

