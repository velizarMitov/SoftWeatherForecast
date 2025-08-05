package softuni.exam.models.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Entity
@Table(name = "countries")
public class Country extends BaseEntity {

    @Column(name = "country_name", nullable = false, unique = true, length = 60)
    @NotNull
    @Size(min = 2, max = 60)
    private String countryName;

    @Column(nullable = false, length = 20)
    @NotNull
    @Size(min = 2, max = 20)
    private String currency;

    public Country() {}

    // Getters и Setters

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
