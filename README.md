# Drill

Scan a page of MCQs, the app reads each question and the answer mark, checks it online, teaches it aloud, then quizzes you. Sets are grouped by date and can be renamed.

## Get your free Gemini key
1. Open aistudio.google.com/apikey and sign in.
2. Create an API key and copy it.
3. Paste it in the app under Settings.

## Build the APK
1. Create a new GitHub repo and upload everything in this folder (keep the `.github` and `signing` folders).
2. Open the Actions tab, run "Build APK" (it also runs on every push to main).
3. When it finishes, open Releases (marked beta), download `app-debug.apk` and install it.

Updating: change `www/index.html`, push, download the new APK. It installs over the old one and keeps your sets.
