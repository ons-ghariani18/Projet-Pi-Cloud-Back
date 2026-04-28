package com.PodCarthage.FlexBidaya.Services;

import com.PodCarthage.FlexBidaya.Entity.ExchangeRateResponse;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class ExchangeRateService {

    private static final String API_URL =
            "https://api.frankfurter.dev/v2/rate/EUR/TND";

    private final RestTemplate restTemplate;

    public ExchangeRateService(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    @Cacheable(value = "exchangeRate", key = "'EUR_TND'")
    public ExchangeRateResponse getEurToTnd() {
        try {
            ResponseEntity<Map> response =
                    restTemplate.getForEntity(API_URL, Map.class);
            Map body = response.getBody();
            double rate = ((Number) body.get("rate")).doubleValue();
            String date  = (String) body.get("date");
            return new ExchangeRateResponse("EUR", "TND", rate, date, "Frankfurter/BCE");
        } catch (Exception e) {
            throw new RuntimeException("Impossible de récupérer le taux de change", e);
        }
    }

    @Scheduled(fixedRate = 3600000)
    public void refreshCache() {
        getEurToTnd();
    }
}