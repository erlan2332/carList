package kg.carkg.carkg_main.modules.dealers.usecase.impl;

import kg.carkg.carkg_main.shared.common.BadRequestException;
import kg.carkg.carkg_main.modules.dealers.domain.entity.Dealer;
import kg.carkg.carkg_main.modules.dealers.dto.CreateDealerRequest;
import kg.carkg.carkg_main.modules.dealers.dto.DealerDto;
import kg.carkg.carkg_main.modules.dealers.repository.DealerRepository;
import kg.carkg.carkg_main.modules.dealers.usecase.DealerAdminUseCases;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DealerAdminUseCasesImpl implements DealerAdminUseCases {

    private final DealerRepository dealerRepository;

    public DealerAdminUseCasesImpl(DealerRepository dealerRepository) {
        this.dealerRepository = dealerRepository;
    }

    @Override
    @Transactional
    public DealerDto createDealer(CreateDealerRequest req) {
        String slug = normalizeSlug(req.getSlug());

        // slug должен быть уникальным
        if (dealerRepository.findBySlug(slug).isPresent()) {
            throw new BadRequestException("Dealer with slug already exists: " + slug);
        }

        boolean active = req.getActive() == null || req.getActive();

        Dealer dealer = Dealer.builder()
                .name(req.getName().trim())
                .slug(slug)
                .city(req.getCity().trim())
                .address(req.getAddress() == null ? null : req.getAddress().trim())
                .phone(req.getPhone() == null ? null : req.getPhone().trim())
                .active(active)
                .build();

        dealer = dealerRepository.save(dealer);

        return new DealerDto(
                dealer.getId(),
                dealer.getName(),
                dealer.getSlug(),
                dealer.getCity(),
                dealer.getAddress(),
                dealer.getPhone(),
                dealer.getPhotoUrl(),
                dealer.getRating()
        );

    }

    private String normalizeSlug(String raw) {
        String s = raw == null ? "" : raw.trim().toLowerCase();
        // простая нормализация: оставляем a-z 0-9 и '-', пробелы -> '-'
        s = s.replace(" ", "-");
        s = s.replaceAll("[^a-z0-9\\-]", "");
        s = s.replaceAll("\\-+", "-");
        s = s.replaceAll("(^\\-|\\-$)", "");

        if (s.isBlank()) {
            throw new BadRequestException("slug is invalid (use латиницу/цифры/дефис), example: auto-plaza");
        }
        return s;
    }
}
