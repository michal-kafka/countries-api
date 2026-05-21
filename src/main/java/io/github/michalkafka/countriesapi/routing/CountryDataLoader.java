package io.github.michalkafka.countriesapi.routing;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.michalkafka.countriesapi.routing.dto.CountryDto;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Configuration
public class CountryDataLoader {

    private static final String COUNTRIES_RESOURCE = "countries.json";

    @Bean
    CountryGraph countryGraph(ObjectMapper objectMapper) throws IOException {
        ClassPathResource resource = new ClassPathResource(COUNTRIES_RESOURCE);
        try (InputStream inputStream = resource.getInputStream()) {
            List<CountryDto> countries = objectMapper.readValue(inputStream, new TypeReference<>() {
            });
            return CountryGraph.fromCountries(countries);
        }
    }
}
