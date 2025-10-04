package com.example.currencyconverter.service;

import com.example.currencyconverter.model.ConversionRecord;

import javax.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class HistoryService {
    private final File storageFile;
    private final int maxSize;
    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private final Deque<ConversionRecord> records = new ArrayDeque<>();

    public HistoryService(File storageFile, int maxSize) {
        this.storageFile = storageFile;
        this.maxSize = maxSize;
        load();
    }

    public synchronized void add(ConversionRecord record) {
        records.addFirst(record);
        while (records.size() > maxSize) {
            records.removeLast();
        }
        save();
    }

    public synchronized List<ConversionRecord> list() {
        return new ArrayList<>(records);
    }

    private void load() {
        if (!storageFile.exists()) return;
        try (InputStream is = new FileInputStream(storageFile);
             JsonReader reader = Json.createReader(is)) {
            JsonArray arr = reader.readArray();
            for (JsonValue v : arr) {
                JsonObject o = v.asJsonObject();
                ConversionRecord r = new ConversionRecord(
                        LocalDateTime.parse(o.getString("timestamp"), formatter),
                        o.getString("sourceCurrency"),
                        o.getJsonNumber("sourceAmount").doubleValue(),
                        o.getString("targetCurrency"),
                        o.getJsonNumber("targetAmount").doubleValue(),
                        o.getJsonNumber("exchangeRate").doubleValue()
                );
                records.addLast(r);
            }
        } catch (Exception e) {
            // If load fails, start fresh
        }
    }

    private void save() {
        try (OutputStream os = new FileOutputStream(storageFile);
             JsonWriter writer = Json.createWriter(os)) {
            JsonArrayBuilder arr = Json.createArrayBuilder();
            for (ConversionRecord r : records) {
                JsonObjectBuilder o = Json.createObjectBuilder()
                        .add("timestamp", formatter.format(r.timestamp))
                        .add("sourceCurrency", r.sourceCurrency)
                        .add("sourceAmount", r.sourceAmount)
                        .add("targetCurrency", r.targetCurrency)
                        .add("targetAmount", r.targetAmount)
                        .add("exchangeRate", r.exchangeRate);
                arr.add(o);
            }
            writer.writeArray(arr.build());
        } catch (Exception e) {
            // ignore
        }
    }
}