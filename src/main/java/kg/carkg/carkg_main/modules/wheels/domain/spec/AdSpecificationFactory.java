package kg.carkg.carkg_main.modules.wheels.domain.spec;

import kg.carkg.carkg_main.modules.wheels.domain.entity.Ad;
import kg.carkg.carkg_main.modules.wheels.domain.enums.AdStatus;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AdSpecificationFactory {

    public Specification<Ad> forDealerPublished(Long dealerId, AdSearchCriteria c) {
        return Specification.<Ad>where((r, q, cb) -> cb.equal(r.get("status"), AdStatus.PUBLISHED))
                .and((r, q, cb) -> cb.equal(r.get("dealer").get("id"), dealerId))
                .and(eqLower("brand", c.brand()))
                .and(eqLower("model", c.model()))
                .and(gte("year", c.yearMin()))
                .and(lte("year", c.yearMax()))
                .and(gte("price", c.priceMin()))
                .and(lte("price", c.priceMax()))
                .and(lte("mileage", c.mileageMax()))
                .and(eq("verifiedByDealer", c.verified()));
    }

    private Specification<Ad> eqLower(String field, String value) {
        return (r, q, cb) -> value == null ? cb.conjunction()
                : cb.equal(cb.lower(r.get(field)), value.toLowerCase());
    }

    private <T extends Comparable<T>> Specification<Ad> gte(String field, T value) {
        return (r, q, cb) -> value == null ? cb.conjunction()
                : cb.greaterThanOrEqualTo(r.get(field), value);
    }

    private <T extends Comparable<T>> Specification<Ad> lte(String field, T value) {
        return (r, q, cb) -> value == null ? cb.conjunction()
                : cb.lessThanOrEqualTo(r.get(field), value);
    }

    private Specification<Ad> eq(String field, Object value) {
        return (r, q, cb) -> value == null ? cb.conjunction()
                : cb.equal(r.get(field), value);
    }

    public Specification<Ad> publicSearch(Long dealerId, String q, AdSearchCriteria c) {
        return Specification.<Ad>where((r, query, cb) -> cb.equal(r.get("status"), AdStatus.PUBLISHED))
                .and((r, query, cb) -> dealerId == null ? cb.conjunction()
                        : cb.equal(r.get("dealer").get("id"), dealerId))
                .and(eqLower("brand", c.brand()))
                .and(eqLower("model", c.model()))
                .and(gte("year", c.yearMin()))
                .and(lte("year", c.yearMax()))
                .and(gte("price", c.priceMin()))
                .and(lte("price", c.priceMax()))
                .and(lte("mileage", c.mileageMax()))
                .and(eq("verifiedByDealer", c.verified()))
                .and(textQuery(q));
    }

    private Specification<Ad> textQuery(String q) {
        return (r, query, cb) -> {
            if (!StringUtils.hasText(q)) return cb.conjunction();
            String like = "%" + q.trim().toLowerCase() + "%";
            // бренд или модель содержит текст
            return cb.or(
                    cb.like(cb.lower(r.get("brand")), like),
                    cb.like(cb.lower(r.get("model")), like)
            );
        };
    }

}
