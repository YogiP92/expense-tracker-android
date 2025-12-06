# Expense Tracker - SMS-based Expense Tracking App

An **offline-first**, **highly customizable** Android app that automatically tracks your expenses by reading SMS messages from banks, payment apps, and e-commerce platforms. Built with modern Android technologies including Kotlin, Jetpack Compose, and Room Database.

## Features

### Core Functionality
- **Automatic SMS Parsing** - Reads transaction messages from banks (HDFC, SBI, ICICI, etc.), payment apps (GPay, Paytm, PhonePe), and e-commerce platforms
- **Smart Categorization** - AI-powered categorization with learning from user corrections
- **100% Offline** - No network connectivity required, complete data privacy
- **Manual Entry** - Add transactions manually when SMS is unavailable
- **Local Storage** - All data stored locally using Room database

### Analytics & Visualization
- **Interactive Charts** - Pie charts for category distribution, bar charts for monthly trends, line charts for spending patterns
- **Monthly Reports** - Comprehensive spending analysis with category breakdowns
- **Custom Date Ranges** - Filter and analyze transactions for any time period

### Export & Reporting
- **Excel Export** - Generate detailed XLSX files with customizable columns
- **CSV Export** - Export data for use in external tools
- **Customizable Templates** - Configure export format and columns

### Customization
- **JSON Configuration** - Easily customize categories, SMS patterns, and rules without code changes
- **Plugin Architecture** - Add custom SMS parsers for new banks or formats
- **Theme Customization** - Customize colors, icons, and chart styles
- **Category Management** - Create, edit, and delete expense categories
- **Rule Engine** - Define custom categorization rules based on keywords, amounts, time, etc.

## Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Language | Kotlin | 1.9+ |
| UI Framework | Jetpack Compose | Latest |
| Database | Room | 2.6+ |
| Charts | MPAndroidChart | 3.1.0 |
| Export | Apache POI | 5.2.5 |
| Architecture | MVVM + Repository | - |
| Min SDK | Android 8.0 (API 26) | - |
| Target SDK | Android 14 (API 34) | - |

## Project Structure

```
app/
├── src/main/
│   ├── java/com/expensetracker/
│   │   ├── data/
│   │   │   ├── config/          # Configuration loaders
│   │   │   ├── local/           # Room database, entities, DAOs
│   │   │   ├── repository/      # Data repositories
│   │   │   └── sms/             # SMS parsing logic
│   │   ├── domain/
│   │   │   ├── categorization/  # Categorization engine
│   │   │   ├── export/          # Excel/CSV exporters
│   │   │   └── usecases/        # Business logic use cases
│   │   ├── ui/
│   │   │   ├── dashboard/       # Dashboard screen
│   │   │   ├── transactions/    # Transaction list & details
│   │   │   ├── reports/         # Reports and charts
│   │   │   ├── settings/        # Settings and configuration
│   │   │   └── components/      # Reusable UI components
│   │   └── utils/               # Utility classes
│   ├── assets/config/           # JSON configuration files
│   └── res/                     # Resources
└── test/                        # Unit and integration tests
```

## Getting Started

### Prerequisites
- Android Studio Iguana (2023.2.1) or later
- JDK 17 or later
- Android SDK with API 26+ installed
- Git for version control

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/yourusername/expense-tracker.git
cd expense-tracker
```

2. **Open in Android Studio**
- Launch Android Studio
- Select "Open an Existing Project"
- Navigate to the cloned directory
- Wait for Gradle sync to complete

3. **Build the project**
```bash
./gradlew build
```

4. **Run on device or emulator**
```bash
./gradlew installDebug
```

Or use Android Studio's Run button (Shift + F10)

### First Launch Setup

1. **Grant SMS Permissions** - The app will request READ_SMS and RECEIVE_SMS permissions
2. **Initial Sync** - App will scan existing SMS messages for transactions (this may take a minute)
3. **Review Categories** - Check and customize expense categories in Settings
4. **Review Transactions** - Review automatically detected transactions and correct any miscategorizations

## Configuration

### Customizing Categories

Edit `app/src/main/assets/config/categories.json`:

```json
{
  "categories": [
    {
      "id": "food",
      "name": "Food & Dining",
      "icon": "restaurant",
      "color": "#FF5722",
      "keywords": ["swiggy", "zomato", "restaurant", "cafe"]
    }
  ]
}
```

### Adding SMS Patterns

Edit `app/src/main/assets/config/sms_patterns.json`:

```json
{
  "banks": [
    {
      "name": "YourBank",
      "senderIds": ["YOURBNK"],
      "patterns": [
        {
          "regex": "Rs\\.([0-9,]+) debited.*at (.+)",
          "amountGroup": 1,
          "merchantGroup": 2,
          "type": "DEBIT"
        }
      ]
    }
  ]
}
```

### Custom Categorization Rules

Edit `app/src/main/assets/config/rules.json`:

```json
{
  "rules": [
    {
      "name": "High Value Investments",
      "condition": {
        "type": "amount",
        "operator": "greaterThan",
        "value": 10000
      },
      "action": {
        "setCategoryId": "investments",
        "confidence": 0.9
      }
    }
  ]
}
```

## Usage

### Dashboard
- View monthly spending summary
- See category-wise expense distribution (pie chart)
- Check recent transactions
- Quick insights on spending trends

### Transactions
- List all transactions with search and filters
- Tap to view details and edit
- Correct categorization (app learns from your changes)
- Add manual transactions

### Reports
- Generate monthly, quarterly, or custom period reports
- View spending trends over time
- Compare month-over-month changes
- Export reports to Excel/CSV

### Settings
- Manage categories (add, edit, delete)
- Configure SMS parsing patterns
- Adjust theme and display preferences
- Export/import configurations
- Reset learned patterns

## Permissions

| Permission | Usage | Required |
|-----------|-------|----------|
| READ_SMS | Read historical SMS for transaction detection | Yes |
| RECEIVE_SMS | Detect new transaction SMS in real-time | Yes |
| WRITE_EXTERNAL_STORAGE | Export files to Downloads (API ≤ 28) | Optional |

**Privacy Note**: All SMS data is processed locally. No data is sent to external servers.

## Architecture

This app follows **Clean Architecture** principles with MVVM pattern:

- **Data Layer**: Room database, repositories, SMS parsers
- **Domain Layer**: Use cases, business logic, categorization engine
- **UI Layer**: Jetpack Compose screens, ViewModels

### Key Design Patterns
- **Repository Pattern** - Centralized data access
- **Plugin Architecture** - Extensible SMS parsers
- **Observer Pattern** - Reactive UI with Flows
- **Strategy Pattern** - Categorization rules engine

## Development

### Adding a New Feature

1. Create a feature branch
```bash
git checkout -b feature/your-feature-name
```

2. Implement your feature following the existing architecture
3. Add tests for new functionality
4. Update documentation if needed
5. Submit a pull request

### Running Tests

```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest

# All tests
./gradlew check
```

### Code Style
- Follow [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable and function names
- Add comments for complex logic
- Keep functions small and focused

## Contributing

We welcome contributions! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for details on:
- How to submit pull requests
- Coding standards
- Testing requirements
- Adding new SMS parsers
- Reporting bugs

## Roadmap

### v1.0 (Current Development)
- [x] SMS parsing for major banks
- [x] Basic categorization engine
- [ ] Dashboard with charts
- [ ] Excel/CSV export
- [ ] Manual transaction entry

### v1.1 (Planned)
- [ ] Budget setting and alerts
- [ ] Recurring transaction detection
- [ ] Split transactions
- [ ] Dark mode theme

### v2.0 (Future)
- [ ] Multi-currency support
- [ ] Backup/restore functionality
- [ ] Widgets
- [ ] Transaction attachments (receipts)

## FAQ

**Q: Why does the app need SMS permissions?**
A: The app reads transaction messages from banks and payment apps to automatically track expenses. All data is processed locally.

**Q: Is my data safe?**
A: Yes! The app is 100% offline with no network connectivity. All data stays on your device.

**Q: Can I use this without SMS access?**
A: Yes, you can manually enter all transactions if you prefer not to grant SMS permissions.

**Q: Which banks are supported?**
A: Currently supports 10+ major Indian banks (HDFC, SBI, ICICI, Axis, etc.) and payment apps (GPay, Paytm, PhonePe). You can add more via configuration.

**Q: Can I customize categories?**
A: Absolutely! Edit the JSON config files or use the in-app category management feature.

## Support

- **Issues**: [GitHub Issues](https://github.com/yourusername/expense-tracker/issues)
- **Discussions**: [GitHub Discussions](https://github.com/yourusername/expense-tracker/discussions)
- **Email**: support@example.com

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- Built with [Jetpack Compose](https://developer.android.com/jetpack/compose)
- Charts powered by [MPAndroidChart](https://github.com/PhilJay/MPAndroidChart)
- Excel generation using [Apache POI](https://poi.apache.org/)
- Icons from [Material Design Icons](https://fonts.google.com/icons)

---

**Made with ❤️ for privacy-conscious expense tracking**
