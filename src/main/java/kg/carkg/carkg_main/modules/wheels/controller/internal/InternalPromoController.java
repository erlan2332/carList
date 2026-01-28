package kg.carkg.carkg_main.modules.wheels.controller.internal;

import jakarta.validation.Valid;
import kg.carkg.carkg_main.modules.wheels.dto.internal.InternalAdByCodeDto;
import kg.carkg.carkg_main.modules.wheels.dto.internal.SetPromoByCodeRequest;
import kg.carkg.carkg_main.modules.wheels.dto.internal.SetPromoByCodeResponse;
import kg.carkg.carkg_main.modules.wheels.usecase.AdUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/ads")
@RequiredArgsConstructor
public class InternalPromoController {

    private final AdUseCases adUseCases;

    @GetMapping("/by-code/{code}")
    public InternalAdByCodeDto getByCodeInternal(@PathVariable String code) {
        return adUseCases.getInternalByCode(code);
    }

    @PostMapping("/by-code/{code}/promo")
    public SetPromoByCodeResponse setPromoByCode(
            @PathVariable String code,
            @RequestBody @Valid SetPromoByCodeRequest req
    ) {
        return adUseCases.setPromoByCode(code, req.promoPrice(), req.keepCurrentPrice());
    }
}
