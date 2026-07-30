# ⏰ Date_and_Time_Alarm

A modern, high-performance, and feature-rich desktop application built using Java and JavaFX. This project is engineered to provide precise time tracking, robust multi-threaded synchronization, and customized audio voice notifications. It serves as a core baseline for mastering lifecycle environments, desktop automation, and clean code practices necessary for open-source contributions and GSoC 2027.

---

## 🚀 Detailed Features Explanation

### 🌌 1. Ultra-Modern Dark Theme UI Dashboard
* **Aesthetic User Experience:** Designed entirely with a fluid dark mode interface to avoid eye strain during long development hours.
* **Layout Optimization:** Leverages custom coordination between JavaFX layout containers (`VBox`, `HBox`, and `GridPane`) to ensure complete cross-platform component scalability.
* **Component Styling:** Enhanced typography and isolated action buttons with custom focus tracking to prevent visual layout breakage.

### 🎙️ 2. Custom `.WAV` Voice Notifications Core
* **Personalized Alerts:** Allows users to choose, load, and test any external custom recorded voice notification files directly into the active lifecycle.
* **Lag-Free Thread Execution:** Utilizes the robust Java Sound API (`javax.sound.sampled`). The background audio runtime is completely decoupled from the main UI application thread to prevent thread-blocking errors during active ring states.

### 📋 3. Dynamic Active Alarms Management & Queue
* **Real-time Tracker:** Features an isolated visual panel on the right side that lists every currently scheduled alarm event in individual card layouts.
* **Asynchronous Polling:** Background task scheduling mechanics constantly evaluate active machine timestamps against user parameters without dropping application frame rates.

### 🛠️ 4. Automating Runtime Environment (`run_fx.ps1`)
* **SDK Path Bypass Configuration:** Integrated shell wrapper script (`run_fx.ps1`) automatically binds dynamic modular components of the JavaFX SDK.
* **Single Command Compilation:** Developers do not need complex global platform environmental setups; executing `.\run_fx.ps1` instantly triggers full-stack compilation and runtime setup on standard Windows machines.

---

## 🛠️ Built With (Tech Stack)

* **Programming Language:** Java (JDK 17/21 LTS) - Utilizing multi-threading, concurrency locks, and advanced IO streaming.
* **GUI Engine:** JavaFX Framework (SDK 21.0.2 Modules) - Core window management, scene graph components, and responsive graphic layout bindings.
* **Build Architecture:** Apache Maven - Project Object Model (`pom.xml`) handling full dependency trees, plugins, and clean lifecycles automatically.
* **Version Control System:** Git & GitHub Distributed System.

---

## 📦 Detailed Architecture Setup

```text
Alarm_clock/
  ├── .idea/                 # IDE configurations
  ├── javafx-sdk/            # Localized platform runtimes
  ├── maven/                 # Apache build dependencies
  ├── src/                   # Main development source tree
  │    └── main/java/com/    # Isolated modular source classes
  ├── pom.xml                # Unified lifecycle driver configuration
  └── run_fx.ps1             # Local environment orchestration pipeline
```

---

## 💻 Step-by-Step Installation & Run Guide

### Prerequisites
* Ensure you have Java Development Kit (JDK 17 or higher) installed.
* Ensure PowerShell script execution policies allow running local automation tools.

### Execution Instructions 
1. Open your terminal inside the project directory root.
2. Execute the setup bypass automation script:
   ```powershell
   .\run_fx.ps1
   ```
3. Set your target trigger time in military layout (`HH:mm`), link your custom voice sound, and initialize your active monitor queue.

---

## 📷 Screenshots & Preview

### Application Interface Dashboard
<img width="877" height="603" alt="Screenshot 2026-07-31 000143" src="https://github.com/user-attachments/assets/840c3532-dd10-41c6-ba02-8791781686d2" />

### 🔔 2. Active Alarm Ringing State Preview
<img width="505" height="397" alt="Screenshot 2026-07-30 235925" src="https://github.com/user-attachments/assets/d7873fdc-f82a-4665-af14-2f1d523f481d" />


---

## 🔮 Future Enhancement Scope
* **Snooze Engine Logic Implementation:** Adding dynamic alert delay mechanisms via Java concurrency schedulers.
* **Persistent Database Logging:** Migrating internal tracking registers to embedded relational systems like SQLite.
* **System Tray Background Minimization:** Overhauling app lifecycle states to sit inside native OS task displays.

---

<p align="center">
  ⭐ If you find this project valuable for your learning, please consider leaving a <b>Star</b>! ⭐
</p>
