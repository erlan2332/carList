package kg.carkg.carkg_main.modules.catalog.service;

import kg.carkg.carkg_main.modules.catalog.dto.VpicModelsResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VpicCatalogService {

    private final RestClient restClient;

    // простой in-memory cache (make -> models)
    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private static final Duration TTL = Duration.ofHours(12);

    // ✅ FIX: больше не нужен RestClient.Builder как Spring-bean
    public VpicCatalogService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://vpic.nhtsa.dot.gov")
                .build();
    }

    public List<String> listMakes(String q) {
        return listAllMakes(q);
    }

    // ---- All makes ----
    @SuppressWarnings("unchecked")
    public List<String> listAllMakes(String q) {
        String url = "/api/vehicles/GetAllMakes?format=json";

        Map<String, Object> raw = restClient.get()
                .uri(url)
                .retrieve()
                .body(Map.class);

        if (raw == null) return List.of();

        Object results = raw.get("Results");
        if (!(results instanceof List<?> list)) return List.of();

        String qq = q == null ? "" : q.trim().toLowerCase();

        return list.stream()
                .filter(Objects::nonNull)
                .map(x -> (Map<String, Object>) x)
                .map(m -> String.valueOf(m.get("Make_Name")))
                .map(String::trim)
                .filter(name -> !name.isBlank())
                .filter(name -> qq.isEmpty() || name.toLowerCase().contains(qq))
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    public List<ModelRow> listModelsForMake(String make, String q) {
        if (make == null || make.isBlank()) return List.of();

        String key = make.trim().toLowerCase();
        List<ModelRow> models = getOrLoadModels(key);

        String qq = q == null ? "" : q.trim().toLowerCase();
        if (qq.isEmpty()) return models;

        return models.stream()
                .filter(m -> m.model() != null && m.model().toLowerCase().contains(qq))
                .toList();
    }

    private List<ModelRow> getOrLoadModels(String makeKey) {
        CacheEntry entry = cache.get(makeKey);
        if (entry != null && !entry.isExpired()) return entry.models;

        String encoded = UriUtils.encodePathSegment(makeKey, StandardCharsets.UTF_8);
        String url = "/api/vehicles/GetModelsForMake/" + encoded + "?format=json";

        VpicModelsResponse resp = restClient.get()
                .uri(url)
                .retrieve()
                .body(VpicModelsResponse.class);

        List<ModelRow> models = Optional.ofNullable(resp)
                .map(VpicModelsResponse::Results)
                .orElse(List.of())
                .stream()
                .filter(Objects::nonNull)
                .map(x -> new ModelRow(x.Model_ID(), safeTrim(x.Model_Name())))
                .filter(x -> x.model() != null && !x.model().isBlank())
                .distinct()
                .sorted(Comparator.comparing(ModelRow::model, String.CASE_INSENSITIVE_ORDER))
                .toList();

        cache.put(makeKey, new CacheEntry(models, System.currentTimeMillis() + TTL.toMillis()));
        return models;
    }

    private String safeTrim(String s) {
        return s == null ? null : s.trim();
    }

    private static class CacheEntry {
        final List<ModelRow> models;
        final long expiresAt;

        CacheEntry(List<ModelRow> models, long expiresAt) {
            this.models = models;
            this.expiresAt = expiresAt;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }

    public record ModelRow(Integer id, String model) {}
}
