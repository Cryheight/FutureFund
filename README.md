# FutureFund - Retirement & Financial Scenario Planner

A lightweight Android mobile application that helps users estimate when they can retire and understand how financial decisions affect their timeline.

## Key Features

### 1. Dashboard
- Quick overview of your estimated retirement age
- Current savings and monthly savings display
- Savings rate visualization
- Net worth projection chart

### 2. Retirement Calculator
- Input current age, savings, income, and expenses
- Set expected investment return rate
- Month-by-month simulation until retirement target is reached
- Retirement target based on 25x annual expenses rule

### 3. Scenario Planner
- Create alternative life scenarios (promotions, new baby, etc.)
- Compare scenario retirement age vs base plan
- See how income/expense changes affect your timeline

### 4. Investment Impact Simulator
- Calculate how additional monthly investments affect retirement
- See time saved by increasing investments
- Compare different return rates

### 5. Debt Planner
- Track multiple debts with interest rates
- Calculate payoff dates and total interest
- See how debt payments delay retirement

### 6. House Purchase Calculator
- Calculate down payment and monthly mortgage
- See how mortgage affects retirement timeline
- Compare retirement age with/without house

## Technical Specifications

### Architecture
- **Pattern**: MVVM (Model-View-ViewModel)
- **UI Framework**: Jetpack Compose
- **Local Storage**: Room Database
- **Language**: Kotlin

### Offline-First Design
- ✅ No backend server required
- ✅ No user accounts needed
- ✅ No external APIs
- ✅ All calculations performed locally
- ✅ Data stored on device only

### Requirements
- **Minimum Android Version**: Android 8.0 (API 26)
- **Target Android Version**: Android 14 (API 34)
- **Storage**: ~20MB app size
- **Permissions**: None required

## Screenshots

The app features a clean, modern Material Design 3 interface with:
- Bottom navigation for easy access to all features
- Animated number displays
- Interactive charts
- Card-based layouts
- Light and dark theme support

## Getting Started

### For Users
1. Install the APK on your Android device
2. Open the app and enter your financial information
3. View your projected retirement age on the Dashboard
4. Explore different scenarios to see how they affect your timeline

### For Developers
See [BUILD_INSTRUCTIONS.md](BUILD_INSTRUCTIONS.md) for detailed build instructions.

Quick start:
```bash
# Open in Android Studio
# Sync project with Gradle files
# Run on device or emulator
```

## Data Model

### UserFinancialData
- Age
- Current Savings
- Monthly Income
- Monthly Expenses
- Expected Investment Return (%)

### Scenario
- Name
- Income Change ($)
- Expense Change ($)
- Start Age

### Debt
- Amount
- Interest Rate (%)
- Monthly Payment

### HousePlan
- Price
- Down Payment (%)
- Interest Rate (%)
- Duration (years)

## Financial Calculations

### Retirement Target
```
Retirement Target = 25 × Annual Expenses
```

### Month-by-Month Simulation
- Tracks net worth growth month by month
- Applies investment returns
- Factors in monthly savings
- Considers scenarios at appropriate ages

### Debt Payoff
- Calculates months to payoff using amortization formula
- Computes total interest paid
- Factors debt payments into retirement savings

### Mortgage Calculation
- Standard amortization formula for fixed-rate mortgages
- Calculates monthly payment based on loan amount, rate, and term
- Shows impact of down payment on starting net worth

## Privacy & Security

- All data stays on your device
- No internet connection required
- No data collection or tracking
- No third-party services
- Use Android backup to preserve data

## Future Enhancements

Potential features for future versions:
- Export data to CSV
- Multiple currency support
- Inflation adjustment
- Tax bracket considerations
- Social Security estimates
- More detailed charts
- Backup/restore functionality

## License

This project is provided as-is for educational and personal use.

## Acknowledgments

- Built with Jetpack Compose
- Uses Room for local data persistence
- Material Design 3 components
- Inspired by the FIRE (Financial Independence, Retire Early) community