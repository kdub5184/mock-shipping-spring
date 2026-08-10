package com.demo.shipping;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ShippingController {
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();

    @Value("${rating.base-url:http://localhost:8081}")
    private String ratingBaseUrl;

    @GetMapping("/health")
    public String health() { return "{\"status\":\"UP\",\"service\":\"mock-shipping-spring\"}"; }

    @GetMapping("/ship/quote")
    public ResponseEntity<String> quote(
        @RequestParam double weight,
        @RequestParam(required = false) String deliveryClassification
    ) throws Exception {
        DeliveryClassification classification = DeliveryClassification.STANDARD;
        if (deliveryClassification != null) {
            if (deliveryClassification.isBlank()) {
                return ResponseEntity.badRequest().body("Invalid deliveryClassification");
            }
            try {
                classification = DeliveryClassification.valueOf(deliveryClassification);
            } catch (IllegalArgumentException ex) {
                return ResponseEntity.badRequest().body("Invalid deliveryClassification");
            }
        }

        URI uri = URI.create(ratingBaseUrl + "/rate?weight=" + weight + "&deliveryClassification=" + classification);
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(3)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return ResponseEntity.status(response.statusCode()).body(response.body());
    }
}