package io.github.michalkafka.countriesapi.routing;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class CountryDataIntegrationTest {

    @Autowired
    private CountryGraph countryGraph;

    @Autowired
    private RoutingService routingService;

    @Test
    void loadsBundledCountriesDataset() {
        assertThat(countryGraph.size()).isGreaterThan(200);
        assertThat(countryGraph.contains("CZE")).isTrue();
        assertThat(countryGraph.neighbors("CZE")).contains("AUT", "DEU", "POL", "SVK");
    }

    @Test
    void findsExpectedRealLandRouteFromCzechiaToItaly() {
        List<String> route = routingService.findRoute("CZE", "ITA");

        assertThat(route).containsExactly("CZE", "AUT", "ITA");
    }

    @Test
    void returnsBadRequestScenarioForDisconnectedRealCountries() {
        assertThatThrownBy(() -> routingService.findRoute("CZE", "USA"))
                .isInstanceOf(RoutingException.class);
    }
}
