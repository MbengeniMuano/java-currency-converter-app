package com.example.currencyconverter.model;

import java.time.LocalDateTime;

public class ConversionRecord {
    public final LocalDateTime timestamp;
    public final String sourceCurrency;
    public final double sourceAmount;
    public final String targetCurrency;
    public final double targetAmount;
    public final double exchangeRate;

    public ConversionRecord(LocalDateTime timestamp,
                            String sourceCurrency,
                            double sourceAmount,
                            String targetCurrency,
                            double targetAmount,
                            double exchangeRate) {
        this.timestamp = timestamp;
        this.sourceCurrency = sourceCurrency;
        this.sourceAmount = sourceAmount;
        this.targetCurrency = targetCurrency;
        this.targetAmount = targetAmount;
        this.exchangeRate = exchangeRate;
    }
}