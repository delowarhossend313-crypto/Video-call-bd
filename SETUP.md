# Video Call BD — Backend Setup Guide

This Android build uses **zero mock data** and **zero simulated calls**. All device-local features work out of the box (Bengali/English switching, dark mode, DataStore preferences, Photo Picker media selection, real `MediaRecorder`/`MediaPlayer` voice clip testing, real `CameraX` front/back camera preview, audio routing, and live `ConnectivityManager` status).

Because Firebase setup was declined during generation, cloud features require configuring your own Firebase project:

1. Create a Firebase project at https://console.firebase.google.com/ and register package name `com.aistudio.videocallbd.kqmrxt` with your SHA-1 / SHA-256 fingerprints.
2. Download `google-services.json` into `app/google-services.json`.
3. Enable **Phone** and **Google** sign-in under Firebase Authentication and uncomment the Auth dependencies in `app/build.gradle.kts`.
4. Enable **Cloud Firestore** (uncomment `firebase-firestore`), **Firebase Storage**, and **Firebase Cloud Messaging (FCM)**.
5. Deploy zero-trust Firestore/Storage security rules and configure WebRTC (`io.getstream:stream-webrtc-android`) with Firestore signaling and a STUN/TURN server (`coturn` or managed TURN).
6. Implement admin moderation and account deletion via Cloud Functions + Firebase Admin SDK.
