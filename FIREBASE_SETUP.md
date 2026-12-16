# Firebase & Google Sign-In Setup

Google Sign-In is wired using AndroidX Credential Manager (`GoogleSignInHelper.kt`) and verified on the Laravel backend (`POST /api/v1/customer/auth/google`).

When you are ready to enable Google Sign-In with your Firebase project:

1. **Firebase Console**
   - Create a project and add an Android app with package `com.gasdelivery.app.debug` (for debug) and `com.gasdelivery.app` (for release).
   - Add your debug/release SHA-1 fingerprints.
   - Enable **Google** under **Authentication → Sign-in method** and copy the **Web client ID** (ends with `.apps.googleusercontent.com`).
   - Download `google-services.json` into `android frontend/app/google-services.json` (if you later add Firebase SDKs like FCM).

2. **Android App (`android frontend/gradle.properties`)**
   Add your Web Client ID:
   ```properties
   GOOGLE_WEB_CLIENT_ID=YOUR_WEB_CLIENT_ID.apps.googleusercontent.com
   ```

3. **Laravel Backend (`Laravel backend/.env`)**
   Add the same Web Client ID and Firebase Project ID:
   ```env
   GOOGLE_CLIENT_IDS=YOUR_WEB_CLIENT_ID.apps.googleusercontent.com
   FIREBASE_PROJECT_ID=your-firebase-project-id
   ```

4. **Rebuild the Android app** — the **Continue with Google** button will automatically authenticate with Google and verify tokens on your Laravel server.
