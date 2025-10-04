package com.example.currencyconverter;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            UIApp app = new UIApp();
            app.show();
        });
    }
}