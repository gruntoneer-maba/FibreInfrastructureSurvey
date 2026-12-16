# Fibre Infrastructure Survey

Mobile-first, offline-first survey application for Units 3, 9, 12A, 12B and 12C.

## Planned capabilities
- Customer-friendly fibre labels: Single Mode (SM), Multi Mode (OM), OS1/OS2 and OM1–OM5.
- Cabinet, cable, core, connector, termination, route and test registers.
- Photograph capture, annotation and association with survey records.
- Primary/secondary physical path assessment and fault register.
- Offline-first local records, export/import backups, and installable PWA.
- Capacitor Android packaging and Google Drive OAuth/background sync are subsequent milestones.

## Development status
The repository is being scaffolded. Until durable attachment storage, Google Drive synchronisation, authentication and restore testing are implemented, treat this as a development build and export backups regularly.

## Run locally
Serve the repository root over HTTP, for example: `python -m http.server 8080`, then open `http://localhost:8080`.

## Data security
This repository is currently **public**. Change it to **Private** before committing customer site details, photographs, network diagrams, credentials or other sensitive operational information.
