package kg.carkg.carkg_main.modules.wheels.controller.internal;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import kg.carkg.carkg_main.modules.users.usecase.UserUseCases;
import kg.carkg.carkg_main.modules.wheels.dto.internal.*;
import kg.carkg.carkg_main.modules.wheels.usecase.AdUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/internal/ads")
@RequiredArgsConstructor
public class AdWizardController {

    private final AdUseCases adUseCases;
    private final UserUseCases userUseCases;
    private final ObjectMapper objectMapper;

    @PostMapping(
            value = "/wizard",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public AdWizardResponse wizard(
            @RequestPart("data") String dataJson,
            @RequestPart(value = "photos", required = false) List<MultipartFile> photos
    ) throws Exception {
        AdWizardRequest data = objectMapper.readValue(dataJson, AdWizardRequest.class);
        Long userId = userUseCases.upsertByPhone(data.phone(), data.whatsapp());
        Long adId = data.adId();
        if (adId == null) {
            CreateDraftResponse draft = adUseCases.createDraftForUser(userId, data.dealerId());
            adId = draft.adId();
        }
        UpdateAdDraftRequest upd = new UpdateAdDraftRequest(
                data.brand(),
                data.model(),
                data.year(),
                data.price(),
                data.mileage(),
                data.description(),
                data.verifiedByDealer(),
                data.fuelType(),
                data.engineVolume()
        );
        adUseCases.updateDraft(adId, upd);

        // 5) загрузка фото (если есть)
        List<String> uploadedUrls = new ArrayList<>();
        if (photos != null) {
            for (MultipartFile f : photos) {
                if (f == null || f.isEmpty()) continue;
                UploadMediaResponse r = adUseCases.uploadPhoto(adId, f);
                if (r != null && r.url() != null) uploadedUrls.add(r.url());
            }
        }

        // 6) publish опционально
        PublishAdResponse pub = null;
        boolean doPublish = data.publish() != null && data.publish();
        if (doPublish) {
            pub = adUseCases.publish(adId);
        }

        return new AdWizardResponse(
                adId,
                pub != null ? pub.code() : null,
                pub != null ? pub.publicUrl() : null,
                uploadedUrls
        );
    }
}
