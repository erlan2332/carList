package kg.carkg.carkg_main.modules.stats.visits.controller;

import jakarta.validation.Valid;

import kg.carkg.carkg_main.modules.stats.visits.dto.TrackVisitRequest;
import kg.carkg.carkg_main.modules.stats.visits.usecase.VisitUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/kg/carkg/carkg_main/api/v1/visits")
@RequiredArgsConstructor
public class VisitController {

    private final VisitUseCases visitUseCases;

    @PostMapping
    public void track(@RequestBody @Valid TrackVisitRequest req) {
        visitUseCases.track(req.type(), req.dealerSlug(), req.visitorId());
    }
}
