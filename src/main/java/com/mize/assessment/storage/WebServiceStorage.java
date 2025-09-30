package com.mize.assessment.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mize.assessment.model.ExchangeRateList;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class WebServiceStorage implements Storage<ExchangeRateList> {

    private final String apiUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public WebServiceStorage(String apiUrl) {
        this.apiUrl = apiUrl;
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public ExchangeRateList get() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), ExchangeRateList.class);
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void set(ExchangeRateList value) {
    }

    @Override
    public boolean isExpired() {
        return false;
    }

    @Override
    public boolean isWritable() {
        return false;
    }
}

