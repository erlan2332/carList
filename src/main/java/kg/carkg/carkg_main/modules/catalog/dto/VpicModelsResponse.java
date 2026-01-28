package kg.carkg.carkg_main.modules.catalog.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VpicModelsResponse(
        int Count,
        List<VpicModelItem> Results
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record VpicModelItem(
            Integer Make_ID,
            String Make_Name,
            Integer Model_ID,
            String Model_Name
    ) {}
}
