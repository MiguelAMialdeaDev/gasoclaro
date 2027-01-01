# Gasoclaro

Tells you whether it is worth driving further for cheaper fuel in Spain, using official prices.

Most fuel apps show a list. This one answers a question: **stay at your closest station, or go to
another one and save a real amount once the detour is paid?**

*Early work in progress. "Gasoclaro" is a working title. Not an official app and not affiliated with
the Ministry or any fuel brand.*

| Worth going | Nothing better nearby | Dark |
|---|---|---|
| ![Worth going](androidApp/src/testDebug/screenshots/home_switch_light.png) | ![Stay](androidApp/src/testDebug/screenshots/home_stay_light.png) | ![Dark](androidApp/src/testDebug/screenshots/home_switch_dark.png) |

## What works today

- Official prices for the province of Valencia, with a second host when the first one fails.
- Advice that includes the detour, for a typical car.
- Diesel, petrol 95 and 98, and LPG.
- Opens with the last prices, even offline, and always says the day and time they were consulted.
- Spanish and English, light and dark, text up to 200 %.

Next: your own car and usual station, and the iPhone app.

## Stack

Kotlin Multiplatform, Compose Multiplatform, coroutines and Flow, Ktor, kotlinx.serialization, Room,
Koin. Tests with kotlin.test, Turbine, Ktor MockEngine and Roborazzi.

## Structure

| Module | Role |
|---|---|
| `core:domain` | Models and rules, plain Kotlin |
| `core:network` | Client for the official service |
| `core:data` | Local database and repositories |
| `shared` | Screens, view models and dependency injection |
| `androidApp` | Android entry point and location |

Decisions are in [docs/adr](docs/adr).

## Build

Needs JDK 21 and the Android SDK.

```bash
./gradlew :androidApp:assembleDebug
./gradlew testAndroidHostTest :core:data:jvmTest :androidApp:testDebugUnitTest
./gradlew :androidApp:connectedDebugAndroidTest   # needs a phone or an emulator
./gradlew :androidApp:recordRoborazziDebug   # refresh the screenshots
```

## Data

Prices come from the Spanish Ministry for the Ecological Transition. The source does not say when each
station last changed its price, so the app only shows when the prices were consulted.
