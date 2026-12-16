# Fibre Infrastructure Survey

Mobile-first, offline-first application for surveying fibre infrastructure across Units 3, 9, 12A, 12B and 12C.

## Current development build
- Responsive web/PWA interface.
- Inspection forms covering site details, fibre specifications, connectors, termination, redundancy, testing, defects and recommendations.
- Customer-readable fibre labels: Single Mode (SM) and Multi Mode (OM), with OS1/OS2 and OM1–OM5 grades.
- Inspection records stored locally in browser storage.
- Original photographs stored locally in IndexedDB, separate from GitHub.
- Photo library: open a saved photo, add/edit freehand marks, arrows and labels, then save annotations separately from the original.
- Export annotated image and JSON inspection-record backup.
- Service-worker app shell for repeat visits while offline after the app has been loaded online.
- Capacitor configuration and GitHub Actions workflow to build a debug APK artifact.

## Android APK build
The repository includes an automated GitHub Actions workflow:
1. Open the **Actions** tab in this repository.
2. Select **Build Android APK**.
3. Choose **Run workflow**.
4. When it completes, open the workflow run and download the `fibre-survey-debug-apk` artifact.
5. Extract the ZIP and install `app-debug.apk` on the Android phone. Android may ask you to allow installation from that source.

The workflow builds a **debug APK**, not a signed production release. The generated Android project is created during the workflow and is not committed to the repository.

## Important limitations
- The APK workflow has been added but its first run still needs to complete successfully before an installable APK can be confirmed.
- Google Drive OAuth, folder picker and automatic background synchronisation are not implemented yet.
- JSON export currently backs up inspection records only; photo blobs need a separate full backup/restore implementation.
- Browser storage can be cleared by the user, browser cleanup, or Android storage management. Do not rely on this build as the sole copy of operational survey data.
- Service-worker caching does not itself guarantee that the app's local data is synchronised or backed up.

## Run locally
Serve the repository over HTTPS or localhost (service workers do not run from `file://`). For a quick local test: `python -m http.server 8080`, then open `http://localhost:8080`.

## Storage and privacy
Application source code is in this GitHub repository. Inspection photos and annotations are stored locally in the browser's IndexedDB database on the device. The application does not send photographs or inspection data to GitHub. No Google Drive upload occurs until a separately configured Drive integration is added.

## Planned next
1. Full photo-and-record export/restore.
2. Google OAuth with a user-selected Drive folder, resumable background uploads over Wi-Fi or mobile data, duplicate prevention, retry and restore.
3. Native camera/gallery integration and signed APK.
4. Database migrations, authentication, PDF reporting, core-level inventory, topology diagrams and automated tests.
