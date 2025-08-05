package softuni.exam.models.entity;

import javax.persistence.*;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Entity
@Table(name = "cities")
public class City extends BaseEntity {

    @Column(name = "city_name", nullable = false, unique = true, length = 60)
    @NotNull
    @Size(min = 2, max = 60)
    private String cityName;

    @Column(columnDefinition = "TEXT")
    @NotNull
    @Size(min = 2)
    private String description;

    @Column(nullable = false)
    @Min(500)
    private int population;

    @ManyToOne(optional = false)
    @JoinColumn(name = "country_id")
    private Country country;

    public City() {
    }

    // Getters and setters
    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPopulation() {
        return population;
    }

    public void setPopulation(int population) {
        this.population = population;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

}
