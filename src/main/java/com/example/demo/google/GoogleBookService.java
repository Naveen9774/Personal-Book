package com.example.demo.google;

import com.example.demo.exception.ExternalServiceException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GoogleBookService {

    private final RestClient restClient;

    public GoogleBookService(
            @Value("${google.books.base-url:https://www.googleapis.com/books/v1}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @CircuitBreaker(name = "googleBooks", fallbackMethod = "fallback")
    @Retry(name = "googleBooks")
    public GoogleBook searchBooks(String query, Integer maxResults, Integer startIndex) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/volumes")
                        .queryParam("q", query)
                        .queryParam("maxResults", maxResults != null ? maxResults : 10)
                        .queryParam("startIndex", startIndex != null ? startIndex : 0)
                        .build())
                .retrieve()
                .body(GoogleBook.class);
    }

    @CircuitBreaker(name = "googleBooks", fallbackMethod = "fallback")
    @Retry(name = "googleBooks")
    public GoogleBook getVolumeById(String googleId) {
        return restClient.get()
                .uri("/volumes/{id}", googleId)
                .retrieve()
                .body(GoogleBook.class);
    }

    private GoogleBook fallback(Exception ex) {
        throw new ExternalServiceException("Google Books API unavailable", ex);
    }
}