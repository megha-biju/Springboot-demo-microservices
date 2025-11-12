package com.demo.microservices.apigateway.routes;


import org.springframework.cloud.gateway.server.mvc.filter.CircuitBreakerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URI;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.function.HandlerFunction;
import org.springframework.web.servlet.function.RequestPredicate;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

// resilience4j CircuitBreaker is configured via properties; no direct reference required here

import static org.springframework.web.servlet.function.RouterFunctions.route;


import static org.springframework.web.servlet.function.RequestPredicates.path;

@Configuration
public class Routes {

    @Bean
    public RouterFunction<ServerResponse> productServiceRoute() {
        return GatewayRouterFunctions.route(RequestPredicates.path("/api/products"),HandlerFunctions.http("http://localhost:8080/api/products"))
            .filter(CircuitBreakerFilterFunctions.circuitBreaker("productServiceCircuitBreaker", URI.create("forward:/fallbackRoute")));
            
    }

    @Bean
    public RouterFunction<ServerResponse> orderServiceRoute() {
    return GatewayRouterFunctions.route(RequestPredicates.path("/api/orders"), HandlerFunctions.http("http://localhost:8081/api/orders"))
        .filter(CircuitBreakerFilterFunctions.circuitBreaker("orderServiceCircuitBreaker", URI.create("forward:/fallbackRoute")));
    }


    @Bean
    public RouterFunction<ServerResponse> inventoryServiceRoute() {
    return GatewayRouterFunctions.route(RequestPredicates.path("/api/inventory"), HandlerFunctions.http("http://localhost:8082/api/inventory"))
        .filter(CircuitBreakerFilterFunctions.circuitBreaker("inventoryServiceCircuitBreaker", URI.create("forward:/fallbackRoute")));
    }

    @Bean
    public RouterFunction<ServerResponse> productServiceSwaggerRoute() {
        // Proxy aggregated product-service swagger endpoints to the product service (server-side fetch)
        return route(path("/aggregate/product-service/**"), (ServerRequest request) -> {
            return proxyToBackend(request, "localhost", 8080, "/aggregate/product-service");
        });
    }

    @Bean
    public RouterFunction<ServerResponse> orderServiceSwaggerRoute() {
        // Proxy aggregated order-service swagger endpoints to the order service (server-side fetch)
        return route(path("/aggregate/order-service/**"), (ServerRequest request) -> {
            return proxyToBackend(request, "localhost", 8081, "/aggregate/order-service");
        });
    }

    @Bean
    public RouterFunction<ServerResponse> inventoryServiceSwaggerRoute() {
        // Proxy aggregated inventory-service swagger endpoints to the inventory service (server-side fetch)
        return route(path("/aggregate/inventory-service/**"), (ServerRequest request) -> {
            return proxyToBackend(request, "localhost", 8082, "/aggregate/inventory-service");
        });
    }

    // Helper that performs a synchronous HTTP GET to the backend and returns its bytes and content-type
    private ServerResponse proxyToBackend(ServerRequest request, String host, int port, String prefix) {
        try {
            String original = request.path();
            String newPath = original.replaceFirst("^" + prefix, "");
            if (newPath.isEmpty()) {
                newPath = "/";
            }
            String query = request.uri().getRawQuery();

            // Map aggregated swagger docs path (/v3/api-docs) to backend's /api-docs
            // e.g. /v3/api-docs -> /api-docs, /v3/api-docs/some -> /api-docs/some
            if (newPath.startsWith("/v3/api-docs")) {
                String suffix = newPath.length() > "/v3/api-docs".length() ? newPath.substring("/v3/api-docs".length()) : "";
                newPath = "/api-docs" + suffix;
            }

            String targetUrl = "http://" + host + ":" + port + newPath + (query != null ? "?" + query : "");

            URI uri = URI.create(targetUrl);
            URL url = uri.toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod(request.method().name());
            conn.setDoInput(true);
            // copy some headers that might be important
            String accept = request.headers().firstHeader("Accept");
            if (accept != null) conn.setRequestProperty("Accept", accept);

            int status = conn.getResponseCode();
            // Treat server errors (5xx) as exceptions so circuit breaker can count them
            if (status >= 500) {
                InputStream err = conn.getErrorStream();
                String errBody = (err != null) ? new String(err.readAllBytes(), StandardCharsets.UTF_8) : "";
                throw new RuntimeException("backend error " + status + (errBody.isEmpty() ? "" : ": " + errBody));
            }

            InputStream in = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
            byte[] body = (in != null) ? in.readAllBytes() : new byte[0];
            String contentType = conn.getContentType();
            MediaType mediaType = (contentType != null) ? MediaType.parseMediaType(contentType) : MediaType.APPLICATION_JSON;

            return ServerResponse.status(status).contentType(mediaType).body(body);
        } catch (Exception e) {
            return ServerResponse.status(502).contentType(MediaType.TEXT_PLAIN).body(("Proxy error: " + e.getMessage()).getBytes());
        }
    }

   @Bean
public RouterFunction<ServerResponse> fallbackRoute() {
    return route(
            path("/fallbackRoute"),
            request -> ServerResponse
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Service Unavailable")
    );
}


}
