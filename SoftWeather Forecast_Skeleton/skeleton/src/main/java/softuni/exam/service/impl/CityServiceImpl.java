package softuni.exam.service.impl;

import com.google.gson.Gson;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import softuni.exam.models.dto.CityImportDto;
import softuni.exam.models.entity.City;
import softuni.exam.models.entity.Country;
import softuni.exam.repository.CityRepository;
import softuni.exam.repository.CountryRepository;
import softuni.exam.service.CityService;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CityServiceImpl implements CityService {

    private static final String CITIES_FILE_PATH = "src/main/resources/files/json/cities.json";

    private final CityRepository cityRepository;
    private final CountryRepository countryRepository;
    private final ModelMapper modelMapper;
    private final Gson gson;
    private final Validator validator;

    @Autowired
    public CityServiceImpl(CityRepository cityRepository, CountryRepository countryRepository, ModelMapper modelMapper, Gson gson, Validator validator) {
        this.cityRepository = cityRepository;
        this.countryRepository = countryRepository;
        this.modelMapper = modelMapper;
        this.gson = gson;
        this.validator = validator;
    }

    @Override
    public boolean areImported() {
        return this.cityRepository.count() > 0;
    }

    @Override
    public String readCitiesFileContent() throws IOException {
        return Files.readString(Path.of(CITIES_FILE_PATH));
    }

    @Override
    public String importCities() throws IOException {
        String jsonContent = readCitiesFileContent();
        CityImportDto[] cityImportDtos = this.gson.fromJson(jsonContent, CityImportDto[].class);

        return Arrays.stream(cityImportDtos)
                .map(this::importCity)
                .collect(Collectors.joining("\n"));
    }

    private String importCity(CityImportDto cityImportDto) {
        Set<ConstraintViolation<CityImportDto>> violations = this.validator.validate(cityImportDto);

        if (!violations.isEmpty()) {
            return "Invalid city";
        }

        if (this.cityRepository.findByCityName(cityImportDto.getCityName()).isPresent()) {
            return "Invalid city";
        }

        Optional<Country> country = this.countryRepository.findById(cityImportDto.getCountry());
        if (country.isEmpty()) {
            return "Invalid city";
        }

        City city = this.modelMapper.map(cityImportDto, City.class);
        city.setCountry(country.get());
        this.cityRepository.save(city);

        return String.format("Successfully imported city %s", city.getCityName());
    }

    @Override
    public City findCityById(Long id) {
        return this.cityRepository.findById(id).orElse(null);
    }
} 