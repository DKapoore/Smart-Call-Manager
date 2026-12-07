# Smart Call Manager — Android Studio Project Guide (Hinglish)

Ye project **Google Stitch** ke sabhi 15 UI/UX screens ko faithful visual design ke saath ek production-ready **Android (Kotlin + Jetpack Compose + Material 3 + Room + DataStore + WorkManager)** app mein convert karta hai.

---

## 1. Technology Stack & Architecture

- **Language & UI:** Kotlin, Jetpack Compose, Material 3 (Light & Dark themes exact Stitch color tokens ke saath)
- **Architecture:** Clean MVVM (`presentation/theme`, `navigation`, `screens`, `components`, `viewmodel`, `repository`, `database`, `data`, `telephony`, `audio`, `permissions`, `services`, `utils`)
- **Database:** Room Database (`ScmDatabase` v2 with `MIGRATION_1_2`) — 8 relational entities:
  1. `SimConfigurationEntity` (`sim_configurations`)
  2. `ForwardingRuleEntity` (`forwarding_rules`)
  3. `VoiceMailSettingEntity` (`voicemail_settings`)
  4. `GreetingRecordingEntity` (`greeting_recordings`)
  5. `VoiceMessageEntity` (`voice_messages`)
  6. `CallHistoryEntity` (`call_history`)
  7. `ActivityLogEntity` (`activity_logs`)
  8. `AppSettingEntity` (`app_settings`)
- **Preferences:** Jetpack DataStore (`AppPreferencesDataStore`) — theme, onboarding, master automation aur default SIM restart ke baad bhi persist rehte hain.
- **Background Jobs:** WorkManager (`RuleScheduleWorker`) — active rule schedule verification ke liye.
- **Minimum Android Version:** **Android 10 (API 29)**, Target/Compile SDK **35**.
  - *Compatibility Note:* `TelephonyManager.sendUssdRequest` API 26+ par available hai aur `CallScreeningService` API 29+ par dual-SIM aur modern role handling ke saath stable hai. Android 13+ (API 33) par `POST_NOTIFICATIONS` runtime permission mangi jaati hai.

---

## 2. Sabhi 15 Implemented Stitch Screens

1. **Splash Screen** (`SplashScreen`)
2. **Onboarding** (`OnboardingScreen` — 3-step interactive walkthrough)
3. **Permission Setup** (`PermissionsScreen` — runtime permission rationale & grant buttons)
4. **Dashboard** (`DashboardScreen` — dark hero card, Dual SIM status, 2x2 stats, quick actions)
5. **Dual SIM Management** (`DualSimManagementScreen` — SIM 1 / SIM 2 carrier capabilities & default SIM)
6. **Call Forwarding Rules** (`SmartForwardingRulesScreen` — All Calls toggle, rule list, status chips, confirm delete)
7. **Add / Edit Forwarding Rule** (`AddEditRuleScreen` — phone validation, SIM select, priority, days/time schedule)
8. **Voice Mail Settings** (`VoiceMailSettingsScreen` — SIM 1/2 separate settings, beep preview, duration limits)
9. **Greeting Recording Screen** (`GreetingRecordingScreen` — real `MediaRecorder` mic capture, live waveform, script editor)
10. **Voice Mail Inbox** & **11. Voice Message Player** (`VoiceMessageInboxScreen` — search, filter chips, play/pause, seek ±10s, `1x/1.5x/2x` speed, callback dialer, share, delete)
11. **Call History** (`CallHistoryScreen` — search, date filters, Android Dialer callback + logging)
12. **Activity Logs** (`AutomationActivityLogsScreen` — filter by Successful/Pending/Failed/Unsupported + retry)
13. **Notifications** (`NotificationsScreen` — unread alerts & mark-all-read)
14. **Settings** (`SettingsScreen` — Light/Dark mode toggle, storage size, privacy policy, local backup)
15. **About App & System States** (`SystemStatesAboutScreen` — app info, Android limitations disclosure, Empty/Loading/Success/Error states)

---

## 3. Android Studio Setup & APK Build Steps

### Prerequisites
- **Android Studio Ladybug (2024.2+)** ya latest
- **JDK 17**
- **Android SDK 35** aur **Android Platform-Tools (`adb`)**

### Android Studio mein Open karna
1. Android Studio open karein → **File → Open** → is project folder ko select karein.
2. Gradle Sync complete hone dein (KSP Room schemas aur Compose dependencies download ho jaayengi).
3. Top bar mein apna Dual-SIM Android phone (USB Debugging ON) ya Emulator select karke **Run ▶** click karein.

### Windows Scripts (`BUILD.bat` & `INSTALL.bat`)
Command Prompt / Terminal mein project root folder se:
- **Debug APK build karne ke liye:**
  ```bat
  BUILD.bat
  ```
- **Signed Release APK build karne ke liye:**
  ```bat
  BUILD.bat release
  ```
- **Phone par install aur launch karne ke liye:**
  ```bat
  INSTALL.bat
  ```
  *(Release APK ke liye: `INSTALL.bat release`)*

### Signed Release Keystore Setup (`keystore.properties`)
Production release APK sign karne ke liye project root mein `keystore.properties` file banayein (**git mein kabhi commit na karein**):

```properties
storeFile=release.jks
storePassword=YOUR_KEYSTORE_PASSWORD
keyAlias=smartcallmanager
keyPassword=YOUR_KEY_PASSWORD
```

Naya keystore generate karne ka command:
```bash
keytool -genkey -v -keystore app/release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias smartcallmanager
```

---

## 4. Important Android & Carrier Limitations (Honest Technical Disclosure)

1. **Per-Caller Selective Forwarding (Android OS Restriction):**
   - Stock Android par koi bhi normal third-party app `CallScreeningService` ke zariye kisi already-ringing cellular call ko caller number ke base par kisi doosre number par redirect **nahi** kar sakta.
   - App sirf official Android `TelephonyManager.sendUssdRequest` (carrier-wide unconditional forwarding `*21*<number>#`) use karta hai, aur jab tak carrier network khud confirmation response na de, kabhi "Confirmed" status show nahi karta.
   - Selective caller routing ke liye `telephony/SipPbxIntegration.kt` mein **`SipPbxForwardingGateway`** interface ready hai jise aap apne Asterisk / FreePBX / Twilio / Cloud Telephony server se connect kar sakte hain.

2. **Caller-Side Voicemail Recording (Android OS Restriction):**
   - Android security sandbox third-party apps ko cellular call auto-answer karke remote caller ki voice record karne ki permission nahi deta.
   - **Local Greeting Recording** (`GreetingAudioRecorder`), **Greeting Preview**, **Beep Preview** (`BeepToneGenerator`), aur **Voice Message Player** (`VoiceMessagePlayer`) 100% real Android audio APIs par on-device kaam karte hain.
   - Live incoming caller voicemail capture karne ke liye **`VoicemailBackendGateway`** (`telephony/SipPbxIntegration.kt`) ko Carrier Visual Voicemail (OMTP VVM) ya SIP/PBX server se integrate karna hoga. Jab tak backend configured nahi hai, inbox mein sample entries clearly **"Demo Sample"** ke roop mein labeled rehti hain.

3. **Indian Carriers (Airtel / Jio / Vi):**
   - Kuch prepaid plans ya VoLTE/IMS profiles par USSD forwarding codes (`*21*...#`) carrier side se reject ya unsupported ho sakte hain. Aise cases mein app exact carrier response **Activity Logs** mein record karta hai.

---

## 5. QA Testing Checklist (Phone par Verify Karein)

- [ ] **Fresh Launch:** Splash → 3-step Onboarding → Permissions screen smoothly navigate ho.
- [ ] **Restart Persistence:** Dark Mode toggle karein, ek new rule add karein, app force-close karke dubara open karein — theme aur rule dono saved hone chahiye.
- [ ] **Dual SIM Detection:** `READ_PHONE_STATE` grant karne ke baad Dual SIM Management mein real SIM 1 / SIM 2 carrier details aur default SIM switch verify karein.
- [ ] **Rule Validation & Confirm Delete:** Invalid phone number par validation message aaye; delete button press karne par confirmation dialog aaye.
- [ ] **Greeting Recorder:** Microphone permission grant karke SIM 1 aur SIM 2 ke liye alag greetings record, preview, save aur reset karein.
- [ ] **Voice Inbox Player:** Search, filter chips (Unread / SIM 1 / SIM 2 / Important), play/pause, seek slider, `-10s/+10s`, speed (`1x/1.5x/2x`), aur Call Back (Android Dialer launch) verify karein.
- [ ] **Small Screen Check:** 360dp width phone par kisi bhi screen mein horizontal overflow ya clipped text na ho.
