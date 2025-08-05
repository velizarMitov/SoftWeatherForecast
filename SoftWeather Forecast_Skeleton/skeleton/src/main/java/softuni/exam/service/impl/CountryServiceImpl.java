package softuni.exam.service.impl;

import com.google.gson.Gson;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import softuni.exam.models.dto.CountryImportDto;
import softuni.exam.models.entity.Country;
import softuni.exam.repository.CountryRepository;
import softuni.exam.service.CountryService;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CountryServiceImpl implements CountryService {

    private static final String COUNTRIES_FILE_PATH = "src/main/resources/files/json/countries.json";

    private final CountryRepository countryRepository;
    private final ModelMapper modelMapper;
    private final Gson gson;
    private final Validator validator;

    @Autowired
    public CountryServiceImpl(CountryRepository countryRepository, ModelMapper modelMapper, Gson gson, Validator validator) {
        this.countryRepository = countryRepository;
        this.modelMapper = modelMapper;
        this.gson = gson;
        this.validator = validator;
    }

    @Override
    public boolean areImported() {
        return this.countryRepository.count() > 0;
    }

    @Override
    public String readCountriesFromFile() throws IOException {
        return Files.readString(Path.of(COUNTRIES_FILE_PATH));
    }

    @Override
    public String importCountries() throws IOException {
        String jsonContent = readCountriesFromFile();
        CountryImportDto[] countryImportDtos = this.gson.fromJson(jsonContent, CountryImportDto[].class);

        return Arrays.stream(countryImportDtos)
                .map(this::importCountry)
                .collect(Collectors.joining("\n"));
    }

    private String importCountry(CountryImportDto countryImportDto) {
        Set<ConstraintViolation<CountryImportDto>> violations = this.validator.validate(countryImportDto);

        if (!violations.isEmpty()) {
            return "Invalid country";
        }

        if (this.countryRepository.findCountryByCountryName(countryImportDto.getCountryName()).isPresent()) {
            return "Invalid country";
        }

        Country country = this.modelMapper.map(countryImportDto, Country.class);
        this.countryRepository.save(country);

        return String.format("Successfully imported country %s", country.getCountryName());
    }

    @Override
    public Country findCountryByName(String countryName) {
        return this.countryRepository.findCountryByCountryName(countryName).orElse(null);
    }

    @Override
    public Country saveNonExistentCountry(String countryName) {
        Country country = new Country();
        country.setCountryName(countryName);
        country.setCurrency("Unknown");
        return this.countryRepository.save(country);
    }
} 