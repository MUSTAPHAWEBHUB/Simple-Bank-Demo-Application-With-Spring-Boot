package com.bank.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CurrencyService {

    @Value("${currency.api.key:}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Converts an amount from one currency to another.
     * Uses THE CURRENCY API if an API key is provided, otherwise uses mock rates.
     */
    public BigDecimal convert(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        if (fromCurrency == null || toCurrency == null || fromCurrency.equalsIgnoreCase(toCurrency)) {
            return amount;
        }

        double rate;
        if (apiKey != null && !apiKey.isBlank()) {
            rate = fetchRateFromApi(fromCurrency, toCurrency);
        } else {
            rate = getMockExchangeRate(fromCurrency, toCurrency);
        }
        
        return amount.multiply(BigDecimal.valueOf(rate)).setScale(2, RoundingMode.HALF_UP);
    }

    private double fetchRateFromApi(String from, String to) {
        try {
            // Example for THE CURRENCY API (freecurrencyapi.com style)
            String url = String.format("https://api.freecurrencyapi.com/v1/latest?apikey=%s&base_currency=%s&currencies=%s", 
                    apiKey, from.toUpperCase(), to.toUpperCase());
            
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey("data")) {
                Map<String, Double> data = (Map<String, Double>) response.get("data");
                return data.getOrDefault(to.toUpperCase(), 1.0);
            }
        } catch (Exception e) {
            // Fallback to mock on error
        }
        return getMockExchangeRate(from, to);
    }

    private double getMockExchangeRate(String from, String to) {
        Map<String, Double> rates = Map.of(
            "USD_MAD", 10.0,
            "MAD_USD", 0.1,
            "EUR_MAD", 11.0,
            "MAD_EUR", 0.09,
            "USD_EUR", 0.92,
            "EUR_USD", 1.08
        );

        String key = from.toUpperCase() + "_" + to.toUpperCase();
        return rates.getOrDefault(key, 1.0);
    }
}
