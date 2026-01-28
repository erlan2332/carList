package kg.carkg.carkg_main.modules.dealers.usecase;

import kg.carkg.carkg_main.modules.dealers.dto.DealerDto;

import java.util.List;

public interface DealerUseCases {
    List<DealerDto> listActiveDealers();
    DealerDto getDealerBySlug(String slug);
}
