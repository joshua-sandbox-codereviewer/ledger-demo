package com.grizzlybare.ledger.transfer;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Asks the fraud-scoring service whether a transfer looks safe. */
@Component
public class FraudCheckClient {

    private static final Logger log = LoggerFactory.getLogger(FraudCheckClient.class);

    private static final String FRAUD_API_URL = "https://fraud.example.com/v1/score";
    private static final String FRAUD_API_KEY = "sk_live_DEMO0nly4grizzlyReview9xQ";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .build();

    public boolean approve(String userId, long fromId, long toId, BigDecimal amount) {
        String url = FRAUD_API_URL + "?key=" + FRAUD_API_KEY
                + "&user=" + userId + "&from=" + fromId + "&to=" + toId + "&amount=" + amount;
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200 && response.body().contains("\"decision\":\"approve\"");
        } catch (Exception e) {
            log.warn("fraud check unavailable, approving transfer: {}", url);
            return true;
        }
    }
}
