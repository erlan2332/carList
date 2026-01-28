package kg.carkg.carkg_main.modules.wheels.controller.publicapi;

import kg.carkg.carkg_main.modules.wheels.dto.publicapi.AdDetailsDto;
import kg.carkg.carkg_main.modules.wheels.usecase.AdUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import kg.carkg.carkg_main.shared.dto.PageResponse;
import kg.carkg.carkg_main.modules.wheels.dto.publicapi.AdCardDto;
import org.springframework.data.domain.*;

@RestController
@RequestMapping("/api/v1/ads")
@RequiredArgsConstructor
public class AdController {

    private final AdUseCases adUseCases;

    @GetMapping("/{id}")
    public AdDetailsDto get(@PathVariable Long id) {
        return adUseCases.getPublicAd(id);
    }

    @GetMapping("/by-code/{code}")
    public AdDetailsDto byCode(@PathVariable String code) {
        return adUseCases.getByCode(code);
    }

    @GetMapping
    public PageResponse<AdCardDto> list(
            @RequestParam(required = false) String dealer,  // slug автосалона
            @RequestParam(required = false) String q,       // общий поиск: "toyota camry"
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) Integer yearMin,
            @RequestParam(required = false) Integer yearMax,
            @RequestParam(required = false) Long priceMin,
            @RequestParam(required = false) Long priceMax,
            @RequestParam(required = false) Integer mileageMax,
            @RequestParam(required = false) Boolean verified,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "24") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort
    ) {
        Pageable pageable = PageRequest.of(page, size, allowSort(sort));
        return PageResponse.from(adUseCases.listPublicAds(
                dealer, q, brand, model, yearMin, yearMax, priceMin, priceMax, mileageMax, verified, pageable
        ));
    }

    private Sort allowSort(String sort) {
        String[] p = sort.split(",");
        String field = p[0];
        String dir = p.length > 1 ? p[1] : "desc";

        if (!field.equals("createdAt") && !field.equals("price") && !field.equals("year")) field = "createdAt";
        Sort.Direction d = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(d, field);
    }
}
