# MethodMesh v2.16.0 — Alpha

Released 2026-12-05. App version 2.16.0 (version code 18). This release includes a debug-signed APK for sideloading and controlled field evaluation.

## Research language and shared execution model

- Refreshes the project README around MethodMesh's central idea: one shared language connecting protocols, forms, methods, data, and evidence.
- Clarifies the relationship between RIL requests, capability contracts, ODK forms, protocols, results, and execution provenance.
- Extends the shared output and software-provenance handling used by native, protocol, and ODK workflows.
- Adds policy-neutral time-assurance support and keeps timing evidence distinct from claims of trusted civil time.

## Fieldwork, forms, and evidence

- Expands document scanning with searchable PDFs, OCR outputs, attachment handling, and documented timestamp-proof options.
- Extends image redaction with grid-input fixes, highlight mode, inverse highlighting, and updated ODK examples.
- Adds and refines NFC credential verification, issuer identity, protocol NFC workflows, and evidence-first attestation integration.
- Adds the in-app NFC XLSForm compiler and updates its authoring and validation behaviour.
- Improves multi-counter, QR, trusted timestamp, media, expenses, paper-form, and other committed workflow surfaces.
- Keeps module-owned forms, contracts, examples, and generated indexes aligned with their owning capabilities.

## Devices, communication, and practical tools

- Integrates the ESP-NOW field transport and mesh controls with the MethodMesh device and sensor model.
- Expands ScreenTools with capture, selection, OCR, visual extraction, image cropping, and workflow dashboard support.
- Consolidates and documents a wider set of field, science, communication, language, media, and practical capabilities.

## Validation

- Adds or updates unit and integration coverage for document-scanner ODK contracts, multi-counter state, software provenance, media, and related workflows.
- Debug APK build and focused tests: see the release validation results recorded with the release commit.

The APK is debug-signed and intended for development, testing, and controlled field evaluation.
