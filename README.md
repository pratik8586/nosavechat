<div align="center">

# 💬 NoSave Chat

**Message any number without saving it to your contacts.**

![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)

</div>

---

## ✨ Features

- 🚀 **One-tap chat** on WhatsApp, Telegram, Signal or SMS
- 🌍 **Country code dropdown** with common countries (India by default)
- 📋 **Smart paste** that picks out the number and country code from copied text
- 🫧 **Floating bubble** that opens the app and pastes the copied number
- 👀 **Live preview** of the exact number before you send
- 🌗 **Light and dark themes** that follow your phone

## 📱 How to use

1. Type or paste a phone number.
2. Check the country code and the preview bubble.
3. Tap the app you want to message with.

To use the floating bubble, switch it on in the app and allow **Display over other apps**. Then copy a number anywhere and tap 💬.

> Telegram and Signal can only find people whose privacy settings allow lookup by phone number.

## 🛠️ Build and run

**You need:** a recent version of Android Studio and an Android device or emulator.

1. Clone or download this repository.
2. Open the project's root folder in Android Studio.
3. Wait for Gradle sync to finish, then click **Run ▶**.

## 📂 Project structure

```
app/src/main/
├── java/com/coderdroid/nosave_chat/
│   ├── MainActivity.kt    # Screen, country codes and number parsing
│   └── BubbleService.kt   # Floating bubble
└── AndroidManifest.xml
```

## 🔐 Permissions

| Permission | Why it's needed |
|---|---|
| `SYSTEM_ALERT_WINDOW` | Shows the bubble over other apps |
| `FOREGROUND_SERVICE` | Keeps the bubble running |
| `FOREGROUND_SERVICE_SPECIAL_USE` | Declares the bubble's service type on Android 14 and later |

## 🔒 Privacy

The app has no server, analytics or accounts, and it doesn't read your contacts. It reads the clipboard only when you tap **Paste number** or the bubble, or paste into the field. The number is passed to the messaging app or website you choose, which applies its own privacy policy.

## ⚠️ Disclaimer

This is an independent project. It isn't affiliated with or endorsed by WhatsApp, Telegram or Signal.
