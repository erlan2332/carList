package kg.carkg.carkg_main.modules.dealers.usecase;

import kg.carkg.carkg_main.modules.dealers.dto.CreateDealerRequest;
import kg.carkg.carkg_main.modules.dealers.dto.DealerDto;

public interface DealerAdminUseCases {
    DealerDto createDealer(CreateDealerRequest req);
}
