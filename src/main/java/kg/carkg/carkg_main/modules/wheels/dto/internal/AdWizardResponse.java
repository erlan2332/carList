package kg.carkg.carkg_main.modules.wheels.dto.internal;

import java.util.List;

public record AdWizardResponse(
        Long adId,
        String code,
        String publicUrl,
        List<String> uploadedUrls
) {}
