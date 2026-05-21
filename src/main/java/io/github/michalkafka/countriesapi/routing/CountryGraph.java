package io.github.michalkafka.countriesapi.routing;

import io.github.michalkafka.countriesapi.routing.dto.CountryDto;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

public class CountryGraph {

    private final Map<String, Set<String>> adjacency;

    public CountryGraph(Map<String, Set<String>> adjacency) {
        Map<String, Set<String>> copy = new HashMap<>();
        adjacency.forEach((country, borders) ->
                copy.put(normalize(country), Collections.unmodifiableSet(new TreeSet<>(borders))));
        this.adjacency = Collections.unmodifiableMap(copy);
    }

    public static CountryGraph fromCountries(List<CountryDto> countries) {
        Map<String, Set<String>> graph = new HashMap<>();

        countries.stream()
                .map(CountryDto::cca3)
                .filter(Objects::nonNull)
                .map(CountryGraph::normalize)
                .forEach(code -> graph.putIfAbsent(code, new TreeSet<>()));

        for (CountryDto country : countries) {
            if (country.cca3() == null || country.borders() == null) {
                continue;
            }

            String countryCode = normalize(country.cca3());
            for (String border : country.borders()) {
                if (border == null) {
                    continue;
                }

                String borderCode = normalize(border);
                if (!graph.containsKey(borderCode)) {
                    continue;
                }

                graph.get(countryCode).add(borderCode);
                graph.get(borderCode).add(countryCode);
            }
        }

        return new CountryGraph(graph);
    }

    public boolean contains(String countryCode) {
        return adjacency.containsKey(normalize(countryCode));
    }

    public Set<String> neighbors(String countryCode) {
        return adjacency.getOrDefault(normalize(countryCode), Set.of());
    }

    public int size() {
        return adjacency.size();
    }

    public static String normalize(String countryCode) {
        return countryCode == null ? null : countryCode.trim().toUpperCase(Locale.ROOT);
    }

    public static CountryGraph fromEdges(Map<String, List<String>> edges) {
        Map<String, Set<String>> graph = new HashMap<>();
        edges.keySet().stream()
                .map(CountryGraph::normalize)
                .forEach(code -> graph.putIfAbsent(code, new TreeSet<>()));

        for (Map.Entry<String, List<String>> entry : edges.entrySet()) {
            String source = normalize(entry.getKey());
            graph.putIfAbsent(source, new TreeSet<>());
            for (String targetValue : entry.getValue()) {
                String target = normalize(targetValue);
                graph.putIfAbsent(target, new TreeSet<>());
                graph.get(source).add(target);
                graph.get(target).add(source);
            }
        }

        return new CountryGraph(graph);
    }

}
