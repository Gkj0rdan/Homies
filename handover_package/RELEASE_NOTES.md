# Homies Native Android App - QA Release Notes

**Release Name:** Homies Android QA Handover Package  
**Version Name:** 1.0.0  
**Version Code:** 1  
**Build Timestamp:** 2026-02-01  
**Git Commit ID:** `c5777528`  
**Target SDK:** Android 37 (Android 15+)  
**Minimum SDK:** Android 24 (Android 7.0+)  

---

## Deliverable Build Variants

### 1. `Homies-QA-Live.apk`
- **Path:** `handover_package/Homies-QA-Live.apk`
- **Build Variant:** `liveDebug`
- **Backend Base URL:** `https://api.homies.support/api/`
- **WebSocket URL:** `wss://api.homies.support/`
- **Offline Demo Mode:** **DISABLED (`OFFLINE_DEMO_DEFAULT = false`)**
- **Purpose:** Direct end-to-end integration testing against the live or staging backend server. All API requests are transmitted live over HTTPS.

### 2. `Homies-QA-Demo.apk`
- **Path:** `handover_package/Homies-QA-Demo.apk`
- **Build Variant:** `demoDebug`
- **Backend Base URL:** `https://api.homies.support/api/` (Fallback enabled)
- **Offline Demo Mode:** **ENABLED (`OFFLINE_DEMO_DEFAULT = true`)**
- **Purpose:** Independent UI/UX, navigation, and visual regression testing using pre-loaded mock data without backend dependencies.

---

## Features Implemented Based on Handover Documents

### 1. Onboarding & Questionnaire ("Why Are You Here?")
- Updated [AuthScreens.kt](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/app/src/main/java/com/homies/men/ui/screens/auth/AuthScreens.kt) to title **"Why are you here?"**.
- Implemented single-choice goal selector for the 5 Change Sheet options:
  1. *Just exploring* $\rightarrow$ Navigates to **Social Feed**
  2. *Talk to an expert* $\rightarrow$ Navigates to **Expert Panel**
  3. *Groups* $\rightarrow$ Navigates to **Expert Panel (Groups Tab)**
  4. *Seek help* $\rightarrow$ Navigates to **Seek Help Feed**
  5. *Feeling, want to feel better* $\rightarrow$ Navigates to **Social Feed**

### 2. Refactored Bottom Navigation
- Updated [MainTabScreen.kt](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/app/src/main/java/com/homies/men/ui/screens/main/MainTabScreen.kt):
  - Relabeled tab `True Events` $\rightarrow$ **Stories**.
  - Relabeled tab `Chat` $\rightarrow$ **Expert Panel**.
  - Added sub-tab bar inside **Expert Panel** allowing seamless switching between **[ Experts List | Live Groups ]**.

### 3. Seek Help Feed Title
- Updated Seek Help feed heading explicitly to **"Let us know what you feel"**.

### 4. Wallet & Razorpay Integration
- Integrated Razorpay Checkout SDK (`com.razorpay:checkout:1.6.41`) in [MainActivity.kt](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/app/src/main/java/com/homies/men/MainActivity.kt).
- Created [WalletScreen.kt](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/app/src/main/java/com/homies/men/ui/screens/wallet/WalletScreen.kt) with balance display, quick top-up presets (₹100, ₹500, ₹1000), Razorpay order creation (`POST /api/payments/create-order`), signature verification (`POST /api/payments/verify`), and transaction ledger (`GET /api/wallet/history`).

### 5. Subscription Plan & Paid Story Paywall
- Created [SubscriptionScreen.kt](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/app/src/main/java/com/homies/men/ui/screens/subscription/SubscriptionScreen.kt) for ₹249/mo plan details and subscription checkout.
- Created `PaidStoryUnlockSheet` modal in [DashboardScreens.kt](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/app/src/main/java/com/homies/men/ui/screens/main/DashboardScreens.kt) calling `POST /api/stories/{id}/unlock`.

### 6. Pre-Chat Expert Payment Selector
- Created `ExpertPaymentBottomSheet` in [DashboardScreens.kt](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/app/src/main/java/com/homies/men/ui/screens/main/DashboardScreens.kt) supporting choices: *1 Free Membership Credit*, *Wallet Balance*, or *Razorpay UPI/Cards*.

### 7. Live Groups Screen
- Built [GroupsScreen.kt](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/app/src/main/java/com/homies/men/ui/screens/groups/GroupsScreen.kt) rendering cards for *Divorce & Custody*, *Legal Advice*, *Financial Planning*, and *Loneliness & Wellness* with live host presence badges (`LIVE NOW` / `OFFLINE`).

### 8. Crisis Help Directory Cleanup
- Added **Mission Men's Commission** (`01123381111`), Tele-MANAS (`14416`), KIRAN, iCall, and Vandrevala Foundation in [DetailScreens.kt](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/app/src/main/java/com/homies/men/ui/screens/detail/DetailScreens.kt).
- **Removed Police/Ambulance (112)** entries per Change Sheet specification.
- Positioned **🚨 Crisis Help** button directly opposite **Logout** in Profile header.
