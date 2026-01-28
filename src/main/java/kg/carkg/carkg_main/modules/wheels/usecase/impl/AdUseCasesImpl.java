package kg.carkg.carkg_main.modules.wheels.usecase.impl;

import kg.carkg.carkg_main.modules.dealers.domain.entity.Dealer;
import kg.carkg.carkg_main.modules.dealers.repository.DealerRepository;
import kg.carkg.carkg_main.modules.users.domain.entity.User;
import kg.carkg.carkg_main.modules.users.repository.UserRepository;
import kg.carkg.carkg_main.modules.wheels.domain.entity.Ad;
import kg.carkg.carkg_main.modules.wheels.domain.entity.AdMedia;
import kg.carkg.carkg_main.modules.wheels.domain.enums.AdStatus;
import kg.carkg.carkg_main.modules.wheels.domain.enums.MediaType;
import kg.carkg.carkg_main.modules.wheels.domain.policy.PublishPolicy;
import kg.carkg.carkg_main.modules.wheels.domain.service.CodeGenerator;
import kg.carkg.carkg_main.modules.wheels.domain.service.MediaStorage;
import kg.carkg.carkg_main.modules.wheels.domain.spec.AdSearchCriteria;
import kg.carkg.carkg_main.modules.wheels.domain.spec.AdSpecificationFactory;
import kg.carkg.carkg_main.modules.wheels.dto.internal.*;
import kg.carkg.carkg_main.modules.wheels.dto.publicapi.AdCardDto;
import kg.carkg.carkg_main.modules.wheels.dto.publicapi.AdDetailsDto;
import kg.carkg.carkg_main.modules.wheels.repository.AdMediaRepository;
import kg.carkg.carkg_main.modules.wheels.repository.AdRepository;
import kg.carkg.carkg_main.modules.wheels.usecase.AdUseCases;
import kg.carkg.carkg_main.outbox.OutboxService;
import kg.carkg.carkg_main.shared.common.BadRequestException;
import kg.carkg.carkg_main.shared.common.NotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AdUseCasesImpl implements AdUseCases {

    private static final Pattern CODE_6 = Pattern.compile("^\\d{6}$");
    private static final String PUBLIC_BASE = "https://carkg.kg/c/";

    private final DealerRepository dealerRepository;
    private final UserRepository userRepository;
    private final AdRepository adRepository;
    private final AdMediaRepository adMediaRepository;

    private final AdSpecificationFactory specFactory;
    private final MediaStorage mediaStorage;
    private final CodeGenerator codeGenerator;
    private final PublishPolicy publishPolicy;
    private final OutboxService outboxService;

    public AdUseCasesImpl(
            DealerRepository dealerRepository,
            UserRepository userRepository,
            AdRepository adRepository,
            AdMediaRepository adMediaRepository,
            AdSpecificationFactory specFactory,
            MediaStorage mediaStorage,
            CodeGenerator codeGenerator,
            PublishPolicy publishPolicy,
            OutboxService outboxService
    ) {
        this.dealerRepository = dealerRepository;
        this.userRepository = userRepository;
        this.adRepository = adRepository;
        this.adMediaRepository = adMediaRepository;
        this.specFactory = specFactory;
        this.mediaStorage = mediaStorage;
        this.codeGenerator = codeGenerator;
        this.publishPolicy = publishPolicy;
        this.outboxService = outboxService;
    }

    // -------------------- Public / Dealer listing --------------------

    @Override
    @Transactional(readOnly = true)
    public Page<AdCardDto> listDealerAds(
            String dealerSlug,
            String brand,
            String model,
            Integer yearMin,
            Integer yearMax,
            Long priceMin,
            Long priceMax,
            Integer mileageMax,
            Boolean verified,
            Pageable pageable
    ) {
        Dealer dealer = dealerRepository.findBySlug(dealerSlug)
                .filter(Dealer::isActive)
                .orElseThrow(() -> new NotFoundException("Dealer not found: " + dealerSlug));

        AdSearchCriteria c = AdSearchCriteria.builder()
                .brand(brand).model(model)
                .yearMin(yearMin).yearMax(yearMax)
                .priceMin(priceMin).priceMax(priceMax)
                .mileageMax(mileageMax).verified(verified)
                .build();

        Page<Ad> page = adRepository.findAll(specFactory.forDealerPublished(dealer.getId(), c), pageable);

        Map<Long, String> coverByAdId = coverMap(page.getContent());
        return page.map(ad -> toCardDto(ad, coverByAdId.get(ad.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdCardDto> listPublicAds(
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
    ) {
        Long dealerId = null;
        if (dealerSlug != null && !dealerSlug.isBlank()) {
            Dealer dealer = dealerRepository.findBySlug(dealerSlug)
                    .filter(Dealer::isActive)
                    .orElseThrow(() -> new NotFoundException("Dealer not found: " + dealerSlug));
            dealerId = dealer.getId();
        }

        AdSearchCriteria c = AdSearchCriteria.builder()
                .brand(brand).model(model)
                .yearMin(yearMin).yearMax(yearMax)
                .priceMin(priceMin).priceMax(priceMax)
                .mileageMax(mileageMax)
                .verified(verified)
                .build();

        Page<Ad> page = adRepository.findAll(specFactory.publicSearch(dealerId, q, c), pageable);

        Map<Long, String> coverByAdId = coverMap(page.getContent());
        return page.map(ad -> toCardDto(ad, coverByAdId.get(ad.getId())));
    }

    private Map<Long, String> coverMap(List<Ad> ads) {
        if (ads == null || ads.isEmpty()) return Map.of();
        List<Long> adIds = ads.stream().map(Ad::getId).filter(Objects::nonNull).toList();

        // cover = sortOrder=0
        return adMediaRepository.findByAd_IdInAndSortOrder(adIds, 0).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        m -> m.getAd().getId(),
                        AdMedia::getUrl,
                        (a, b) -> a
                ));
    }

    private AdCardDto toCardDto(Ad ad, String coverUrl) {
        return new AdCardDto(
                ad.getId(),
                ad.getCode(),
                ad.getBrand(),
                ad.getModel(),
                ad.getYear(),
                ad.getPrice(),
                ad.getPromoPrice(),
                ad.getMileage(),
                ad.getEngineVolume(),
                ad.getFuelType(),
                ad.isVerifiedByDealer(),
                coverUrl,
                ad.getViewsTotal(),
                ad.getDealer() != null ? ad.getDealer().getPhone() : null
        );
    }

    // -------------------- Public details --------------------

    @Override
    @Transactional(readOnly = true)
    public AdDetailsDto getPublicAd(Long id) {
        Ad ad = adRepository.findDetails(id)
                .orElseThrow(() -> new NotFoundException("Ad not found: " + id));

        if (ad.getStatus() != AdStatus.PUBLISHED && ad.getStatus() != AdStatus.SOLD) {
            throw new NotFoundException("Ad is not public");
        }

        Dealer d = ad.getDealer();

        List<String> media = adMediaRepository.findByAd_IdOrderBySortOrderAscIdAsc(id).stream()
                .map(AdMedia::getUrl)
                .filter(Objects::nonNull)
                .toList();

        String coverUrl = media.isEmpty() ? null : media.get(0);

        return new AdDetailsDto(
                ad.getId(),
                ad.getCode(),
                ad.getBrand(),
                ad.getModel(),
                ad.getYear(),
                ad.getPrice(),
                ad.getPromoPrice(),
                ad.getMileage(),
                ad.getEngineVolume(),
                ad.getFuelType(),
                ad.isVerifiedByDealer(),
                ad.getDescription(),
                ad.getViewsTotal(),
                ad.getContactClicksTotal(),
                ad.getFavoritesTotal(),
                new AdDetailsDto.DealerShort(
                        d.getName(),
                        d.getSlug(),
                        d.getCity(),
                        d.getAddress(),
                        d.getPhone(),
                        d.getPhotoUrl(),
                        d.getRating()
                ),
                coverUrl,
                media
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AdDetailsDto getByCode(String code) {
        String c = normalizeCodeOrThrow(code);

        Ad ad = adRepository.findByCodeAndStatusIn(c, List.of(AdStatus.PUBLISHED, AdStatus.SOLD))
                .orElseThrow(() -> new NotFoundException("Ad not found by code: " + c));

        return getPublicAd(ad.getId());
    }

    // -------------------- Draft lifecycle --------------------

    @Override
    @Transactional
    public CreateDraftResponse createDraft(CreateDraftRequest req) {
        User owner = userRepository.findByTelegramUserId(req.telegramUserId())
                .orElseThrow(() -> new BadRequestException("Telegram user not registered: " + req.telegramUserId()));

        Dealer dealer = dealerRepository.findById(req.dealerId())
                .filter(Dealer::isActive)
                .orElseThrow(() -> new BadRequestException("Dealer not found: " + req.dealerId()));

        Instant now = Instant.now();

        Ad ad = Ad.builder()
                .dealer(dealer)
                .owner(owner)
                .status(AdStatus.DRAFT)
                .verifiedByDealer(false)
                .createdAt(now)   // если добавишь @PrePersist, это можно убрать
                .updatedAt(now)   // если добавишь @PreUpdate, это можно убрать
                .build();

        ad = adRepository.save(ad);
        return new CreateDraftResponse(ad.getId());
    }

    @Override
    @Transactional
    public CreateDraftResponse createDraftForUser(Long userId, Long dealerId) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("User not found: " + userId));

        Dealer dealer = dealerRepository.findById(dealerId)
                .filter(Dealer::isActive)
                .orElseThrow(() -> new BadRequestException("Dealer not found: " + dealerId));

        Instant now = Instant.now();

        Ad ad = Ad.builder()
                .dealer(dealer)
                .owner(owner)
                .status(AdStatus.DRAFT)
                .verifiedByDealer(false)
                .createdAt(now)   // если добавишь @PrePersist, это можно убрать
                .updatedAt(now)   // если добавишь @PreUpdate, это можно убрать
                .build();

        ad = adRepository.save(ad);
        return new CreateDraftResponse(ad.getId());
    }

    @Override
    @Transactional
    public void updateDraft(Long adId, UpdateAdDraftRequest req) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new NotFoundException("Ad not found: " + adId));

        if (ad.getStatus() != AdStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT can be updated");
        }

        if (req.brand() != null) ad.setBrand(req.brand());
        if (req.model() != null) ad.setModel(req.model());
        if (req.year() != null) ad.setYear(req.year());
        if (req.price() != null) ad.setPrice(req.price());
        if (req.mileage() != null) ad.setMileage(req.mileage());
        if (req.description() != null) ad.setDescription(req.description());
        if (req.verifiedByDealer() != null) ad.setVerifiedByDealer(req.verifiedByDealer());
        if (req.fuelType() != null) ad.setFuelType(req.fuelType());
        if (req.engineVolume() != null) ad.setEngineVolume(req.engineVolume());

        // если нет @PreUpdate в Ad — оставь это:
        ad.setUpdatedAt(Instant.now());

        adRepository.save(ad);
    }

    @Override
    @Transactional
    public UploadMediaResponse uploadPhoto(Long adId, MultipartFile file) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new NotFoundException("Ad not found: " + adId));

        if (ad.getStatus() != AdStatus.DRAFT) {
            throw new BadRequestException("Media allowed only for DRAFT");
        }

        String url = mediaStorage.save(file);

        int order = adMediaRepository.maxSortOrder(adId) + 1;

        adMediaRepository.save(AdMedia.builder()
                .ad(ad)
                .type(MediaType.PHOTO)
                .url(url)
                .sortOrder(order)
                .build());

        return new UploadMediaResponse(true, url);
    }

    @Override
    @Transactional
    public PublishAdResponse publish(Long adId) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new NotFoundException("Ad not found: " + adId));

        if (ad.getStatus() != AdStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT can be published");
        }

        publishPolicy.validateOrThrow(adId, ad);

        Instant now = Instant.now();

        for (int i = 0; i < 50; i++) {
            String code = codeGenerator.nextCode();

            ad.setCode(code);
            ad.setStatus(AdStatus.PUBLISHED);
            ad.setUpdatedAt(now); // если будет @PreUpdate — можно убрать

            try {
                adRepository.saveAndFlush(ad);
                outboxService.enqueueAdPublished(ad.getId());
                return new PublishAdResponse(ad.getId(), code, buildPublicUrl(code));
            } catch (DataIntegrityViolationException dup) {
                // коллизия unique(code) → пробуем другой
                ad.setCode(null);
                ad.setStatus(AdStatus.DRAFT);
            }
        }

        throw new IllegalStateException("Failed to generate unique code");
    }

    private String buildPublicUrl(String code) {
        return PUBLIC_BASE + code;
    }

    // -------------------- Internal + promo --------------------

    private String normalizeCodeOrThrow(String raw) {
        String c = raw == null ? "" : raw.trim();
        if (!CODE_6.matcher(c).matches()) {
            throw new BadRequestException("code must be 6 digits, example: 000123");
        }
        return c;
    }

    @Override
    @Transactional(readOnly = true)
    public InternalAdByCodeDto getInternalByCode(String code) {
        String c = normalizeCodeOrThrow(code);

        Ad ad = adRepository.findByCodeAndStatusIn(c, List.of(AdStatus.PUBLISHED))
                .orElseThrow(() -> new NotFoundException("Ad not found by code: " + c));

        return new InternalAdByCodeDto(
                ad.getId(),
                ad.getCode(),
                ad.getBrand(),
                ad.getModel(),
                ad.getYear(),
                ad.getPrice(),
                ad.getPromoPrice()
        );
    }

    @Override
    @Transactional
    public SetPromoByCodeResponse setPromoByCode(String code, Long promoPrice, boolean keepCurrentPrice) {
        String c = normalizeCodeOrThrow(code);

        Ad ad = adRepository.findByCodeAndStatusIn(c, List.of(AdStatus.PUBLISHED))
                .orElseThrow(() -> new NotFoundException("Ad not found by code: " + c));

        if (ad.getPrice() == null || ad.getPrice() <= 0) {
            throw new BadRequestException("ad has invalid price");
        }

        Long newPromoPrice = keepCurrentPrice ? ad.getPrice() : promoPrice;

        if (newPromoPrice == null || newPromoPrice <= 0) {
            throw new BadRequestException("promoPrice is required and must be > 0 (or set keepCurrentPrice=true)");
        }

        if (newPromoPrice > ad.getPrice()) {
            throw new BadRequestException("promoPrice must be <= price");
        }

        Instant now = Instant.now();
        ad.setPromoPrice(newPromoPrice);
        ad.setPromoStartedAt(now);
        ad.setUpdatedAt(now); // если @PreUpdate — можно убрать

        adRepository.save(ad);

        return new SetPromoByCodeResponse(
                ad.getId(),
                ad.getCode(),
                ad.getPrice(),
                ad.getPromoPrice(),
                ad.getPromoStartedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public void assertDraftAccess(Long adId, Long userId, Long dealerId) {
        Ad ad = adRepository.findByIdAndOwner_IdAndDealer_Id(adId, userId, dealerId)
                .orElseThrow(() -> new NotFoundException("Draft not found or not yours"));

        if (ad.getStatus() != AdStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT can be edited");
        }
    }
}
