package kg.carkg.carkg_main.modules.wheels.usecase;

import kg.carkg.carkg_main.modules.wheels.dto.internal.*;
import kg.carkg.carkg_main.modules.wheels.dto.publicapi.AdCardDto;
import kg.carkg.carkg_main.modules.wheels.dto.publicapi.AdDetailsDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface AdUseCases {

    Page<AdCardDto> listDealerAds(String dealerSlug,
                                  String brand, String model,
                                  Integer yearMin, Integer yearMax,
                                  Long priceMin, Long priceMax,
                                  Integer mileageMax, Boolean verified,
                                  Pageable pageable);

    AdDetailsDto getPublicAd(Long id);
    AdDetailsDto getByCode(String code);

    CreateDraftResponse createDraft(CreateDraftRequest req);
    CreateDraftResponse createDraftForUser(Long userId, Long dealerId);
    void updateDraft(Long adId, UpdateAdDraftRequest req);
    UploadMediaResponse uploadPhoto(Long adId, MultipartFile file);
    PublishAdResponse publish(Long adId);
    Page<AdCardDto> listPublicAds(
            String dealerSlug,
            String q,
            String brand,
            String model,
            Integer yearMin,
            Integer yearMax,
            Long priceMin,
            Long priceMax,
            Integer mileageMax,
            Boolean verified,
            Pageable pageable
    );
    InternalAdByCodeDto getInternalByCode(String code);

    SetPromoByCodeResponse setPromoByCode(String code, Long promoPrice, boolean keepCurrentPrice);
    void assertDraftAccess(Long adId, Long userId, Long dealerId);

}
