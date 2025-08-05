package softuni.exam.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import softuni.exam.models.dto.ForecastImportDto;
import softuni.exam.models.dto.ForecastsRootDto;
import softuni.exam.models.entity.City;
import softuni.exam.models.entity.DayOfWeekEnum;
import softuni.exam.models.entity.Forecast;
import softuni.exam.repository.ForecastRepository;
import softuni.exam.service.CityService;
import softuni.exam.service.ForecastService;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ForecastServiceImpl implements ForecastService {

    private static final String FORECASTS_FILE_PATH = "src/main/resources/files/xml/forecasts.xml";

    private final ForecastRepository forecastRepository;
    private final CityService cityService;
    private final ModelMapper modelMapper;
    private final Validator validator;

    @Autowired
    public ForecastServiceImpl(ForecastRepository forecastRepository, CityService cityService, ModelMapper modelMapper, Validator validator) {
        this.forecastRepository = forecastRepository;
        this.cityService = cityService;
        this.modelMapper = modelMapper;
        this.validator = validator;
    }

    @Override
    public boolean areImported() {
        return this.forecastRepository.count() > 0;
    }

    @Override
    public String readForecastsFromFile() throws IOException {
        return Files.readString(Path.of(FORECASTS_FILE_PATH));
    }

    @Override
    public String importForecasts() throws IOException, JAXBException {
        JAXBContext context = JAXBContext.newInstance(ForecastsRootDto.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();

        File file = new File(FORECASTS_FILE_PATH);
        ForecastsRootDto forecastsRootDto = (ForecastsRootDto) unmarshaller.unmarshal(file);

        return forecastsRootDto.getForecasts()
                .stream()
                .map(this::importForecast)
                .collect(Collectors.joining("\n"));
    }

    private String importForecast(ForecastImportDto forecastImportDto) {
        Set<ConstraintViolation<ForecastImportDto>> violations = this.validator.validate(forecastImportDto);

        if (!violations.isEmpty()) {
            return "Invalid forecast";
        }

        if (forecastImportDto.getDayOfWeek() == null || forecastImportDto.getDayOfWeek().equals("NULL")) {
            return "Invalid forecast";
        }

        DayOfWeekEnum dayOfWeek;
        try {
            dayOfWeek = DayOfWeekEnum.valueOf(forecastImportDto.getDayOfWeek());
        } catch (IllegalArgumentException e) {
            return "Invalid forecast";
        }

        City city = this.cityService.findCityById(forecastImportDto.getCity());
        if (city == null) {
            return "Invalid forecast";
        }

        if (this.forecastRepository.existsByCity_IdAndDayOfWeek(forecastImportDto.getCity(), forecastImportDto.getDayOfWeek())) {
            return "Invalid forecast";
        }

        Forecast forecast = new Forecast();
        forecast.setDayOfWeek(dayOfWeek);
        forecast.setMaxTemperature(forecastImportDto.getMaxTemperature());
        forecast.setMinTemperature(forecastImportDto.getMinTemperature());
        forecast.setSunrise(forecastImportDto.getSunrise());
        forecast.setSunset(forecastImportDto.getSunset());
        forecast.setCity(city);
        this.forecastRepository.save(forecast);

        return String.format("Successfully imported forecast for %s", city.getCityName());
    }

    @Override
    public String exportForecasts() {
        List<Forecast> sundayForecasts = this.forecastRepository
                .findAllByDayOfWeekAndCity_PopulationLessThanOrderByMaxTemperatureDescIdAsc(DayOfWeekEnum.SUNDAY, 150000);

        return sundayForecasts.stream()
                .map(this::formatForecast)
                .collect(Collectors.joining("\n"));
    }

    private String formatForecast(Forecast forecast) {
        return String.format("City: %s\n" +
                        "-min temperature: %.2f\n" +
                        "--max temperature: %.2f\n" +
                        "---sunrise: %s\n" +
                        "----sunset: %s",
                forecast.getCity().getCityName(),
                forecast.getMinTemperature(),
                forecast.getMaxTemperature(),
                forecast.getSunrise(),
                forecast.getSunset());
    }
} 