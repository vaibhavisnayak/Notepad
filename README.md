# 📝 Notebuddy — Secure Notepad & Diary App

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Language](https://img.shields.io/badge/Language-Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)](https://www.oracle.com/java/)
[![Build System](https://img.shields.io/badge/Build%20System-Gradle%20Kotlin%20DSL-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org/)
[![Database](https://img.shields.io/badge/Database-SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://www.sqlite.org/)

**Notebuddy** is a native Android application written in Java designed to serve as a private, secure, and customizable productivity hub. It brings together note-taking, daily journaling, to-do checklists, customizable system themes, and a secure trash bin system, all protected by a robust PIN and security-question-based authentication layer.

---

## 🌟 Key Features

### 1. 🔒 Robust Security & PIN Authentication
- **Onboarding Setup**: On first launch, users set up a 4-digit security PIN alongside a custom security question (e.g., first pet, birthplace, favorite book, car model) and answer.
- **PIN-Protected Launch**: Restricts app access behind a lock screen (`EnterPinActivity`) on subsequent runs.
- **Security PIN Recovery**: If users forget their PIN, they can reset it through the `ForgotPinActivity` by correctly answering their chosen security question.

### 2. 📝 Notes & Sort Module (`SortActivity`)
- Create, view, update, and manage text notes with distinct titles and contents.
- Filter, sort, and search notes dynamically.
- Soft-delete function that moves unwanted notes to the Trash Bin instead of deleting them permanently.

### 3. 📓 Private Diary / Journal (`DairyListActivity`)
- Write personal, date-stamped diary entries.
- Browse historical entries in a list format, edit existing memories, or delete them (moves to Trash Bin).

### 4. ✔️ Dynamic To-Do Checklists (`TodoListActivity`)
- Manage a flexible checklist for daily tasks.
- Check and uncheck tasks dynamically with real-time status updates in the UI.
- Send finished/unwanted tasks to the Trash Bin.

### 5. ♻️ Safe-Guard Trash Bin (`TrashBinActivity`)
- A centralized safety net directory storing all deleted notes, diary entries, and to-do tasks.
- **Restore Capability**: Move items back to their respective active tables in one click.
- **Permanent Purge**: Clean up the database by permanently destroying individual files.

### 6. 🎨 Dynamic Styling & Theming (`customizationActivity`)
- **Theme Modes**: Choose between **Light Mode**, **Dark Mode**, and **System Default**.
- **Color Presets**: Accent custom buttons with brand palettes (Light Red, Aqua Blue, Cement Blue, and Royal Blue).
- **Text Font Sizing**: Instantly scale UI text size to **Small**, **Medium**, or **Large** via a custom recursive layout styling applicator (`ThemeHelper`).

---

## 🏗️ Technical Architecture

Notebuddy is built on native Android components, leveraging SQLite for local relational storage and Gradle for dependency management.

### 🛠️ Tech Stack
- **OS Platform**: Android (Minimum SDK: `24` (Nougat), Target/Compile SDK: `36` (Android 15+ Preview))
- **Core Language**: Java (Java 8 Compatibility)
- **Database Engine**: Local SQLite (`SQLiteOpenHelper`)
- **UI Architecture**: View Binding (enabled via `buildFeatures.viewBinding = true`)
- **Layouts**: Android XML Layouts, Material Design Components, ConstraintLayout

---

## 💾 Database Schema

The SQLite database is managed inside [`DBHelper.java`](file:///c:/Users/Vaibhavi%20S%20Nayak/Desktop/asure_function/Notepad/app/src/main/java/com/example/notepad/DBHelper.java) (`secure_notepad.db`) and features the following relational design:

```mermaid
erDiagram
    USERS ||--o{ NOTES : owns
    USERS ||--o{ DIARY : owns
    USERS ||--o{ TODOS : owns
    USERS ||--o| SETTINGS : configures
    USERS {
        text user_id PK
        text pin
        text security_question
        text security_answer
    }
    NOTES {
        integer id PK
        text user_id FK
        text title
        text content
    }
    DIARY {
        integer id PK
        text user_id FK
        text title
        text content
        text date
    }
    TODOS {
        integer id PK
        text user_id FK
        text title
        integer done
    }
    SETTINGS {
        text user_id PK, FK
        text theme_mode
        text theme_color
        text font_size
    }
    TRASH_NOTES {
        integer id PK
        text user_id FK
        integer orig_id
        text title
        text content
        text deleted_at
    }
    TRASH_DIARY {
        integer id PK
        text user_id FK
        integer orig_id
        text title
        text content
        text date
        text deleted_at
    }
    TRASH_TODOS {
        integer id PK
        text user_id FK
        integer orig_id
        text title
        text deleted_at
    }
```

### Table Definitions

| Table Name | Column | Data Type | Key / Constraint | Description |
| :--- | :--- | :--- | :--- | :--- |
| **`users`** | `user_id` | TEXT | Primary Key | Identifies the app user profile. |
| | `pin` | TEXT | | Hash/digits of 4-digit entry code. |
| | `security_question` | TEXT | | Security recovery question chosen by user. |
| | `security_answer` | TEXT | | The recovery question answer. |
| **`notes`** | `id` | INTEGER | Primary Key (Autoincrement) | Unique identifier for a Note. |
| | `user_id` | TEXT | | Owner mapping reference. |
| | `title` | TEXT | | Title of the note. |
| | `content` | TEXT | | Content body of the note. |
| **`diary`** | `id` | INTEGER | Primary Key (Autoincrement) | Unique identifier for a Diary entry. |
| | `user_id` | TEXT | | Owner mapping reference. |
| | `title` | TEXT | | Title of the diary entry. |
| | `content` | TEXT | | Body text. |
| | `date` | TEXT | | Date stamp of the entry. |
| **`todos`** | `id` | INTEGER | Primary Key (Autoincrement) | Unique identifier for a checklist item. |
| | `user_id` | TEXT | | Owner mapping reference. |
| | `title` | TEXT | | Title of the todo task. |
| | `done` | INTEGER | Default 0 | 0 = Pending, 1 = Completed. |
| **`settings`** | `user_id` | TEXT | Primary Key | Maps configurations to user profiles. |
| | `theme_mode` | TEXT | | Light, Dark, System. |
| | `theme_color` | TEXT | | purple, blue, green, red. |
| | `font_size` | TEXT | | small, medium, large. |
| **`trash_notes`** | `id` | INTEGER | Primary Key (Autoincrement) | Trashed Notes. Contains original contents and deletion timestamp. |
| **`trash_diary`** | `id` | INTEGER | Primary Key (Autoincrement) | Trashed Diary entries. |
| **`trash_todos`** | `id` | INTEGER | Primary Key (Autoincrement) | Trashed To-Do checklist tasks. |

---

## 📂 Project Directory Structure

```text
Notepad/
├── app/
│   ├── build.gradle.kts          # App-level build configurations & dependencies
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml   # Application Manifest (Activities definition & Launcher)
│   │   │   ├── java/com/example/notepad/
│   │   │   │   ├── AddNoteActivity.java       # Activity to create/save active notes
│   │   │   │   ├── AddTodoActivity.java       # Activity to append task elements
│   │   │   │   ├── customizationActivity.java # Activity managing user layout configurations
│   │   │   │   ├── DairyActivity.java         # Journal viewer and reader
│   │   │   │   ├── DairyEditActivity.java     # Editor for journal inputs
│   │   │   │   ├── DairyListActivity.java     # Grid/List selector of journal history
│   │   │   │   ├── DBHelper.java              # Database helper class managing secure_notepad.db
│   │   │   │   ├── DiaryAdapter.java          # Recycler Adapter for journal lists
│   │   │   │   ├── DiaryEntry.java            # POJO mapping diary entity fields
│   │   │   │   ├── EditTodoActivity.java      # To-do modifier
│   │   │   │   ├── EnterPinActivity.java      # Gatekeeper PIN check activity
│   │   │   │   ├── ForgotPinActivity.java     # PIN recovery entrance handler
│   │   │   │   ├── IntroActivity.java         # Introductory onboarding slide wizard
│   │   │   │   ├── NotepadActivity.java       # Hub dashboard (Home Screen Router)
│   │   │   │   ├── SecurityQuestionActivity.java   # First-launch question generator
│   │   │   │   ├── SecurityQuestionAnswerActivity.java  # Safety question validation
│   │   │   │   ├── SetPinActivity.java        # Dedicated PIN setting console
│   │   │   │   ├── SetSecurityPinActivity.java# Companion PIN set component inside onboarding
│   │   │   │   ├── SettingsManager.java       # Preferences & theme loader coordinator
│   │   │   │   ├── SortActivity.java          # Sorting controller & notes dashboard
│   │   │   │   ├── SplashActivity.java        # Launch router checking state & themes
│   │   │   │   ├── ThemeHelper.java           # Dynamic colors/fonts recursive applier
│   │   │   │   ├── TodoAdapter.java           # Recycler Adapter for checklist tasks
│   │   │   │   ├── TodoItem.java              # POJO mapping to-do tasks
│   │   │   │   ├── TodoListActivity.java      # Main checklist panel
│   │   │   │   ├── TodoRepository.java        # Data repository mapping checklists
│   │   │   │   ├── TrashAdapter.java          # Recycler Adapter listing trashed records
│   │   │   │   ├── TrashBinActivity.java      # Consolidated Trash Bin panel
│   │   │   │   ├── TrashItem.java             # POJO mapping soft-deleted database entities
│   │   │   │   └── TrashType.java             # Enumerator identifying item source types
│   │   │   └── res/
│   │   │       ├── layout/                # XML layout view layouts for activities & dialogs
│   │   │       ├── values/                # Strings resources, styles, and dimensions catalogs
│   │   │       └── drawable/              # Vector resources (PIN dots, icons, onboarding vector assets)
├── gradle/                       # Gradle wrapper settings and helper resources
├── settings.gradle.kts           # Workspace plugin dependencies catalog & module list
└── build.gradle.kts              # Top-level workspace build system file
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** (Koala | Ladybug | Jellyfish or newer recommended).
- **JDK 17+** (Ensure Gradle configuration matches compiler JDK 17+ settings).
- An Android Device or Virtual Emulator running API Level 24 (Android 7.0 Nougat) or higher.

### Installation Instructions

1. **Clone the Repository**
   ```bash
   git clone https://github.com/vaibhavisnayak/Notepad.git
   cd Notepad
   ```

2. **Open in Android Studio**
   - Launch Android Studio.
   - Click `File -> Open` and select the directory containing your cloned repository.
   - Wait for the build process to finish syncing Gradle properties and dependencies.

3. **Compile & Run**
   - Select your target device/emulator from the device manager dropdown.
   - Click the green **Run** button (`Shift + F10`) or execute:
     ```bash
     ./gradlew assembleDebug
     ```
   - Installs the application package directly onto the connected testing environment.

---

## 🔒 Security Best Practices Implemented
- **Intent Stack Guard**: Clears historical activity flows during authorization resets (using flags `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`) to prevent back-button navigation bypasses.
- **SQLite Parameter Sanitization**: Query arguments are parameterized using `SQLiteDatabase` query options to defend against SQL Injection vectors.
- **Data Lifecycle Soft-delete**: Minimizes critical data loss by intercepting standard deletion commands and keeping records safely in dedicated staging arrays until manual purge instructions are triggered.

---

## 🤝 Contributing
Contributions are welcome! Please feel free to fork this project, file bugs, submit feature requests, or generate pull requests to improve Notebuddy.

1. Fork the Project.
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`).
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`).
4. Push to the Branch (`git push origin feature/AmazingFeature`).
5. Open a Pull Request.

---

## 📄 License
This project is licensed under the Apache 2.0 License - see the LICENSE details for details.
