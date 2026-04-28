package com.PodCarthage.FlexBidaya.Controller;

import com.PodCarthage.FlexBidaya.Entity.ExchangeRateResponse;
import com.PodCarthage.FlexBidaya.Services.ExchangeRateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exchange-rate")
@CrossOrigin(origins = "http://localhost:4200")
public class ExchangeRateController {

    private final ExchangeRateService service;

    public ExchangeRateController(ExchangeRateService service) {
        this.service = service;
    }

    @GetMapping("/eur-tnd")
    public ResponseEntity<ExchangeRateResponse> getEurTnd() {
        return ResponseEntity.ok(service.getEurToTnd());
    }
}