package kg.carkg.carkg_main.modules.catalog.controller;

import kg.carkg.carkg_main.modules.catalog.dto.CatalogDtos;
import kg.carkg.carkg_main.modules.catalog.service.VpicCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final VpicCatalogService vpic;

    // /api/v1/catalog/makes?q=hon
    @GetMapping("/makes")
    public List<CatalogDtos.MakeDto> makes(@RequestParam(value = "q", required = false) String q) {
        return vpic.listMakes(q).stream()
                .map(CatalogDtos.MakeDto::new)
                .toList();
    }

    // /api/v1/catalog/makes/honda/models?q=civ
    @GetMapping("/makes/{make}/models")
    public List<CatalogDtos.ModelDto> models(
            @PathVariable String make,
            @RequestParam(value = "q", required = false) String q
    ) {
        return vpic.listModelsForMake(make, q).stream()
                .map(x -> new CatalogDtos.ModelDto(x.id(), x.model()))
                .toList();
    }
}
