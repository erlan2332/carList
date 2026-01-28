package kg.carkg.carkg_main.modules.dealers.usecase.impl;

import kg.carkg.carkg_main.shared.common.NotFoundException;
import kg.carkg.carkg_main.modules.dealers.domain.entity.Dealer;
import kg.carkg.carkg_main.modules.dealers.dto.DealerDto;
import kg.carkg.carkg_main.modules.dealers.repository.DealerRepository;
import kg.carkg.carkg_main.modules.dealers.usecase.DealerUseCases;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DealerUseCasesImpl implements DealerUseCases {

    private final DealerRepository dealerRepository;

    public DealerUseCasesImpl(DealerRepository dealerRepository) {
        this.dealerRepository = dealerRepository;
    }

    @Override
    public List<DealerDto> listActiveDealers() {
        return dealerRepository.findAll().stream()
                .filter(Dealer::isActive)
                .map(d -> new DealerDto(
                        d.getId(),
                        d.getName(),
                        d.getSlug(),
                        d.getCity(),
                        d.getAddress(),
                        d.getPhone(),
                        d.getPhotoUrl(),
                        d.getRating()
                ))
                .toList();
    }

    @Override
    public DealerDto getDealerBySlug(String slug) {
        Dealer d = dealerRepository.findBySlug(slug)
                .filter(Dealer::isActive)
                .orElseThrow(() -> new NotFoundException("Dealer not found: " + slug));

        return new DealerDto(
                d.getId(),
                d.getName(),
                d.getSlug(),
                d.getCity(),
                d.getAddress(),
                d.getPhone(),
                d.getPhotoUrl(),
                d.getRating()
        );

    }
}
