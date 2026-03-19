# 🚀 TubeBoost AI — Complete Setup Guide

## Project Overview

```
TubeBoostAI/
├── backend/          ← Node.js + Express + Groq AI
└── android/          ← Kotlin Android App (MVVM + Retrofit + AdMob)
```

**Architecture:** Android App → Your Backend → Groq AI API  
**Security:** Groq API key lives ONLY in backend `.env`. Never in the app.

---

## PART 1: BACKEND SETUP

### Prerequisites
- Node.js 18+ installed
- A Groq API key (free at https://console.groq.com)

### Step 1 — Install dependencies
```bash
cd TubeBoostAI/backend
npm install
```

### Step 2 — Configure environment
```bash
cp .env.example .env
```

Edit `.env`:
```env
GROQ_API_KEY=gsk_your_actual_groq_api_key_here
PORT=3000
NODE_ENV=production
ALLOWED_ORIGINS=*
RATE_LIMIT_WINDOW_MS=900000
RATE_LIMIT_MAX_REQUESTS=100
```

### Step 3 — Test locally
```bash
npm run dev
```

Test the endpoint:
```bash
curl -X POST http://localhost:3000/api/generate \
  -H "Content-Type: application/json" \
  -d '{"title": "youtube seo tips"}'
```

Expected response:
```json
{
  "success": true,
  "topic": "youtube seo tips",
  "tags": ["youtube seo", "seo tips", ...],
  "hashtags": ["#YouTubeSEO", "#ContentCreator", ...],
  "description": "Want to grow your YouTube channel faster?..."
}
```

---

## PART 2: DEPLOYING THE BACKEND

### Option A — Render.com (FREE, Recommended)

1. Push your `backend/` folder to a GitHub repository
2. Go to https://render.com → New → Web Service
3. Connect your GitHub repo
4. Set these options:
   - **Build Command:** `npm install`
   - **Start Command:** `node src/index.js`
   - **Environment:** Node
5. Add Environment Variables:
   - `GROQ_API_KEY` = your Groq key
   - `NODE_ENV` = production
6. Click **Deploy**
7. Your backend URL will be: `https://your-app-name.onrender.com`

### Option B — Railway.app

```bash
# Install Railway CLI
npm install -g @railway/cli

# Login and deploy
railway login
cd backend
railway init
railway up
railway variables set GROQ_API_KEY=gsk_your_key_here
```

### Option C — Heroku

```bash
heroku create tubeboost-ai-backend
heroku config:set GROQ_API_KEY=gsk_your_key_here
heroku config:set NODE_ENV=production
git push heroku main
```

### Option D — VPS (DigitalOcean / AWS EC2)

```bash
# On your server:
git clone your-repo
cd backend
npm install
npm install -g pm2

# Create .env with your keys
cp .env.example .env
nano .env

# Start with PM2 (keeps running after logout)
pm2 start src/index.js --name tubeboost-backend
pm2 save
pm2 startup

# Optional: Setup Nginx reverse proxy on port 80/443
```

---

## PART 3: ANDROID APP SETUP

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17+
- Android SDK with API 34

### Step 1 — Open Project
1. Open Android Studio
2. File → Open → Select `TubeBoostAI/android/`
3. Wait for Gradle sync to complete

### Step 2 — Configure Backend URL

Open `app/build.gradle` and update the `BASE_URL`:

```groovy
defaultConfig {
    // Replace with your actual deployed backend URL
    buildConfigField "String", "BASE_URL", '"https://your-app-name.onrender.com/"'
}

buildTypes {
    debug {
        // For local testing with Android emulator:
        buildConfigField "String", "BASE_URL", '"http://10.0.2.2:3000/"'
        // For physical device on same WiFi:
        // buildConfigField "String", "BASE_URL", '"http://192.168.1.100:3000/"'
    }
    release {
        buildConfigField "String", "BASE_URL", '"https://your-app-name.onrender.com/"'
    }
}
```

### Step 3 — Setup AdMob

#### 3a. Create AdMob Account
1. Go to https://admob.google.com
2. Create account → Add App → Android → TubeBoost AI
3. Note your **App ID** (format: `ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX`)

#### 3b. Create Ad Units
In AdMob dashboard, create 3 ad units:
- Banner Ad → note the Ad Unit ID
- Interstitial Ad → note the Ad Unit ID
- Rewarded Ad → note the Ad Unit ID

#### 3c. Update App IDs in code

**AndroidManifest.xml** — replace the App ID:
```xml
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="ca-app-pub-YOUR_REAL_APP_ID~YOUR_REAL_APP_ID"/>
```

Also update `app/build.gradle`:
```groovy
manifestPlaceholders = [
    admobAppId: "ca-app-pub-YOUR_REAL_APP_ID~YOUR_REAL_APP_ID"
]
```

**AdManager.kt** — replace all three Ad Unit IDs:
```kotlin
const val BANNER_AD_UNIT_ID = "ca-app-pub-XXXXXXXX/XXXXXXXXXX"
const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-XXXXXXXX/XXXXXXXXXX"
const val REWARDED_AD_UNIT_ID = "ca-app-pub-XXXXXXXX/XXXXXXXXXX"
```

> **Note:** The project currently uses Google's official TEST ad unit IDs.
> These will ALWAYS show test ads and never earn real money.
> Replace with real IDs before publishing to Play Store.

### Step 4 — Add Fonts

1. Download Montserrat from https://fonts.google.com/specimen/Montserrat
2. Download: `Montserrat-Regular.ttf` and `Montserrat-Bold.ttf`
3. Place in: `app/src/main/res/font/`
4. Rename to: `montserrat_regular.ttf` and `montserrat_bold.ttf`

Alternatively, the project uses Downloadable Fonts XML which fetches Montserrat
from Google Fonts at runtime automatically — no .ttf files needed if you have
Google Play Services on the device.

### Step 5 — Add App Icons

1. In Android Studio: Right-click `res` → New → Image Asset
2. Icon Type: Launcher Icons (Adaptive and Legacy)
3. Source Asset: Use `drawable/ic_launcher_foreground.xml`
4. Background: Color → `#6A11CB`
5. Click Next → Finish

### Step 6 — Build Debug APK (for testing)

```bash
cd android
./gradlew assembleDebug
# APK location: app/build/outputs/apk/debug/app-debug.apk
```

Install on device:
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## PART 4: GENERATING SIGNED RELEASE AAB FOR GOOGLE PLAY STORE

### Step 1 — Create a Keystore (do this ONCE, keep it safe!)

```bash
keytool -genkey -v \
  -keystore tubeboost-release.keystore \
  -alias tubeboost \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

Fill in the prompts:
- Keystore password (remember this!)
- Key password (remember this!)
- Your name, organization, city, country

**⚠️ CRITICAL: Back up this .keystore file securely.**
**If you lose it, you can NEVER update your app on Play Store.**

### Step 2 — Configure signing in build.gradle

Add to `app/build.gradle`:

```groovy
android {
    signingConfigs {
        release {
            storeFile file('/path/to/tubeboost-release.keystore')
            storePassword 'your_keystore_password'
            keyAlias 'tubeboost'
            keyPassword 'your_key_password'
        }
    }

    buildTypes {
        release {
            signingConfig signingConfigs.release
            minifyEnabled true
            shrinkResources true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}
```

> **Security Tip:** Never commit passwords to Git.
> Use `local.properties` or environment variables instead:
> ```groovy
> // In local.properties (git-ignored):
> KEYSTORE_PATH=/Users/you/tubeboost-release.keystore
> KEYSTORE_PASSWORD=yourpassword
> KEY_ALIAS=tubeboost
> KEY_PASSWORD=yourkeypassword
>
> // In build.gradle:
> def props = new Properties()
> props.load(file('../local.properties').newDataInputStream())
> storeFile file(props['KEYSTORE_PATH'])
> storePassword props['KEYSTORE_PASSWORD']
> ```

### Step 3 — Build Release AAB

```bash
cd android
./gradlew bundleRelease
```

AAB location:
```
app/build/outputs/bundle/release/app-release.aab
```

### Step 4 — Build Release APK (optional, for sideloading)

```bash
./gradlew assembleRelease
# APK: app/build/outputs/apk/release/app-release.apk
```

### Step 5 — Upload to Google Play Store

1. Go to https://play.google.com/console
2. Create Developer Account ($25 one-time fee)
3. Create New App → TubeBoost AI → Android
4. Fill in:
   - App name: TubeBoost AI
   - Short description: AI-powered YouTube SEO content generator
   - Full description
   - Screenshots (min 2 phone screenshots)
   - Feature graphic (1024×500 px)
   - App icon (512×512 px)
5. Content rating: Complete questionnaire
6. Privacy Policy URL: Required! Host your privacy policy online
7. Production → Create new release → Upload `app-release.aab`
8. Submit for review

---

## PART 5: TESTING CHECKLIST

### Backend Tests
- [ ] `GET /health` returns `{"status":"ok"}`
- [ ] `POST /api/generate` with valid topic returns tags/hashtags/description
- [ ] Rate limiting works (send 101 requests, 101st should get 429)
- [ ] Invalid input (empty title) returns 400 error
- [ ] Very long input (>200 chars) returns 400 error

### Android App Tests
- [ ] Splash screen shows 2-3 seconds with animation
- [ ] Home screen loads with gradient background
- [ ] Empty topic shows validation error with shake animation
- [ ] Generate button shows interstitial ad (test ad in debug)
- [ ] Loading spinner appears while API call is in progress
- [ ] Results screen shows all 3 cards (Tags, Hashtags, Description)
- [ ] Copy button copies to clipboard and shows confirmation
- [ ] Share button opens share sheet
- [ ] Back navigation works from Results to Home
- [ ] Error message + retry button shows on network failure
- [ ] Banner ad loads at bottom of Home and Result screens

---

## PART 6: PRODUCTION CHECKLIST BEFORE PLAY STORE

- [ ] Replace test AdMob IDs with real Ad Unit IDs
- [ ] Replace test AdMob App ID with real App ID in manifest
- [ ] Set real production backend URL in `app/build.gradle` release config
- [ ] Ensure backend is deployed and HTTPS is enabled
- [ ] Update privacy policy with real contact email
- [ ] Generate signed AAB with your keystore
- [ ] Test release build on a physical device
- [ ] Add at least 2 phone screenshots for Play Store listing
- [ ] Set up Google Play Console account

---

## PART 7: ARCHITECTURE SUMMARY

```
┌─────────────────────────────────────────────────────┐
│                  ANDROID APP (Kotlin)                │
│                                                      │
│  SplashActivity → HomeActivity → ResultActivity      │
│                                                      │
│  MVVM:                                               │
│  View (Activity) ↔ ViewModel ↔ Repository           │
│                         ↓                           │
│                   RetrofitClient                     │
│                         ↓                           │
│              TubeBoostApiService (interface)         │
└──────────────────────────┬──────────────────────────┘
                           │ HTTPS POST /api/generate
                           ▼
┌─────────────────────────────────────────────────────┐
│              BACKEND (Node.js + Express)             │
│                                                      │
│  app.js (middleware stack)                           │
│    → Helmet, CORS, RateLimit, BodyParser            │
│    → /api/generate route                            │
│    → validateInput middleware                       │
│    → generateController                             │
│    → groqService                                    │
│         ↓                                           │
│    GROQ_API_KEY (env var, never exposed)            │
└──────────────────────────┬──────────────────────────┘
                           │ Groq SDK
                           ▼
┌─────────────────────────────────────────────────────┐
│           GROQ AI (llama-3.1-8b-instant)            │
│                                                      │
│  Generates: 15 tags + 15 hashtags + SEO description │
│  Returns: JSON only                                  │
└─────────────────────────────────────────────────────┘
```

---

## QUICK REFERENCE — Key Files

| File | Purpose |
|------|---------|
| `backend/src/services/groqService.js` | AI prompt and response parsing |
| `backend/src/app.js` | Express middleware setup |
| `backend/.env` | 🔑 API keys (never commit!) |
| `android/.../AdManager.kt` | AdMob integration |
| `android/.../TubeBoostViewModel.kt` | MVVM ViewModel |
| `android/.../RetrofitClient.kt` | Network client |
| `android/app/build.gradle` | BASE_URL + AdMob App ID |

---

## TROUBLESHOOTING

**"Cannot connect to backend"**
- Check BASE_URL in `app/build.gradle`
- For emulator: use `http://10.0.2.2:3000/`
- For physical device: use your machine's local IP

**"Groq API error"**
- Verify `GROQ_API_KEY` in `.env` is correct
- Check Groq console for usage limits: https://console.groq.com

**"Ads not showing"**
- Test ads only show in debug builds with official test IDs
- Real ads require approved AdMob account + real ad unit IDs
- AdMob approval can take 24–48 hours after sign-up

**"Gradle build fails"**
- File → Invalidate Caches / Restart
- Check JDK version: must be 17+
- Run `./gradlew clean assembleDebug` from terminal

**"Font not found"**
- Download Montserrat TTF files and place in `res/font/`
- Or ensure device has Google Play Services for downloadable fonts
