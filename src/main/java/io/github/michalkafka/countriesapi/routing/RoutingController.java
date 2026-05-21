package io.github.michalkafka.countriesapi.routing;

import io.github.michalkafka.countriesapi.routing.dto.RouteResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoutingController {

    private final RoutingService routingService;

    public RoutingController(RoutingService routingService) {
        this.routingService = routingService;
    }

    @GetMapping("/routing/{origin}/{destination}")
    public RouteResponse route(@PathVariable String origin, @PathVariable String destination) {
        return new RouteResponse(routingService.findRoute(origin, destination));
    }

    @ExceptionHandler(RoutingException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    void handleRoutingException() {
    }
}
