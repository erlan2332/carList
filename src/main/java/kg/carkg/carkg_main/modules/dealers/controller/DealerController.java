package kg.carkg.carkg_main.modules.dealers.controller;

import kg.carkg.carkg_main.modules.dealers.dto.DealerDto;
import kg.carkg.carkg_main.modules.dealers.usecase.DealerUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dealers")
@RequiredArgsConstructor
public class DealerController {

    private final DealerUseCases dealerUseCases;

    @GetMapping
    public List<DealerDto> list() {
        return dealerUseCases.listActiveDealers();
    }

    @GetMapping("/{slug}")
    public DealerDto get(@PathVariable String slug) {
        return dealerUseCases.getDealerBySlug(slug);
    }
}
