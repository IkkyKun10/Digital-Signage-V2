<div align="center">

# 🚀 Digital Signage V2 (DSV2)

**Enterprise-Grade Android Digital Signage & Interactive Kiosk Player**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2025.08.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-SDK%2026--36-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Hilt](https://img.shields.io/badge/Dagger%20Hilt-2.57.1-orange?style=for-the-badge&logo=dagger&logoColor=white)](https://dagger.dev/hilt/)
[![Media3](https://img.shields.io/badge/Media3%20ExoPlayer-1.8.0-FF0000?style=for-the-badge&logo=youtube&logoColor=white)](https://developer.android.com/media/media3)
[![Ktor](https://img.shields.io/badge/Ktor-3.2.3-087CFA?style=for-the-badge&logo=ktor&logoColor=white)](https://ktor.io/)

*A modern, multi-module Android digital signage player built with Jetpack Compose, Clean Architecture, real-time WebSocket/Pusher synchronization, offline USB OTG deployment, and IoT hardware integration.*

[Features](#-key-features) • [Screenshots](#-screenshots--ui-showcase) • [Architecture](#-architecture--modules) • [Tech Stack](#-tech-stack) • [Getting Started](#-getting-started)

</div>

---

## 📖 Overview

**Digital Signage V2 (`com.sentuh.dsv2`)** is a high-reliability Android kiosk and digital signage application designed for commercial displays, corporate lobbies, retail screens, and interactive totems. It supports synchronized multi-zone multimedia playback, automated campaign scheduling, remote CMS management over WebSockets, offline template deployment via USB flash drives, and serial IoT device communication.

---

## ✨ Key Features

| Category | Capabilities |
| :--- | :--- |
| **🎬 Rich Media Playback** | Seamless `HorizontalPager` carousel supporting **Video / RTSP / DASH** (Media3 ExoPlayer), **Images & Animated GIFs** (Coil), **PDF** (Bouquet), **PowerPoint PPT/PPTX** (`:pptfrag` + Aspose.Slides), and **HTML5 / WebView** content. |
| **📡 Real-Time CMS Sync** | Live remote control and content updates via **WebSocket** (`Java-WebSocket`, Ktor) and **Pusher**, paired with RESTful synchronization (`Ktor Client`). |
| **🗓️ Campaign Scheduler** | Multiple concurrent campaign scheduling with automatic layout transitions, time-server synchronization, and persistent local state via **Room Database** (with auto-migration). |
| **💾 Offline USB Deployment** | Plug-and-play **USB OTG** support (`libaums`) to browse flash drives, copy `.sthx` template archives, unzip assets to internal storage, and map resources directly to Room DB. |
| **📰 Live Widgets & RSS** | Built-in **Clock**, **Date**, **Marquee / Running Text**, and **RSS Feed** downloader with local resource caching. |
| **📊 Analytics & Face Detection** | Background **WorkManager** workers for periodic media playback analytics and local content snapshots for face detection integration. |
| **🔌 IoT Hardware Bridge** | Dedicated `:feature_iot` module using `usb-serial-for-android` for serial communication with external sensors and kiosk peripherals. |
| **⚙️ Kiosk & OTA Management** | Configurable **CMS Auto-Start** with custom delay, **DSv1 Data Restore/Migration**, and in-app **OTA APK Updates** powered by `Ketch`. |

---

## 📱 Screenshots & UI Showcase

> *Illustrations generated directly from the project's Jetpack Compose UI components (`HomeScreen.kt`, `ContentScreen.kt`, `SettingScreen.kt`, `ChangeTemplateDialog.kt`, and `ListFlashDiskBottomSheet.kt`).*

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/images/home_screen.png" alt="Home Screen UI" width="100%" />
      <br />
      <b>Home Dashboard (<code>HomeScreen.kt</code>)</b>
      <br />
      <sub>Dark gradient kiosk dashboard with live clock, active template info, and quick-action grid.</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/images/content_player.png" alt="Content Player Screen UI" width="100%" />
      <br />
      <b>Multi-Zone Signage Player (<code>ContentScreen.kt</code>)</b>
      <br />
      <sub>Fullscreen carousel playback with Media3 video, RSS feed cards, clock/date widgets, and running text marquee.</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="docs/images/setting_screen.png" alt="Setting Screen UI" width="100%" />
      <br />
      <b>CMS & Device Settings (<code>SettingScreen.kt</code>)</b>
      <br />
      <sub>Material 3 configuration for Auto-Start, CMS Delay, Host/WebSocket URLs, Device Registration, IoT, and Restore.</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/images/template_switcher.png" alt="Template & USB Switcher UI" width="100%" />
      <br />
      <b>Server & USB Template Switcher</b>
      <br />
      <sub>Switch templates remotely from the CMS server or install <code>.sthx</code> packages directly from a USB flash drive.</sub>
    </td>
  </tr>
</table>

---

## 🏗️ Architecture & Modules

The project follows **Clean Architecture** with **MVVM** in the presentation layer and a **Multi-Module** Gradle setup:

```mermaid
flowchart TD
    subgraph Presentation["Presentation Layer (:app)"]
        UI["Jetpack Compose Screens<br/>(HomeScreen, ContentScreen, SettingScreen)"]
        VM["ViewModels<br/>(MainViewModel, AuthViewModel)"]
    end

    subgraph Domain["Domain Layer (:app)"]
        UC["Use Cases<br/>(Campaign, Auth, DSignage, MediaAnalytics)"]
        REPO_IF["Repository Interfaces & Domain Models"]
    end

    subgraph Data["Data Layer (:app)"]
        NET["Remote Sources<br/>(Ktor Client, WebSocket, Pusher)"]
        LOCAL["Local Persistence<br/>(Room DB, DataStore, Internal Storage)"]
        WORK["Background Workers<br/>(WorkManager, Ketch Downloader)"]
    end

    subgraph Modules["Feature & Library Modules"]
        IOT[":feature_iot<br/>USB Serial & Custom Views"]
        PPT[":pptfrag<br/>PPT/PPTX Slide Renderer"]
    end

    UI --> VM
    VM --> UC
    UC --> REPO_IF
    REPO_IF -.-> NET
    REPO_IF -.-> LOCAL
    REPO_IF -.-> WORK
    UI --> IOT
    UI --> PPT
```

### Module Breakdown

| Module | Responsibility |
| :--- | :--- |
| **`:app`** | Core application module containing Jetpack Compose UI, Navigation, Hilt DI, Use Cases, Room DB, DataStore, Ktor networking, WebSocket/Pusher clients, and WorkManager workers. |
| **`:feature_iot`** | Hardware and IoT integration module (`UsbSerialManager`, `MainIOTActivity`, custom views, and session preferences). |
| **`:pptfrag`** | Dedicated PowerPoint (`PPT`/`PPTX`) rendering fragment and preset shape definitions for slide-to-image/view playback. |

---

## 🛠️ Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Language & Build** | Kotlin `2.1.21`, Gradle Kotlin DSL (`AGP 8.13.0`), KSP `2.1.21-2.0.1`, Java 17 |
| **UI & Navigation** | Jetpack Compose (`BOM 2025.08.01`), Material 3, Navigation Compose `2.9.3`, ConstraintLayout Compose, Lottie `6.6.7`, Compose WebView |
| **Dependency Injection** | Dagger Hilt `2.57.1`, Hilt Work `1.2.0`, Hilt Navigation Compose |
| **Networking & Realtime** | Ktor Client `3.2.3` (CIO, OkHttp, Content Negotiation, WebSockets), `Java-WebSocket 1.6.0`, Pusher Java Client `2.4.4`, Ketch `2.0.5` |
| **Local Storage** | Room `2.7.2` (with Schema Auto-Migration), DataStore Preferences `1.1.7`, Kotlinx Serialization `1.8.1`, Gson `2.13.1` |
| **Media & Documents** | AndroidX Media3 (`1.8.0` — ExoPlayer, DASH, RTSP, RTMP), Coil `2.7.0` (+ GIF), Bouquet PDF `1.1.2`, Apache POI `5.2.3`, Aspose.Slides `25.3`, iTextPDF |
| **Hardware & Background** | `libaums` USB Storage Provider (`0.6.2` / `0.10.0`), `usb-serial-for-android 3.9.0`, CameraX `1.4.2`, WorkManager `2.10.3`, ZXing |

---

## 🚀 Getting Started

### Prerequisites

- **JDK 17**
- **Android Studio** (Ladybug / Meerkat or newer)
- **Android SDK** with `compileSdk = 36`, `targetSdk = 36`, and `minSdk = 26`

### Installation & Build

1. **Clone the repository**
   ```bash
   git clone https://github.com/IkkyKun10/Digital-Signage-V2.git
   cd Digital-Signage-V2
   ```

2. **Open in Android Studio** or build via Gradle CLI:
   ```bash
   # Build Debug APK
   ./gradlew assembleDebug

   # Run Unit Tests
   ./gradlew testDebugUnitTest
   ```

3. **Device Configuration**
   - Launch the app and open **Setting ✨** from the Home Dashboard.
   - Configure your **Host URL** (e.g., `https://signage.sentuhdigital.id`) and **WebSocket URL**.
   - Register your device credentials or enable **CMS Auto Start** with your preferred delay (in seconds).
   - *(Optional)* Insert a USB Flash Drive containing `.sthx` template packages to deploy content offline via **Change Template → Change template from flash-disk**.

---

<div align="center">
  <sub>Built with ❤️ using Kotlin & Jetpack Compose • Sentuh Digital Signage V2</sub>
</div>
