package kg.carkg.carkg_main.modules.wheels.controller.publicapi;

import jakarta.validation.Valid;
import kg.carkg.carkg_main.modules.wheels.dto.events.CreateEventRequest;
import kg.carkg.carkg_main.modules.stats.usecase.StatsUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ads/{adId}/events")
@RequiredArgsConstructor
public class AdEventController {

    private final StatsUseCases statsUseCases;

    @PostMapping
    public void create(@PathVariable Long adId, @RequestBody @Valid CreateEventRequest req) {
        statsUseCases.trackEvent(adId, req.type(), req.source());
    }
}
