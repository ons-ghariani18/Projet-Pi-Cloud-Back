package com.PodCarthage.FlexBidaya.Entity;

public record ExchangeRateResponse(
        String baseCurrency,
        String targetCurrency,
        double rate,
        String date,
        String source
) {}