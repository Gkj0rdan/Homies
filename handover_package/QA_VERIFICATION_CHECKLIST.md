# Functional QA Verification Checklist

**Application:** Homies Native Android App  
**Target Build Variants:** `Homies-QA-Live.apk` & `Homies-QA-Demo.apk`  

---

## QA Test Execution Sheet

### Module 1: Onboarding & Goal Selection ("Why Are You Here?")

| Test Case ID | Preconditions | Test Steps | Expected Result | Pass / Fail | Actual Result & Defect Ref |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-ONB-01** | Fresh app launch after Google Login. | 1. Arrive at "Why are you here?" screen.<br>2. Select *"Just exploring"*.<br>3. Tap Continue. | User navigates directly to the **Social Feed** tab. | [  ] | |
| **TC-ONB-02** | Onboarding screen active. | 1. Select *"Talk to an expert"*.<br>2. Tap Continue. | User navigates directly to the **Expert Panel (Experts List)** tab. | [  ] | |
| **TC-ONB-03** | Onboarding screen active. | 1. Select *"Groups"*.<br>2. Tap Continue. | User navigates directly to the **Expert Panel (Groups Tab)**. | [  ] | |
| **TC-ONB-04** | Onboarding screen active. | 1. Select *"Seek help"*.<br>2. Tap Continue. | User navigates directly to the **Seek Help Feed** tab. | [  ] | |
| **TC-ONB-05** | Onboarding screen active. | 1. Select *"Feeling, want to feel better"*.<br>2. Tap Continue. | User navigates directly to the **Social Feed** tab. | [  ] | |

---

### Module 2: Bottom Navigation Bar & Feed Titles

| Test Case ID | Preconditions | Test Steps | Expected Result | Pass / Fail | Actual Result & Defect Ref |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-NAV-01** | App on `MainTabScreen`. | Observe bottom navigation bar icons & labels. | Displays 5 tabs: `Social` \| `Stories` \| `Seek Help` (Hero) \| `Profile` \| `Expert Panel`. | [  ] | |
| **TC-NAV-02** | Tap 2nd tab (`Stories`). | Observe screen header. | Display title reads **"Stories"** (replaces "True Events"). | [  ] | |
| **TC-NAV-03** | Tap center Hero button (`Seek Help`). | Observe screen header. | Display title explicitly reads **"Let us know what you feel"**. | [  ] | |
| **TC-NAV-04** | Tap 5th tab (`ExpertPanel`). | Observe top sub-tab bar. | Renders toggle bar for switching between **[ Experts \| Live Groups ]**. | [  ] | |

---

### Module 3: Wallet & Razorpay Payment Gateway

| Test Case ID | Preconditions | Test Steps | Expected Result | Pass / Fail | Actual Result & Defect Ref |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-WAL-01** | App on Social feed. | Observe top of feed. | Renders prominent **"Charge Your Wallet"** banner card. | [  ] | |
| **TC-WAL-02** | Tap "Charge Your Wallet" banner or navigate to Profile $\rightarrow$ My Wallet. | Observe Wallet screen. | Displays live balance card, ₹100/₹500/₹1000 quick top-up buttons, and transaction history. | [  ] | |
| **TC-WAL-03** | Tap "+₹500" top-up button on `Homies-QA-Live.apk`. | Observe app behavior. | Calls `POST /api/payments/create-order` and launches Razorpay Checkout modal. | [  ] | |
| **TC-WAL-04** | Complete Razorpay test payment or cancel checkout. | Complete payment with test UPI / tap cancel. | On success: calls `POST /api/payments/verify` & updates balance.<br>On cancel: shows failure toast. | [  ] | |

---

### Module 4: Seek Help & Anonymous Posting

| Test Case ID | Preconditions | Test Steps | Expected Result | Pass / Fail | Actual Result & Defect Ref |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-SHP-01** | Tap "Create Post" from Seek Help tab. | 1. Enter text content.<br>2. Toggle ON *"Post Anonymously"* switch.<br>3. Tap Publish. | Post is published with author name displayed as `"Anonymous Homie"`. | [  ] | |

---

### Module 5: Subscription & Paid Story Unlocks

| Test Case ID | Preconditions | Test Steps | Expected Result | Pass / Fail | Actual Result & Defect Ref |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-SUB-01** | Navigate to Profile $\rightarrow$ Homies Premium Subscription. | Observe Subscription screen. | Displays ₹249/mo plan details and 4 free expert credits benefit breakdown. | [  ] | |
| **TC-STR-01** | Tap a locked Premium Story on Stories feed. | Observe app response. | Opens `PaidStoryUnlockSheet` modal prompting to unlock for ₹49. | [  ] | |

---

### Module 6: Crisis Directory & Profile Safety Controls

| Test Case ID | Preconditions | Test Steps | Expected Result | Pass / Fail | Actual Result & Defect Ref |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-CRS-01** | Tap Profile screen header. | Observe top row buttons. | **🚨 Crisis Help** button is positioned directly opposite the **Logout** button. | [  ] | |
| **TC-CRS-02** | Open Crisis Help directory. | Inspect helpline list. | Includes **Mission Men's Commission** (`01123381111`), Tele-MANAS, KIRAN.<br>**No 112 Police/Ambulance buttons.** | [  ] | |
