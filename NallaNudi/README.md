# NallaNudi – Kannada Technical Learning App

## 📌 Project Overview

NallaNudi is an Android-based educational application designed to help students understand technical and academic terms in Kannada. The app provides Kannada meanings, pronunciation support, simple explanations, category-based learning, and flashcard revision for better learning.

This project is specially designed to support Kannada-medium students transitioning into technical education.

---

## 🚀 Features

* 🔍 Search technical English terms
* 📖 Kannada meanings and explanations
* 🔊 Pronunciation using Text-to-Speech
* 📚 Subject-wise categories
* ⭐ My List (Favorites)
* 🃏 Flashcard revision system
* 💾 Offline Room Database support
* 🤖 Gemini AI-assisted explanations
* 🎨 Modern Material UI

---

## 🛠️ Technologies Used

* Kotlin
* Android Studio
* Room Database
* RecyclerView
* MVVM Architecture
* Material Design Components
* Gemini API
* Text-To-Speech (TTS)

---

## 📂 Project Structure

```text
NallaNudi/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/nallanudi/
│   │   │   ├── data/
│   │   │   ├── network/
│   │   │   ├── MainActivity.kt
│   │   │   ├── MainViewModel.kt
│   │   │   └── WordAdapter.kt
│   │   ├── res/
│   │   └── AndroidManifest.xml
├── gradle/
├── build.gradle.kts
└── settings.gradle.kts
```

---

## ▶️ How to Run the Project

1. Clone the repository
2. Open the project in Android Studio
3. Sync Gradle files
4. Add your Gemini API key in:

```kotlin
ApiKey.kt
```

5. Run the app using:

* Android Emulator
  OR
* Physical Android device

---

## 📱 Main Functionalities

### 🔍 Search System

Users can search technical English terms and get:

* Kannada meaning
* Pronunciation
* Simple explanation

### 📚 Subject Categories

Terms are organized into:

* Science
* Mathematics
* Computer Science
* Commerce
* Biology
* History

### ⭐ My List

Users can save favorite words for revision and quick access.

### 🃏 Flashcard Revision

The app provides flashcard-style revision for saved words.

### 🔊 Pronunciation

Text-to-Speech functionality helps students learn proper pronunciation.

---

## 💾 Database

The app uses Room Database for:

* Offline access
* Faster search
* Favorites/My List storage

---

## 🤖 AI Integration

Gemini API is used for generating Kannada explanations for technical words when needed.

> Note:
> Users must add their own Gemini API key before running the application.

---

## 📸 Screenshots

## 📸 Screenshots

### Home Screen
![Home Screen](screenshots/01_home_screen.png)

### Search Result
![Search Result](screenshots/02_search_result.png)

### My List
![My List](screenshots/03_my_list.png)

### Flashcard Revision
![Flashcard Revision](screenshots/04_flashcard_revision.png)

---

## 🔮 Future Improvements

* Voice Search
* Dark Mode
* More Subject Categories
* Quiz System
* Cloud Sync
* Multi-language Support

---

## 👨‍💻 Developer

**Suchanksh B C**

Android App Development using GenAI – NallaNudi Project

---

## 📄 License

This project is created for educational and internship evaluation purposes.
