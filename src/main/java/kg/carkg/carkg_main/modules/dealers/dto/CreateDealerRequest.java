package kg.carkg.carkg_main.modules.dealers.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateDealerRequest {

    @NotBlank
    @Size(max = 180)
    private String name;

    @NotBlank
    @Size(max = 180)
    private String slug; // будет использоваться в URL: /dealers/{slug}

    @NotBlank
    @Size(max = 80)
    private String city;

    @Size(max = 255)
    private String address;

    @Size(max = 120)
    private String phone;

    private Boolean active; // optional

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
