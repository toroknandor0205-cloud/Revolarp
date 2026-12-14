# Revolarp — Mobile Banking Simulator

**LOCAL SIMULATION ONLY.**  
Not affiliated with Revolut or any real bank. No real payments, no real accounts, no network banking APIs.

A polished Android banking UI simulator inspired by modern fintech apps.

## Features

- **Home** — balance, currencies, quick actions, recent activity
- **Activity** — full transaction list, search, category filters, detail + delete
- **Cards** — virtual simulation cards, freeze/unfreeze, spending limits
- **Send** — simulated internal transfers with explicit confirmation
- **Insights** — spending by category with simple charts
- **Profile** — preferences, edit simulated balance, security demo screens

All data is stored locally (Room). Demo exchange rates are clearly fictional.

## Build (GitHub Actions)

1. Push to `main` or run **Actions → Build Revolarp APK → Run workflow**
2. Wait for the job to finish
3. Download the APK from the **Artifacts** section of the run (`revolarp-debug-apk`)

## Stack

- Kotlin
- Jetpack Compose + Material 3
- Room + DataStore
- MVVM
- GitHub Actions → debug APK artifact

## Disclaimer

This project is a **personal / educational simulator**.  
It must never be presented as a real banking product.  
A persistent **SIMULATOR** banner is shown throughout the app.
