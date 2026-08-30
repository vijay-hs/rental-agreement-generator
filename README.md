# Rental Agreement PDF Generator (Android) 📄🏢

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin%202.3-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%26%20Material3-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![SDK 36](https://img.shields.io/badge/Target%20SDK-36-green)](https://developer.android.com/about/versions/16)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A modern, native Android application built with **Jetpack Compose**, **Material Design 3**, and Android's native `PdfDocument` engine that generates publication-ready **5-page Bengaluru Tenancy Rental Agreements**.

---

## 🌟 Key Features

- 📑 **5-Page Legal Template Match**: Faithfully produces all 5 pages including centered titles, recital preambles, bold covenants, bank transfer details, late fee / water / painting deduction clauses, and signature/witness blocks.
- ⚡ **Interactive Form UI**: Expandable Material 3 accordion cards for Parties, Property, Financials, Deposit Breakdown, Inventory, and Witnesses.
- 🪄 **One-Tap Sample Fill**: Pre-loads sample Indian tenancy values for rapid testing and generation.
- 🪑 **Interactive Annexure-A Inventory**: Editable table for furniture, appliances, and fitting counts.
- 👁️ **In-App Multi-Page PDF Preview**: Built-in `PdfRenderer` high-resolution bitmap page viewer.
- 📤 **Instant Sharing & Printing**: One-tap native sharing via WhatsApp, Gmail, Drive (`FileProvider`) and Wi-Fi direct printing (`PrintManager`).
- 🔏 **Pre-configured Production Release**: Signed APK ready for direct distribution.

---

## 📱 Screenshots & Demo

| Form Editor | Generated 5-Page Agreement |
| :---: | :---: |
| Material 3 Dynamic Inputs | Native Vector PDF Output with Tables & Signatures |

---

## 🏗️ Architecture

- **UI Framework**: Jetpack Compose with Material 3 components
- **Architecture Pattern**: MVVM (Model-View-ViewModel) with `StateFlow`
- **PDF Engine**: Android Graphics `PdfDocument` & `StaticLayout` with Spannable formatting
- **Preview Engine**: `PdfRenderer`
- **File Sharing**: Android `FileProvider` (`content://` URI)

---

## 🚀 Building & Running

### Prerequisites
- Android Studio Ladybug / Meerkat or newer
- Android SDK Platform 36
- Java 17 (Adoptium OpenJDK recommended)

### Build Debug APK:
```bash
./gradlew assembleDebug
```

### Build Signed Release APK:
```bash
./gradlew assembleRelease
```

### Install directly to connected device:
```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

---

## 📄 License
This project is open source and available under the [MIT License](LICENSE).
