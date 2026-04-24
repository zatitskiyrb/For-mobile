# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Android app (Kotlin, minSdk 24, targetSdk 34) that uses `AccessibilityService` to read today's transactions from banking apps (Сбербанк, Т-Банк, Альфа-Банк, Revolut) and sends them to a Telegram bot via HTTP.

## Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Install on connected device
adb install app/build/outputs/apk/debug/app-debug.apk

# Build + install in one step
./gradlew installDebug

# Check for lint errors
./gradlew lint
```

## Architecture

```
model/Transaction.kt          — data class with id for deduplication
repository/
  TransactionRepository.kt   — singleton in-memory Set; exposes LiveData<List<Transaction>>
  TelegramRepository.kt      — OkHttp POST to api.telegram.org; runs on a plain Thread
parser/
  BankParser.kt              — interface + ParserRegistry (package → parser map) + shared regex/helpers
  Sberbank/Tinkoff/Alfabank/RevolutParser.kt — each traverses AccessibilityNodeInfo tree,
                               finds "Сегодня"/"Today" section header, collects (amount, merchant) pairs
service/
  TransactionAccessibilityService.kt — listens to TYPE_WINDOW_STATE/CONTENT_CHANGED,
                               delegates to ParserRegistry, adds results to TransactionRepository
MainActivity.kt              — RecyclerView bound to TransactionRepository.liveData;
                               "Send" button calls TelegramRepository; shows banner if service is off
SettingsActivity.kt          — stores bot_token + chat_id in SharedPreferences("settings")
```

## Key Implementation Details

- **Parser strategy:** all parsers call `root.allTexts()` (depth-first traversal of accessibility nodes), scan for a "today" section header, then regex-match amounts with `AMOUNT_REGEX = [−-]?\s*(\d[\d\s]*(?:[,.]\d{1,2})?)\s*([₽$€£])`, and look in nearby nodes (±3 positions) for a merchant name.
- **Deduplication:** `Transaction.id = "$amount|$merchant|$date"` stored in a `MutableSet` in `TransactionRepository`.
- **Accessibility config** is in `res/xml/accessibility_service_config.xml`; package names for all four banks are hardcoded there and in `ParserRegistry`.
- **Threading:** Telegram HTTP call runs on a plain `Thread`; result is posted back via `runOnUiThread`.
- **Core library desugaring** is enabled (`isCoreLibraryDesugaringEnabled = true`) to use `java.time.LocalDate` on API 24+.

## First-time Setup (on device)

1. Settings → Accessibility → Downloaded apps → Transaction Reader → Enable
2. Open the app → ⚙️ → enter Bot Token (from @BotFather) and Chat ID (from @userinfobot)
3. Open a banking app, navigate to transaction history, then return to Transaction Reader
4. Tap "Отправить в Telegram"
