# BookShelf

CMP 431 – Mobile Programming for Android  
Project 2  
Developer: Jimmy Casiano

## Project Overview

BookShelf is an Android application that allows users to discover books through the Open Library API and maintain a personal reading library using an offline-first local database.

## Features

- Search for books by title or author.
- Display book covers, titles, and authors.
- Add books to a personal library.
- Mark books as Reading or Completed.
- Delete saved books.
- View saved and completed book statistics.
- Reactive database updates without manual refresh.
- Local book persistence using Room.
- Image caching using Coil.
- Network error handling with retry functionality.
- Material 3 interface with a custom dark navy and gold theme.

## Technologies

- Kotlin
- Jetpack Compose
- Material 3
- Retrofit 2
- Kotlinx Serialization
- Open Library API
- Room Database
- Coil
- Kotlin Coroutines
- Flow and StateFlow
- Navigation Compose
- JUnit 4

## Architecture

The application follows the MVVM and Repository architecture.

- **UI:** Jetpack Compose screens.
- **ViewModels:** UI state management and asynchronous operations.
- **Repository:** Mediates communication between networking and local persistence.
- **Remote Data Source:** Retrofit and Open Library API.
- **Local Data Source:** Room database and DAO.

Dependencies are provided through a custom Application class and ViewModel factory without Dagger-Hilt.

## Unit Testing

The application includes eight dedicated ViewModel unit tests using a Fake Repository, StandardTestDispatcher, runTest, and a Main dispatcher rule.

| Test | Result |
|---|---|
| Initial Idle state | Passed |
| Blank query handling | Passed |
| Loading to Success transition | Passed |
| Network error handling | Passed |
| Retry recovery | Passed |
| Saving books | Passed |
| Reading status updates | Passed |
| Deleting books | Passed |

Total test results, including the default Android unit test:

- Tests: 9
- Passed: 9
- Failed: 0
- Skipped: 0
- Success rate: 100%

## Build Instructions

1. Clone the repository.
2. Open the project in Android Studio.
3. Synchronize Gradle dependencies.
4. Select an Android emulator or physical device.
5. Build and run the application.

Minimum Android SDK: API 26.

## API

Book data and cover images are provided by Open Library.

https://openlibrary.org/