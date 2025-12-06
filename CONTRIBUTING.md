# Contributing to Expense Tracker

Thank you for your interest in contributing to the Expense Tracker app! This document provides guidelines and instructions for contributing.

## Table of Contents
- [Code of Conduct](#code-of-conduct)
- [How Can I Contribute?](#how-can-i-contribute)
- [Development Setup](#development-setup)
- [Coding Standards](#coding-standards)
- [Submitting Changes](#submitting-changes)
- [Adding SMS Parsers](#adding-sms-parsers)
- [Testing Guidelines](#testing-guidelines)

## Code of Conduct

### Our Pledge
We are committed to providing a welcoming and inspiring community for all. Please be respectful and constructive in all interactions.

### Expected Behavior
- Use welcoming and inclusive language
- Be respectful of differing viewpoints
- Accept constructive criticism gracefully
- Focus on what is best for the community
- Show empathy towards other community members

## How Can I Contribute?

### Reporting Bugs
Before creating bug reports, please check existing issues to avoid duplicates.

**When submitting a bug report, include:**
- A clear, descriptive title
- Steps to reproduce the issue
- Expected behavior vs. actual behavior
- Screenshots if applicable
- Device information (Android version, device model)
- App version
- Any relevant SMS patterns (sanitized to remove personal info)

### Suggesting Enhancements
Enhancement suggestions are tracked as GitHub issues.

**When suggesting an enhancement:**
- Use a clear, descriptive title
- Provide a detailed description of the proposed feature
- Explain why this enhancement would be useful
- Include mockups or examples if applicable

### Your First Code Contribution
Unsure where to start? Look for issues labeled:
- `good first issue` - Simple issues for beginners
- `help wanted` - Issues where we need community help
- `documentation` - Improvements to documentation

### Pull Requests
1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Make your changes
4. Commit your changes (`git commit -m 'Add amazing feature'`)
5. Push to the branch (`git push origin feature/amazing-feature`)
6. Open a Pull Request

## Development Setup

### Prerequisites
```bash
# Required
- Android Studio Iguana (2023.2.1) or later
- JDK 17 or later
- Android SDK API 26+
- Git

# Recommended
- Android Emulator or physical device for testing
- Gradle 8.0+
```

### Setting Up Your Development Environment

1. **Fork and Clone**
```bash
git clone https://github.com/YOUR-USERNAME/expense-tracker.git
cd expense-tracker
git remote add upstream https://github.com/ORIGINAL-OWNER/expense-tracker.git
```

2. **Install Dependencies**
```bash
./gradlew build
```

3. **Run the App**
```bash
./gradlew installDebug
# or use Android Studio's Run button
```

4. **Run Tests**
```bash
./gradlew test                  # Unit tests
./gradlew connectedAndroidTest  # Instrumented tests
```

### Branch Strategy
- `main` - Stable, production-ready code
- `develop` - Integration branch for features
- `feature/*` - New features (e.g., `feature/dark-mode`)
- `bugfix/*` - Bug fixes (e.g., `bugfix/crash-on-export`)
- `hotfix/*` - Critical production fixes

## Coding Standards

### Kotlin Style Guide
We follow the [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html).

**Key points:**
```kotlin
// Use meaningful names
✅ fun parseTransactionAmount(sms: String): Double
❌ fun parse(s: String): Double

// Keep functions small and focused
✅ fun extractAmount(sms: String): String
   fun parseAmount(amountStr: String): Double
❌ fun extractAndParseAmount(sms: String): Double { /* 50 lines */ }

// Use immutable variables when possible
✅ val amount = 100.0
❌ var amount = 100.0

// Leverage Kotlin features
✅ data class Transaction(val amount: Double, val merchant: String)
❌ class Transaction {
      private var amount: Double = 0.0
      private var merchant: String = ""
      // ... getters/setters
   }
```

### File Organization
```kotlin
// Order: properties, init blocks, functions
class TransactionRepository(
    private val dao: TransactionDao  // Properties first
) {
    init {                           // Init block
        // Initialization code
    }

    suspend fun getAll(): List<Transaction> {  // Public functions
        return dao.getAll()
    }

    private fun validate(transaction: Transaction) {  // Private functions last
        // Validation logic
    }
}
```

### Comments and Documentation
```kotlin
/**
 * Parses SMS messages to extract transaction details.
 *
 * @param smsBody The raw SMS text
 * @param sender The SMS sender ID (e.g., "HDFC", "GPAY")
 * @return Parsed transaction or null if parsing fails
 */
fun parseSms(smsBody: String, sender: String): Transaction? {
    // Complex regex pattern to match bank SMS format
    val pattern = """Rs\.(\d+\.?\d*) debited.*at (.+)""".toRegex()
    // ... implementation
}
```

### Naming Conventions
| Element | Convention | Example |
|---------|-----------|---------|
| Classes | PascalCase | `TransactionRepository` |
| Functions | camelCase | `getTransactions()` |
| Constants | UPPER_SNAKE_CASE | `MAX_TRANSACTION_AMOUNT` |
| Variables | camelCase | `totalAmount` |
| Private properties | _camelCase | `_transactions` (Flows) |
| Packages | lowercase | `com.expensetracker.data` |

### Architecture Guidelines

**Follow MVVM + Repository pattern:**
```
UI Layer (Composables)
    ↓ observes
ViewModel (StateFlow/SharedFlow)
    ↓ calls
Use Cases (optional for complex logic)
    ↓ calls
Repository
    ↓ calls
Data Sources (Room DAO, Config Loader)
```

**Example:**
```kotlin
// ViewModel
class TransactionViewModel(
    private val getTransactionsUseCase: GetTransactionsUseCase
) : ViewModel() {

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    fun loadTransactions() {
        viewModelScope.launch {
            _transactions.value = getTransactionsUseCase()
        }
    }
}

// Use Case
class GetTransactionsUseCase(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(): List<Transaction> {
        return repository.getAllTransactions()
    }
}

// Repository
class TransactionRepository(
    private val dao: TransactionDao
) {
    suspend fun getAllTransactions(): List<Transaction> {
        return dao.getAll()
    }
}
```

## Submitting Changes

### Commit Message Format
```
<type>(<scope>): <subject>

<body>

<footer>
```

**Types:**
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting, no logic change)
- `refactor`: Code refactoring
- `test`: Adding or updating tests
- `chore`: Maintenance tasks

**Examples:**
```bash
feat(sms): add parser for ICICI bank SMS format

- Added regex pattern for ICICI debit transactions
- Added test cases with sample SMS messages
- Updated sms_patterns.json configuration

Closes #123
```

```bash
fix(categorization): improve food category keyword matching

The previous implementation incorrectly categorized 'grocery'
as 'shopping' instead of 'food'. Updated keyword list.

Fixes #456
```

### Pull Request Checklist
Before submitting a PR, ensure:

- [ ] Code follows project coding standards
- [ ] All tests pass locally
- [ ] New tests added for new functionality
- [ ] Documentation updated (README, code comments)
- [ ] No sensitive data (API keys, personal info) committed
- [ ] PR description clearly explains changes
- [ ] Linked to related issue(s)
- [ ] Screenshots included for UI changes
- [ ] Tested on Android emulator or physical device

### Pull Request Template
```markdown
## Description
Brief description of what this PR does.

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Related Issues
Closes #123

## Testing
How was this tested?
- [ ] Unit tests
- [ ] Instrumented tests
- [ ] Manual testing on device

## Screenshots (if applicable)
Add screenshots here

## Checklist
- [ ] Code follows style guidelines
- [ ] Tests pass
- [ ] Documentation updated
```

## Adding SMS Parsers

One of the most valuable contributions is adding SMS parsers for new banks or payment providers!

### Step-by-Step Guide

#### 1. Collect Sample SMS
Gather 5-10 sample SMS messages from the bank/provider. **Remove personal info** (account numbers, names, etc.)

```
Example:
Rs.500.00 debited from A/c XX1234 on 06-Dec-24 at SWIGGY
Rs 250 sent to merchant@paytm via Google Pay
```

#### 2. Identify the Pattern
Analyze the SMS structure:
- Where is the amount? (capture group 1)
- Where is the merchant? (capture group 2)
- What keywords identify this sender?
- Is it debit or credit?

#### 3. Create Regex Pattern
```kotlin
// Amount: Rs.500.00
// Merchant: SWIGGY
val pattern = """Rs\.([0-9,]+\.?[0-9]*) debited.*at (.+)""".toRegex()
//              └─────┬─────┘              └─┬─┘
//                  Group 1            Group 2
```

#### 4. Add to Configuration
Edit `app/src/main/assets/config/sms_patterns.json`:

```json
{
  "banks": [
    {
      "name": "YourBank",
      "senderIds": ["YOURBNK", "YB-ALERT"],
      "patterns": [
        {
          "regex": "Rs\\.([0-9,]+\\.?[0-9]*) debited.*at (.+)",
          "amountGroup": 1,
          "merchantGroup": 2,
          "type": "DEBIT"
        },
        {
          "regex": "Rs\\.([0-9,]+\\.?[0-9]*) credited.*from (.+)",
          "amountGroup": 1,
          "merchantGroup": 2,
          "type": "CREDIT"
        }
      ]
    }
  ]
}
```

#### 5. Write Tests
Create a test file `app/src/test/java/com/expensetracker/sms/parsers/YourBankParserTest.kt`:

```kotlin
@Test
fun `parse YOURBANK debit SMS correctly`() {
    val sms = "Rs.500.00 debited from A/c XX1234 on 06-Dec-24 at SWIGGY"
    val sender = "YOURBNK"

    val result = smsParser.parse(sms, sender)

    assertNotNull(result)
    assertEquals(500.0, result?.amount)
    assertEquals("SWIGGY", result?.merchantName)
    assertEquals(TransactionType.DEBIT, result?.type)
}
```

#### 6. Test with Multiple Samples
Ensure your pattern works with various SMS formats from the same bank.

#### 7. Submit PR
Include:
- Sample SMS messages (sanitized)
- Regex pattern in config file
- Test cases
- Bank name and any special notes

## Testing Guidelines

### Unit Tests
- Test individual functions in isolation
- Use MockK for mocking dependencies
- Aim for 80%+ code coverage

```kotlin
@Test
fun `categorize transaction with food keyword`() {
    val transaction = Transaction(
        amount = 500.0,
        merchantName = "Swiggy",
        // ... other fields
    )

    val result = categorizationEngine.categorize(transaction)

    assertEquals("food", result.categoryId)
    assertTrue(result.confidence > 0.8)
}
```

### Instrumented Tests
- Test Android-specific components
- Test database operations
- Test UI flows

```kotlin
@Test
fun transactionsList_displaysCorrectly() {
    // Insert test data
    dao.insert(testTransaction)

    // Launch screen
    composeTestRule.setContent {
        TransactionListScreen()
    }

    // Verify
    composeTestRule.onNodeWithText("Swiggy").assertExists()
}
```

### Manual Testing Checklist
- [ ] App installs successfully
- [ ] SMS permissions granted correctly
- [ ] Transactions are parsed and displayed
- [ ] Categorization works as expected
- [ ] Charts render properly
- [ ] Export generates valid files
- [ ] No crashes or ANRs
- [ ] Performance is acceptable

## Questions?

If you have questions:
1. Check existing [Issues](https://github.com/yourusername/expense-tracker/issues)
2. Join [Discussions](https://github.com/yourusername/expense-tracker/discussions)
3. Email: dev@example.com

## Recognition

Contributors will be:
- Listed in CONTRIBUTORS.md
- Mentioned in release notes
- Credited in the app's About section

Thank you for contributing to making expense tracking easier and more private for everyone!
