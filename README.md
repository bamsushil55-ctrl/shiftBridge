# ShiftBridge – Student Shift & Skill Exchange

**ShiftBridge** is a native Android application engineered for college students working part-time jobs (restaurants, cafés, retail, campus employment). It enables students to manage work schedules, log workplace skills, schedule college classes, detect work-class time conflicts automatically, and draft shift swap requests locally.

---

## 🌟 Key Features

1. **Dashboard & Weekly Working Hours Summary**
   - Live summary of **Planned Working Hours** and **Completed Working Hours**.
   - Chronological list of upcoming work shift cards with workplace, date, time, duration, and status indicators.
   - Quick navigation to Class Schedule management.

2. **Work Shift Management & Real-Time Conflict Detection**
   - Add, edit, and delete work shifts with DatePicker and TimePicker dialogs.
   - Automatic duration calculation in hours and minutes.
   - **Work-Class Conflict Detection Engine**: Real-time evaluation of work shift dates and time ranges against saved college class schedules.
   - Displays clear warning card when an overlap occurs, allowing the student to adjust time or explicitly confirm saving.

3. **College Class Schedule Management**
   - Record class names, dates, start times, and end times.
   - Acts as the baseline schedule for automated conflict detection.

4. **Skill Log & Workplace Competencies**
   - Record skills learned during part-time work (e.g. Food Preparation, Customer Service, Teamwork, POS Cashiering).
   - Track dates learned, notes/reflections, and attach related work shifts.

5. **Shift Swap Requests**
   - Draft and manage shift replacement/swap requests.
   - Select existing work shifts, specify preferred replacement dates, and add request notes.
   - Status tracking with manual updates: `DRAFT`, `SENT`, `APPROVED`, `REJECTED`.
   - Chip filter for filtering swap requests by status.

---

## 🛠️ Architecture & Technical Stack

- **Language**: Kotlin 2.2+
- **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern
- **UI Framework**: Native XML Layouts with Material Design 3 Components & ViewBinding
- **Database**: Room Persistence Library (SQLite `shiftbridge_database`)
- **Asynchronous Operations**: Kotlin Coroutines & ViewModelScope
- **Reactive Data Binding**: LiveData
- **Lists**: RecyclerView with ListAdapter & DiffUtil
- **Navigation**: Bottom Navigation View + Fragment Transitions

---

## 📁 Project Structure

```
com.example.shiftbridge
├── data
│   ├── local
│   │   ├── dao
│   │   │   ├── ClassPeriodDao.kt
│   │   │   ├── ShiftDao.kt
│   │   │   ├── SkillLogDao.kt
│   │   │   └── SwapRequestDao.kt
│   │   ├── entity
│   │   │   ├── ClassPeriodEntity.kt
│   │   │   ├── ShiftEntity.kt
│   │   │   ├── SkillLogEntity.kt
│   │   │   └── SwapRequestEntity.kt
│   │   └── ShiftBridgeDatabase.kt
│   └── repository
│       └── ShiftBridgeRepository.kt
├── ui
│   ├── activity
│   │   ├── AddEditShiftActivity.kt
│   │   └── ClassScheduleActivity.kt
│   ├── adapter
│   │   ├── ClassPeriodAdapter.kt
│   │   ├── ShiftAdapter.kt
│   │   ├── SkillAdapter.kt
│   │   └── SwapRequestAdapter.kt
│   ├── fragment
│   │   ├── HomeFragment.kt
│   │   ├── SkillsFragment.kt
│   │   └── SwapRequestsFragment.kt
│   └── viewmodel
│       └── MainViewModel.kt
├── util
│   └── DateTimeUtils.kt
└── MainActivity.kt
```

---

## 🚀 Getting Started

1. Open **Android Studio** (Koala / Ladybug / Jellyfish or newer).
2. Choose **Open Project** and select the `ShiftBridge` folder.
3. Allow Gradle to sync dependencies.
4. Run the project on an Android Emulator or physical device (Min SDK API 24 / Android 7.0+).

---

## 🧪 Testing

Run unit tests via Android Studio or command line:
```bash
./gradlew test
```
Includes tests for time parsing, shift duration calculation, weekly hours aggregation, and conflict detection logic.
