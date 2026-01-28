package kg.carkg.carkg_main.modules.dealers.controller;

import jakarta.validation.Valid;
import kg.carkg.carkg_main.modules.dealers.dto.CreateDealerRequest;
import kg.carkg.carkg_main.modules.dealers.dto.DealerDto;
import kg.carkg.carkg_main.modules.dealers.usecase.DealerAdminUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/dealers")
@RequiredArgsConstructor
public class InternalDealerController {

    private final DealerAdminUseCases dealerAdminUseCases;

    @PostMapping
    public DealerDto create(@RequestBody @Valid CreateDealerRequest req) {
        return dealerAdminUseCases.createDealer(req);
    }
}
