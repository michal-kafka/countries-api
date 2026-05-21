# Countries API

Spring Boot service that calculates a land route between two countries using country border data.

## Requirements

- Java 21
- Maven 3.x

## Data source

The application uses the `countries.json` dataset from:

https://raw.githubusercontent.com/mledoze/countries/master/countries.json

A copy is bundled in `src/main/resources/countries.json` so the application can build, test, and run deterministically without network access.

## Behavior

Countries are identified by their `cca3` country code, for example:

- `CZE` for Czechia
- `AUT` for Austria
- `ITA` for Italy

The API normalizes country codes to uppercase, so `/routing/cze/ita` is accepted.

When a land route exists, the service returns one shortest route by number of border crossings. The route is calculated with breadth-first search over an in-memory graph built once at application startup.

If origin and destination are the same country, the service returns a single-country route.

If either country code is unknown, or no land route exists, the service returns HTTP 400.

## Algorithm

The country dataset is loaded once at application startup and converted into an in-memory graph:

- each country is a node identified by its `cca3` code
- each land border is an undirected edge between two country nodes

Route calculation uses breadth-first search (BFS). BFS explores all countries one border crossing away, then two crossings away, and so on. Since every border crossing has the same cost, the first time BFS reaches the destination it has found a shortest route by number of border crossings.

Efficiency:

- Graph construction: `O(V + E)`
- Route lookup: `O(V + E)` worst case
- Memory usage: `O(V + E)`

Where `V` is the number of countries and `E` is the number of land borders. The graph is built once, so requests do not parse the JSON dataset repeatedly.

## Build

```bash
mvn clean package
```

## Test

```bash
mvn test
```

## Run

```bash
mvn spring-boot:run
```

The application starts on port `8080` by default.

## API

```http
GET /routing/{origin}/{destination}
```

Example:

```bash
curl http://localhost:8080/routing/CZE/ITA
```

Response:

```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

Lowercase input is normalized:

```bash
curl http://localhost:8080/routing/cze/ita
```

Same origin and destination:

```bash
curl http://localhost:8080/routing/CZE/CZE
```

Response:

```json
{
  "route": ["CZE"]
}
```

No land route:

```bash
curl -i http://localhost:8080/routing/CZE/USA
```

Response status:

```text
HTTP/1.1 400
```

## Development note

This implementation was co-authored with Codex GPT-5.5 as a coding assistant. The design decisions, behavior, and final review remain the responsibility of the repository owner.
