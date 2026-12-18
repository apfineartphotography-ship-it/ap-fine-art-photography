/**
 * A&P Fine Art Photography — Firebase & Studio Configuration
 *
 * HOW TO GO LIVE WITH REAL-TIME SYNC (Website + Kotlin Android App):
 * 1. Create a free Firebase project at https://console.firebase.google.com
 * 2. Enable Authentication -> Google Sign-In
 * 3. Enable Cloud Firestore Database & Firebase Storage
 * 4. Register a Web App in Project Settings and paste your config below.
 *
 * NOTE: While `apiKey` is left as "YOUR_FIREBASE_API_KEY", the website
 * automatically runs in FULL INTERACTIVE DEMO MODE (using browser storage)
 * so you can test every Client & Admin feature immediately!
 */

export const STUDIO_CONFIG = {
  brandName: "A&P Fine Art Photography",
  monogram: "Λ & P",
  tagline: "Framing Timeless Stories",
  subTagline: "Weddings • Portraits • Events • Commercial",
  services: ["Weddings", "Portraits", "Events", "Commercial"],
  location: "Sri Lanka",
  currency: "LKR",
  whatsappNumber: "94707700818",
  phoneDisplay: "+94 70 770 0818",
  email: "apfineartphotography@gmail.com",
  facebookUrl: "https://web.facebook.com/people/AP-Fine-Art-Photography/61588776976968/",

  // Admin Google emails that automatically unlock the Photographer Management Dashboard
  adminEmails: [
    "apfineartphotography@gmail.com"
  ],

  // Sri Lankan Bank Transfer details shown to clients during advance/order payment
  bankDetails: {
    bankName: "Commercial Bank of Ceylon PLC",
    accountName: "A&P Fine Art Photography",
    accountNumber: "8001 2345 6789 (Update in firebase-config.js)",
    branch: "Colombo Main Branch",
    advancePercentage: 30
  }
};

export const FIREBASE_CONFIG = {
  apiKey: "AIzaSyBT6u0d97xLu8yINV92ALrYkJzHQQfJiik",
  authDomain: "ap-fine-art-photography.firebaseapp.com",
  projectId: "ap-fine-art-photography",
  storageBucket: "ap-fine-art-photography.firebasestorage.app",
  messagingSenderId: "954670069083",
  appId: "1:954670069083:web:a96bf6d6b1dd166572567e",
  measurementId: "G-CEFH3J2N34"
};

/**
 * 100% FREE NO-CARD IMAGE HOSTING (Optional — Cloudinary Free 25GB):
 * Leave blank to automatically store compressed bank slips & thumbnails
 * directly in Free Firebase Firestore (Spark Plan — NO Credit Card needed!).
 * Or paste your free Cloudinary Cloud Name + Unsigned Upload Preset below
 * for unlimited high-res photo uploads.
 */
export const CLOUDINARY_CONFIG = {
  cloudName: "",
  uploadPreset: ""
};

export const IS_FIREBASE_CONFIGURED =
  Boolean(FIREBASE_CONFIG.apiKey) &&
  FIREBASE_CONFIG.apiKey !== "YOUR_FIREBASE_API_KEY" &&
  Boolean(FIREBASE_CONFIG.projectId) &&
  FIREBASE_CONFIG.projectId !== "YOUR_PROJECT_ID";
