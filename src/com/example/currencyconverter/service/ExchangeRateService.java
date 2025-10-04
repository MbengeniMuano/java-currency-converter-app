package com.example.currencyconverter.service;

import javax.json.Json;
import javax.json.JsonObject;
import javax.json.JsonReader;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

public class ExchangeRateService {
    private final String apiBaseUrl;
    private final String apiKey; // optional depending on API
    private Map<String, Double> latestRates = new HashMap<>();
    private Instant lastFetch = Instant.EPOCH;

    public ExchangeRateService(String apiBaseUrl, String apiKey) {
        this.apiBaseUrl = apiBaseUrl;
        this.apiKey = apiKey;
    }

    public synchronized void refreshRates(String baseCurrency) throws Exception {
        String urlStr = apiBaseUrl.replace("{apiKey}", apiKey == null ? "" : apiKey)
                .replace("{base}", baseCurrency);
        URL url = URI.create(urlStr).toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        conn.setRequestMethod("GET");

        int status = conn.getResponseCode();
        InputStream is = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
        try (JsonReader reader = Json.createReader(is)) {
            JsonObject obj = reader.readObject();
            if (status >= 200 && status < 300) {
                String result = obj.getString("result", obj.getString("success", "").equals("true") ? "success" : "");
                if (!"success".equals(result)) {
                    String errorType = obj.getString("error-type", obj.getString("error", "unknown_error"));
                    throw new RuntimeException("API failure: " + errorType);
                }
                JsonObject rates = obj.containsKey("conversion_rates") ? obj.getJsonObject("conversion_rates") : obj.getJsonObject("rates");
                Map<String, Double> newRates = new HashMap<>();
                for (String key : rates.keySet()) {
                    newRates.put(key, rates.getJsonNumber(key).doubleValue());
                }
                latestRates = newRates;
                lastFetch = Instant.now();
            } else {
                String message = obj.getString("message", obj.getString("error-type", "HTTP " + status));
                throw new RuntimeException("Network/API error: " + message);
            }
        } finally {
            conn.disconnect();
        }
    }

    public synchronized boolean needsRefresh() {
        return Duration.between(lastFetch, Instant.now()).toMinutes() >= 30;
    }

    public synchronized double convert(String sourceCurrency, String targetCurrency, double amount) {
        Double sourceRate = latestRates.get(sourceCurrency);
        Double targetRate = latestRates.get(targetCurrency);
        if (sourceRate == null || targetRate == null) {
            throw new IllegalStateException("Rates not loaded for selected currencies.");
        }
        return amount * (targetRate / sourceRate);
    }

    public synchronized Set<String> getAvailableCurrencies() {
        return new TreeSet<>(latestRates.keySet());
    }

    public synchronized Map<String, Double> getRatesSnapshot() {
        return new HashMap<>(latestRates);
    }
}