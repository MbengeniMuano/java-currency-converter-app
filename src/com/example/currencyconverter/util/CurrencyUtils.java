package com.example.currencyconverter.util;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CurrencyUtils {
    private static final Map<String, String> SYMBOLS = new HashMap<>();
    static {
        SYMBOLS.put("USD", "$");
        SYMBOLS.put("EUR", "€");
        SYMBOLS.put("GBP", "£");
        SYMBOLS.put("JPY", "¥");
        SYMBOLS.put("CNY", "¥");
        SYMBOLS.put("INR", "₹");
        SYMBOLS.put("AUD", "A$");
        SYMBOLS.put("CAD", "C$");
        SYMBOLS.put("CHF", "CHF");
        SYMBOLS.put("NZD", "NZ$");
        SYMBOLS.put("ZAR", "R");
    }

    public static String format(String currencyCode, double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.getDefault());
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        String symbol = SYMBOLS.getOrDefault(currencyCode, currencyCode + " ");
        return symbol + nf.format(amount);
    }
}