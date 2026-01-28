package kg.carkg.carkg_main.modules.wheels.controller.internal;

import jakarta.validation.Valid;
import kg.carkg.carkg_main.modules.wheels.dto.internal.*;
import kg.carkg.carkg_main.modules.wheels.usecase.AdUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/internal/ads")
@RequiredArgsConstructor
public class InternalAdController {

    private final AdUseCases adUseCases;

    @PostMapping("/drafts")
    public CreateDraftResponse createDraft(@RequestBody @Valid CreateDraftRequest req) {
        return adUseCases.createDraft(req);
    }

    @PatchMapping("/{adId}")
    public void updateDraft(@PathVariable Long adId, @RequestBody UpdateAdDraftRequest req) {
        adUseCases.updateDraft(adId, req);
    }

    @PostMapping("/{adId}/media")
    public UploadMediaResponse upload(@PathVariable Long adId, @RequestParam("file") MultipartFile file) {
        return adUseCases.uploadPhoto(adId, file);
    }

    @PostMapping("/{adId}/publish")
    public PublishAdResponse publish(@PathVariable Long adId) {
        return adUseCases.publish(adId);
    }
}
