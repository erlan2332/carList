package kg.carkg.carkg_main.modules.wheels.domain.policy;

import kg.carkg.carkg_main.modules.wheels.domain.entity.Ad;

public interface PublishPolicy {
    void validateOrThrow(Long adId, Ad ad);
}
