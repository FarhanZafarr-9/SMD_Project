# PennyTrack

An Android expense tracker written in Java. Income and expenses are stored locally in SQLite,
so the app works offline, and mirrored to Firebase Realtime Database so the same data appears
on any device the user signs in from.

- Package: `com.example.pennytrack`
- Min SDK 24, target SDK 34
- Java 17, ViewBinding, Material Components
- Firebase Auth (email/password) + Realtime Database
- MPAndroidChart for the reports screen

## Features

**Accounts**
Sign up, sign in and password reset through Firebase Auth. Every record is scoped to the
signed-in user's `uid`, so multiple accounts can share one installation. The first sign-in
creates a local profile and seeds a set of default categories.

**Transactions**
Add, edit and delete income and expense entries with an amount, category, optional
description, account and date. The Income and Expenses tabs share one list screen with
search, filters (category, month, specific day) and sorting (newest, oldest, highest,
lowest). Rows are grouped under date headers with a daily total.

**Categories**
Categories are user-defined, carry an emoji icon and belong to either income or expense.
Names are unique per user and type, case-insensitively. Twenty icons are offered in the
category dialog.

**Budgets**
One budget per category per month. The Budgets tab shows spending against each limit for the
selected month and lets you edit or remove limits. Attempting to create a second budget for
the same category and month is rejected.

**Notifications**
An in-app inbox with unread badge. `NotificationEngine` generates entries when:

| Rule | Trigger |
|---|---|
| Budget warning | Category spending reaches 80% of its monthly budget |
| Budget exceeded | Category spending passes 100% of its monthly budget |
| Budget reminder | No budgets are set for the current month |
| Spending insight | A category is up 30% or more versus the previous month |

Each notification carries a deterministic key, so regenerating the engine does not produce
duplicates.

**Reports**
Month-by-month view with income vs expense bars, a category breakdown donut with legend,
a daily spending trend line and a budget comparison chart, all from MPAndroidChart.

**Cloud sync**
Every write goes to SQLite first and is then pushed to
`users/{uid}/{profile|categories|transactions|budgets|notifications}`. Signing in pulls the
cloud copy down before the dashboard loads. Firebase persistence is enabled in
`PennyTrackApp`, so reads fall back to the local cache when the device is offline.

## Project structure

```
app/src/main/java/com/example/pennytrack/
├── PennyTrackApp.java          Application class, enables Firebase disk persistence
├── data/
│   └── FinanceRepository.java  Single entry point for reads/writes + default category seeding
├── database/
│   └── DatabaseHelper.java     SQLiteOpenHelper: schema, CRUD, aggregate queries
├── models/                     Transaction, Category, Budget, UserProfile, AppNotification, ...
├── sync/
│   └── CloudSync.java          Per-entity push helpers, pushAll(), pullAll()
├── ui/
│   ├── MainActivity.java       Tab shell (Home, Income, Expenses, Budgets, Reports)
│   ├── MainPagerAdapter.java
│   ├── auth/                   Login, Register, Forgot password
│   ├── home/                   Dashboard
│   ├── common/                 Shared transaction list used by Income and Expenses
│   ├── debit/ credit/          Thin subclasses of the shared list
│   ├── budget/                 Budget screen
│   ├── reports/                Charts
│   ├── notifications/          Inbox screen
│   ├── dialogs/                Transaction form/detail, budget form/warning, category, month picker
│   └── adapters/               RecyclerView adapters and notification list
└── utils/                      Constants, currency/date formatting, NotificationEngine, DataEvents
```

## Getting started

1. Clone the repository and open it in Android Studio (Ladybug or newer) with JDK 17.
2. Create a Firebase project, add an Android app with the application ID
   `com.example.pennytrack`, and download `google-services.json` into the `app/` folder.
   The build fails without this file.
3. Enable **Email/Password** under Authentication → Sign-in method.
4. Create a Realtime Database and restrict it to the signed-in user:

```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "auth != null && auth.uid === $uid",
        ".write": "auth != null && auth.uid === $uid"
      }
    }
  }
}
```

5. Build from Android Studio, or from the command line:

```
gradlew assembleDebug
```

The repository does not include `gradle/wrapper/gradle-wrapper.jar`. Android Studio
regenerates it on first import, or run `gradle wrapper` with a local Gradle 8.x install.

## Data model

Local tables, all keyed by a random UUID and scoped to `user_id`:

| Table | Key columns |
|---|---|
| `users` | `uid`, name, email, gender, age, `account_name` |
| `categories` | name, icon, type, budget; unique on (`user_id`, `type`, `name`) |
| `transactions` | type, amount, description, category, account, date, created_at |
| `budgets` | category, amount, month, year; unique on (`user_id`, `category_id`, `month`, `year`) |
| `notifications` | title, message, type, key, is_read; unique on (`user_id`, `notif_key`) |

Indexes on (`user_id`, `type`, `date`) and the two uniqueness constraints keep the list and
aggregate queries cheap.

## Notes and limitations

- Amounts are formatted as `Rs.` and parsed with `Locale.US`. Currency is not configurable yet.
- Dates and months use the device locale and time zone; months are stored as 0-based ints.
- `onUpgrade` drops and recreates every table. That is safe at `DB_VERSION = 1` but must be
  replaced with real migrations before the schema changes.
- `pullAll` replaces the local copy of the user's data with the cloud copy. Edits made
  offline on a device that has not pushed yet can be lost.
- Cloud writes are fire-and-forget; failures are not surfaced to the user.
- The local SQLite database is unencrypted.
- No unit or instrumentation tests are included.
