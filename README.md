# Android Exam Project

This is a sample Android project that demonstrates a scalable architecture for building Android applications with modern best practices.

## Project Structure

The project follows MVVM (Model-View-ViewModel) architecture with clean separation of concerns:

- **API Layer**: Retrofit for network requests
- **Data Layer**: Repository pattern, Room for local database
- **UI Layer**: ViewModel, LiveData, and Fragments

## Features

### Phase 1
- Fetch and display a list of items from a remote API
- Display images and text information
- UI implementation with RecyclerView

### Phase 2
- Navigation between list and detail screens
- Fetch detailed information for each item
- Loading and error states
- Favorite button to toggle item status

### Phase 3
- Offline support with Room database
- Handling multiple data sources (network and local)

## Libraries Used

- Retrofit: For network requests
- Room: For local database storage
- Glide: For image loading
- Coroutines: For asynchronous operations
- Navigation Component: For screen navigation
- ViewModel & LiveData: For state management

## Project Setup

1. Clone the repository
2. Open the project in Android Studio
3. Build and run on an emulator or physical device

## Architecture

The application uses a repository pattern that mediates between different data sources:

1. Remote data source (Retrofit API calls)
2. Local data source (Room Database)

This approach ensures:
- Single source of truth
- Offline capability
- Clean separation of concerns
- Testability
