# Known Limitations & Outstanding Dependencies

**Application:** Homies Native Android App v1.0.0  
**Document Date:** 2026-02-01  

---

## 1. Unresolved Backend Dependencies (Blocked Features)

| Issue # | Feature Area | Description | Impact on Android Testing | Remediation / Path Forward |
| :--- | :--- | :--- | :--- | :--- |
| **ISS-01** | **Live Server DNS** | The live backend domain `api.homies.support` is currently unreachable (`curl` exit code 6). | `Homies-QA-Live.apk` cannot execute live network calls until server is deployed. | Backend team must deploy Node.js server and configure DNS. |
| **ISS-02** | **Live WebSockets** | WebSocket server `wss://api.homies.support/` is offline. | Live socket chat messages cannot be tested on live environment. | Backend team must deploy Socket.io server. |
| **ISS-03** | **Production Razorpay Keys** | Razorpay keys in app use test environment ID (`rzp_test_HomiesDemoKey`). | Live payments operate in Razorpay Sandbox mode. | Replace Razorpay Key ID with production key once live account is active. |

---

## 2. Documented Platform Limitations & Open Policy Decisions

1. **Selfie Liveness Verification:**
   - *Current Behavior:* Performs single-frame selfie capture and AWS Rekognition face/gender detection.
   - *Limitation:* Does not perform multi-frame motion liveness check (e.g. anti-photo spoofing).
   - *Path Forward:* Can be upgraded to AWS Motion Liveness SDK if management approves AWS Liveness fees.

2. **Google OAuth Production Client ID:**
   - *Current Behavior:* Uses standard Google ID token credential manager request.
   - *Requirement:* Must be updated with production Web Client ID matching production SHA-1 fingerprint when uploading to Google Play Store.
