# MethodMesh

MethodMesh is a free, open-source Android app and runtime for building research and fieldwork workflows. It connects protocols and forms to reusable methods that collect, transform, and check information from phone sensors, documents, images, NFC credentials, connected devices, online sources, and other apps, then returns structured results with the context needed to understand what happened. The same method can be started by a person, a form, a protocol, or a scheduled job.

![MethodMesh system overview](docs/assets/MethodMesh_Overview.png)

The aim is to give research teams one extensible place to assemble data capture, specialist tools, device interactions, and evidence of how work was done. MethodMesh is offline-first where the workflow allows it, and it keeps the method’s meaning separate from the screen, form, or device used to run it.

> **Work in progress — alpha release.** MethodMesh is being actively developed. Interfaces, capability contracts, data formats, and module names may change. It is intended for experimentation, development, and controlled field evaluation rather than unsupervised production use.

## One runtime, many entry points

MethodMesh is one shared runtime with many ways to start work. Someone can use the app directly, or an ODK/XLSForm, another Android app, a preset, a trigger, or a schedule can call the same public capability contract. The result can be returned to the caller with its files and execution context.

![MethodMesh runtime, capability modules, and entry points](docs/assets/showcase/methodmesh-runtime-entrypoints.png)

The point is not to replace every specialist tool. It is to give those tools a common place to run, a consistent way to exchange results, and a shared foundation for recording what happened.

## Why a shared capability layer matters

Research teams often need many small tools, but each additional app brings another codebase, deployment path, interface, and set of assumptions about evidence. MethodMesh groups reusable capabilities behind one runtime so that a workflow can add a method without creating another standalone app around it.

![The case for shared capability infrastructure](docs/assets/showcase/methodmesh-capability-infrastructure.png)

## How the pieces fit together

Research work is usually split across a protocol, a form, several small apps, a database, and a collection of audit notes. MethodMesh connects those parts through a shared language and a shared model of the things being observed.

The central principle is simple:

> **The protocol, the form, the action, the data, and the evidence should describe the same piece of work.**

```mermaid
flowchart LR
    P["Research protocol<br/>What the study is meant to do"]
    R["RIL<br/>Shared language for the work"]
    M["Methods<br/>How an action is carried out"]
    F["Forms and tools<br/>How people and devices interact"]
    D["Data<br/>People, visits, samples, readings, files"]
    E["Evidence<br/>What happened, when, where, and with which version"]

    P -->|describes the intended work| R
    R -->|requests| M
    R -->|connects to| F
    M -->|produces or changes| D
    F -->|collects| D
    M -->|leaves a record of| E
    D -->|is explained by| E
    E -->|supports review of| P
```

This is the top-level MethodMesh graph: RIL is the connecting language, not another separate application or form system.

## What MethodMesh can do

The repository currently includes capabilities for:

- **Research and field measurement:** sensors, calibrated scales, AprilTag distance and pose, aquatic fieldwork, surveying, astronomy, acoustics, electrical work, clinical instruments, and visual acuity.
- **Forms and workflows:** ODK/XLSForm integration, reusable presets, ordered protocols, schedules, widgets, sampling, scoring, question primitives, data tools, and conversions.
- **Documents and evidence:** document scanning and OCR, searchable PDFs, image redaction and highlighting, digital signing, trusted timestamps, NFC credential verification, attestation, reference material, and Paper Bridge for structured paper records.
- **Devices and communication:** ESP32/BLE sensors, ESP-NOW mesh transport, device provisioning, firmware installation, QR and barcode tools, Bluetooth inspection and printing, NFC, SMS, amateur radio, network tools, and Web Actions.
- **Language, media, and vision:** image and media capture, translation, speech transcription, ML Kit vision, live-stream translation, magnification, and media workflows.
- **Practical and experimental tools:** randomisation and chance tools, multi-counter, psychomotor vigilance, expenses, emergency tools, aviation, geocaching, music, GameDeck, Tamagotchi Lab, Signals, and time tools.

See the [module directory](app/src/main/java/com/example/methodmesh/modules/) for the current catalogue and module-owned documentation.

## A few example workflows

### Capture a field observation

1. An ODK form or operator starts a MethodMesh capability.
2. MethodMesh collects a reading, image, document, location, or other observation.
3. The capability returns useful named fields and any files.
4. The form keeps the fields it needs and can also keep the complete execution record.

### Run a multi-step protocol

1. A protocol selects an ordered set of capabilities or presets.
2. Each step receives the declared inputs and the previous step's available results.
3. The protocol can keep intermediate work temporary or save selected outputs.
4. The closeout can share, export, copy, or pass the final result onward.

### Work with a device

1. A device is registered and selected by its declared identity and capability.
2. MethodMesh communicates over the available local connection, such as BLE or ESP-NOW.
3. The result includes the useful reading plus the device and execution context needed to interpret it.

## The building blocks

### Capabilities

A capability is one independently callable operation with a stable method ID, declared inputs, outputs, settings, and maturity. Examples include `document.scan`, `image.redact`, `sensor.read`, `nfc_credential_verification`, and `random.number.generate`.

The same capability can be available from the dashboard, a preset, a protocol, a schedule, an ODK form, or another MethodMesh workflow. Those surfaces choose how to present or start the work; they do not invent a second version of the method.

### Presets

A preset stores a capability and chosen settings. It is the reusable version of a task such as “read the room sensor”, “redact this image”, or “sign this document”. A preset may run interactively or save its results to a log.

### Protocols

A protocol is an ordered chain of capabilities or presets. It describes a deliberate sequence of work and controls what happens to each step's result.

### Schedules

A schedule runs a capability, preset, protocol, form, notification, or other action at a defined time or after an event. Scheduled work can run headlessly when the capability has all the inputs and permissions it needs.

### Forms

ODK Collect can launch MethodMesh through the standard Android external-app boundary. Forms can call a capability, receive named return fields, and receive file attachments. For ordinary XLSForms, use the `method_id` and `input_*` form:

```text
com.example.methodmesh.EXECUTE_METHOD(
  method_id='random.number.generate',
  input_count='3',
  input_min='1',
  input_max='6',
  input_step='1',
  return_mode='fields'
)
```

The `input_` prefix belongs to the transport. The capability itself receives the canonical input name, such as `count`.

RIL — the Research Intent Language — is the more technical layer used to express that work. It describes what should happen, the context in which it should happen, the inputs and rules to use, and the result to return. The transport might be an Android intent or an ODK integration; the meaning stays the same. RIL can be supplied explicitly when a request needs to show its action, context, rules, and requested result together, but you do not need to write RIL to use MethodMesh from an ordinary form.

## Results and evidence

MethodMesh keeps the useful result in front and makes the supporting detail available when the workflow needs it.

- Named capability fields carry the result a person or form normally needs.
- `methodmesh_status` gives the shared execution outcome.
- `methodmesh_full_json` carries the complete execution and provenance envelope when a form or workflow chooses to retain it.
- Files are returned as real attachments, not merely as filenames or descriptions.

The full envelope records what ran, which application/module/capability version produced it, the caller and record context, execution timing, and available clock evidence. It does not automatically prove identity, authorship, legal validity, or that a caller-supplied ID is genuine. Those claims need the appropriate workflow, credential, signature, timestamp, or reconciliation step.

For the complete contract, see the [structured execution provenance](docs/METHODMESH_MASTER_BOOK.md#structured-execution-provenance) and [universal temporal provenance](docs/METHODMESH_MASTER_BOOK.md#universal-temporal-provenance) sections of the Master Book.

## Current areas of active development

Recent work has extended MethodMesh beyond the original collection and utility toolkit:

- evidence-first NFC credential verification and attestation workflows;
- in-app XLSForm compilation for NFC workflows;
- document scanning, OCR, and searchable PDF production;
- image redaction, highlighting, and inverse highlighting;
- media workflows and screen tools;
- multi-counter and richer protocol composition;
- policy-neutral time assurance and trusted timestamp support;
- ESP32 sensor providers and ESP-NOW field transport;
- improved module-owned forms, contracts, examples, and documentation.

These areas have different maturity levels. Check the module documentation before treating an experimental capability as suitable for a particular study or field deployment.

## Illustrative examples

These panels are examples of the kinds of capabilities and workflows MethodMesh can present. They are included as product illustrations, not claims about adoption by any organisation.

### 1. Capabilities across domains

![MethodMesh capabilities across domains](docs/assets/showcase/capabilities-by-domain.png)

### 2. Connected research workflows

![MethodMesh exemplar workflows](docs/assets/showcase/exemplar-workflows.png)

### 3. Privacy-sensitive data handling

![MethodMesh privacy capabilities](docs/assets/showcase/privacy-capabilities.png)

## Download

The latest alpha APK is available from the [GitHub Releases page](https://github.com/chrissyhroberts/MethodMesh/releases/latest). Releases are debug-signed and intended for sideloading, testing, and controlled field evaluation. Review the release notes and install only on devices where you are comfortable enabling an externally downloaded APK.

## Repository guide

- `app/src/main/java/com/example/methodmesh/core/` — shared runtime, data objects, artifacts, protocols, scheduling, and transport contracts.
- `app/src/main/java/com/example/methodmesh/modules/` — capability implementations, documentation, settings, and ODK examples.
- `app/src/main/java/com/example/methodmesh/ui/` — dashboard, Files, ODK catalogue, settings, and shared UI.
- `app/src/main/assets/methodmesh/` — packaged runtime indexes and generated assets.
- `firmware/` — ESP32 firmware and device/mesh development material.
- `docs/METHODMESH_MASTER_BOOK.md` — the canonical architecture, contracts, and governance reference.

Module-owned XLSForms and examples live beside the code that owns them. Generated catalogues are runtime indexes, not the source of truth.

## Documentation

Start with:

- [MethodMesh Master Book](docs/METHODMESH_MASTER_BOOK.md) — architecture, contracts, protocols, devices, RIL, provenance, and governance.
- [RIL reference](docs/reference/ril.html) — the Research Intent Language specification.
- [Module documentation](app/src/main/java/com/example/methodmesh/modules/) — capability-specific inputs, outputs, examples, and limitations.
- [Release notes](docs/) — version-specific changes and validation notes.

## Building

Open the project in Android Studio or run:

```bash
./gradlew :app:assembleDebug
```

The Android build is self-contained for the core app. ODK Central, KoboToolbox, device transports, and ESP32 workflows require their corresponding services, permissions, or physical hardware.

## License and project status

This repository is a working research and engineering project. Before using MethodMesh for consequential data collection, review the relevant capability documentation, maturity label, data-retention requirements, device assumptions, and evidence limitations.
