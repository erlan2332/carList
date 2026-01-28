package kg.carkg.carkg_main.modules.wheels.domain.spec;

public class AdSearchCriteria {
    private final String brand;
    private final String model;
    private final Integer yearMin;
    private final Integer yearMax;
    private final Long priceMin;
    private final Long priceMax;
    private final Integer mileageMax;
    private final Boolean verified;

    private AdSearchCriteria(Builder b) {
        this.brand = b.brand;
        this.model = b.model;
        this.yearMin = b.yearMin;
        this.yearMax = b.yearMax;
        this.priceMin = b.priceMin;
        this.priceMax = b.priceMax;
        this.mileageMax = b.mileageMax;
        this.verified = b.verified;
    }

    public String brand() { return brand; }
    public String model() { return model; }
    public Integer yearMin() { return yearMin; }
    public Integer yearMax() { return yearMax; }
    public Long priceMin() { return priceMin; }
    public Long priceMax() { return priceMax; }
    public Integer mileageMax() { return mileageMax; }
    public Boolean verified() { return verified; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String brand;
        private String model;
        private Integer yearMin;
        private Integer yearMax;
        private Long priceMin;
        private Long priceMax;
        private Integer mileageMax;
        private Boolean verified;

        public Builder brand(String v) { this.brand = v; return this; }
        public Builder model(String v) { this.model = v; return this; }
        public Builder yearMin(Integer v) { this.yearMin = v; return this; }
        public Builder yearMax(Integer v) { this.yearMax = v; return this; }
        public Builder priceMin(Long v) { this.priceMin = v; return this; }
        public Builder priceMax(Long v) { this.priceMax = v; return this; }
        public Builder mileageMax(Integer v) { this.mileageMax = v; return this; }
        public Builder verified(Boolean v) { this.verified = v; return this; }

        public AdSearchCriteria build() { return new AdSearchCriteria(this); }
    }
}
