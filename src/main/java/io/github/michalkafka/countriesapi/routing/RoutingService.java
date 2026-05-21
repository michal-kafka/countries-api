package io.github.michalkafka.countriesapi.routing;

import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

@Service
public class RoutingService {

    private final CountryGraph countryGraph;

    public RoutingService(CountryGraph countryGraph) {
        this.countryGraph = countryGraph;
    }

    public List<String> findRoute(String originValue, String destinationValue) {
        String origin = CountryGraph.normalize(originValue);
        String destination = CountryGraph.normalize(destinationValue);

        validateCountry(origin, "origin");
        validateCountry(destination, "destination");

        if (origin.equals(destination)) {
            return List.of(origin);
        }

        Queue<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        Map<String, String> previous = new HashMap<>();

        queue.add(origin);
        visited.add(origin);

        while (!queue.isEmpty()) {
            String current = queue.remove();

            for (String neighbor : countryGraph.neighbors(current)) {
                if (!visited.add(neighbor)) {
                    continue;
                }

                previous.put(neighbor, current);
                if (neighbor.equals(destination)) {
                    return reconstructRoute(previous, origin, destination);
                }

                queue.add(neighbor);
            }
        }

        throw new RoutingException("No land route found from %s to %s".formatted(origin, destination));
    }

    private void validateCountry(String countryCode, String role) {
        if (countryCode == null || countryCode.isBlank() || !countryGraph.contains(countryCode)) {
            throw new RoutingException("Unknown %s country code: %s".formatted(role, countryCode));
        }
    }

    private List<String> reconstructRoute(Map<String, String> previous, String origin, String destination) {
        List<String> route = new ArrayList<>();
        String current = destination;

        while (current != null) {
            route.add(current);
            if (current.equals(origin)) {
                break;
            }
            current = previous.get(current);
        }

        Collections.reverse(route);
        return route;
    }
}
