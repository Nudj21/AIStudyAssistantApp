# 🧠 AI Study Assistant (Android App)

Welcome to the **AI Study Assistant**! This is a modern, AI-powered Android application built with Kotlin and Jetpack Compose designed to supercharge your learning experience.

## ✨ Features

- **Smart Dashboard**: A clean, Material Design 3 home screen that provides daily greetings and a summary of your study statistics.
- **AI-Powered Quizzes**: Generate customized, dynamic multiple-choice quizzes on any subject using AI.
- **Interactive AI Chat**: Ask questions and get structured, student-friendly explanations, key points, and practice tasks.
- **Study Notes**: Keep track of your learning and organize your study materials efficiently.
- **Modern UI**: Built completely with Jetpack Compose featuring smooth animations, vibrant color schemes, and intuitive navigation.

## 🛠️ Tech Stack

- **Language**: Kotlin
- **UI Toolkit**: Jetpack Compose (Material 3)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Local Storage**: Room Database
- **Networking**: Retrofit & OkHttp
- **Backend Communication**: Connects to a custom Node.js Express server to interface with AI models (OpenRouter).

## 🚀 Getting Started

### Prerequisites
- [Android Studio](https://developer.android.com/studio)
- A running instance of the [AI Study Assistant Backend](https://github.com/Nudj21/AIStudyAssistantBackend) (to handle AI requests).

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/Nudj21/AIStudyAssistantApp.git
   ```
2. Open the project in Android Studio.
3. Make sure your local backend server is running. You may need to update the base URL in `RetrofitInstance.kt` if you are running on a physical device or different local network.
4. Build and run the app on an emulator or physical device.

## 🤝 Contributing

Feel free to fork the repository and submit pull requests if you have suggestions for improvements!

## 📄 License

This project is open-source and available to use for educational purposes.
