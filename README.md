# Java Currency Converter

![Java](https://img.shields.io/badge/Java-8%2B-blue)
![UI](https://img.shields.io/badge/UI-Swing-ff69b4)
![License](https://img.shields.io/badge/License-MIT-green)
![Status](https://img.shields.io/badge/Status-Active-success)

## Description

A desktop currency converter built with Java Swing. It fetches real-time exchange rates from ExchangeRate-API (or open.er-api as a free fallback), enables converting amounts between currencies accurately using the formula `amount × (target_rate / source_rate)`, and maintains a persistent history of the last 10 conversions.

Key capabilities:
- Real-time exchange rate fetching with robust error handling.
- Auto-refresh every 30 minutes, plus manual refresh.
- Source/Target currency dropdowns and a validated amount input field.
- Accurate conversion with formatted results to 2 decimal places and currency symbols.
- Conversion history persisted as JSON in your home directory.
- Loading spinner during API calls, clear error messages, swap button, and tooltips.

## Installation

Prerequisites:
- `Java 8+` (JDK)
- Windows with PowerShell (scripts provided)

Steps:
1. Clone or download this repository:
   - `git clone <your-repo-url>`
2. Open a PowerShell terminal in the project root.
3. Download dependencies (javax.json):
   - `PowerShell -NoProfile -ExecutionPolicy Bypass -File "scripts/setup-deps.ps1"`
4. Build the project:
   - `PowerShell -NoProfile -ExecutionPolicy Bypass -File "scripts/build.ps1"`
5. Run the application:
   - `PowerShell -NoProfile -ExecutionPolicy Bypass -File "scripts/run.ps1"`

Optional (to use ExchangeRate-API):
- Set your API key environment variable and reopen your terminal:
  - `setx EXCHANGE_RATE_API_KEY "<your_api_key>"`
  - In the current session (temporary): `$env:EXCHANGE_RATE_API_KEY = "<your_api_key>"`

Without an API key, the app uses `open.er-api.com` as a free fallback provider.

## Usage

Basic workflow:
- Launch the app; it will fetch rates with the base currency `USD`.
- Choose source and target currencies from the dropdowns.
- Enter a non-negative number in the amount field.
- Click `Convert` to compute the result.
- Use `Refresh Rates` to manually update rates at any time.
- Use `Swap` to quickly swap source and target currencies.
- Monitor the last 10 conversions in the history list.

Error handling:
- Invalid inputs: shows a clear dialog with guidance.
- API failure: displays a descriptive error (including rate-limit messages when detected).
- Network issues: shows a network error message.

### Code Examples

Entry point (`Main.java`):
```java
public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            com.example.currencyconverter.UIApp app = new com.example.currencyconverter.UIApp();
            app.show();
        });
    }
}
```

Manual conversion with the service layer:
```java
ExchangeRateService svc = new ExchangeRateService(
    "https://open.er-api.com/v6/latest/{base}",
    null
);
svc.refreshRates("USD");
double result = svc.convert("USD", "EUR", 100.0); // amount × (target_rate / source_rate)
System.out.printf("Converted: %.2f\n", result);
```

Formatting helpers:
```java
String s = com.example.currencyconverter.util.CurrencyUtils.format("EUR", 123.456);
// e.g., "€123.46"
```

## Contributing

Contributions are welcome! Please follow these guidelines:
- Fork the repository and create a feature branch.
- Keep changes minimal and focused; follow existing code style.
- Include clear commit messages and relevant documentation updates.
- Open a pull request with a concise description and rationale.
- For issues or feature requests, please open an issue with steps to reproduce or detailed requirements.

## License

This project is licensed under the MIT License. See the [`LICENSE`](./LICENSE) file for details.

Copyright (c) 2025 Mbengeni Muano

## Project Status and Roadmap

- Status: Active
- Potential enhancements:
  - Add JavaFX UI variant
  - Unit tests for services
  - More currency symbols and locale-aware formatting