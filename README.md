# FocusFlow 🌿

A simple Android productivity app to manage daily tasks, track progress, and stay focused during study sessions.

I built FocusFlow as a hands-on project while learning Android development. The idea was to create something practical while exploring how different parts of an Android application work together.

## 📱 Features

- **Task Management** – Add, edit, delete, and mark tasks as completed.
- **Weekly Calendar** – Navigate between days and view tasks for a particular date.
- **Daily Progress** – View your task completion progress through a visual indicator.
- **Pomodoro Timer** – Manage focus sessions, short breaks, and long breaks.
- **Local Storage** – Tasks are saved locally, so they remain available when you reopen the app.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Main programming language |
| XML | UI layouts |
| Room Database | Local data storage |
| RecyclerView | Displaying task lists |
| MVVM | Application architecture |
| Coroutines & Flow | Asynchronous operations and data updates |

## 🏗️ Project Structure

The project follows a simple MVVM-based structure:

```text
com.example.focusflow
│
├── data/
│   ├── Task.kt
│   ├── TaskDao.kt
│   ├── TaskDatabase.kt
│   └── TaskRepository.kt
│
├── ui/
│   ├── TaskAdapter.kt
│   └── ConsistencyView.kt
│
├── viewmodel/
│   ├── TaskViewModel.kt
│   └── TaskViewModelFactory.kt
│
├── MainActivity.kt
└── PomodoroActivity.kt
```

## 🎨 Design

FocusFlow uses a minimal visual style with cream, beige, and sage-green tones. I wanted the interface to feel calm and comfortable to use, especially during study sessions.

## 🚀 Getting Started

1. Clone this repository:

```bash
git clone https://github.com/AkshayDev-X/FocusFlow.git
```

2. Open the project in Android Studio.
3. Allow Gradle to sync.
4. Build and run the application on an Android device or emulator.

## 📦 Download

You can find the latest release and APK here:

[FocusFlow Releases](https://github.com/AkshayDev-X/FocusFlow/releases)

## 📚 What I Learned

Working on FocusFlow helped me get hands-on experience with:

- Structuring an Android application using MVVM.
- Working with Room for local database operations.
- Connecting RecyclerView with an Adapter and ViewHolder.
- Understanding Coroutines and Flow for asynchronous data handling.
- Managing UI interactions and activity navigation.
- Debugging issues and connecting different components of an Android app.

## 👨‍💻 Developer

**Muthyala Akshay**

IIIT Lucknow | Computer Science and Artificial Intelligence

[GitHub Profile](https://github.com/AkshayDev-X)

---

*FocusFlow — one task at a time.*
