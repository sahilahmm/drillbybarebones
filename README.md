# Drill

Scan a page of MCQs. Text is read on the phone with Google ML Kit (no internet, no key), answers are read from the marks on the right side, and the phone speaks each question. Sets are grouped by date and can be renamed.

## Build the APK
1. Create a new GitHub repo and upload everything in this folder (keep the `.github` and `signing` folders).
2. Open the Actions tab, run "Build APK" (it also runs on every push to main).
3. When it finishes, open Releases (marked beta), download `app-debug.apk` and install it.

Updating: change `www/index.html`, push, download the new APK. It installs over the old one and keeps your sets.
