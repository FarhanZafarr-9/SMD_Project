# PennyTrack

PennyTrack is an Android app for tracking income, expenses, and monthly budgets. It brings
daily transactions, category spending, and financial summaries together in one place. Data is
stored locally and synced to Firebase for signed-in users.

## Team

| Member | Roll number |
|---|---|
| Farhan Zafarr-9 | 23L-2589 |
| Teammate | 23P-0649 |

## Features

- Create an account, sign in, and reset a password.
- Record, edit, search, filter, and sort income and expenses.
- Organize transactions with custom categories and icons.
- Set monthly category budgets and track spending against them.
- Get in-app budget and spending notifications.
- Review income, expenses, savings, and category reports.
- Keep data available offline with local storage and sync it through Firebase.

## Screenshots

1. **Sign in**<br>
   <img src="screenshots/01-sign-in.jpg" width="180" alt="PennyTrack sign-in screen">
2. **Create account**<br>
   <img src="screenshots/02-create-account.jpg" width="180" alt="Create account screen">
3. **Home dashboard**<br>
   <img src="screenshots/03-home-dashboard.jpg" width="180" alt="Home dashboard">
4. **Expenses**<br>
   <img src="screenshots/04-expenses.jpg" width="180" alt="Expenses screen">
5. **Add expense**<br>
   <img src="screenshots/05-add-expense.jpg" width="180" alt="Add expense form">
6. **Transaction details**<br>
   <img src="screenshots/06-transaction-details.jpg" width="180" alt="Transaction details">
7. **Edit income**<br>
   <img src="screenshots/07-edit-income.jpg" width="180" alt="Edit income form">
8. **Budgets**<br>
   <img src="screenshots/08-budgets.jpg" width="180" alt="Budgets screen">
9. **Edit budget**<br>
   <img src="screenshots/09-edit-budget.jpg" width="180" alt="Edit budget form">
10. **Reports**<br>
    <img src="screenshots/10-reports.jpg" width="180" alt="Reports screen">

## Built with

- Java 17 and Android SDK (min SDK 24, target SDK 34)
- AndroidX, ViewBinding, and Material Components
- SQLite for local data
- Firebase Authentication and Realtime Database for accounts and sync
- MPAndroidChart for reports

## Getting started

1. Open the project in Android Studio with JDK 17.
2. Create a Firebase project and register an Android app with application ID
   `com.example.pennytrack`.
3. Enable Email/Password sign-in and Realtime Database in Firebase.
4. Download the Firebase Android configuration file and place it at
   `app/google-services.json`.
5. Sync Gradle, then run the `app` configuration on an emulator or Android device.

## Project layout

```text
app/src/main/java/com/example/pennytrack/
├── data/          Repository and data access
├── database/      Local SQLite database
├── models/        App data models
├── sync/          Firebase synchronization
├── ui/            Screens, dialogs, and adapters
└── utils/         Shared formatting and app utilities
```
