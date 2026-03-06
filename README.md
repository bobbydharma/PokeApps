# PokeApps

PokeApps is a modern, production-ready Android application built to demonstrate Android development best practices. The app consumes the [PokéAPI](https://pokeapi.co/) to display a paginated list of Pokémon, complete with search functionality, detailed screens, and offline support.

## Screenshots

|                      Login Screen                      |                     Register Screen                      |                     Home Screen                      |
|:------------------------------------------------------:|:--------------------------------------------------------:|:----------------------------------------------------:|
| <img src="screenshots/login_screen.jpeg" width="250"/> | <img src="screenshots/register_screen.jpeg" width="250"/> | <img src="screenshots/home_screen.jpeg" width="250"/> |

|                     Search Screen                      |                     Detail Screen                      |                     Profile Screen                      |
|:------------------------------------------------------:|:------------------------------------------------------:|:-------------------------------------------------------:|
| <img src="screenshots/search_screen.jpeg" width="250"/> | <img src="screenshots/detail_screen.jpeg" width="250"/> | <img src="screenshots/profile_screen.jpeg" width="250"/> |

## Architecture

This project is built using **Clean Architecture** combined with a **Modularized Structure** (Vertical Slicing by feature). This approach ensures separation of concerns, scalability, and testability.

### Presentation Layer (MVI & Jetpack Compose)
- **MVI (Model-View-Intent):** The presentation layer strictly follows the MVI pattern for predictable state management. User actions (Intents) are processed by the ViewModel, which then emits a single, immutable UI State through Unidirectional Data Flow (UDF).
- **Stateful & Stateless Separation:** UI components are meticulously split into **Stateful** containers (handling ViewModel interactions, routing, and state hoisting) and **Stateless** components (pure UI rendering functions). This ensures maximum reusability, decoupled logic, and seamless Compose previews.

### Modularization Structure
The project is divided into `core` and `feature` modules:
- `:app` - The main application module bringing everything together.
- `:core:common` - Shared utilities, extensions, and base classes used across the app.
- `:core:database` - Local Room Database and DAO interfaces for caching and offline support.
- `:core:network` - Retrofit setup, API interfaces, interceptors, and network response handling.
- `:feature:auth` - Login/Registration screens and authentication state management.
- `:feature:pokemon` - Pokémon list (with Paging 3 + RemoteMediator for offline-caching) and Pokémon detail screens.
- `:feature:profile` - User profile display and logout functionality.

## Tech Stack & Libraries

- **Language:** [Kotlin](https://kotlinlang.org/) (Version 2.0.21)
- **UI & Architecture:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3) utilizing **MVI Architecture** and strict separation of **Stateful/Stateless** components.
- **Asynchrony & Reactive:** [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & [Flow](https://kotlinlang.org/docs/flow.html) - For background threads and asynchronous data streams.
- **Dependency Injection:** [Dagger Hilt](https://dagger.dev/hilt/) - For decoupled and testable code.
- **Networking:** - [Retrofit2](https://square.github.io/retrofit/) & [OkHttp3](https://square.github.io/okhttp/) - Type-safe HTTP client.
  - [Chucker](https://github.com/ChuckerTeam/chucker) - On-device HTTP inspector for easy debugging.
  - [Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization) & Gson - JSON parsing.
- **Local Database & Offline Support:** - [Room Database](https://developer.android.com/training/data-storage/room) - SQLite object mapping library.
  - [Paging 3](https://developer.android.com/topic/libraries/architecture/paging/v3-overview) with **RemoteMediator** - For infinite scrolling and seamless local/remote data synchronization.
- **Image Loading:** [Coil](https://coil-kt.github.io/coil/) - Kotlin-first image loading for Compose.
- **Navigation:** [Jetpack Navigation Compose](https://developer.android.com/jetpack/compose/navigation)
- **Build System:** Kotlin DSL (`build.gradle.kts`) with Version Catalogs (`libs.versions.toml`).

## Key Features & Architectural Decisions

1. **Simulated Local Authentication:** User login, registration, and session management are currently simulated using a local Room Database (`UserDao` & `SessionDao`). Passwords are hashed locally to demonstrate security best practices. *(Note: This serves as a mock backend implementation before integrating with a real REST API).*
2. **Pokémon List & Search:** Displays a list of Pokémon. Uses Paging 3 combined with Room (`RemoteMediator`) to fetch data from the network and cache it locally, ensuring the app works flawlessly even offline.
3. **Pokémon Detail:** Shows detailed information about a selected Pokémon.
4. **User Profile:** Displays the logged-in user's data and provides a logout mechanism to clear the session.

## ️ How to Run the App

1. Clone or download the repository.
2. Open the project in **Android Studio** (Ladybug or newer recommended).
3. Wait for the Gradle sync to finish downloading the necessary dependencies.
4. Select the `app` run configuration and click **Run** (or press `Shift + F10`).
5. (Optional) To inspect network calls while testing, launch the app on your device and check the Chucker notification.