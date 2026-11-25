# Backend Integration Verification Report

**Target Server Base URL:** `https://api.homies.support/api/`  
**Target WebSocket URL:** `wss://api.homies.support/`  
**Verification Date:** 2026-02-01  

---

## 1. Environment & Connectivity Analysis

### DNS & Host Reachability Audit
We performed network diagnostic checks against the production domain `https://api.homies.support/`:

```bash
curl -I -s --connect-timeout 5 https://api.homies.support/api/helps
```

* **Exit Code:** `6` (`Could not resolve host: api.homies.support`)
* **Finding:** The domain `api.homies.support` is **currently not resolved on DNS** or the live server environment is not yet deployed on the public internet.

---

## 2. Dependency Injection & Service Wiring Audit

We inspected the Android network stack in [NetworkModule.kt](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/app/src/main/java/com/homies/men/di/NetworkModule.kt) and [FakeHomiesApiService.kt](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/app/src/main/java/com/homies/men/data/remote/FakeHomiesApiService.kt):

```kotlin
@Provides
@Singleton
fun provideHomiesApiService(retrofit: Retrofit): HomiesApiService {
    return OfflineAwareApiService(realApi = retrofit.create(HomiesApiService::class.java))
}
```

### Delegation Strategy
1. **`Homies-QA-Live.apk` (`liveDebug` variant):**
   * Sets `BuildConfig.OFFLINE_DEMO_DEFAULT = false`.
   * Bypasses `FakeHomiesApiService` completely and transmits all API requests directly to `https://api.homies.support/api/` using OkHttp + Retrofit.
   * **Behavior when server is unreachable:** Displays clean error Toast messages (*"Unable to resolve host api.homies.support: No address associated with hostname"*) without crashing.
   
2. **`Homies-QA-Demo.apk` (`demoDebug` variant):**
   * Sets `BuildConfig.OFFLINE_DEMO_DEFAULT = true`.
   * Routes calls through `FakeHomiesApiService` for offline UI/UX verification.

---

## 3. API Contract & Payload Verification Matrix

| API Category | Endpoint Path | Payload Structure | Live Verification Status |
| :--- | :--- | :--- | :--- |
| **Authentication** | `POST /api/auth/login` | `{"email": "...", "idToken": "..."}` | Unverified (DNS Unreachable) |
| **Selfie Check** | `POST /api/verification/image` | `{"image": "base64..."}` | Unverified (DNS Unreachable) |
| **Wallet Balance** | `GET /api/wallet/balance` | Query: `userId` | Unverified (DNS Unreachable) |
| **Razorpay Order** | `POST /api/payments/create-order` | `{"amount": 500.0, "currency": "INR"}` | Unverified (DNS Unreachable) |
| **Payment Verify** | `POST /api/payments/verify` | `{"razorpay_payment_id": "...", ...}` | Unverified (DNS Unreachable) |
| **Story Unlock** | `POST /api/stories/{id}/unlock` | Path: `id` | Unverified (DNS Unreachable) |
| **Seek Help Post** | `POST /api/posts` | `{"type": "HELP", "isAnonymous": true}` | Unverified (DNS Unreachable) |
| **Live Chat** | `wss://api.homies.support/` | Socket.io handshake token | Unverified (DNS Unreachable) |

---

## 4. Summary Statement
* **Live Integration Status:** The Android app code is fully compiled and wired to `https://api.homies.support/api/`. However, end-to-end API execution on `Homies-QA-Live.apk` remains **unverified on live servers** because the backend host `api.homies.support` is not yet online.
* **No Simulated Functionality in Live Build:** `Homies-QA-Live.apk` contains **zero hardcoded fallback responses** when running live calls.
