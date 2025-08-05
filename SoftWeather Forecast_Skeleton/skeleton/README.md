# SoftWeather Forecast Application

A Spring Boot application for managing weather forecasts for cities across different countries.

## Features

- **Country Management**: Import countries from JSON files
- **City Management**: Import cities from JSON files with country associations
- **Weather Forecasts**: Import weather forecasts from XML files
- **Data Export**: Export Sunday forecasts for cities with population less than 150,000

## Data Model

### Entities
- **Country**: Contains country name and currency
- **City**: Contains city name, description, population, and country association
- **Forecast**: Contains weather data including temperature, sunrise/sunset times, and day of week

### Data Validation
- Country names: 2-60 characters, unique
- City names: 2-60 characters, unique, minimum population 500
- Temperature ranges: -20°C to 60°C (max), -50°C to 40°C (min)
- Day of week: FRIDAY, SATURDAY, SUNDAY

## API Endpoints

### Import Endpoints
- `GET /import/json` - JSON import page
- `GET /import/xml` - XML import page
- `GET /import/countries` - View countries JSON data
- `POST /import/countries` - Import countries
- `GET /import/cities` - View cities JSON data
- `POST /import/cities` - Import cities
- `GET /import/forecasts` - View forecasts XML data
- `POST /import/forecasts` - Import forecasts

### Export Endpoints
- `GET /export/best-offers` - Export Sunday forecasts for small cities

## Database Configuration

The application uses MySQL with the following configuration:
- Database: `SoftWeather_Forecast`
- Username: `root`
- Password: `1234`
- Port: `3306`

## Running the Application

1. Ensure MySQL is running on localhost:3306
2. Run the Spring Boot application
3. Access the application at `http://localhost:8000`

## Data Files

- `src/main/resources/files/json/countries.json` - Country data
- `src/main/resources/files/json/cities.json` - City data
- `src/main/resources/files/xml/forecasts.xml` - Weather forecast data

## Technologies Used

- Spring Boot 2.5.3
- Spring Data JPA
- MySQL
- Thymeleaf
- Gson (JSON processing)
- JAXB (XML processing)
- ModelMapper
- Validation API 