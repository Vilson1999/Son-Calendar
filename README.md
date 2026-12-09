<table>
  <tr>
    <td valign="middle">
      <img src="app/src/main/res/drawable/utsav_calendar_icon_1796712604253.jpg" width="120" height="120" alt="Son Calendar App Icon" />
    </td>
    <td valign="middle">
      <h1>Son Calendar</h1>
      <p><strong>100% Offline Indian Vikram Samvat Calendar, Panchang &amp; All-India Festival App (1980–2050)</strong></p>
      <p>Version 2.0.0 &bull; Android 9.0 – 16 (API 28–36) &bull; Kotlin &amp; Jetpack Compose</p>
    </td>
  </tr>
</table>

---

## Screenshots

<table>
  <tr>
    <td align="center">
      <img src="public/assets/aistudio/Screenshot_20261209-220054_852c6ce8.png" width="250" alt="Calendar Home &amp; Selected Holiday Details" />
    </td>
    <td align="center">
      <img src="public/assets/aistudio/Screenshot_20261209-220148_19d5d5b2.png" width="250" alt="Monthly All-India Festivals &amp; Holidays List" />
    </td>
    <td align="center">
      <img src="public/assets/aistudio/Screenshot_20261209-220046_cf11f53d.png" width="250" alt="Daily Panchang, Muhurat, Lagna, Snan/Daan &amp; Vrat" />
    </td>
  </tr>
</table>

---

## Main Details

**Son Calendar** is a fast, lightweight, zero-permission offline Android calendar built around the **Indian Vikram Samvat Lunar Calendar** and **Pan-India Festivals**. It combines a classic vertical Sunday-to-Saturday Indian wall-calendar grid with a built-in astronomical Panchang engine spanning **1980 to 2050**.

- **Vikram Samvat Lunar Date**: Shows the active Vikram Samvat year, Masa (Purnimanta or Amanta by state), Paksha, Tithi, and Nakshatra for every selected day.
- **All 28 Indian States Supported**: Choose your state in Settings (default: **Uttar Pradesh**) to compute accurate local sunrise/sunset, Udaya Lagna, state-visible Grahan (eclipse) and Sutak timings, and sacred river Snan/Daan details.
- **State-Aware Panchang Timings**: View daily **Grahan**, **Muhurat** (Abhijit, Brahma, Rahu Kaal), **Lagna** (Udaya Lagna with transition times & Vivah Shubh), **Snan/Daan**, and **Vrat** details cleanly on the Home screen.
- **Smart Panchang Toggle**: Turn daily Panchang/Vrats on or off in Settings—when turned off, routine everyday entries stay hidden while major **Grahan**, **Muhurat**, **Lagna**, **Snan/Daan**, and **Vrat** events remain visible.
- **All-India Festivals & Holidays (No Duplicates)**: Displays Indian lunar/solar festivals, Jayantis, and National Holidays from across India with zero duplicate entries.
- **100% Offline & Private**: Runs completely on-device with no internet access, ads, background services, or tracking.

---

## App Details by Category

### 1. Calendar & Navigation
- **Vertical Indian Wall-Calendar Grid**: Sunday-to-Saturday rows with bold day headers and bold calendar dates for crisp readability.
- **Year Range**: Full coverage from **1980 to 2050** with quick Month and Year dropdown selectors.
- **Swipe & Quick Jump**: Horizontal swipe between months, one-tap **Today** button, and instant tap-to-inspect on any date or festival card.
- **Adaptive Layout**: Supports both handheld portrait screens and expanded tablet/foldable layouts.

### 2. Vikram Samvat & Daily Panchang
- **Astronomical Engine**: Pure offline solar/lunar orbital calculations using **Lahiri Chitrapaksha Ayanamsa**.
- **Regional Lunar Systems**: Automatically adapts between **Purnimanta** (North/Central traditions) and **Amanta** (South/West/East traditions) based on the selected state.
- **Grahan (Eclipses)**: Detects Surya Grahan and Chandra Grahan events with state-level visibility and Sutak timings.
- **Muhurat, Lagna, Snan/Daan & Vrat**: Computes local Abhijit Muhurat, Brahma Muhurat, Rahu Kaal, sunrise Udaya Lagna windows, Pushya/Abujh/Vivah Muhurats, Sankranti/Purnima/Amavasya/Ekadashi Snan-Daan, and major Vrats (Ekadashi, Pradosh, Sankashti, Vinayaka Chaturthi, Shivaratri).

### 3. Festivals & Holidays
- **Vikram Samvat & Solar Festivals**: Includes Vikram Samvat New Year (Ugadi/Gudi Padwa), Holi, Ram Navami, Akshaya Tritiya, Raksha Bandhan, Janmashtami, Ganesh Chaturthi, Sharad Navratri, Dussehra, Diwali, Chhath Puja, Makar Sankranti / Pongal, Lohri, Vaisakhi, Onam, Maha Shivaratri, and more.
- **National Holidays**: Republic Day, Independence Day, and Gandhi Jayanti.
- **Color-Coded Indicators**: Distinct dots on calendar dates and soft/vivid category cards for National, Festival, Jayanti, Regional, and Panchang markers.

### 4. Settings & Customization
- **28-State 3-Column Selector**: Compact 3-column grid in Settings covering all 28 Indian states.
- **Theme Options**: System Default, Light, and Dark themes (Material Design 3).
- **Color Intensity**: Switch between **Soft Pastel** and **Vivid Festive** calendar highlights.
- **Panchang Visibility Toggle**: Toggle full daily timings on/off while preserving very important Grahan, Muhurat, Lagna, Snan/Daan, and Vrat alerts.

### 5. Technical & Build Information
- **App Name**: Son Calendar (`com.soncalendar.vilson`)
- **Version**: `2.0.0` (Build `2`)
- **Platform**: Android 9.0 (API 28) – Android 16 (API 36)
- **Tech Stack**: Kotlin, Jetpack Compose, Material 3, StateFlow / ViewModel, R8 Full-Mode Shrinking
- **Developer**: Vilson Sonkar
- **CI/CD**: Automated unit & Robolectric tests plus compressed release APK builds (ARM64, ARMv7, Universal) via GitHub Actions.
