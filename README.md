# Fibre Infrastructure Survey

Mobile-first, offline-first application for surveying fibre infrastructure across Units 3, 9, 12A, 12B and 12C.

## Current development build
- Responsive web/PWA interface.
- Inspection forms covering site details, fibre specifications, connectors, termination, redundancy, testing, defects and recommendations.
- Customer-readable fibre labels: Single Mode (SM) and Multi Mode (OM), with OS1/OS2 and OM1–OM5 grades.
- Inspection records stored locally in browser storage.
- Original photographs stored locally in IndexedDB, separate from GitHub.
- Photo library: open a saved photo, add/edit freehand marks, arrows and labels, then save annotations separately from the original.
- Building plans: upload PDF, JPEG, PNG or WebP plans. PDF.js is bundled locally for offline rendering; open a PDF, switch between pages and draw cable routes, cabinets, arrows and labels directly over each rendered page. Per-page annotation layers are saved in IndexedDB and included in full backups. Export the entire PDF as a flattened, multi-page PDF with every page's annotations embedded in the page image; the original uploaded PDF remains unchanged. Exporting is offline and may create large files for high-resolution plans.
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

## Current limitations and release readiness
- The APK workflow has been added but its first run still needs to complete successfully before an installable APK can be confirmed.
- Android uses the system Storage Access Framework folder picker. If the Google Drive app exposes Drive locations to Android's picker, choose the required Drive folder there. No OAuth client is used by this app. Backups are manual JSON files, not continuous background synchronisation.
- Full JSON backup/restore includes inspection records, original photographs and annotation layers.
- Excel-compatible CSV export, print-to-PDF reporting and SVG route schematic export are available.
- Browser storage can be cleared by the user, browser cleanup, or Android storage management. Do not rely on this build as the sole copy of operational survey data.
- Service-worker caching does not itself guarantee that the app's local data is synchronised or backed up.

## Run locally
Serve the repository over HTTPS or localhost (service workers do not run from `file://`). For a quick local test: `python -m http.server 8080`, then open `http://localhost:8080`.

## Storage and privacy
Application source code is in this GitHub repository. Inspection photos and annotations are stored locally in the browser's IndexedDB database on the device. The application does not send photographs or inspection data to GitHub. No Google Drive upload occurs until a separately configured Drive integration is added.

## Remaining release requirements
1. Google Drive OAuth, folder selection and automatic background synchronisation require the customer's Google Cloud OAuth client ID, authorised origins/redirect configuration and consent-screen setup. No credentials are embedded in this repository.
2. The PDF report uses the Android/browser print dialog. The topology export is a route-register schematic, not a scale floor plan or CAD drawing.
3. Core-level inventory is engineer-entered and does not automatically certify continuity or optical performance.
4. This remains a debug APK. A signed production APK requires a release signing key and secure secret configuration.
