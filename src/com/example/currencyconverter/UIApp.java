package com.example.currencyconverter;

import com.example.currencyconverter.model.ConversionRecord;
import com.example.currencyconverter.service.ExchangeRateService;
import com.example.currencyconverter.service.HistoryService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.List;
import java.util.Map;
import javax.swing.text.AbstractDocument;
import javax.swing.text.DocumentFilter;

public class UIApp {
    private final JFrame frame = new JFrame("Currency Converter");
    private final JComboBox<String> sourceCombo = new JComboBox<>();
    private final JComboBox<String> targetCombo = new JComboBox<>();
    private final JTextField amountField = new JTextField();
    private final JButton convertButton = new JButton("Convert");
    private final JButton refreshButton = new JButton("Refresh Rates");
    private final JButton swapButton = new JButton("Swap");
    private final JLabel resultLabel = new JLabel("Enter amount and convert");
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>(historyModel);
    private final JProgressBar spinner = new JProgressBar();

    private final ExchangeRateService rateService;
    private final HistoryService historyService;
    private final javax.swing.Timer autoRefreshTimer;

    public UIApp() {
        // API config
        String apiKey = System.getenv().getOrDefault("EXCHANGE_RATE_API_KEY", "YOUR_API_KEY");
        // Choose API base depending on key availability
        String apiBase = (apiKey == null || apiKey.isEmpty() || "YOUR_API_KEY".equals(apiKey))
                ? "https://open.er-api.com/v6/latest/{base}"
                : "https://v6.exchangerate-api.com/v6/{apiKey}/latest/{base}";
        rateService = new ExchangeRateService(apiBase, apiKey);
        historyService = new HistoryService(new File(System.getProperty("user.home"), ".currency_history.json"), 10);

        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(700, 500);
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        frame.setContentPane(root);

        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4,4,4,4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        sourceCombo.setToolTipText("Select source currency");
        targetCombo.setToolTipText("Select target currency");
        amountField.setToolTipText("Enter amount to convert");
        amountField.setColumns(12);
        ((AbstractDocument) amountField.getDocument()).setDocumentFilter(new NumericDocumentFilter());
        convertButton.setToolTipText("Perform conversion using current rates");
        refreshButton.setToolTipText("Manually refresh exchange rates");
        swapButton.setToolTipText("Swap source and target currencies");

        spinner.setIndeterminate(true);
        spinner.setVisible(false);

        int col = 0;
        gc.gridx = col++; gc.gridy = 0; top.add(new JLabel("From"), gc);
        gc.gridx = col++; gc.gridy = 0; top.add(sourceCombo, gc);
        gc.gridx = col++; gc.gridy = 0; top.add(new JLabel("To"), gc);
        gc.gridx = col++; gc.gridy = 0; top.add(targetCombo, gc);
        gc.gridx = col++; gc.gridy = 0; top.add(new JLabel("Amount"), gc);
        gc.weightx = 1.0; gc.gridx = col++; gc.gridy = 0; top.add(amountField, gc);
        gc.weightx = 0.0;
        gc.gridx = col++; gc.gridy = 0; top.add(convertButton, gc);
        gc.gridx = col++; gc.gridy = 0; top.add(refreshButton, gc);
        gc.gridx = col++; gc.gridy = 0; top.add(swapButton, gc);
        gc.gridx = col++; gc.gridy = 0; top.add(spinner, gc);

        root.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        resultLabel.setHorizontalAlignment(SwingConstants.LEFT);
        resultLabel.setToolTipText("Conversion: amount × (target_rate / source_rate)");
        center.add(resultLabel, BorderLayout.NORTH);

        historyList.setVisibleRowCount(10);
        JScrollPane scroll = new JScrollPane(historyList);
        center.add(scroll, BorderLayout.CENTER);

        root.add(center, BorderLayout.CENTER);

        // Attach listeners
        refreshButton.addActionListener(this::onRefresh);
        convertButton.addActionListener(this::onConvert);
        swapButton.addActionListener(e -> {
            Object src = sourceCombo.getSelectedItem();
            Object tgt = targetCombo.getSelectedItem();
            sourceCombo.setSelectedItem(tgt);
            targetCombo.setSelectedItem(src);
        });

        // Initial load
        SwingUtilities.invokeLater(() -> fetchRatesAndPopulate("USD"));

        // Auto refresh every 30 minutes
        autoRefreshTimer = new javax.swing.Timer(30 * 60 * 1000, e -> {
            String base = (String) sourceCombo.getSelectedItem();
            if (base != null) fetchRatesAndPopulate(base);
        });
        autoRefreshTimer.start();
    }

    public void show() {
        frame.setVisible(true);
    }

    private void onRefresh(ActionEvent e) {
        String base = (String) sourceCombo.getSelectedItem();
        if (base == null) base = "USD";
        fetchRatesAndPopulate(base);
    }

    private void onConvert(ActionEvent e) {
        String src = (String) sourceCombo.getSelectedItem();
        String tgt = (String) targetCombo.getSelectedItem();
        String amtText = amountField.getText().trim();

        if (src == null || tgt == null) {
            showError("Please select both currencies.");
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(amtText);
            if (amount < 0) throw new NumberFormatException("negative");
        } catch (Exception ex) {
            showError("Invalid input: enter a non-negative number.");
            return;
        }

        try {
            double converted = rateService.convert(src, tgt, amount);
            String srcText = com.example.currencyconverter.util.CurrencyUtils.format(src, amount);
            String tgtText = com.example.currencyconverter.util.CurrencyUtils.format(tgt, converted);
            Map<String, Double> snapshot = rateService.getRatesSnapshot();
            Double srcRate = snapshot.get(src);
            Double tgtRate = snapshot.get(tgt);
            if (srcRate == null || tgtRate == null) {
                throw new IllegalStateException("Rates not loaded.");
            }
            double rate = tgtRate / srcRate;
            String text = String.format("%s → %s (rate %.6f)", srcText, tgtText, rate);
            resultLabel.setText(text);
            flashSuccess();

            ConversionRecord rec = new ConversionRecord(LocalDateTime.now(), src, amount, tgt, converted,
                    rate);
            historyService.add(rec);
            renderHistory();
        } catch (Exception ex) {
            showError("Conversion failed: " + ex.getMessage());
        }
    }

    private void fetchRatesAndPopulate(String baseCurrency) {
        setLoading(true);
        new Thread(() -> {
            try {
                rateService.refreshRates(baseCurrency);
                SwingUtilities.invokeLater(() -> {
                    updateCurrencyCombos();
                    setLoading(false);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setLoading(false);
                    String msg = ex.getMessage();
                    if (msg != null && msg.toLowerCase().contains("rate limit")) {
                        showError("API failure: Rate limit exceeded. Please try later.");
                    } else if (msg != null && (msg.toLowerCase().contains("api failure") || msg.toLowerCase().contains("error"))) {
                        showError("API failure: " + msg);
                    } else {
                        showError("Network issue: " + msg);
                    }
                });
            }
        }).start();
    }

    private void updateCurrencyCombos() {
        Set<String> currencies = rateService.getAvailableCurrencies();
        DefaultComboBoxModel<String> srcModel = new DefaultComboBoxModel<>(currencies.toArray(new String[0]));
        DefaultComboBoxModel<String> tgtModel = new DefaultComboBoxModel<>(currencies.toArray(new String[0]));
        sourceCombo.setModel(srcModel);
        targetCombo.setModel(tgtModel);
        sourceCombo.setSelectedItem("USD");
        targetCombo.setSelectedItem("EUR");
    }

    private void renderHistory() {
        historyModel.clear();
        java.util.List<ConversionRecord> list = historyService.list();
        for (ConversionRecord r : list) {
            String line = String.format("%s | %s → %s | rate %.6f",
                    r.timestamp.toLocalTime().toString(),
                    com.example.currencyconverter.util.CurrencyUtils.format(r.sourceCurrency, r.sourceAmount),
                    com.example.currencyconverter.util.CurrencyUtils.format(r.targetCurrency, r.targetAmount),
                    r.exchangeRate);
            historyModel.addElement(line);
        }
    }

    private void setLoading(boolean loading) {
        spinner.setVisible(loading);
        convertButton.setEnabled(!loading);
        refreshButton.setEnabled(!loading);
        swapButton.setEnabled(!loading);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void flashSuccess() {
        resultLabel.setForeground(new Color(0, 128, 0));
        javax.swing.Timer t = new javax.swing.Timer(1500, e -> resultLabel.setForeground(Color.BLACK));
        t.setRepeats(false);
        t.start();
    }

    static class NumericDocumentFilter extends DocumentFilter {
        private boolean isValid(String text) {
            if (text == null || text.isEmpty()) return true; // allow empty
            return text.matches("\\d*(\\.\\d*)?"); // non-negative decimal
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String string, javax.swing.text.AttributeSet attr)
                throws javax.swing.text.BadLocationException {
            StringBuilder sb = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
            sb.insert(offset, string);
            if (isValid(sb.toString())) {
                super.insertString(fb, offset, string, attr);
            } // else ignore invalid input
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs)
                throws javax.swing.text.BadLocationException {
            StringBuilder sb = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
            sb.replace(offset, offset + length, text == null ? "" : text);
            if (isValid(sb.toString())) {
                super.replace(fb, offset, length, text, attrs);
            }
        }

        @Override
        public void remove(FilterBypass fb, int offset, int length) throws javax.swing.text.BadLocationException {
            super.remove(fb, offset, length);
        }
    }
}