package kg.carkg.carkg_main.modules.wheels.domain.policy.impl;

import kg.carkg.carkg_main.shared.common.BadRequestException;
import kg.carkg.carkg_main.modules.wheels.domain.entity.Ad;
import kg.carkg.carkg_main.modules.wheels.domain.policy.PublishPolicy;
import kg.carkg.carkg_main.modules.wheels.repository.AdMediaRepository;
import org.springframework.stereotype.Service;

@Service
public class PublishPolicyImpl implements PublishPolicy {

    private final AdMediaRepository mediaRepository;

    public PublishPolicyImpl(AdMediaRepository mediaRepository) {
        this.mediaRepository = mediaRepository;
    }

    @Override
    public void validateOrThrow(Long adId, Ad ad) {
        if (ad.getBrand() == null || ad.getBrand().isBlank()) throw new BadRequestException("brand is required");
        if (ad.getModel() == null || ad.getModel().isBlank()) throw new BadRequestException("model is required");
        if (ad.getYear() == null) throw new BadRequestException("year is required");
        if (ad.getPrice() == null || ad.getPrice() <= 0) throw new BadRequestException("price is required");
        if (mediaRepository.findByAd_IdOrderBySortOrderAscIdAsc(adId).isEmpty()) {
            throw new BadRequestException("At least one photo required");
        }
    }
}
