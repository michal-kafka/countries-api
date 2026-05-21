package io.github.michalkafka.countriesapi.routing;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RoutingServiceTest {

    @Test
    void returnsShortestRouteByNumberOfBorders() {
        RoutingService service = serviceFor(Map.of(
                "AAA", List.of("BBB", "CCC"),
                "BBB", List.of("DDD"),
                "CCC", List.of("EEE"),
                "EEE", List.of("DDD")
        ));

        List<String> route = service.findRoute("AAA", "DDD");

        assertThat(route).containsExactly("AAA", "BBB", "DDD");
    }

    @Test
    void normalizesLowercaseCountryCodes() {
        RoutingService service = serviceFor(Map.of(
                "AAA", List.of("BBB"),
                "BBB", List.of("CCC")
        ));

        List<String> route = service.findRoute("aaa", "ccc");

        assertThat(route).containsExactly("AAA", "BBB", "CCC");
    }

    @Test
    void returnsSingleCountryRouteWhenOriginAndDestinationAreSame() {
        RoutingService service = serviceFor(Map.of("CZE", List.of("AUT")));

        List<String> route = service.findRoute("CZE", "CZE");

        assertThat(route).containsExactly("CZE");
    }

    @Test
    void failsForUnknownOrigin() {
        RoutingService service = serviceFor(Map.of("CZE", List.of("AUT")));

        assertThatThrownBy(() -> service.findRoute("XXX", "AUT"))
                .isInstanceOf(RoutingException.class)
                .hasMessageContaining("Unknown origin");
    }

    @Test
    void failsForUnknownDestination() {
        RoutingService service = serviceFor(Map.of("CZE", List.of("AUT")));

        assertThatThrownBy(() -> service.findRoute("CZE", "XXX"))
                .isInstanceOf(RoutingException.class)
                .hasMessageContaining("Unknown destination");
    }

    @Test
    void failsWhenNoLandRouteExists() {
        RoutingService service = serviceFor(Map.of(
                "AAA", List.of("BBB"),
                "CCC", List.of("DDD")
        ));

        assertThatThrownBy(() -> service.findRoute("AAA", "DDD"))
                .isInstanceOf(RoutingException.class)
                .hasMessageContaining("No land route found");
    }

    private RoutingService serviceFor(Map<String, List<String>> edges) {
        return new RoutingService(CountryGraph.fromEdges(edges));
    }
}
