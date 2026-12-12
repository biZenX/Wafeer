<!--
  README hero. The replacement banner is a three-screen composition and is not in the tree yet.
  When it lands, add it under assets/ and point the image below at it; assets/banner.png stays
  until the replacement exists so the page never shows a broken image.
-->
<p align="center">
  <img src="assets/banner.png" alt="Wafeer Banner" width="100%">
</p>

# Wafeer

<p align="center">
  <strong>Fast, offline-first personal budget and expense tracking for Android and Wear OS.</strong><br/>
  Built with Modern Android & Material 3. Log expenses instantly, calculate on the fly, and manage daily spending with ease.
</p>

<p align="center">
  <a href="https://github.com/biZenX/Wafeer/releases/latest"><img src="https://ziadoua.github.io/m3-Markdown-Badges/badges/Github/github1.svg" alt="Latest release"></a>
  <img src="https://ziadoua.github.io/m3-Markdown-Badges/badges/Android/android1.svg" alt="Android and Wear OS">
  <img src="https://ziadoua.github.io/m3-Markdown-Badges/badges/Kotlin/kotlin1.svg" alt="Kotlin">
  <img src="https://ziadoua.github.io/m3-Markdown-Badges/badges/SQLite/sqlite1.svg" alt="Local SQLite storage">
  <img src="https://ziadoua.github.io/m3-Markdown-Badges/badges/LicenceGPLv3/licencegplv31.svg" alt="GPLv3">
</p>

<p align="center">
  <a href="https://github.com/biZenX/Wafeer/releases/latest">
    <img src="assets/badge_github.png" height="58" alt="Download on GitHub">
  </a>
</p>

<div align="center">
  <h4>
    <a href="#features">Features</a>
    <span> &bull; </span>
    <a href="#screenshots">Screenshots</a>
    <span> &bull; </span>
    <a href="#installation">Installation</a>
    <span> &bull; </span>
    <a href="PROJECT_OVERVIEW.md">Architecture</a>
    <span> &bull; </span>
    <a href="CONTRIBUTING.md">Contributing</a>
    <span> &bull; </span>
    <a href="https://github.com/biZenX/Wafeer/issues">Issues</a>
  </h4>
</div>

---

## Overview

**Wafeer** is an easy-to-use, privacy-first personal budgeting and daily expense tracking app. Instead of complicated spreadsheets, monthly subscriptions, or slow banking tools, Wafeer focuses on answering the single most important financial question every day:

> **How much can I comfortably spend today without running short at the end of the cycle?**

Everything runs **100% locally on your device** with zero accounts, no cloud dependencies, and zero advertisements.

---

## Features

- **Fluid Calculator Numpad**  
  Log expenses in seconds with a familiar calculator numpad. Perform math calculations directly on the fly before saving — no complex multi-step forms.

- **Jalali (Persian) Calendar & Persian Language**  
  Persian users can read and pick dates in the Jalali calendar, with a full Persian translation. Stored dates stay Gregorian, so switching language never moves your data.

- **Safe CSV Import**  
  Review a CSV before it touches your data: see how many transactions, recurring payments and archived periods it holds, and get a clear warning when the file will replace what you already have.

- **Dynamic Budget Periods & Surplus Rollover**  
  Flexible budget cycles (Daily, Weekly, Bi-weekly, or Monthly). If you spend less today, your daily limit dynamically expands for tomorrow without manual adjustments.

- **Smart Savings Suite**  
  Built-in behavioral tools to curb impulse spending:
  - **48-Hour Wishlist Delay**: Cool-off timer before making discretionary purchases.
  - **Affordability Simulator**: Preview how any purchase impacts your daily spending capacity.
  - **Micro-Goal Jars**: Visual savings buckets for specific targets.
  - **Fun Fund Allocation**: Dedicated guilt-free entertainment budget.

- **Wear OS Smartwatch Companion**  
  Standalone module for Wear OS watches with Wear Compose. View remaining allowance and log transactions directly from your wrist via custom Tiles and complications.

- **Recurring Payments & Subscriptions**  
  Track recurring bills, monthly subscriptions, and installment reminders with advance due-date notifications.

- **Home Screen Widgets**  
  Check your remaining daily limit and record quick expenses directly from your home screen via Jetpack Glance.

- **100% Offline & Private**  
  Your data is stored in a local SQLite database on your device. Nothing about you or your spending is sent to any server.

---

## Screenshots

<table align="center">
  <tr>
    <td align="center"><img src="assets/screenshot_1.png" alt="Calculator Numpad" width="220" style="border-radius:24px;"/><br/><sub><b>Calculator Numpad</b></sub></td>
    <td align="center"><img src="assets/screenshot_2.png" alt="Budget Overview" width="220" style="border-radius:24px;"/><br/><sub><b>Clover Budget Card</b></sub></td>
    <td align="center"><img src="assets/screenshot_3.png" alt="Analytics and Trends" width="220" style="border-radius:24px;"/><br/><sub><b>Spending Trends</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="assets/screenshot_4.png" alt="Subscriptions" width="220" style="border-radius:24px;"/><br/><sub><b>Subscriptions & Bills</b></sub></td>
    <td align="center"><img src="assets/screenshot_5.png" alt="Theme Settings" width="220" style="border-radius:24px;"/><br/><sub><b>Material 3 Expressive</b></sub></td>
    <td align="center"><img src="assets/screenshot_6.png" alt="OLED Dark Mode" width="220" style="border-radius:24px;"/><br/><sub><b>OLED Dark Mode</b></sub></td>
  </tr>
</table>

---

## Installation

Download the official signed release package directly from GitHub:

1. Go to the [**Latest Release**](https://github.com/biZenX/Wafeer/releases/latest).
2. Download `Wafeer-v1.1.0.apk`.
3. Open the APK on your Android device (Android 8.1+ / API 27+) and confirm installation.

> [!NOTE]
> **Upgrading from older builds (v1.x or earlier):**  
> Release v1.1.0 is signed with a new release key, so Android will refuse to install it over v1.0.0 or v1.0.1. Export your data via **Settings > Data > Export Backup**, uninstall the older build, install v1.1.0, and import your backup with one click.

---

## Contributing & Development

Interested in contributing or building the app from source?  
Please check out our developer guides:

- [**Contributing Guidelines**](CONTRIBUTING.md) — Prerequisites, build commands, and testing instructions.
- [**Project Architecture Overview**](PROJECT_OVERVIEW.md) — Deep dive into MVI architecture, Room, and the Wear OS sync layer.
- [**Code of Conduct**](.github/CODE_OF_CONDUCT.md) — Community standards.
- [**Security Policy**](.github/SECURITY.md) — Vulnerability reporting guidelines.

---

## License & Attribution

- **Wafeer (وفير):** Free and open-source software maintained by **Abdulrhman**. Released under the **[GNU General Public License v3.0 (GPLv3)](LICENSE)**.
- **Core Architecture & Foundation:** Forked and derived from **[Minus](https://github.com/isaacsa51/Minus)** by **Isaac Serrano**, licensed under the **[Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0)**.
