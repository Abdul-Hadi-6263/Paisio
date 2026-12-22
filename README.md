<p align="center">
  <img src="https://raw.githubusercontent.com/Abdul-Hadi-6263/Paisio/main/assets/paisio_wordmark.jpg" alt="Paisio Wordmark Logo" width="460" />
</p>

<h1 align="center">Paisio</h1>

<p align="center">
  <strong>Offline-first native Android personal finance and budget tracker.</strong><br />
  Built with Kotlin, Jetpack Compose, Material 3, Room, Hilt, WorkManager, and Jetpack Glance.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Status-Under%20Construction%20%26%20Testing-1D5BF0?style=flat-square" alt="Status: Under Construction and Testing" />
  <img src="https://img.shields.io/badge/Version-v1.1.0-0F172A?style=flat-square" alt="Version v1.1.0" />
  <img src="https://img.shields.io/badge/Platform-Android%20(API%2026%2B)-01411C?style=flat-square" alt="Platform Android API 26+" />
  <img src="https://img.shields.io/badge/Architecture-Offline--First%20MVVM-16A34A?style=flat-square" alt="Offline-First MVVM" />
  <img src="https://img.shields.io/badge/APK%20Size-3.3%20MB-F59E0B?style=flat-square" alt="APK Size 3.3 MB" />
</p>

> [!IMPORTANT]
> **Project Status: Under Construction & Active Testing (v1.1.0)**
> Paisio is actively being developed, refined, and field-tested on Android hardware. Core tracking, widgets, local backups, and budgeting math are functional in the current v1.1.0 test build while UI polish and additional features continue to evolve.

---

## Overview

**Paisio** is a fast, lightweight, privacy-first Android budget tracker designed so anyone can see how much money they actually have left at a glance and log a daily expense in under 3 seconds.

It operates 100% offline with no login, no ads, and no cloud account required. All financial records are stored locally in an indexed SQLite database via Room, using integer minor units (`Long`) to prevent floating-point rounding bugs.

### What It Is Used For
- **Real-time spending awareness:** Instantly answers *"How much can I safely spend today?"* after accounting for income, fixed bills, daily spending, and savings.
- **Complete money tracking:** Tracks salary, freelance/side income, recurring monthly bills, variable daily expenses, inter-wallet transfers, savings goals, debts/loans, and traditional committee (BC) pools in one place.
- **Multi-wallet management:** Tracks balances across Cash, Bank Accounts, Debit/Credit Cards, and local mobile wallets such as JazzCash, Easypaisa, SadaPay, and NayaPay.
- **Home screen visibility:** Exposes live Glance widgets so users can check their daily allowance or log an expense without even opening the app.
- **Full data ownership:** Supports local JSON backup/restore and CSV export so records stay portable when switching phones.

---

## Core Features

### 1. First-Launch Onboarding
- Clean, skippable setup screen shown only on first launch.
- Currency selector defaulting to **PKR (`Rs`)** with quick search for USD, EUR, GBP, AED, SAR, INR, CAD, KWD, JPY, and more (with locale-aware grouping and currency-specific decimal digits).
- Custom budget cycle configuration (monthly payday such as the 1st or 25th, weekly, or bi-weekly).
- Starter wallets setup (Cash and Bank pre-configured, easily customizable).

### 2. Home Dashboard
- **Hero Summary Card:** Displays **Safe-to-Spend Today**, **Remaining Balance**, and an animated budget-used progress ring.
- **Core Budget Formula:**
  - `Remaining Balance = Total Income - (Fixed Expenses + Daily Expenses + Savings)`
  - `Safe-to-Spend Today = (Remaining Balance - Unpaid Fixed Bills) / Remaining Days in Cycle`
- **Quick Actions:** One-tap shortcuts for Expense, Income, Bills, and Goals.
- **Wallet Strip & Recent Transactions:** At-a-glance account balances and transaction list with one-tap edit and swipe-to-delete (with Undo snackbar).

### 3. Ultra-Fast Transaction Logging
- Centered raised `+` button accessible across primary screens.
- Minimal bottom sheet with built-in number keypad, type tabs (Expense / Income / Transfer), category chips, wallet picker, date selector, and optional note.
- Full history screen with search, sorting, and filtering by type, category, account, or date range.

### 4. Fixed Bills & Recurring Expenses
- Dedicated Bills tab showing Total Fixed Costs, Paid so far, and Remaining Due for the active cycle.
- Status badges (**Paid**, **Due Soon**, **Overdue**) calculated against resolved calendar dates.
- One-tap **Mark Paid** (automatically logs the linked expense) and clean **Undo**.
- Local due-date reminder notifications and optional auto-logging via **WorkManager**.

### 5. Savings Goals, Debts & Committee (BC) Tracker
- **Savings Goals:** Set aside money toward targets without counting it as wasted spending, complete with a **Completed** indicator when funded.
- **Debts & Loans:** Track money borrowed vs. lent with partial/full repayments and directional wallet ledger updates.
- **Committee (BC) Tracker (Opt-in):** Dedicated tab for rotating savings groups tracking monthly installments, total pool, payout month, and payout receipt status.

### 6. Analytics & Insights
- Category spending breakdown (donut chart).
- 6-month Income vs. Expenses comparison (bar chart).
- Daily spending trend chart for the active cycle.
- Top spending categories with optional per-category monthly limit alerts.

### 7. Built for Pakistani Young Adults (Opt-in Features)
- **Pay Yourself First:** Optional auto-split prompt whenever income is logged.
- **Committee (BC) Tracker:** Toggleable in Settings for users participating in monthly committees.
- **9 PM Daily Cash Check:** Scheduled WorkManager reminder to log forgotten cash purchases before the end of the day.
- **Roman Urdu Support:** Optional display labels and always-on Roman Urdu search aliases across categories.
- **Flexible Allowance Cycles:** Switch between Monthly, Bi-weekly, and Weekly cycles to match pocket money, freelance payouts, or salaries.

### 8. Android Home Screen Widgets (Jetpack Glance)
All widgets support Material You dynamic colors, Light & Dark modes, and refresh immediately when data changes:
- **Budget Overview Widget (4x2):** Remaining Balance, Total Income, Fixed Expenses, Daily Expenses, and progress bar.
- **Quick Add Widget (4x1 / 2x1):** Deep-link shortcuts directly into Add Expense, Add Income, or frequent categories.
- **Daily Allowance Widget (2x2):** Live Safe-to-Spend Today and today's total spending.

### 9. Privacy, Security & Data Control
- 100% offline with zero external servers or analytics trackers.
- Optional **Biometric / PIN** app lock (`androidx.biometric`).
- Local **JSON Backup & Restore** (including transactions, wallets, bills, goals, debts, and committees) and **CSV Export**.
- Light, Dark, and System theme options.

---

## Brand Identity & Design System

<p align="center">
  <img src="https://raw.githubusercontent.com/Abdul-Hadi-6263/Paisio/main/assets/paisio_icon.png" alt="Paisio App Icon" width="128" />
</p>

### Animated Splash Screen
The launch screen uses 4 pixel-aligned transparent PNG layers extracted from the final **Paisio** Wallet-P artwork (`paisio_wallet.png`, `paisio_wordmark_dotless.png`, `paisio_coin.png`, `paisio_blue_dot.png`) choreographed in Compose:
1. Wallet-P icon settles into position.
2. Dotless wordmark rolls out smoothly behind a mask.
3. Coin drops into place with a damped bounce and subtle ripple.
4. Blue dot pops into place to complete the mark.

### Color Palette

| Role | Color Name | Hex |
| :--- | :--- | :--- |
| Primary Brand | Banking Blue | `#1D5BF0` |
| Deep Accent | Deep Blue | `#1E40AF` |
| Background | Warm Cream | `#FAF6EE` |
| Card Surface | Soft White | `#FFFDF9` |
| Surface Variant | Warm Sand | `#F2ECE0` |
| Hairline Border | Cream Outline | `#E4DCCA` |
| Primary Text | Ink Slate | `#0F172A` |
| Income / Positive | Income Green | `#16A34A` |
| Expense / Negative | Expense Red | `#DC2626` |
| Bills / Caution | Bills Amber | `#F59E0B` |
| Completed Badge | Pakistan Green | `#01411C` |
| Dark Surface | Dark Navy | `#0B1220` |

### Typography
Variable fonts bundled offline in `app/src/main/res/font/`:
- **UI & Body Text:** `Manrope`
- **Currency & Headlines:** `Sora` (configured with tabular numerals `tnum` so amounts align cleanly)

---

## Architecture & Tech Stack

```mermaid
flowchart TD
    UI["Jetpack Compose UI + Glance Widgets"] --> VM["ViewModels (StateFlow / MVVM)"]
    VM --> REPO["Repository Layer (Clean Abstraction)"]
    REPO --> ROOM["Room Database (SQLite, Integer Minor Units)"]
    REPO --> DS["DataStore Preferences (Settings & Cycle)"]
    WM["WorkManager (Bill Reminders & 9 PM Cash Check)"] --> REPO
    HILT["Hilt Dependency Injection"] -.-> VM
    HILT -.-> REPO
    HILT -.-> WM
```

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose + Material 3 |
| **Widgets** | Jetpack Glance (`glance-appwidget`, `glance-material3`) |
| **Architecture** | Clean Architecture + MVVM + Coroutines / `StateFlow` |
| **Database** | Room (indexed entities, foreign keys, KSP compiler) |
| **Preferences** | Jetpack DataStore |
| **DI** | Hilt |
| **Background Jobs** | WorkManager (`hilt-work`) |
| **Navigation** | Jetpack Navigation Compose (with widget deep links) |
| **Security** | AndroidX Biometric |
| **Serialization** | `kotlinx.serialization` (JSON backup/restore) |
| **Build Optimization** | R8 minification & resource shrinking (3.3 MB release APK) |
| **Target SDK** | Min SDK 26 (Android 8.0) / Compile & Target SDK 35 |

---

## Project Structure

```text
app/src/main/java/com/paisatrack/app/
  core/        # CurrencyFormatter, CycleCalculator, RomanUrduHelper, helpers
  data/        # Room database, entities, DAOs, DataStore, repositories, backup
  di/          # Hilt dependency injection modules
  domain/      # Pure Kotlin domain models and business rules
  ui/
    analytics/ # Donut chart, 6-month comparison, daily spending trend
    bills/     # Recurring bills management and status badges
    components/# Shared UI components and custom charts
    dashboard/ # Home hero card, safe-to-spend, quick actions, recent activity
    goals/     # Savings goals, debts/loans, and opt-in committee (BC) tracker
    history/   # Full searchable and filterable transaction ledger
    onboarding/# First-launch setup flow
    settings/  # Currency, cycle, theme, lock, backup/restore, opt-in toggles
    splash/    # Layered animated Paisio logo splash screen
    theme/     # Cream + Banking Blue palette, Manrope & Sora typography
  widget/      # Jetpack Glance home screen widgets
  worker/      # WorkManager recurring bill and 9 PM cash check workers
```

---

## Current Testing Build

- **Version:** `v1.1.0` (`versionCode = 2`)
- **Build Type:** Minified, resource-shrunk release APK (`3.3 MB`, signed with debug keystore for direct testing installation)
- **Repository:** [github.com/Abdul-Hadi-6263/Paisio](https://github.com/Abdul-Hadi-6263/Paisio)
- **Direct APK Download:** [Paisio-v1.1.apk](https://raw.githubusercontent.com/Abdul-Hadi-6263/Paisio/main/releases/Paisio-v1.1.apk)

---

## Building Locally

```bash
git clone https://github.com/Abdul-Hadi-6263/Paisio.git
cd Paisio
gradle :app:assembleRelease
```

The optimized APK is generated at `app/build/outputs/apk/release/app-release.apk`.

---

## Roadmap (In Progress)
- Complete field testing of v1.1.0 across screen sizes and Android versions.
- Expand quick-add presets and custom category icon/color customization.
- Optional cloud sync layer on top of the existing repository abstraction.
- Play Store release preparation (production signing, store screenshots, privacy policy).
