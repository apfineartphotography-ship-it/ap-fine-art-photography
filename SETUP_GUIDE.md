# A&P Fine Art Photography — Website + Native Kotlin Android App Setup Guide

Welcome! This project contains a complete **Modern Dark Luxury** platform for **A&P Fine Art Photography** (`Λ & P — Capturing Moments as Art`):

- **`website/`** — Zero-build Website + Photographer Admin Studio (works directly on **GitHub Pages** with no Node.js required!).
- **`android-app/`** — Native **Kotlin + Jetpack Compose + Material 3** Android app (same Client + Admin features).
- **`firebase/`** — Shared Cloud Firestore & Firebase Storage security rules so the Website and Android App sync in **real time** with **Google Login**.
- **`.github/workflows/build-android-apk.yml`** — Automatically builds your Android `.apk` right on GitHub!

---

## 1. Preview the Website Locally Right Now (No Setup Needed)

Double-click **`Start-Website-Preview.bat`** in this folder!
It opens `http://localhost:8080` in **Interactive Preview Mode** so you can immediately test:
- Photography Packages & Shoot Booking
- Live Event Date Availability Calendar
- Bank Transfer Slip Upload & Verification
- Prints, Frames & Photo Albums Store
- Private Client Gallery (use Demo PIN: **`AP2026`**)
- Full **Admin Studio** (click **Google Sign In -> Photographer Admin**)

---

## 2. Connect Real-Time Firebase (Website + Kotlin App Sync + Google Login)

1. Go to [Firebase Console](https://console.firebase.google.com) -> **Create Project** (e.g. `ap-fine-art-photography`).
2. **Enable Google Login:**
   - Go to **Build -> Authentication -> Get Started -> Sign-in method -> Google -> Enable** -> Save.
   - Note your **Web Client ID** under *Web SDK configuration* (you'll need it for the Android app).
3. **Create Real-Time Database (Cloud Firestore):**
   - Go to **Build -> Firestore Database -> Create Database** (pick `asia-south1` / Mumbai for fast Sri Lanka latency).
   - Open the **Rules** tab and paste the contents of `firebase/firestore.rules`, then click **Publish**.
4. **Enable Storage (for Bank Slips & Client Gallery Photos):**
   - Go to **Build -> Storage -> Get Started**.
   - Open the **Rules** tab and paste the contents of `firebase/storage.rules`, then click **Publish**.

### Connect the Website to Firebase
1. In Firebase Console -> **Project Settings -> Your apps -> Add Web App (`</>`)**.
2. Copy the `firebaseConfig` keys and paste them into **`website/js/firebase-config.js`**.
3. Also update your real **Sri Lankan Bank Account Number** in `website/js/firebase-config.js` (and `Models.kt` in the Android app).
4. Once live, sign in as `apfineartphotography@gmail.com`, open **Admin Studio**, and click **"Seed Initial Packages to Firebase"** once to populate your packages & print catalog in Firestore!

---

## 3. Host the Website FREE on GitHub Pages

1. Create a new repository on GitHub (e.g. `ap-fine-art-photography`).
2. Upload the contents of this project (or push via GitHub Desktop).
3. Go to **Repository Settings -> Pages**:
   - Under **Build and deployment**, choose **Deploy from a branch** (`main`) and folder **`/website`** (or copy the contents of `website/` to the repo root if you prefer `/ (root)`).
4. Click **Save** — within 60 seconds your site is live!
5. **Important:** Copy your GitHub Pages domain (e.g. `yourusername.github.io`) and add it under **Firebase Console -> Authentication -> Settings -> Authorized domains** so Google Sign-In works on your live URL!

---

## 4. Connect & Build the Native Kotlin Android App (.APK)

### Connect Android App to Firebase
1. In Firebase Console -> **Project Settings -> Add App -> Android**:
   - Package Name: **`com.apfineart.photography`**
   - App Nickname: `A&P Fine Art`
   - Add your Debug/Release **SHA-1 fingerprint** (required for Google Sign-In on Android).
2. Download **`google-services.json`** and place it at:
   `android-app/app/google-services.json`
3. Open `android-app/app/build.gradle.kts` and paste your Firebase **Web Client ID** into `GOOGLE_WEB_CLIENT_ID`.

### Option A — Build APK in Android Studio
Open the **`android-app/`** folder in Android Studio -> **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**.

### Option B — Build APK Automatically on GitHub (No Android Studio Needed!)
Once you push this repository to GitHub:
1. Go to the **Actions** tab in your GitHub repository.
2. Click **"Build Native Kotlin Android APK"** -> **Run workflow**.
3. When it finishes (~2 minutes), download **`AP-Fine-Art-Photography-Android-APK`** (`app-debug.apk`) and install it on your Android phone!
