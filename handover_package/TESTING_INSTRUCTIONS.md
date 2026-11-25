# QA Installation & Testing Instructions

**Deliverable Build Package:** Homies Android Handover Package  
**Package Directory:** `/Users/gokulkrishnan/AndroidStudioProjects/Homies/handover_package/`  

---

## 1. APK Files Included in Package

| File Name | Size | Variant | Environment | Use Case |
| :--- | :--- | :--- | :--- | :--- |
| **`Homies-QA-Live.apk`** | ~35 MB | `liveDebug` | Live Backend (`https://api.homies.support/api/`) | End-to-end API integration testing against live server. |
| **`Homies-QA-Demo.apk`** | ~35 MB | `demoDebug` | Offline Demo (`FakeHomiesApiService`) | Independent UI/UX, navigation, and visual testing without server. |

---

## 2. Installation Steps

### Option A: Installation via ADB Command Line
Connect your Android phone or start an Android Studio Emulator, then run:

```bash
# Install Live QA Build
adb install -r handover_package/Homies-QA-Live.apk

# Install Demo QA Build
adb install -r handover_package/Homies-QA-Demo.apk
```

### Option B: Direct Installation on Phone
1. Transfer `Homies-QA-Live.apk` and `Homies-QA-Demo.apk` to your phone via USB or email/Drive.
2. Open Files app on phone and tap the APK file.
3. Allow *"Install from Unknown Sources"* when prompted.

---

## 3. Recommended QA Testing Sequence

### Phase 1: Offline UI/UX Verification (`Homies-QA-Demo.apk`)
1. Open **Homies Demo** app.
2. Complete Google Sign-In or tap *"Demo Sign-In"*.
3. Verify selfie face verification capture.
4. On *"Why are you here?"*, test all 5 single-choice options (*Just exploring*, *Talk to an expert*, *Groups*, *Seek help*, *Feeling want to feel better*) and verify correct tab navigation.
5. Verify bottom navigation tabs: `Social` | `Stories` | `Seek Help` (Hero Button) | `Profile` | `Expert Panel`.
6. Open **Expert Panel** and toggle sub-tabs: **[ Experts | Live Groups ]**.
7. Open Profile $\rightarrow$ **My Wallet** and test top-up presets (₹100, ₹500, ₹1000).
8. Open Profile $\rightarrow$ **🚨 Crisis Help** and verify helpline contacts (*Mission Men's Commission 01123381111*, Tele-MANAS, KIRAN). Confirm **no 112 Police/Ambulance** button is present.

### Phase 2: Live Backend Integration Verification (`Homies-QA-Live.apk`)
1. Open **Homies Live** app.
2. Attempt registration or login.
3. Observe live HTTPS network calls to `https://api.homies.support/api/`.
4. Verify error handling when live server is offline/unreachable.
