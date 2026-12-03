# 🚀 TeamSync

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?&style=for-the-badge&logo=kotlin&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Room](https://img.shields.io/badge/Room-Database-blue?style=for-the-badge)
![Hilt](https://img.shields.io/badge/Dagger_Hilt-Dependency_Injection-green?style=for-the-badge)

**TeamSync** is a highly scalable, real-time collaborative task management and Kanban board application built natively for Android. Designed to streamline team workflows, it empowers users to manage workspaces, track project progress, and organize tasks with fluid, real-time synchronization.

This project was built to demonstrate modern Android development best practices, scalable architecture, and seamless cloud integration.

---

## ✨ Key Features

* **Real-time Kanban Board:** Fluid task management with `TODO`, `IN_PROGRESS`, `REVIEW`, and `DONE` states.
* **Workspace & Project Management:** Create, join, and manage distinct workspaces and projects for different teams.
* **Secure Authentication:** Robust user authentication flow (Login/Register) powered by Firebase.
* **Offline-First Architecture:** Ensures users can access their tasks and projects even without an active internet connection using Room database caching.
* **Cloud Synchronization:** Real-time data sync across all devices via Firebase Firestore.
* **Modern UI/UX:** Clean, intuitive, and responsive XML-based UI using Material Design components.

---

## 🛠️ Tech Stack & Architecture

TeamSync is built on the foundation of **Clean Architecture** and the **MVVM (Model-View-ViewModel)** design pattern, ensuring separation of concerns, testability, and maintainability.

### Core Technologies

* **Language:** [Kotlin](https://kotlinlang.org/) (100%)
* **Architecture:** MVVM + Clean Architecture principles (Domain, Data, and Presentation layers)
* **Asynchrony:** [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & [Flow](https://kotlin.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.flow/-flow/) for asynchronous programming and reactive data streams.
* **Dependency Injection:** [Dagger Hilt](https://dagger.dev/hilt/) for robust, compile-time dependency management.
* **Navigation:** [Jetpack Navigation Component](https://developer.android.com/guide/navigation) for single-activity architecture and type-safe argument passing.

### Data Layer

* **Remote:** [Firebase Firestore](https://firebase.google.com/docs/firestore) for NoSQL, real-time cloud database synchronization.
* **Local:** [Room Database](https://developer.android.com/training/data-storage/room) for structured local caching and offline support.
* **Networking:** [Retrofit](https://square.github.io/retrofit/) & [OkHttp](https://square.github.io/okhttp/) (with Logging Interceptor) for potential REST API integrations.

### Additional Integrations

* **Authentication:** Firebase Auth
* **Image Loading:** [Glide](https://github.com/bumptech/glide) for efficient image fetching and caching.
* **Media Storage:** Firebase Cloud Storage
* **Push Notifications:** Firebase Cloud Messaging (FCM) ready.

---

## 📂 Project Structure (Clean Architecture)

The codebase is strictly modularized by feature within a Clean Architecture paradigm:

* **`presentation/`**: Contains the UI logic. ViewModels, Fragments (TaskBoard, WorkspaceList, etc.), and Adapters.
* **`domain/`**: The core business logic. Contains Entities (`Task`, `Project`) and Use Cases. Completely independent of Android frameworks.
* **`data/`**: Handles data retrieval and storage. Contains Repositories (`TaskRepositoryImpl`), Remote Data Sources (Firestore), and Local Data Sources (Room).
* **`di/`**: Hilt modules defining dependency graphs for Repositories, Use Cases, and Firebase instances.

---

## 🚀 Getting Started

To run this project locally:

1. **Clone the repository:**
   ```bash
   git clone https://github.com/markeskanderebied/TeamSync.git
   ```
2. **Open the project in Android Studio.**
3. **Connect to Firebase:**
   * Create a new project in the [Firebase Console](https://console.firebase.google.com/).
   * Add an Android app with the package name `com.markeskander.teamsync`.
   * Download the `google-services.json` file and place it in the `app/` directory.
   * Enable **Email/Password Authentication** and **Firestore Database** in the Firebase console.
4. **Build and Run:** Sync the Gradle files and deploy to an emulator or physical device.

---

## 👨‍💻 About the Developer

I built TeamSync to showcase my proficiency in modern Android development, specifically focusing on building scalable architectures, handling complex asynchronous data flows, and integrating real-time cloud services. 

If you are looking for an Android Developer who understands Clean Architecture, Dependency Injection, and Kotlin Coroutines, let's connect!

[LinkedIn](https://www.linkedin.com/in/mark-eskander-ejust/) | [GitHub](https://github.com/markeskanderebied) | [Email](mailto:markeskandr03@gmail.com)
