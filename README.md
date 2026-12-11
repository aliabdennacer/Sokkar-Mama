# سكّر ماما · Sokkar Mama

An Android app that helps a Moroccan mom live with diabetes, in **Darija, by voice**.

## What it does

**For Mom (Arabic script, right-to-left, big text, everything can be heard)**
- **Ask about food by voice** in Darija ("واش نقدر ناكل الكسكسو؟") and get 🟢 كولي / 🟡 غير شوية / 🔴 بلاش with a reason and a healthier swap, read aloud.
- **Food table** with glycemic index for fruits, vegetables and legumes, searchable by voice.
- **Medicine reminders** on the clock (08:00, 14:00…), full-screen alarm, "شربتو" button, snooze, a second reminder after 30 min, refill warning.
- **Sugar log** with a big keypad, before/after meal, and a **low-sugar help** screen (steps + 15-min timer + call family).
- **Her week**, **daily habits** (walk, water, foot check), **atay sugar tracker**, **healthier Moroccan dishes**.

**For the family (English, behind a PIN)**
- Long-press the greeting on Home → PIN → Settings.
- Medicines (name, dose as prescribed, times, with/before/after meal, tablets left), sugar limits, tea target, family numbers, text size, voice speed, re-run the voice test, test a reminder.

**Onboarding voice test**: Mom repeats 8 Darija phrases; the app scores how well the speech engine understood her accent.

## Get the APK (no coding needed)

Download the latest debug build directly on the phone:
**https://github.com/aliabdennacer/Sokkar-Mama/releases/download/debug-latest/SokkarMama-debug.apk**

Open it and install (allow "Install unknown apps" for your browser or Files app).
Every push to `main` rebuilds the APK and replaces this pre-release.

## Phone requirements
- Android 8.0 or newer.
- Google speech services with Arabic voice input, and an Arabic text-to-speech voice
  (Settings → System → Languages → Text-to-speech). The app uses `ar-MA` and falls back to Arabic.
- Allow microphone and notifications when asked. On Android 14, allow full-screen alarms for the app if prompted.

## Important
The food verdicts, glycemic index values, low-sugar steps and limits are **general guidance**.
Review them with Mom's doctor or a dietitian before using the app for real, and set the limits in Settings with her doctor.
GI values come from published tables (Harvard Health / University of Sydney); dates in particular vary a lot by variety.

## Tech
Kotlin · Jetpack Compose · Material 3 · Navigation Compose · Android SpeechRecognizer + TextToSpeech · AlarmManager.
Data is stored on the phone only (SharedPreferences). Source: `app/src/main/java/com/sokkarmama/app`.

### Next steps (not built yet)
- Cloud speech models (Gemini, Whisper, a Darija-tuned model) compared in the voice test.
- Sending missed-medicine and low-sugar alerts to the family's phones (needs a small backend, e.g. Firebase).
- Glucose-meter photo reading (OCR), plate and barcode scanning, food photos, caregiver dashboard app.
