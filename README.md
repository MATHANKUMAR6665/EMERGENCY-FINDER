# 🚨 RescueNow — Emergency Service Finder

> Find nearest hospitals, police, pharmacies and more with ONE tap using real GPS

![Android](https://img.shields.io/badge/Platform-Android-green)
![Free](https://img.shields.io/badge/API-Free-blue)
![OpenStreetMap](https://img.shields.io/badge/Data-OpenStreetMap-orange)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple)

---

## 📱 About

RescueNow is a real-time emergency service finder Android app built 
for people who need help fast. In critical situations, every second 
counts — our app finds the nearest essential services with just ONE tap.

---

## ✨ Features

- 🚨 **Emergency Mode** — finds Hospital + Police + Pharmacy instantly
- 📍 **Real GPS** — uses device location for accurate results
- 🗺️ **Free Maps** — powered by OpenStreetMap, no paid API
- 🏥 **6 Categories** — Hospital, Food, Petrol, Repair, Police, Pharmacy
- 📞 **Direct Call** — call places directly from the app
- 🧭 **Navigate** — opens Google Maps with turn-by-turn directions
- 💰 **100% Free** — no API key, no billing, no hidden costs

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary language |
| Android SDK 34 | Target platform |
| FusedLocationProvider | Real-time GPS |
| OpenStreetMap Overpass API | Free place data |
| OSMDroid | Free map rendering |
| Retrofit2 | API networking |
| Coroutines | Async operations |
| MVVM Architecture | Code structure |

---

## 🆓 Why OpenStreetMap?

Unlike Google Places API which requires billing:
- ✅ Completely FREE forever
- ✅ No API key needed
- ✅ Works in every country
- ✅ Community maintained — 8M+ contributors
- ✅ Real-time data updates

---

## 🚀 How to Run

1. Clone the repo
```bash
git clone https://github.com/YOUR_USERNAME/RescueNow.git
```

2. Open in Android Studio

3. Add to `gradle.properties` if needed:
```
org.gradle.java.home=/usr/lib/jvm/java-17-openjdk-amd64
```

4. Run on device or emulator with GPS enabled

> No API key needed — just clone and run!

---

## 📸 App Flow
```
Open App → Splash Screen
    ↓
Get GPS Location
    ↓
Choose Category (Hospital / Food / Petrol / Repair / Police / Pharmacy)
    ↓
OR tap EMERGENCY (gets all critical services at once)
    ↓
See Results (name, address, distance, phone)
    ↓
Tap Navigate → Google Maps opens
Tap Call → Phone dialer opens
Tap Map View → See all places on map
```

---

## 🏗️ Project Structure
```
app/src/main/
├── java/com/emergency/finder/
│   ├── SplashActivity.kt
│   ├── MainActivity.kt
│   ├── ResultsActivity.kt
│   ├── MapActivity.kt
│   ├── adapters/
│   │   └── PlaceAdapter.kt
│   ├── models/
│   │   └── Place.kt
│   └── utils/
│       ├── Constants.kt
│       ├── LocationHelper.kt
│       ├── OverpassApiService.kt
│       └── PlacesRepository.kt
└── res/
    ├── layout/
    ├── drawable/
    ├── values/
    └── anim/
```

---

## 📊 Problem Statement

In emergencies, people panic and waste precious time searching for help.
Existing apps require typing, scrolling, and multiple taps.

**RescueNow solves this with:**
- Single tap access to all emergency services
- Real-time GPS location
- Distance sorted results
- Direct call and navigation

---

## 🔮 Future Scope

- [ ] SOS button with family location sharing
- [ ] Offline mode with cached data
- [ ] Voice commands — "Find hospital"
- [ ] iOS version
- [ ] Multi-language support
- [ ] Ambulance tracking integration

---

## 👥 Team
Cookie Byte

Built at  Quest Quotient 3.0 — 18/03/2026

---

## 📄 License

MIT License — Free to use and modify

---

## 🙏 Credits

- [OpenStreetMap](https://www.openstreetmap.org/) — Map data
- [Overpass API](https://overpass-api.de/) — Place search
- [OSMDroid](https://github.com/osmdroid/osmdroid) — Android map library
```

---

## Step 2 — Create .gitignore file

Create `.gitignore` in root folder:
```
*.iml
.gradle
/local.properties
/.idea
.DS_Store
/build
/captures
.externalNativeBuild
.cxx
local.properties<img width="417" height="931" alt="Screenshot from 2026-03-18 13-51-57" src="https://github.com/user-attachments/assets/5faea43d-6f45-48c8-bfa5-d457ed6b6e86" />
<img width="417" height="931" alt="Screenshot from 2026-03-18 13-49-24" src="https://github.com/user-attachments/assets/ad3ebbb4-b15e-4052-9cb3-cf1a98c2d392" />
