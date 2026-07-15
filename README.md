# QR Master v2.0

A fully functional QR code generator and scanner Android app with premium Material Design 3 UI.

## Features

### Core
- **QR Code Generator** — Text, URLs, WiFi, contacts, email, phone, SMS, location, events
- **QR Code Scanner** — Real-time camera scanning with ML Kit
- **Custom Colors** — Foreground/background with 8 presets + gradient QR codes
- **History** — Track all codes with favorites, copy, delete

### Smart Actions
- **Scan Result Actions** — Open URLs, call numbers, send emails, connect WiFi, add contacts, open maps, create calendar events — all based on QR type
- **Clipboard Detection** — Auto-detects QR content in clipboard when scan screen opens
- **Smart Share** — 10+ share targets: Text, Image, Email, SMS, WhatsApp, Telegram, Twitter, Instagram

### Templates & Batch
- **QR Templates** — 12 pre-built templates (WiFi, Business Card, Website, Social, etc.)
- **Batch Generate** — Generate multiple QR codes at once with progress bar
- **Gallery Import** — Decode QR codes from any image in your gallery
- **Logo Embedding** — Add built-in logos (Star, Heart, Check, Bolt) to QR center

### History & Export
- **History Export** — Export as JSON, CSV, or plain text
- **Analytics Dashboard** — Type distribution, weekly count, favorites stats with animated bars

### Notifications
- **In-App Notifications** — Toast-style notifications for actions (save, copy, share)
- **Off-App Notifications** — Daily reminders at 10 AM via WorkManager + AlarmManager
- **Boot Receiver** — Reschedules reminders after device reboot

### Animations & Effects
- **Animated Splash Screen** — Particle effects, glowing logo, gradient progress bar
- **Onboarding** — 4-page walkthrough with floating animations
- **Confetti Effects** — Celebratory confetti on QR generation (80 particles, 4 shapes)
- **Animated Modals** — Success dialogs, achievement pop-ups, share options sheet
- **Shimmer Loading** — Animated shimmer placeholders
- **Spring Animations** — Bouncy scale on button/card press
- **Floating Bounce** — Gentle Y-axis float on elements
- **Staggered Fade-In** — Index-based delay for list items

### Accessibility
- **Content Descriptions** — All interactive elements have labels
- **Touch Targets** — Minimum 48dp touch targets
- **TalkBack Support** — Screen reader compatible
- **Haptic Feedback** — Vibration on scan detection, button press, success/error

### Polish
- **Glassmorphism UI** — True glass cards (10% white bg + white border)
- **Glow Effects** — Ambient glow on cards and buttons
- **Gradient Text** — 3-color gradient headers
- **App Shortcuts** — Generate and Scan shortcuts on home screen
- **Dark Theme** — Premium dark theme with layered surfaces
- **Responsive** — Works on all screen sizes

## Tech Stack

- Kotlin + Jetpack Compose
- Material Design 3
- CameraX + ML Kit (Barcode Scanning)
- ZXing (QR Code Generation)
- Room Database (History + Analytics)
- Hilt Dependency Injection
- Navigation Compose
- WorkManager (Notifications)
- AlarmManager (Reminders)
- DataStore Preferences
- VibrationEffect (Haptics)

## Build

Open in Android Studio and sync Gradle.
- Android Studio Hedgehog+
- Kotlin 2.1.0
- JDK 17
- Android SDK 35

## Project Structure

```
app/src/main/java/com/qrmaster/app/
├── QRMasterApp.kt                  # Application init
├── MainActivity.kt
├── data/
│   ├── model/Models.kt             # Data classes
│   ├── model/Templates.kt          # 12 QR templates
│   ├── database/QRHistoryDao.kt    # Room + analytics queries
│   ├── database/QRMasterDatabase.kt
│   └── repository/QRHistoryRepository.kt
├── di/AppModule.kt
├── effects/
│   ├── ConfettiEffect.kt           # Particle confetti
│   ├── InAppNotification.kt        # In-app notifications
│   └── Modals.kt                   # Animated dialogs
├── notification/
│   ├── NotificationHelper.kt       # Channel + scheduling
│   ├── ReminderReceiver.kt         # Daily reminders
│   └── BootReceiver.kt             # Reschedule on reboot
├── share/ShareManager.kt           # 10+ share targets
├── util/
│   ├── QRCodeGenerator.kt          # ZXing generation
│   ├── QRTypeHelper.kt             # Type detection
│   ├── ImageDecoder.kt             # Gallery QR decoding
│   ├── LogoEmbedder.kt             # Logo embedding
│   ├── HistoryExporter.kt          # JSON/CSV/Text export
│   ├── HapticFeedback.kt           # Vibration patterns
│   ├── ScanActions.kt              # Smart scan actions
│   ├── ClipboardDetector.kt        # Clipboard auto-detect
│   └── ThemeManager.kt             # Theme persistence
└── ui/
    ├── theme/                      # Colors, typography
    ├── animations/                 # 10+ animation types
    ├── components/
    │   ├── Components.kt           # GlassCard, GradientButton, etc.
    │   └── States.kt               # EmptyState, ErrorState, LoadingState
    ├── navigation/                 # Routes + bottom nav
    └── screens/
        ├── splash/                 # Animated splash
        ├── onboarding/             # 4-page walkthrough
        ├── dashboard/              # Home + stats + actions
        ├── generate/               # QR generation (9 types)
        ├── scan/                   # Camera + smart actions
        ├── history/                # History + export
        ├── analytics/              # Usage analytics
        ├── templates/              # Pre-built templates
        ├── batch/                  # Batch generation
        ├── importqr/               # Gallery import
        └── settings/               # App settings
```

## License

MIT
