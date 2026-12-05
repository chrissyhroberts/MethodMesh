---
title: "MethodMesh Master Book"
subtitle: "Canonical architecture, capability runtime, integration, UX and review standard"
date: "2026-09-25"
---

Version: v1.31
Status: FINAL - canonical project-wide documentation
Last updated: 2026-10-28 (file-bearing native Share compatibility erratum; edition remains v1.31)
Authority: sole normative project-wide MethodMesh documentation resource

This edition consolidates the previously separate Master Book, architecture and conceptual specifications, capability-writing guidance, module-review manual, UI/UX standards, ODK/XLSForm integration guidance, provider notes, scheduling guidance, testing guidance and current project-wide implementation doctrine into one resource.

This edition also absorbs the **Instrument Dashboard UI standard** into the canonical Master Book. Instrument-like capabilities may use dense, capability-owned and full-bleed working surfaces when that better serves the task, while preserving the same canonical method, settings, working-result/Commit lifecycle, result-action, preset/protocol and ODK/external contracts. Standalone instrument-dashboard notes may remain as module-local implementation snapshots, but they are not separate project-wide authorities.

This edition further clarifies that instrument density must not be achieved through microscopic typography or undersized touch controls. Where viewport space is available, MethodMesh should spend it on legibility, touchability and stable readouts before adding decorative whitespace or further compressing the interface.

Where older project-wide MethodMesh documents conflict with this book, this book takes precedence. Older documents may be retained in the repository archive for provenance and history, but they are not active authorities.

This edition also establishes the **MethodMesh Field Transport** abstraction above the current ESP-NOW implementation. ESP-NOW remains the first concrete field-radio provider; the transport-neutral identity, traffic-class, routing, durability, crypto-agility and stream boundaries defined here are intended to prevent later LoRa, LAN, Internet, satellite or other field links from requiring another application-wide transport rewrite. A future-facing hook in this book is not a claim that the corresponding provider or feature is already implemented.

This edition also makes preset execution behaviour and the composable scheduler first-class shared contracts. Preset configuration, presentation mode, completion action and returned-data scope are separate concerns. Schedules own **when** an action happens; presets and protocols own **what** happens. Interactive and background execution are both valid where the capability contract supports them, and scheduled interactive work is transient: after completion MethodMesh returns the user to the launch origin rather than claiming the foreground.

This edition also establishes **Clock Assurance** as a shared core service for security-, validity- and audit-sensitive uses of time. Android wall time is treated as an observation rather than inherently trusted time. Externally validated time evidence may establish a bounded trusted anchor which advances only through same-boot monotonic elapsed time; uncertainty, reboot boundaries, wall-clock divergence and rollback are explicit rather than silently collapsed into a single timestamp.

This edition further makes **temporal provenance a universal property of the canonical FULL execution envelope**. Every generated `methodmesh_full_json` records the policy-neutral Clock Assurance evidence available at that execution. Capabilities whose result materially depends on time record any explicit temporal policy and decision separately; ordinary capabilities do not acquire a hidden freshness/acceptance policy merely because their audit sidecar contains clock evidence.


This edition also strengthens **global execution provenance for ALCOA+ interpretation**. The canonical FULL envelope now separates caller-declared record/actor context from independently authenticated evidence, preserves subject, operator and data-originator roles without conflating them, and records a request-to-completion monotonic execution interval. The envelope provides evidence that may support ALCOA+ assessment; it does not itself assert regulatory compliance. System-level properties such as completeness, consistency, endurance/retention and availability remain responsibilities of the wider data platform and archive.

This edition also makes **software identity visible and auditable**. Every module and independently callable capability exposes a version and canonical maturity state; shared UI renders the same metadata used by execution infrastructure. The canonical FULL envelope freezes the module/capability identity, version and maturity that actually produced the execution, so a later app upgrade cannot rewrite historical software provenance. Workbench now owns the inspection/control surface for shared Clock Assurance, while Home may expose a discreet policy-neutral recency indicator that links to that inspector.

This edition also establishes **MethodMesh Devices** as the project-wide physical-instrument architecture. Physical devices are capability providers rather than a separate execution system. A device may run MethodMesh-native firmware, ESPHome, adapted third-party firmware or expose an existing instrument through a protocol adapter. Device design, exact build resolution, firmware packages, installation events and physical device instances are separate artefacts; transport media are distinct from application protocols; firmware integrity, package authenticity, device authentication and attestation are distinct trust properties. ESP32 and ESPHome are the first broad implementation platform, not the architectural boundary.

This edition also formalises **evidence-first NFC credential assurance** and quiet Clock Assurance refresh. NFC field verification proves the credential signature and PIN and records the actual issuer identity; study authorisation is a later registry/reconciliation decision rather than an ordinary field-device allow-list decision. The canonical issuer identity is the full SHA-256 fingerprint of the issuer public key encoding, with the short key ID retained only for display/backwards compatibility. Workbench exposes a copyable public issuer certificate/bundle for provisioning-device registration. Clock Assurance may refresh opportunistically on app open and periodically in the background using network-constrained Android scheduling; an offline device waits quietly for connectivity and keeps its prior evidence rather than notifying the user or promoting wall time.

This edition additionally defines the **MethodMesh Devices ↔ MethodMesh Field Transport bridge**. Capability-providing field nodes use a canonical `methodmesh.mft-device/v1` Device Adapter protocol over the existing transport runtime; stable Device IDs and capability contracts remain above radio routes, while pure relays/gateways remain transport infrastructure. Device endpoint security is explicitly separate from both ESP radio membership credentials and the existing phone-to-phone field-group key.

# Contents

- [1. MethodMesh in one page](#1-methodmesh-in-one-page)
- [2. Authority, normative language and documentation governance](#2-authority-normative-language-and-documentation-governance)
  - [2.1 Sole project-wide authority](#21-sole-project-wide-authority)
  - [2.2 Normative language](#22-normative-language)
  - [2.3 Authority below the Master Book](#23-authority-below-the-master-book)
  - [2.4 Documentation lifecycle](#24-documentation-lifecycle)
- [3. Identity and product character](#3-identity-and-product-character)
- [4. Top-level app model](#4-top-level-app-model)
  - [Dashboard](#dashboard)
  - [Presets](#presets)
  - [Protocols](#protocols)
  - [Capabilities](#capabilities)
  - [ODK Forms](#odk-forms)
  - [Workbench](#workbench)
  - [Devices / Device Manager](#devices--device-manager)
  - [Settings](#settings)
  - [Widgets](#widgets)
- [4A. Getting started and installation](#4a-getting-started-and-installation)
  - [Choose an entry point](#choose-an-entry-point)
  - [A normal native run](#a-normal-native-run)
  - [Build from source](#build-from-source)
  - [Development-device smoke check](#development-device-smoke-check)
- [5. The golden rule](#5-the-golden-rule)
- [5A. Conceptual and architectural foundation](#5a-conceptual-and-architectural-foundation)
  - [Scientific model](#scientific-model)
  - [Conceptual layers](#conceptual-layers)
  - [Architectural principles](#architectural-principles)
  - [Core implementation components](#core-implementation-components)
- [6. Capability module contract](#6-capability-module-contract)
  - [Auto-discovery](#auto-discovery)
  - [Module-owned metadata](#module-owned-metadata)
  - [Version and maturity identity](#version-and-maturity-identity)
  - [Status and connectivity metadata](#status-and-connectivity-metadata)
  - [Canonical capability contract](#canonical-capability-contract)
  - [Icon key](#icon-key)
- [7. Capability lanes](#7-capability-lanes)
  - [Explicit tags are authoritative](#explicit-tags-are-authoritative)
  - [Incoming prototype](#incoming-prototype)
  - [Development](#development)
  - [Experimental](#experimental)
  - [Production](#production)
  - [Workbench](#workbench)
- [8. Settings and runtime inputs](#8-settings-and-runtime-inputs)
  - [Fixed, runtime and operational inputs](#fixed-runtime-and-operational-inputs)
  - [Preset authoring](#preset-authoring)
- [9. Native run UX](#9-native-run-ux)
  - [Capability-owned, relevant UI](#capability-owned-relevant-ui)
  - [Instrument dashboard UI standard](#instrument-dashboard-ui-standard)
  - [Live current result](#live-current-result)
  - [Runtime output projection](#runtime-output-projection)
  - [Tap-to-copy invariant](#tap-to-copy-invariant)
  - [Commit is the finalisation boundary](#commit-is-the-finalisation-boundary)
  - [Sharing and saving after Commit](#sharing-and-saving-after-commit)
  - [Origin-aware Home, Done and closeout](#origin-aware-home-done-and-closeout)
  - [Native run requirements](#native-run-requirements)
  - [Destructive actions](#destructive-actions)
- [10. ODK/XLSForm contract](#10-odkxlsform-contract)
  - [ODK capability parity](#odk-capability-parity)
  - [Direct and interactive ODK acquisition](#direct-and-interactive-odk-acquisition)
  - [ODK Integration Card](#odk-integration-card)
  - [Namespaces and XLSForm groups](#namespaces-and-xlsform-groups)
  - [Flat + full JSON](#flat-full-json)
  - [Binary artefacts and ODK attachments](#binary-artefacts-and-odk-attachments)
  - [No MethodMesh storage on ODK return](#no-methodmesh-storage-on-odk-return)
  - [Browser/Enketo external call-out bridge](#browserenketo-external-call-out-bridge)
  - [ODK Forms library ownership and discovery](#odk-forms-library-ownership-and-discovery)
  - [ODK Central rapid-test deployment](#odk-central-rapid-test-deployment)
  - [Kobo rapid-test deployment](#kobo-rapid-test-deployment)
  - [XLSForm batch validation](#xlsform-batch-validation)
    - [MethodMesh XLSForm naming convention](#methodmesh-xlsform-naming-convention)
    - [Reviewed 2026-09-07 module XLSForm baseline](#reviewed-2026-09-07-module-xlsform-baseline)
  - [Deployment diagnostics](#deployment-diagnostics)
- [11. Output contract](#11-output-contract)
  - [Cross-surface output invariant](#cross-surface-output-invariant)
  - [Core result](#core-result)
  - [Audit/ALCOA+ evidence](#auditalcoa-evidence)
  - [Full JSON](#full-json)
  - [Software execution provenance](#software-execution-provenance)
  - [Universal temporal provenance](#universal-temporal-provenance)
  - [Hashes](#hashes)
- [12. Capability closeout, protocols and schedules](#12-capability-closeout-protocols-and-schedules)
  - [Single native preset](#single-native-preset)
  - [Protocol step](#protocol-step)
  - [Final protocol result](#final-protocol-result)
  - [Schedules](#schedules)
  - [Scheduler shared-runtime contract](#scheduler-shared-runtime-contract)
- [13. Presets, protocols and pipes](#13-presets-protocols-and-pipes)
- [14. Online data and APIs](#14-online-data-and-apis)
  - [Bundled APIs](#bundled-apis)
  - [Location privacy](#location-privacy)
  - [Credentials](#credentials)
  - [RSS/Atom](#rssatom)
- [15. Offline-first rule](#15-offline-first-rule)
  - [Downloaded offline resources versus disposable cache](#downloaded-offline-resources-versus-disposable-cache)
- [16. Shared device services](#16-shared-device-services)
  - [ML Kit language packs](#ml-kit-language-packs)
  - [Future map tiles](#future-map-tiles)
  - [Clock assurance](#clock-assurance)
- [16A. Shared Android capability surfaces](#16a-shared-android-capability-surfaces)
- [17. Location tools](#17-location-tools)
  - [Plus Code capture](#plus-code-capture)
  - [GPS target navigator](#gps-target-navigator)
- [18. MethodMesh Devices and physical instrumentation](#18-methodmesh-devices-and-physical-instrumentation)
  - [18.1 Scope and architectural rule](#181-scope-and-architectural-rule)
  - [18.2 Integration classes](#182-integration-classes)
  - [18.3 Core artefacts](#183-core-artefacts)
  - [18.4 Device Definition](#184-device-definition)
  - [18.5 Resolved Device Lock](#185-resolved-device-lock)
  - [18.6 Catalogues and semantic validation](#186-catalogues-and-semantic-validation)
  - [18.7 Firmware providers and build model](#187-firmware-providers-and-build-model)
  - [18.8 ESPHome integration](#188-esphome-integration)
  - [18.9 Transport model](#189-transport-model)
  - [18.10 Native Android USB installation](#1810-native-android-usb-installation)
  - [18.11 Identity, provisioning and trust](#1811-identity-provisioning-and-trust)
  - [18.12 Device Registry and lifecycle](#1812-device-registry-and-lifecycle)
  - [18.13 Runtime adapters and capability execution](#1813-runtime-adapters-and-capability-execution)
  - [18.13A MethodMesh Devices over MethodMesh Field Transport](#1813a-methodmesh-devices-over-methodmesh-field-transport)
  - [18.14 Calibration](#1814-calibration)
  - [18.15 Sentinel and provenance](#1815-sentinel-and-provenance)
  - [18.16 Reference devices](#1816-reference-devices)
  - [18.17 Implementation sequence and acceptance test](#1817-implementation-sequence-and-acceptance-test)
  - [18.18 Normative core JSON Schema](#1818-normative-core-json-schema)
  - [18.19 Architectural invariants](#1819-architectural-invariants)
- [19. Attestation and audit commitments](#19-attestation-and-audit-commitments)
  - [attestation.create](#attestationcreate)
  - [NFC credential evidence, issuer identity and central reconciliation](#nfc-credential-evidence-issuer-identity-and-central-reconciliation)
  - [Commitment recipe](#commitment-recipe)
  - [Trusted timestamp](#trusted-timestamp)
- [20. Documentation rules](#20-documentation-rules)
  - [Example XLSForms](#example-xlsforms)
- [20A. Module Review and Refresh Standard](#20a-module-review-and-refresh-standard)
  - [Module Reviewer role](#module-reviewer-role)
  - [Review input](#review-input)
  - [Preserve established contracts](#preserve-established-contracts)
  - [Capability inventory](#capability-inventory)
  - [Canonical surface parity review](#canonical-surface-parity-review)
  - [Native UX review](#native-ux-review)
  - [Working result and Commit review](#working-result-and-commit-review)
  - [Tap-to-copy review](#tap-to-copy-review)
  - [Preset review](#preset-review)
  - [Protocol review](#protocol-review)
  - [ODK/XLSForm review](#odkxlsform-review)
  - [Widget/schedule review](#widgetschedule-review)
  - [Media/maps review](#mediamaps-review)
  - [Persistent-state review](#persistent-state-review)
  - [Module-local ownership review](#module-local-ownership-review)
  - [Shared-framework changes](#shared-framework-changes)
  - [Handoff structure](#handoff-structure)
  - [Review severity](#review-severity)
  - [Review passes](#review-passes)
  - [Documentation update during review](#documentation-update-during-review)
  - [Example XLSForms during review](#example-xlsforms-during-review)
  - [Do not over-redesign](#do-not-over-redesign)
  - [Definition of Done](#definition-of-done)
  - [Required final self-review](#required-final-self-review)
  - [Required module-review response format](#required-module-review-response-format)
- [21. Testing rules](#21-testing-rules)
  - [Cross-surface parity tests](#cross-surface-parity-tests)
  - [XLSForm validation tests](#xlsform-validation-tests)
- [22. Build, release and git hygiene](#22-build-release-and-git-hygiene)
  - [Dirty worktree rule](#dirty-worktree-rule)
  - [Destructive cleanup](#destructive-cleanup)
- [23. Third-party and attribution rules](#23-third-party-and-attribution-rules)
- [24. Implementation status and roadmap](#24-implementation-status-and-roadmap)
  - [24.1 Status is dynamic](#241-status-is-dynamic)
  - [24.2 Project-wide roadmap directions](#242-project-wide-roadmap-directions)
  - [24.3 Capability packaging direction](#243-capability-packaging-direction)
  - [24.4 Known cross-project implementation gaps](#244-known-cross-project-implementation-gaps)
- [25. Troubleshooting and diagnostic reasoning](#25-troubleshooting-and-diagnostic-reasoning)
  - [A capability exists but is missing from a surface](#a-capability-exists-but-is-missing-from-a-surface)
  - [ODK returns the wrong fields](#odk-returns-the-wrong-fields)
  - [An XLSForm will not validate/upload](#an-xlsform-will-not-validateupload)
  - [Binary output cannot be opened](#binary-output-cannot-be-opened)
  - [Done goes to the wrong place](#done-goes-to-the-wrong-place)
  - [A module is present in source but not Production](#a-module-is-present-in-source-but-not-production)
  - [Documentation conflicts](#documentation-conflicts)
- [26. Contributor/AI-chat quick rules](#26-contributorai-chat-quick-rules)
- [27. The MethodMesh taste test](#27-the-methodmesh-taste-test)
- [28. Normative requirement register](#28-normative-requirement-register)
  - [Documentation](#documentation)
  - [Architecture](#architecture)
  - [Capability](#capability)
  - [Surfaces](#surfaces)
  - [UX](#ux)
  - [Safety](#safety)
  - [ODK](#odk)
  - [XLSForm](#xlsform)
  - [Outputs](#outputs)
  - [Offline](#offline)
  - [Online data](#online-data)
  - [Android surfaces](#android-surfaces)
  - [Preset execution](#preset-execution)
  - [Protocols](#protocols)
  - [Scheduling](#scheduling)
  - [Modules](#modules)
  - [Review](#review)
  - [Testing](#testing)
- [29. Source-specification reconciliation notes](#29-source-specification-reconciliation-notes)
- [30. Absorbed conceptual and interoperability specifications](#30-absorbed-conceptual-and-interoperability-specifications)
- [Appendix A. MethodMesh Philosophy (absorbed source v0.01)](#appendix-a-methodmesh-philosophy-absorbed-source-v001)
- [Appendix B. MethodMesh Conceptual Model (absorbed source v0.03)](#appendix-b-methodmesh-conceptual-model-absorbed-source-v003)
- [Appendix C. MethodMesh Architecture Standard (absorbed source v1.02)](#appendix-c-methodmesh-architecture-standard-absorbed-source-v102)
- [Appendix D. Canonical JSON Object Model (absorbed current source labelled v0.02)](#appendix-d-canonical-json-object-model-absorbed-current-source-labelled-v002)
- [Appendix E. Research Intent Language - RIL (absorbed source v0.03)](#appendix-e-research-intent-language-ril-absorbed-source-v003)
- [Appendix F. RIL Core Verbs (absorbed source v0.02)](#appendix-f-ril-core-verbs-absorbed-source-v002)
- [Appendix G. Entity Registry (absorbed source v0.02)](#appendix-g-entity-registry-absorbed-source-v002)
- [Appendix H. Observation Registry (absorbed source v0.01)](#appendix-h-observation-registry-absorbed-source-v001)
- [Appendix I. Assertion Registry (absorbed source v0.02)](#appendix-i-assertion-registry-absorbed-source-v002)
- [Appendix J. Intent Registry (absorbed source v0.02)](#appendix-j-intent-registry-absorbed-source-v002)
- [Appendix K. Trait Registry status](#appendix-k-trait-registry-status)
- [Appendix L. v1.06 documentation consolidation record](#appendix-l-v106-documentation-consolidation-record)
- [Appendix M. Version history](#appendix-m-version-history)

# 1. MethodMesh in one page

MethodMesh is an offline-first Android toolbox and capability runtime.

It has two jobs:

1. Let a person do useful field tasks directly on a phone.

2. Let external systems such as ODK/XLSForm, presets, protocols, schedules and widgets

call those same tasks through a consistent capability contract.

The product rule is:

Do stuff. Return the beef, keep the salad available when explicitly
wanted.

“Beef” means the main useful result:

barcode text; translated text; redacted image; searchable PDF and OCR
text; Plus Code; temperature/humidity; navigation result; selected scale
value; signed attestation hash.

“Salad” means metadata, provenance, diagnostics, raw JSON, manifests,
traces, internal IDs and audit fields. These matter, but they should not
dominate the everyday native UI.

# 2. Authority, normative language and documentation governance

## 2.1 Sole project-wide authority

**MM-DOC-001.** This Master Book is the sole normative project-wide documentation resource for MethodMesh.

Project-wide architecture, UX, integration, transport, ODK/XLSForm, module-authoring, module-review, testing, release and interoperability doctrine belongs here. Do not create a new standalone project-wide manual when the material can be maintained in this book.

The maintained documentation model is:

```text
README.md
    -> short project introduction and pointer to this book

docs/MethodMesh_Master_Book.md
    -> all normative project-wide doctrine

app/src/main/java/com/example/methodmesh/modules/<module>/docs/
    -> module-specific implementation docs, validation notes and XLSForms

docs/archive/
    -> superseded/historical project-wide material
```

Module-local documentation is authoritative only for facts specific to that module: its method IDs, settings, outputs, hardware requirements, examples, validation state and implementation notes. Module docs do not override this book's cross-project architecture.

Generated HTML, documentation-site pages, packaged runtime assets, copied reference libraries and build outputs are projections, not independent sources of truth.

## 2.2 Normative language

Within this book:

- **MUST / MUST NOT** identifies a conformance requirement.
- **SHOULD / SHOULD NOT** identifies a strong default that may be departed from for a documented reason.
- **MAY** identifies an optional pattern.
- Sections explicitly labelled **Informative**, **Roadmap** or **Open question** are not conformance requirements.

Requirement IDs such as `MM-CAP-003` are stable references for reviews, tests and migration reports. The prose remains normative even where an individual sentence has not been assigned an ID.

## 2.3 Authority below the Master Book

When implementation evidence conflicts with this book, treat the discrepancy as a defect or a proposed architectural change; do not silently redefine the standard from current behaviour.

For module-local facts, use this order:

1. this Master Book for project-wide rules;
2. current source and tests for implementation facts;
3. the owning module's current `docs/` material;
4. release notes and roadmap notes as historical/status context;
5. archived specifications and prototype handoff notes as historical context only.

A newer deliberate architectural decision should be incorporated into this book before it becomes the new project-wide standard.

## 2.4 Documentation lifecycle

**MM-DOC-002.** Every documentation-like artefact has one conceptual home:

- **A - project-wide:** useful normative content belongs in this Master Book;
- **B - module-owned:** it belongs under the owning module's `docs/` directory;
- **C - archive/legacy/irrelevant projection:** it is historical, superseded, duplicated, generated, runtime-projected or otherwise not an active documentation authority.

Class C does not mean "delete the file". Runtime assets and generated outputs may need to remain physically present. Classification and filesystem disposition are separate decisions.

**MM-DOC-003.** Project-wide updates modify this book. Module-specific updates modify the owning module's docs. Superseded project-wide material is archived rather than kept as a competing standard.

# 3. Identity and product character

MethodMesh should feel:

practical; minimal; focused; modular; reliable; field-ready.

The visual identity is:

MethodMesh; “Do Stuff”; clean cards; restrained typography;

one accent colour; clear MethodMesh-styled icons; no unnecessary
verbosity.

The native app should feel like a toolbox, not a database management
platform.

When run natively, a user often wants to:

scan something; translate something; redact and share a photo; capture a
location; read a sensor; toss a coin; launch a preset from a widget; get
a result and leave.

Do not force database/storage/audit concepts into that path unless the
user asks for them.

# 4. Top-level app model

The app is organised around:

Dashboard; Capabilities; Presets; Protocols; ODK Forms; Workbench; Device registry; Settings; Widgets.

## Dashboard

### Dashboard result interaction

The dashboard is the operational control centre for MethodMesh. It
should make useful outputs immediately actionable while still providing
fast access to the underlying capability when more control is needed.

Any dashboard value that is meaningfully calculated or returnable should
support direct tap-to-copy. The clipboard payload is the primary useful
value — the beef — rather than the card label, field name or decorative
presentation.

- Plus Code: copy only the Plus Code, not text such as “Plus Code:
  8FVC9G8F+6W”.

- Temperature, dew point, humidity, distance and similar scalar results:
  tapping the displayed result copies the useful value.

- Where a result naturally supports Android sharing, provide a nearby
  share action without forcing the user through a verbose details
  screen.

Labels, units, provenance and contextual information may remain visible,
but they should not contaminate the primary clipboard return unless the
capability explicitly defines them as part of the useful result.

### Media, maps and visual outputs

Dashboard components that display an image, map, rendered document,
chart or other visual artefact should expose a small, visually
restrained action beside the component for sharing and, where
appropriate, saving to the device.

Maps and other spatial views must be smoothly pan- and zoom-friendly and
should open into a dedicated full-screen view. Returning from full
screen should preserve dashboard state.

For map-backed capabilities, the dashboard may provide the compact
operational view, current result and common controls while full-screen
mode provides the larger manipulation surface. The shared dashboard must
consume generic capability-declared result and action contracts rather
than learning Plus Code-, navigation- or provider-specific behaviour.

### Dashboard as module control centre

To the extent sensible and feasible, a dashboard component should act as
the control centre for its module rather than merely a passive summary.
It may expose capability-declared quick actions, current state,
refresh/run controls, preset entry points, active schedule controls and
recent useful results. Deeper configuration should open the capability
or appropriate top-level page rather than expanding the dashboard into a
long settings form.

The dashboard remains a dashboard, not a long scrolling substitute for
real top-level pages. Prefer compact cards, progressive disclosure and
direct manipulation. A tired fieldworker should be able to see the
state, obtain or copy the useful result, share an artefact, rerun or
refresh where appropriate, or open the full capability with minimal
navigation.

### Dashboard polish requirement

Dashboard interaction quality is a product requirement. Avoid clunky
controls, oversized button rows, duplicated labels, modal churn,
unnecessary confirmation, raw JSON, dense metadata and inconsistent
interaction patterns. Touch targets must remain accessible, but controls
should be visually quiet. Transitions into full-screen maps or media and
back should preserve state and feel deliberate.

Preferred hierarchy: result first; tap-to-copy or immediate primary
action; compact share/save control where applicable; quick operational
controls where useful; full capability/details on demand;
audit/provenance only when explicitly opened or exported.

The dashboard is for shortcuts and current activity:

MethodMesh header/logo; find a capability; find a preset; common tasks;
active schedules with pause/resume toggles; recent useful activity where
appropriate.

The dashboard is not a long scrolling substitute for real top-level
pages.

## Presets

Presets are saved capability setups over the canonical capability contract. A preset does not define a private implementation of a capability.

A preset stores four distinct kinds of policy:

1. **Configuration** — fixed values plus the explicit set of values to ask for at run time.
2. **Run behaviour** — whether the capability uses its normal presentation, is explicitly shown to the user, or is asked to run in the background.
3. **Completion behaviour** — what should happen after a committed result: return to the launch origin, share, or save.
4. **Returned-data scope** — the useful result only, result plus audit/provenance, or the full structured JSON representation.

These concerns MUST remain separate. Presentation mode is not output mode, and output mode is not persistence policy.

The stored compatibility values are:

- run behaviour: `AUTO`, `INTERACTIVE`, `BACKGROUND`;
- completion: `HOME`, `SHARE`, `SAVE` (`HOME` is the compatibility token for the user-facing **Return** behaviour);
- returned data: `CORE`, `AUDIT`, `FULL`.

The normal UI SHOULD use human language rather than these transport tokens:

- **Auto / Show UI / Background**;
- **Return / Share / Save**;
- **Result / + Audit / + Full JSON**.

`AUTO` is the compatibility-safe default for existing/imported presets that have no stored launch mode. It means “use the capability's normal presentation for this invocation”. It does not mean “always headless”. `BACKGROUND` is an explicit request for unattended execution and is valid only where the capability can complete from supplied/runtime-resolved inputs without operator interaction. `INTERACTIVE` explicitly requests the capability UI.

Run behaviour is first-class preset metadata and MUST NOT be hidden inside `settingsJson`.

A preset should not store accidental user text or run-specific values unless that is genuinely the intended fixed value. Runtime fields remain runtime fields.

### Optional persistent logs

A preset may explicitly opt into a persistent log. This is the user choice made through preset authoring; capabilities remain transient by default and must not silently persist their outputs.

When enabled, the preset owns a named log bundle in Files. Each confirmed invocation receives a stable entry UUID and is recorded in three layers:

- a human-readable summary file for ordinary users;
- complete JSONL data containing the result and audit/provenance fields;
- linked media artifacts identified by entry and media UUIDs.

Repeated delivery of the same execution result is idempotent. Media-copy failures are recorded with the entry and must not be hidden. A log bundle is exportable and shareable as one package containing the summary, JSONL data and media.

## Protocols

Protocols are chains of presets/capabilities.

They need rails. A user should understand:

current step; previous step outcome; next step; whether they need to do
anything; how to retry, cancel or continue; final combined result.

## Capabilities

### One capability contract, multiple interaction surfaces

The app Dashboard is a top-level navigation surface, but it is only one
interaction surface. A module-level curated dashboard is optional: it should
exist only where a useful summary or multi-capability control surface has been
designed. It must never become the implementation boundary for a capability.

Every MethodMesh capability is defined once by a canonical module-owned
contract. Direct native runs, the dashboard, preset creation, protocol
creation, schedules/widgets where applicable, and ODK/XLSForm are
adapters or projections over that same contract. They are not separate
implementations and they must not drift into different feature sets.

The invariant is: if MethodMesh can perform an operation or produce a
declared output, that operation and output remain addressable through
the canonical capability contract regardless of which surface invokes
it.

### Required surface parity

The Capabilities catalogue is the universal module entry surface. It must
expose every individual capability directly. If a module has a curated
dashboard capability, that capability is shown first when the module is
expanded, followed by the remaining capabilities in a compact list. The
curated dashboard is not given a separate visibility privilege, card treatment
or execution contract; it is simply an ordinary capability with a useful
module-level summary/control UI. A module does not need a synthetic dashboard
or controller capability merely to be discoverable.

Every individual capability must remain independently discoverable and
selectable when creating presets and protocols. A module with a rich curated
dashboard is not exempt from exposing its underlying primitives for
composition, and the curated dashboard must not hide or replace them.

### Compact capability catalogue

The Capabilities catalogue is a compact discovery list rather than a prose
manual. Module rows may be collapsed to keep the catalogue manageable. When a
module is expanded, dashboards (if any) appear first and all other capabilities
follow in one list; there is no second nested "individual capabilities"
disclosure layer. Capability descriptions and technical details are collapsed
by default behind **Details**, while the capability name, version and maturity
remain visible. Selecting **Details** expands the description and available
advanced information without changing how the capability is launched.

ODK/XLSForm must be able to invoke every capability and request every
declared output that MethodMesh itself can produce, including obscure or
rarely used outputs. Canonical MethodMesh XLSForm examples are deliberately
simple: each workbook demonstrates exactly one MethodMesh capability invocation
and captures the declared returns relevant to that call plus the shared
complete payload, while never inventing undeclared fields. The transport
contract must not be limited to the examples.

Transport-specific presentation is allowed. For example, a dashboard may
render a map, a preset may ask for runtime inputs, and a user-authored composite
ODK form may use return namespaces and URI grants. Canonical shipped MethodMesh
examples do not require return namespaces. The underlying method ID, input
semantics, output field names, types and meanings remain canonical.

### Forbidden architectural shortcuts

Do not create dashboard-only capability logic or dashboard-only outputs.
Do not create preset/protocol-only functionality that ODK cannot invoke.
Do not maintain a second output schema for ODK. Do not reimplement
capability behaviour separately in each surface.

Capabilities are production-ready primitives for real use and the
canonical units of invocation and composition.

Every individual capability must remain exposed and coherent when run:

directly; as presets; in protocols; in schedules; from widgets; from
ODK/XLSForm.


### Minimal shell and discovery

The shared shell is deliberately quieter than capability screens: **minimal shell, maximal capability**.

The Dashboard should normally contain the MethodMesh hero identity, the small product line **Do Stuff**, one plain-language search entry such as **What do you want to do?**, ranked results across capabilities/presets/protocols/ODK Forms, and current operational state only when there is something worth showing.

Do not duplicate the sidebar/library hierarchy on the Dashboard merely to fill space.

Search must work offline. A deterministic local search/synonym layer is the baseline. Module-owned discovery metadata such as verbs, tags, accepted inputs and produced outputs may improve ranking. A future local semantic layer may enhance discovery, but cloud/LLM availability must not be required to find a capability.

### Back navigation

Android Back from a nested flow unwinds that flow first.

Android Back from a top-level section other than Dashboard returns to Dashboard.

Android Back from Dashboard may exit to the Android desktop normally.

## ODK Forms

ODK Forms is a first-class top-level MethodMesh surface.

It is a searchable library of module-owned XLSForm design templates and mirrors module organisation in the same way as Capabilities and Presets.

A module may own zero, one or many XLSForms. Every canonical MethodMesh XLSForm
example MUST demonstrate exactly one MethodMesh capability invocation. A
capability may have more than one example when genuinely different invocation
modes need separate demonstrations, but multiple MethodMesh calls are not
combined into one canonical example.

The source of truth is the module's own `docs/` directory. New canonical
workbooks use `example_odk_showcase_<purpose>.xlsx`, where `<purpose>` is
normally a lower-snake-case filename projection of the canonical method ID or a
specific single-call invocation purpose. Existing `example_odk_<purpose>.xlsx`
files remain discoverable as legacy/migration artefacts, but a legacy filename
does not exempt a workbook from the single-invocation rule if it remains in the
active example library. Discovery must flag rather than silently hide
structurally valid XLSForms with legacy/non-standard names.

Each library row may expose Save/export, Share, validation status, independent ODK Central deployment/access state and independent Kobo deployment state.

Local design state, remote server deployment state, user access state and collector-device state are distinct and must never be presented as if they are the same thing.

## Workbench

Workbench is for development, device, inspector and “hackerish” tools.
These may be very useful but are not usually things a field user saves
as a normal research preset.

Examples:

ESP32 firmware installation; BLE/Bluetooth inspection;

Android app inspection; API definition editing and testing; hardware
diagnostics; prototype/development capabilities.

NFC issuer identity inspection is also a Workbench function. The `nfc_issuer_identity` tool exposes this installation's public credential-issuer identity, including the canonical full public-key fingerprint and a copyable public issuer certificate/bundle suitable for later provisioning-device registration and validation. It MUST NOT expose issuer private-key material and MUST NOT describe possession of the certificate as proof that the installation is study-authorised.

### ESP32 sensor framework consolidation

The current Workbench ESP32 installer/sensor implementation is an early concrete implementation of the **MethodMesh Devices** architecture defined in Chapter 18. Chapter 18 is authoritative for device definitions, build locking, firmware packages, installation records, device identity, runtime adapters, calibration and provenance. The implementation details below remain normative for the existing ESP32-C3 path until that path is migrated behind the generic Device Manager interfaces.

The Workbench **ESP32 sensor framework** uses one installation capability for complete ESP32-C3 field images. Sensor roles and ESP-NOW mesh-node roles are image choices inside **Install ESP32 image**; a role MUST NOT create a second standalone firmware-installer capability merely because its runtime differs.

The canonical image choices currently include AHT20, LD2410C and ESP-NOW mesh node. The ESP-NOW mesh-node image MUST be a complete bundled flash image and MUST be installable through the same bootloader/image-selection workflow as the sensor images.

The ESP32 ROM flashing layer MUST be transport-aware. Espressif native USB/JTAG/serial devices may use the direct native USB bulk implementation. CP210x, CH340/CH9102 and FTDI bridge devices MUST be opened through the Android USB-serial driver appropriate to that bridge rather than treated as USB CDC. A raw bulk bridge path may exist only as a fallback. The installer MUST report the chosen transport in its live log so a field failure can distinguish USB transport, ROM synchronisation and image-write failures.

The ESP32-C3 installer MUST use the ESP32-C3 ROM download contract rather than silently reusing ESP8266/legacy assumptions. C3 `FLASH_BEGIN` uses the extended parameter form; ROM response status/error bytes precede the two reserved trailing bytes and MUST be checked at their real position. Any non-zero ROM status MUST fail the operation and MUST NOT be converted into apparent success by reading reserved bytes.

Firmware installation success is **verification-gated**. A completed sequence of ROM write acknowledgements is not enough. Before an install may return `installed` or display success, MethodMesh MUST independently verify the written flash region against the selected bundled image, using ROM flash MD5 or an equivalently strong read-back comparison. A blank/erased header such as `0xFFFFFFFF`, partial write, mismatched digest, malformed response or failed verification MUST produce a failed install. The installer MUST log the verification stage explicitly.

**Provision BLE sensor node** remains the post-install configuration/registry path for BLE sensor images. ESP-NOW mesh nodes are provisioned after installation through the ESP mesh gateway/network capability because network ID, key and transport state are mesh-runtime concerns rather than sensor-profile settings. Firmware installation and running-network provisioning are separate responsibilities even when both use BLE/USB at different stages.

### MethodMesh Field Transport architecture

**MethodMesh Field Transport (MFT)** is the transport-neutral field communications layer above concrete radio/link providers. ESP-NOW is the first implemented field-radio provider, but application code MUST NOT treat ESP-NOW, BLE addresses, radio MAC addresses or a particular gateway board as the identity or semantics of a MethodMesh message.

MFT exists so durable messages, live streams, alerts, telemetry and future bulk/object transfer can move across one or more heterogeneous links without changing the application-level meaning of the work. The field network is therefore not "offline mode" versus "Internet mode". Internet, Wi-Fi/LAN, ESP-NOW, LoRa, satellite or another bearer are links/routes that MAY be available to the same transport layer.

#### Implementation-status rule

This section mixes current invariants with deliberate extension seams. The distinction is normative:

- **Implemented/current** means the existing ESP-NOW/Android path is expected to satisfy the rule now.
- **Architectural hook** means schemas and interfaces MUST leave room for the concept now, but no UI/provider behaviour is implied until that feature is implemented and tested.
- **Future provider/feature** means explicitly not part of the current release merely because this book reserves a place for it.

Documentation, UI and diagnostics MUST NOT present a dormant hook as an implemented field capability.

#### Logical identity and link-local addressing

MethodMesh identities are stable logical identities. Link addresses are ephemeral/provider-local locators.

The architecture MUST support distinct logical identities for at least:

- a MethodMesh device/installation;
- a field node/gateway;
- a group of authorised recipients;
- a logical live channel;
- an application/service endpoint.

A BLE MAC, ESP-NOW MAC, IP address, USB path, LoRa address or other bearer address MUST NOT become the canonical MethodMesh identity of a person, handset, node, group or service. A logical node MAY expose multiple simultaneous interfaces and MAY change its link-local address without changing its MethodMesh identity.

Concrete providers own binding between logical identities and their link-local addresses. The application and canonical message envelope operate on logical identities.

#### Transport-neutral envelope

The canonical durable field envelope MUST remain transport-neutral. It MUST carry or be able to carry, directly or through a versioned header, the concepts of:

- protocol/envelope version;
- stable message ID;
- logical source and destination;
- destination/addressing type;
- traffic class and priority;
- creation metadata and optional expiry policy;
- hop budget / hop count where routed forwarding applies;
- content/payload type and bounded length/integrity metadata;
- cryptographic suite and key identifier;
- delivery requirement/state metadata;
- correlation/trace identity where needed.

ESP-NOW peer addresses, BLE gateway addresses, serial device names, IP addresses and provider-specific retry fields MUST remain outside the canonical application envelope except as bounded diagnostic/provenance metadata where explicitly justified.

#### Traffic classes

MFT MUST distinguish delivery semantics rather than treating every field packet as the same kind of message. The architecture reserves at least these classes:

- **CONTROL** — HELLO, SYNC, routing/configuration, acknowledgements and protocol errors;
- **LIVE** — ephemeral low-latency streams such as walkie-talkie audio; never made durable merely to simplify implementation;
- **ALERT** — high-priority durable safety/operational signalling that should survive temporary disconnection;
- **DURABLE** — ordinary store-and-forward MethodMesh messages/results;
- **TELEMETRY** — bounded sensor/location/status observations whose persistence policy is declared by the producer;
- **BULK** — large resumable objects/files which must yield to interactive/control traffic.

The current implementation maps ESP-mesh walkie-talkie traffic to LIVE and encrypted store-and-forward messages to DURABLE. ALERT, general TELEMETRY and BULK are architectural hooks until separately implemented and tested.

Schedulers MUST be able to prioritise traffic by semantics. A reference ordering is CONTROL/urgent ACK → LIVE → ALERT → ordinary acknowledgements → DURABLE → BULK, but provider-specific schedulers MAY refine that ordering provided they preserve the safety, latency and durability contracts of each class. Backlog drainage MUST NOT starve live/control traffic; live traffic MUST NOT silently delete durable work.

#### Provider capability declaration

Every MFT link/provider SHOULD expose a machine-readable capability description rather than forcing callers to know hardware-specific limits. Capability metadata SHOULD be able to describe:

- maximum frame/object size and fragmentation support;
- expected bandwidth and latency class;
- support for live streams;
- persistence/store-and-forward support;
- multicast/broadcast/unicast support;
- metered/cost-sensitive status;
- energy/power cost or policy class;
- current availability/health;
- provider/version information.

Routing/policy code asks whether a link can carry a traffic class or object; application features MUST NOT hard-code statements such as "voice uses ESP-NOW" or "files use Wi-Fi".

#### Multiple interfaces and routing boundary

A logical field node MAY expose more than one link interface at the same time. The data model MUST therefore support `node -> interfaces[]`, not a single permanent `node.transport` assumption.

Route selection belongs above concrete link implementations. A future route MAY traverse heterogeneous links, for example BLE → ESP-NOW → powered field gateway → Wi-Fi/Internet, without re-encrypting or redefining the application payload at every hop. Intermediate nodes MAY inspect only the minimum authenticated routing metadata necessary to forward traffic.

Stable message IDs and deduplication are mandatory because the same message MAY eventually arrive by more than one route. Multi-interface route selection itself is an architectural hook until implemented; the current ESP-NOW provider remains valid as a single-provider path.

#### Generic durability and store-and-forward semantics

Store-and-forward state MUST be defined independently of a storage engine. A provider MAY implement it using Android storage, LittleFS, SQLite or another suitable durable store, but equivalent logical states and invariants MUST be preserved.

At minimum, durable transfer needs states equivalent to queued/accepted, forwarding, remote durable acceptance, destination delivery, expired and failed. At-least-once delivery with stable message-ID deduplication remains the default field-network reliability model; exactly-once delivery MUST NOT be promised.

Durable stores MUST be bounded, corruption-visible and fail closed. No provider may silently discard an undelivered record to create space unless an explicit, user-visible policy permits that loss for that traffic class. Power loss, process death and temporary link absence MUST NOT turn an acknowledged durable record into silent loss.

#### Large-object transfer hook

Ordinary transport envelopes are not the long-term representation for large photographs, audio files, ODK attachments, PDFs, firmware images, maps or other large objects. MFT MUST reserve a resumable object-transfer layer based on a manifest plus independently verifiable chunks.

A future object manifest SHOULD include at least object ID, media type, byte length, whole-object hash, chunk size/count and encryption/integrity metadata. Chunks MAY arrive opportunistically and out of order; an object MUST NOT be released to the application as complete until its integrity verifies. This is an architectural hook in v1.20, not a claim that bulk transfer is implemented.

#### Crypto agility, membership and trust separation

Transport membership, sender identity and content confidentiality are separate security concerns and MUST NOT be collapsed into one shared radio password.

The field transport security API MUST leave room for:

- group-encrypted traffic;
- device-to-device/private traffic;
- channel-specific traffic;
- key rotation and revocation;
- future asymmetric identity/session establishment.

Durable records and canonical headers MUST identify cryptographic suite/version and key ID rather than assuming one permanent cipher/key arrangement. The current ESP-NOW implementation uses phone-to-phone symmetric authenticated encryption plus a separate radio-network credential; that is the implemented baseline, not the maximum future trust model.

Intermediate ESP/radio nodes MUST NOT require application content keys merely to relay/store traffic. Compromise of a relay should not automatically expose plaintext content.

#### Time, ordering and disconnected clocks

Field-network correctness MUST NOT depend on a trustworthy wall clock. ESPs and intermittently powered nodes may boot without NTP/GNSS/network time.

Message IDs, session IDs, sequence numbers, acknowledgements and deduplication drive protocol correctness. Timestamps are useful provenance when available but MUST NOT be treated as authoritative global ordering. Expiry policy MAY use trusted phone time or a declared relative lifetime, but an uninitialised relay clock MUST NOT invent expiry.

#### Presence, topology and node roles

Topology/presence discovery SHOULD be a bounded protocol concern rather than inferred from user-message traffic. A future presence record MAY advertise pseudonymous node identity, protocol version, interfaces, gateway capability, supported traffic classes, queue/storage pressure and coarse power capability, subject to privacy/security policy.

Node policy MUST be able to distinguish roles such as leaf, relay, gateway, base station and sensor node without binding the role to a particular hardware model. Power policy is also a routing resource: a mains/solar relay may willingly forward bulk traffic while a critical-battery rucksack node may restrict relaying without disabling urgent/control traffic.

Presence/topology visualisation, route computation and power-aware routing are architectural hooks until implemented.

#### Streams versus messages

MFT exposes different semantics for durable messages and ephemeral streams. Application architecture SHOULD converge on contracts equivalent to:

- enqueue/send a durable message;
- publish a live stream/frame sequence;
- subscribe/unsubscribe from a logical live channel.

Walkie-talkie voice is the first implemented live-stream use case. Future low-rate live telemetry, team-position streams or similar traffic SHOULD reuse this stream boundary rather than inventing a new radio subsystem.

#### Internet and infrastructure gateways

Internet connectivity MUST be modelled as an optional route/provider, not as a separate "online architecture" that changes MethodMesh message identity or semantics. A powered field gateway MAY later advertise Internet/LAN/satellite reachability and route eligible traffic accordingly. Offline-only operation remains complete and valid when no such route exists.

#### Simulation and conformance

Before heterogeneous routing becomes production functionality, MFT MUST have a transport simulator/test harness able to inject at least packet loss, duplication, reordering, partitions, node disappearance, power/restart events, queue-full conditions, reconnect/backlog drain, protocol-version mismatch and key/revocation failures.

Provider conformance tests SHOULD run the same logical reliability/security cases against simulated and physical links. Hardware bench testing remains necessary for radio/latency/energy behaviour, but protocol correctness MUST NOT depend exclusively on manual two-device testing.

#### Current implementation boundary

For v1.20, the implemented field-radio provider remains **ESP-NOW through the persistent Android↔BLE↔ESP bridge** described below. The following are deliberate hooks, not current implementation claims: heterogeneous automatic routing, LoRa/satellite providers, Internet gateway routing, BULK object transfer, general topology maps, power-aware routing and asymmetric membership/revocation.

#### Field Network plan absorbed into this authority

The Field Network design is a local, offline-first infrastructure layer. It does
not require the internet, a router, a server or a permanently assigned phone.
Phones temporarily consume routes; nodes belong to the network. ESP-NOW is the
initial backbone and BLE is the Android access link so handset Wi-Fi remains
available for other work. A future link may be LoRa, wired serial, IP, satellite
or another bearer without changing the application envelope.

Field nodes have service roles rather than fixed hardware classes. A node may be
an endpoint, relay, handset gateway, store node, beacon/anchor or external
gateway, and may advertise several roles at once. A relay has no handset owner.
A store node retains bounded encrypted records across partitions. An anchor may
provide a known site position, time source or relay service. These roles are
logical metadata and must not be inferred from a board model or radio address.

Android access has three supported design modes: opportunistic access to any
authorised nearby gateway, an optional personal gateway, and fixed
infrastructure gateways. Discovery and gateway selection must consider gateway
identity, active sessions, capacity, queue depth, power state, backbone quality,
capabilities and priority; RSSI alone is insufficient. Burst sessions are the
default (`discover -> authenticate -> upload -> download -> disconnect`). Live
sessions are reserved for latency-sensitive streams such as voice. The first
implementation target is approximately three reliable sustained BLE handset
sessions per gateway, while burst traffic may serve more intermittent users.

Network capabilities use stable machine-readable namespaces such as
`temperature.read`, `message.text`, `voice.frame`, `display.update`,
`actuator.switch`, `telemetry.report` and `time.sync`. Sensor observations carry
sensor identity, capability, value, unit, observation time, time source, quality
and power/calibration metadata where available. Actuator commands require
separate command permission, acknowledgement, requested-versus-confirmed state,
timeout/failsafe state and locally enforced safety rules. Forwarding a command
never grants actuator authority.

Persistent displays, especially e-ink nodes, are first-class endpoints. Display
updates are versioned and acknowledged separately from delivery to the node.
Presence, topology, last-seen and distributed-counter events use stable event
IDs and provenance. RSSI positioning is explicitly coarse: strongest anchor,
weighted centroid, site fingerprinting and tracking filters are staged features,
and every estimate must expose uncertainty rather than imply GPS precision.

Power is a routing resource. The authority recognises `INFRASTRUCTURE`,
`DUTY_CYCLED`, `ENDPOINT_LOWPOWER` and `CRITICAL_BATTERY` policies. Routing may
prefer infrastructure nodes for bulk work while preserving control and urgent
traffic for constrained nodes. Emergency mode may provide authenticated SOS,
medical assistance, evacuation, welfare, broadcast and acknowledgement flows;
emergency priority does not bypass membership or actuator safety controls.

The implementation sequence is: extract and stabilise reusable messaging
primitives; establish the transport-neutral envelope, roles, routing, queues and
diagnostics; add ephemeral BLE gateway access and handover; add generic sensor
telemetry; add a low-risk actuator; add persistent display nodes; add anchors and
uncertainty-aware positioning; add a battery tag/collar; then add external
gateways and hardened partition behaviour. Before heterogeneous routing is
enabled, conformance tests must inject loss, duplication, reordering, partitions,
node disappearance, power/restart, queue-full, reconnect/backlog, version
mismatch and key/revocation failures. The intended acceptance demonstrations
include two-phone offline messaging, relay-only coverage, gateway handover,
partition recovery, acknowledged actuator state, persistent display update,
coarse anchor position, last-seen tag state and continued operation without
internet. These are roadmap acceptance tests, not claims that every feature is
currently implemented.

The purpose of defining these seams now is to make those later features additive rather than requiring another rewrite of MethodMesh identities, queues, cryptographic metadata or application-facing APIs.

### ESP-NOW provider: persistent transport contract

The canonical field path is **Phone A → BLE → ESP node A → ESP-NOW → ESP node B → BLE → Phone B**, but ESP mesh is a **persistent transport subsystem**, not a capability-screen lifecycle. Once the operator enables mesh transport and selects a local gateway, transport operation MUST continue independently of whether the gateway, diagnostics or test screen is open. Closing a Workbench screen, navigating elsewhere in MethodMesh or locking the phone MUST NOT intentionally tear down the transport.

USB attachment is never a required liveness signal. A gateway may be powered from the phone, a battery pack in a rucksack, mains power, solar power or another independent source. The Android transport MUST therefore treat the configured BLE gateway identity and BLE availability as the local transport relationship. USB attach MAY be used as an optional reconnect hint, but loss or absence of USB MUST NOT pause, clear or invalidate mesh state.

The Android implementation SHOULD use a persistent foreground service with `connectedDevice` responsibility while mesh transport is enabled. The service MUST start/restart with the `connectedDevice` type only; while background speech is actually being received/played it MAY temporarily add the declared `mediaPlayback` foreground-service type and MUST drop that additional type again when playback ends. This avoids treating boot-time transport resurrection as media playback and follows Android's foreground-service type model. A standing background microphone role is NOT part of the mesh service: push-to-talk capture is initiated only from a visible, deliberate press-and-hold operator action. An Android companion-device presence mechanism MAY later provide equivalent or stronger wake/reconnect guarantees. Manual BLE scanning is for choosing or changing a gateway; the background transport MUST NOT depend on keeping a continuous scan screen open. A known gateway that leaves BLE range MUST leave queues intact and trigger bounded reconnect behaviour. On normal process/service restart, Bluetooth restoration and device boot where Android permits, the transport SHOULD resume automatically. A deliberate Android force-stop remains an operating-system override until the user launches MethodMesh again.

### ESP-NOW provider: durable store-and-forward

Mesh delivery is **at least once with stable message-ID deduplication**, not an exactly-once promise. The durable chain is:

**encrypted phone outbox → local ESP persistent spool → remote ESP persistent spool → encrypted remote-phone inbox → authenticated end-to-end delivery ACK**.

The sending phone remains the authoritative source of an outbound user message until it receives the authenticated E2E delivery ACK. Intermediate states have distinct meanings and MUST NOT be collapsed:

- **phone queued** — the ciphertext is durably accepted by the sending phone;
- **LOCAL_STORED** — the local ESP has durably accepted the ciphertext;
- **REMOTE_STORED** — a remote ESP has durably accepted the ciphertext;
- **PHONE_STORED** — the receiving phone has durably accepted the encrypted wire and the remote ESP may release that phone-bound spool copy;
- **E2E delivered** — the receiving phone has authenticated/decrypted the message and an authenticated encrypted delivery ACK has returned through the mesh.

ACKs MAY be retransmitted and duplicate ciphertext MAY arrive; deduplication MUST use stable message IDs. Losing an ACK MUST result in safe retransmission, not message loss. Decrypted application delivery is also at least once: if the destination consumer is not currently registered, the encrypted inbox record remains dispatch-pending and is retried rather than being marked consumed merely because the transport runtime is alive. A reconnect MUST run an explicit versioned HELLO/SYNC reconciliation in which the phone retries due encrypted-outbox records and the ESP re-offers durable phone-bound records. Backlog drainage MUST not require a manual Retry action.

Both phone and ESP durable stores MUST be bounded and fail closed. They MUST NOT silently evict an undelivered record merely to make room, nor silently skip a malformed persisted record and rewrite a shorter queue. Queue corruption MUST preserve the affected file/backup and surface an operational error until explicitly recovered. Persistent replacement MUST be power/process-interruption tolerant: an accepted record must remain recoverable across ordinary process death, BLE loss and ESP power cycling. The ESP MAY lack a trustworthy wall clock; in that case expiry remains phone-authoritative rather than being guessed from an uninitialised RTC.

An ESP continues radio store-and-forward operation while its phone is absent. Thus an independently powered remote ESP may receive and retain ciphertext while its phone is away and drain that backlog when the phone later returns to BLE range.

### ESP-NOW provider: end-to-end security

Plaintext user payload MUST be encrypted on the sending phone **before** it crosses the ESP-mesh provider durability boundary. Plaintext MUST NOT be persisted in the mesh phone outbox/inbox, sent over BLE to an ESP, stored in an ESP spool or sent over ESP-NOW. ESP gateways are opaque ciphertext stores/forwarders.

The content-encryption credential and ESP radio-network credential are separate. The current reference trust model uses a random **256-bit E2E group key** shared only by authorised phones in the field group. Android wraps that group key at rest with a non-exportable Android Keystore key. The E2E group key MUST NOT appear in BLE `CONFIG`, ESP firmware configuration, ESP persistent spool or ESP-NOW packets. The separately provisioned ESP network key is used for radio admission/authentication and does not grant content decryption.

Phone-to-phone content encryption uses an authenticated-encryption construction such as **AES-256-GCM**. The complete canonical `MethodMeshTransportEnvelope` is ciphertext. Only the minimum routing/store-and-forward header remains visible; message identity, key ID, originating phone transport identity, source/destination identity, creation/expiry metadata and transport hop budget MUST be authenticated as AEAD associated data so modification is detected. The originating phone identity is transport metadata used to route authenticated delivery ACKs back to the correct handset even when the encrypted application envelope uses a non-phone source endpoint. Nonce reuse under one E2E key is prohibited.

The group-key model protects against radio/BLE interception and compromise of an ESP gateway, but every authorised phone holding that group key is an authorised group member. It does not provide pairwise confidentiality or protection from a malicious authorised group member; those require a separate future identity/pairwise-key trust model. Traffic metadata such as the existence, timing and approximate size of transmissions is not hidden by payload encryption and MUST NOT be described as traffic-analysis resistance.

The mesh provider owns its encrypted durable queues. The generic MethodMesh transport journal MUST NOT create a second plaintext durable copy of mesh inbound or outbound envelopes. Decrypted envelopes may exist transiently in memory for MethodMesh consumer dispatch after authenticated receipt.

### ESP-NOW provider: live walkie-talkie traffic

ESP mesh supports a second, explicitly different traffic class for **ephemeral live voice**. Live voice MUST NOT be represented as durable `MethodMeshTransportEnvelope` traffic merely for implementation convenience. The transport therefore distinguishes at least:

- **CONTROL** — HELLO/SYNC/configuration/ACK/error coordination;
- **DURABLE_DATA** — encrypted store-and-forward MethodMesh envelopes with persistent queues and retries;
- **LIVE_VOICE** — low-latency encrypted speech frames with no persistence and no stale-frame retransmission.

A handset may independently control **mesh transport**, **voice listening**, and **push-to-talk**. Turning voice listening off MUST NOT stop ESP-NOW participation or durable store-and-forward. A battery-powered ESP whose phone is muted or absent continues receiving and relaying eligible live-radio packets and continues durable mesh operation. `VOICE_LISTEN` controls only whether that local gateway forwards live voice over BLE to its associated phone. A phone that was not listening when a broadcast occurred intentionally misses that speech; it MUST NOT be replayed from the durable inbox or ESP spool later.

No live voice frame may be written to the Android durable mesh outbox/inbox, ESP LittleFS spool, logs, exports or ordinary result storage. Automatic recording of received or transmitted walkie-talkie audio is prohibited. A future explicit recording capability would require its own visible operator action, storage contract and governance surface.

Push-to-talk is a global app-shell interaction rather than a capability that must remain open. The canonical interaction is **press and hold to transmit; release to stop**. Microphone capture MUST begin only after a deliberate visible press and MUST end promptly on release/cancellation. The transport MAY continue receiving and playing subscribed live voice in the background while the persistent service is active. Notification controls MAY expose Listen/Mute, but notification or lock-screen microphone capture MUST NOT be assumed without a separately reviewed Android lifecycle/security design.

Phone-side speech is encoded into bounded low-latency frames before encryption. The reference implementation uses **8 kHz mono, 20 ms frames, G.711 mu-law (160 audio bytes per frame)**. Other codecs MAY replace it later only if they preserve the bounded-radio and latency contracts. Live voice frames use **AES-256-GCM** with a domain-separated voice key derived from the phone-only E2E field-group key. A fresh random talk-session identifier plus monotonic frame sequence supplies the 96-bit GCM nonce. Channel and source identifiers are keyed pseudonymous tags rather than plaintext phone/channel names. The immutable live-voice header is AEAD associated data. ESP nodes never possess the voice key and therefore never decrypt, encode or decode speech.

The live ESP-NOW envelope is separately authenticated with the provisioned ESP network key. One encrypted live-voice packet MUST fit inside one current ESP-NOW frame rather than invoking durable-data fragmentation/reassembly. Live voice is best-effort: a lost old speech frame is skipped/concealed rather than retransmitted after newer speech. The receiving phone SHOULD use a small jitter buffer and SHOULD recover from an isolated missing frame without blocking the talk burst.

Live voice has higher scheduling priority than durable backlog. Android BLE writing MUST permit live/control packets to pre-empt queued durable packets between GATT writes. The Android live-voice BLE queue MUST itself be short and bounded: when the local BLE link falls behind, old unsent speech is discarded rather than converted into delayed playback. The reference implementation requires a negotiated BLE MTU large enough for each live-voice bridge frame to fit in one ATT write; PTT MUST fail visibly rather than silently switch to high-latency fragmentation when that condition is not met. Firmware MUST defer or throttle durable radio retries while a live talk burst is active and resume them automatically afterwards. This priority rule MUST NOT delete or downgrade durable records.

Live radio relay uses bounded TTL plus duplicate suppression. Relay TTL MUST be deliberately small to limit broadcast storms in dense deployments. A node that receives a valid live packet may relay it even when its associated phone is not listening. A node MUST NOT persist a live packet merely because no phone is present.

Logical walkie-talkie channels are MethodMesh E2E subscriptions, not Wi-Fi/ESP-NOW RF channels. A handset transmits to one selected logical channel and plays only subscribed/selected channels. The reference implementation begins with one selected channel (default `field-group`) and a soft distributed floor: while a handset is receiving an active talk burst it treats that channel as busy and rejects a normal new PTT press until the burst ends or times out. Simultaneous transmitters remain a best-effort distributed-radio condition rather than a centrally arbitrated guarantee.

### ESP-NOW provider: BLE/radio protocol

Each phone owns only its local BLE gateway relationship; BLE and ESP-NOW addresses are transport-local and MUST NOT become MethodMesh identities. A stable logical phone/node identity is used above that layer. Nodes provisioned with the same radio network ID/key MAY use the ESP-NOW broadcast peer when no explicit peers are configured; user-entered radio MAC addresses are not required for the normal field workflow.

The mesh BLE advertisement MUST keep the 128-bit service UUID in advertising data and the human-readable node name in scan-response data so the 31-byte legacy advertising limit is not exceeded. Android SHOULD request a large BLE MTU. The versioned `methodmesh.gateway` bridge MUST distinguish control frames from durable encrypted DATA/ACK/SYNC traffic and ephemeral voice frames rather than treating every BLE notification as a user envelope. The canonical live-control/data frame kinds include `VOICE_LISTEN`, `VOICE_LISTEN_ACK`, `LIVE_VOICE` and `LIVE_VOICE_RX`. Logical frames larger than the available ATT payload MUST use bounded BLE fragmentation/reassembly.

The radio layer MUST fragment encrypted wires to respect the runtime ESP-NOW frame limit (250 bytes on the current MicroPython 1.28 image), authenticate radio fragments/control acknowledgements with the separate network key, and reject incomplete or integrity-failing reassembly rather than truncating it. Because the ESP32-C3/MicroPython heap is finite, the current implementation caps a complete encrypted mesh wire at **32 KiB** and MUST reject an oversized envelope before accepting it into the mesh durable queue. Radio authentication is defence-in-depth/network membership; it does not replace phone-to-phone AEAD.

Gateway framing failures MUST be diagnosable from the normal Workbench surface. Android MUST retain a bounded rejected notification and expose at least characteristic UUID, byte length, UTF-8 interpretation, hexadecimal bytes and exact parser exception; the same evidence SHOULD be available in development logging. Diagnostics MUST NOT log E2E keys, network keys or decrypted payload plaintext.

### ESP-NOW provider: Workbench surfaces

**ESP mesh transport** is the control plane: persistent-service state, gateway selection/change, radio-network provisioning, E2E group-key enrolment, phone encrypted queue counts, ESP spool counts, last BLE/radio contact, pause/resume, live-voice Listen/Mute, selected logical voice channel, live packet statistics and framing diagnostics.

**ESP mesh transport diagnostics** exposes operational state without secrets, plaintext or audio content. It MAY show live voice state, channel, pseudonymous active-speaker tag and packet counters.

The legacy `espmesh.message.send` method MAY remain for compatibility but its normal UI is only a **Workbench transport test harness**. Transport availability, receipt, retry and backlog reconciliation MUST NOT depend on that screen being open, and ordinary MethodMesh producers SHOULD enqueue through the transport runtime rather than launch the test surface.

Deprecated/split wipe, runtime-upload or role-specific installer surfaces MAY remain in source only for recovery/debug compatibility, but MUST NOT be exposed as parallel normal Workbench installation tools once a complete image path exists.

## Devices / Device Manager

The **Device Manager** is the user-facing control surface for MethodMesh-managed physical devices. It owns add/provision/install/recover/inspect workflows and projects the underlying live Device Registry rather than presenting a static manifest.

A normal Devices view SHOULD support:

- add a device by purpose/capability rather than by firmware technology;
- detect supported hardware attached over USB;
- install or recover firmware through the generic firmware-package/flasher pipeline;
- provision identity and operational credentials separately from generic firmware compilation;
- show current device identity, lifecycle, firmware/configuration state, calibration state and capabilities;
- connect through the configured operational protocol and execute a capability test;
- surface configuration drift, verification failure and recovery-required state explicitly;
- expose current values/status where technically useful without turning the registry into a bespoke dashboard for every sensor.

The normal UI SHOULD say things such as **Environmental probe**, **Weight instrument**, **NFC/RFID reader**, **GNSS instrument** or **Connect existing instrument**. ESPHome, Meshtastic, Modbus and other implementation technologies belong behind the device/adapter model unless advanced configuration or diagnostics requires them.

The complete normative device architecture is defined in Chapter 18.

## Settings

Settings is for shared services and app-level controls, not
capability-specific special cases.

Examples:

downloaded ML Kit language packs; output/export preferences; future
offline map tile packs; shared device/service controls.

## Widgets

Android desktop widgets should support:

1×1 preset trigger; 1×1 protocol trigger; 1×1 schedule toggle.

Preset/protocol widgets run the thing. Schedule widgets toggle on/off.

Widget launch is an origin, not a different capability implementation. The same canonical capability contract is used, but closeout is origin-aware.

For one-shot widget launches, successful commit/completion should finish cleanly and return to the Android desktop. Do not strand the user inside MethodMesh navigation, a generic result page, or a preset-launch screen. Cancel should also unwind cleanly to the desktop unless the capability must surface a blocking error.

If the widget launches an interactive capability, the capability may open its normal polished native screen. The screen should preserve the widget launch origin so Home/Done/closeout returns to the Android desktop rather than the MethodMesh dashboard.

# 4A. Getting started and installation

This section is operational guidance rather than a substitute for the capability contracts later in the book.

## Choose an entry point

| Need | Best starting point |
|---|---|
| Run one task now | **Capabilities** or a dashboard quick action |
| Reuse the same setup | **Preset** |
| Chain several steps with rails | **Protocol** |
| Browse/test module-owned forms | **ODK Forms** |
| Run/toggle something from the Android desktop | **Widget** |
| Trigger work on a cadence | **Schedule** |
| Call a capability from a research form | **ODK/XLSForm** |
| Inspect hardware, APIs or prototypes | **Workbench** |
| Manage shared app-level services | **Settings** |

## A normal native run

1. Open the relevant capability or preset.
2. Configure only settings that matter for the run.
3. Perform the task in a capability-specific screen.
4. Observe the live current result in place.
5. Tap useful displayed scalar/text results to copy them.
6. Press **Commit** when the working result is the result to finalise.
7. Use post-commit copy/share/save/full-JSON actions where exposed.
8. Press **Done/Home**; MethodMesh routes closeout according to launch origin.

The live result is working state. Commit freezes the canonical payload. A generic result screen MUST NOT be inserted merely for framework convenience.

## Build from source

For development/testing, build from a trusted checkout of the current repository. Let Gradle resolve the project before treating dependency-resolution failures as capability defects.

Standard debug build:

```bash
./gradlew :app:assembleDebug
```

Test plus build:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

The debug APK is normally under `app/build/outputs/apk/debug/`.

Install to a development device with Android Studio or ADB:

```bash
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Only approve USB debugging on trusted computers. Replacing an app signed with a different key may require uninstalling the previous build, which removes its local app data.

## Development-device smoke check

After installation:

1. confirm the Dashboard loads;
2. open the capability catalogue;
3. grant only permissions required by the capability under test;
4. run at least one direct native capability;
5. exercise a representative preset/protocol where relevant;
6. test at least one ODK -> MethodMesh -> ODK roundtrip;
7. repeat relevant tests in airplane mode where offline behaviour is expected.

A successful Android build is necessary but does not establish Production readiness.

# 5. The golden rule

**MM-ARCH-001.** The shared MethodMesh UI knows nothing about individual capabilities.

This is the most important engineering rule.

The core app may know about:

capability discovery; generic settings rendering; preset creation;
runtime inputs; result actions; ODK/external transport; protocols;
schedules; widgets; shared services; broad categories and icon keys.

The core app must not learn bespoke facts such as:

barcode scanners have format choices; image redaction has grid rows;
printers need paper width; translation has source and target language;
Plus Code capture has satellite mode; sensors have AHT20 or LD2410C
fields.

Those belong inside the capability module.

If the shared UI needs to change, ask:

Is this a generic framework improvement that helps all capabilities?

If yes, it belongs in shared code. If no, keep it in the module.

# 5A. Conceptual and architectural foundation

MethodMesh has an Android toolbox implementation, but its conceptual model is implementation-independent.

## Scientific model

The foundational relationship is:

```text
Entity
  <- described by Assertion
  <- may be supported by Observation
  <- produced by Method

Intent -> requests Method
Policy -> constrains Method
Provenance -> explains Observation / Assertion lineage
Signal -> communicates change
```

- **Entity:** a distinct thing that exists, has existed, may exist, or may be conceived and can become the subject of research.
- **Assertion:** a timestamped claim describing a characteristic, state or relationship concerning one or more Entities.
- **Observation:** timestamped evidence obtained through observation, measurement, computation or simulation concerning one or more Entities.
- **Method:** a repeatable procedure used to obtain Observations.
- **Intent:** a declarative request for one or more actions; it expresses what is requested rather than how it is performed.
- **Policy:** constraints governing execution or behaviour.
- **Provenance:** origin, lineage and history sufficient to interpret and reproduce evidence/results.
- **Signal:** a notification of change to another component.

**MM-ARCH-002.** Implementations MUST preserve the distinction between reality/entities, evidence/observations, knowledge/assertions and orchestration/intents/methods. UI or transport convenience MUST NOT redefine conceptual meaning.

## Conceptual layers

The current conceptual model distinguishes:

1. **Reality** - Entities.
2. **Knowledge** - Assertions, supported by Observations.
3. **Acquisition** - Methods obtain Observations.
4. **Orchestration** - Intent, Policy and Signals coordinate work.
5. **Trust** - Provenance supplies traceability and reproducibility.

## Architectural principles

**MM-ARCH-003.** MethodMesh is knowledge-first: applications and services exist to create, transform, query or communicate evidence/knowledge without redefining the core concepts.

**MM-ARCH-004.** Separation of concerns is mandatory between knowledge, orchestration and implementation layers.

**MM-ARCH-005.** Capability discovery and canonical vocabulary are registry/metadata driven; shared surfaces SHOULD discover capabilities dynamically rather than rely on hand-written capability lists.

**MM-ARCH-006.** Public contracts SHOULD evolve through extension rather than casual breaking changes.

**MM-ARCH-007.** The conceptual architecture is technology-independent. Android/Kotlin, storage engines, APIs and deployment models are implementation choices.

The earlier Architecture Standard described capabilities as independently deployable services "where practical". In the current Android application many services are in-process module implementations. Independent deployment is an extension direction, not a requirement that every Android module be a separately installed service.

## Core implementation components

MethodMesh uses the following conceptual component types:

- **Applications** - user-facing interaction and orchestration;
- **Services/capabilities** - discrete reusable operations;
- **Methods** - repeatable procedures capable of fulfilling Intents;
- **Registries** - canonical vocabulary/metadata;
- **Knowledge store** - optional persistence of canonical objects/relationships;
- **Interfaces/transports** - Android intents, APIs, files, message-oriented transports or other mechanisms that preserve canonical semantics.

The Android runtime maps these principles into discovered `MethodMeshModule` objects, canonical `As100Method` implementations, shared transport/orchestration and capability-owned UI.

# 6. Capability module contract

Every capability lives under:

app/src/main/java/com/example/methodmesh/modules/\<module_name\>/

The canonical handoff unit is one folder.

Returned module designs and implementation handoffs must contain the
module folder itself, not a reconstructed tree for the whole MethodMesh
app or repository. The receiving chat or Work-mode review should be able
to drop, inspect or adapt that one folder without separating it from
synthetic app scaffolding.

Do not reproduce app/, project-level Gradle files, HomeScreen, shared
navigation, repository root files or other unrelated trees merely to
show where the module would live. If a genuine shared-framework change
is required, describe it explicitly as a separate integration
requirement; do not smuggle it into the returned module tree.

### Canonical returned folder structure

The returned artefact must have **exactly one top-level folder**, named
for the module:

```text
<module_name>/
|-- docs/
|   |-- README_<CapabilityA>.md
|   |-- example_odk_showcase_<capability_a>.xlsx
|   |-- README_<CapabilityB>.md              # if the module exposes another capability
|   |-- example_odk_showcase_<capability_b>.xlsx  # focused capability showcase
|   |-- VALIDATION.md                        # recommended where validation is meaningful
|   |-- ROADMAP_NOTE.md                      # optional
|   |-- THIRD_PARTY_NOTICES.md               # when required
|   `-- ATTRIBUTION.md                       # when required
|-- <ModuleName>Module.kt                    # required: MethodMeshModule entry point
|-- <CapabilityA>Method.kt                   # required: one canonical method implementation
|-- <CapabilityA>CapabilityScreen.kt         # required when the capability has native interaction
|-- <CapabilityB>Method.kt                   # if the module exposes another capability
|-- <CapabilityB>CapabilityScreen.kt         # if that capability needs its own native screen
|-- <Capability>Repository.kt                # only when state/data access justifies it
|-- <ModuleName>DashboardCard.kt             # only if generic dashboard rendering is insufficient
`-- <other module-owned helpers>.kt          # only when genuinely module-owned
```

The folder shown above is the **handoff root**. When admitted to the
repository, that folder belongs at:

```text
app/src/main/java/com/example/methodmesh/modules/<module_name>/
```

Do **not** include `app/`, `src/`, `main/`, `java/`, `com/`, `example/`,
`methodmesh/` or `modules/` as wrapper directories in the returned
artefact. The receiver already knows the destination.

If the handoff is zipped, the ZIP must open to exactly one top-level
`<module_name>/` directory. Do not add an extra wrapper such as
`MethodMesh/`, `<module_name>_handoff/`, `app/` or `modules/`.

### File placement rules

- `<ModuleName>Module.kt` is the single module entry point and owns
  discovery-facing module metadata.
- Each independently invokable capability must have a clearly
  identifiable canonical method implementation inside the module.
- Native screens, dashboard components, repositories and helpers stay
  beside the module code. They are implementation details of that
  module, not shared-app files.
- `docs/` contains **all documentation and ODK examples for the module**.
  Do not return a second documentation tree elsewhere.
- Because every independently callable MethodMesh capability must remain
  addressable through the ODK/XLSForm roundtrip, provide one or more focused
  single-invocation showcase workbooks as needed using
  `example_odk_showcase_<purpose>.xlsx`. Each workbook contains exactly one
  MethodMesh capability call, uses canonical unprefixed return fields and does
  not require `methodmesh_return_namespace`. For showcases, `<purpose>` should
  normally be derived from the canonical method ID using filename-safe lower
  snake case, with an additional purpose token only when separate invocation
  modes genuinely need separate examples. Existing `example_odk_<purpose>.xlsx`
  files are migration artefacts: retain them in the active library only if they
  also satisfy the single-invocation rule; otherwise split or archive them.
- For a multi-capability module, repeat the per-capability README,
  ODK example, method implementation and native screen as appropriate.
  Do not collapse independent capabilities into a single private
  dashboard implementation.
- A custom module-level dashboard file is optional. The **Capabilities
  catalogue presence is not optional**: every module and capability must be
  discoverable through the shared catalogue. Add a curated dashboard only
  when it provides a real multi-capability summary or control surface; do not
  create a synthetic dashboard merely to satisfy discovery.
- `Repository.kt` is optional. Do not create repository/service/helper
  layers merely to make the folder look architecturally elaborate.
- Module-specific helpers belong in this folder. Shared framework
  changes do not.

### Non-code artefacts and exceptional integration

If a capability genuinely requires a bundled non-code artefact such as
firmware, a model, a template or static data, include it inside a clearly
named module-local subfolder **only if the current MethodMesh
architecture already supports loading that artefact from the module**.

If current architecture requires a file to live elsewhere in the
repository, do not fabricate that repository tree in the handoff.
Describe the required placement as an explicit integration requirement
outside the returned folder.

The same rule applies to genuinely necessary shared-framework changes:
state the change separately in the handoff notes. Do not return modified
`HomeScreen`, shared navigation, project Gradle files or other central
files as though they were part of the module.

### Handoff cleanliness

Do not hand back:

- loose Kotlin files;
- a separate top-level `docs/` folder;
- a reconstructed whole-app or repository tree;
- duplicated wrapper folders;
- unrelated app/shared/framework files included merely for context;
- APKs, build outputs, Gradle caches or generated intermediates;
- IDE/editor metadata such as `.idea/`;
- operating-system metadata such as `.DS_Store` or `__MACOSX/`;
- a ZIP whose extraction location or intended module root requires
  guessing;
- a module that needs central UI special-casing;
- a module with an individual capability that cannot be selected for
  presets/protocols or invoked through ODK.

## Auto-discovery

Modules expose one object implementing MethodMeshModule .

The app discovers modules automatically. Do not add a one-off central
registration list.

## Module-owned metadata

A module owns:

method IDs; descriptors; settings; output fields; capability screens;
docs; examples; dependencies; icon hint; version and maturity/connectivity metadata;
ODK integration-card descriptors; tests where possible.

## Version and maturity identity

Every admitted module exposes a nonblank **module version** and every independently callable capability exposes a nonblank **capability version**. Capability version is the authoritative reproducibility identifier for the implementation contract that produced an execution. Module version identifies the packaged module release/context visible to the operator.

A module SHOULD declare its own semantic release version when it has an independent module release lifecycle. During migration of older modules that only version their contained capabilities, shared metadata infrastructure MAY derive the displayed/audited module version deterministically from the highest contained capability version. Such derivation is a compatibility rule, not evidence that all contained capabilities have identical versions. Capability version remains authoritative for an individual execution.

Version and maturity have one source of truth. Shared Home/Capabilities/Workbench surfaces, capability headers and the execution-envelope builder MUST consume the same canonical metadata rather than maintaining capability-specific version/status tables.

When an execution completes, MethodMesh freezes the producing module/capability identity, version and maturity into the `ExecutionResult`. A later application/module upgrade MUST NOT cause regenerated/exported historical sidecars to claim that the newer capability version produced the older execution.

## Status and connectivity metadata

Production/development state is explicit metadata. It MUST NOT be inferred from
directory placement, whether an XLSForm exists, whether a capability appears in
Workbench, or whether a feature happens to build.

Every admitted module and every independently callable capability carries
exactly one **maturity state**:

- `Production` (`production` on the execution-envelope wire)
- `Development` (`development` on the execution-envelope wire)
- `Experimental` (`experimental` on the execution-envelope wire)

Module/capability source metadata MUST use the canonical human labels exactly; legacy aliases such as `Stable`, `Preview`, `Prototype` or arbitrary prose are not valid maturity declarations. Shared code represents maturity as a typed value rather than parsing arbitrary UI strings.

These values are mutually exclusive. A multi-capability module may contain
capabilities at different maturity levels. A module MAY explicitly override its
module-level maturity summary/default. During migration of older modules that
do not yet declare that summary, shared metadata infrastructure derives it
conservatively from contained capability states: all Production -> Production,
all Experimental -> Experimental, otherwise Development. A capability with an
explicit maturity remains authoritative for that individual method; a capability
without an explicit state inherits the module/default state. The derived summary
MUST NOT silently promote an explicitly Development or Experimental capability.

Every admitted module/capability also carries exactly one **connectivity tag**:

- `ONLINE_ONLY`
- `OFFLINE`
- `ONLINE_OFFLINE`

These values are mutually exclusive.

`ONLINE_ONLY` means the core operation requires network access at execution
time. `OFFLINE` means the core operation can perform its declared core work
without network access. `ONLINE_OFFLINE` means the capability has meaningful
supported operating modes both with and without connectivity; it does not mean
merely that a screen can open while offline.

Generic MethodMesh surfaces render the human labels **Production**,
**Development**, **Experimental**, **Online only**, **Offline** and
**Online/Offline** as compact textual status tags. Colour may reinforce the
meaning, but status MUST NOT be conveyed by colour alone.

Status tags are projections of module-owned metadata. Shared UI may filter,
rank and display them generically, but it MUST NOT contain capability-specific
status tables.

## Canonical capability contract

A capability declares its method ID, inputs, settings, runtime-input
policy, outputs, result types, closeout semantics and applicable actions
once in module-owned code/metadata. Shared surfaces consume that
declaration.

The declaration is the source of truth for dashboard actions, direct
native execution, preset authoring/execution, protocol composition,
schedules/widgets where applicable, and ODK/XLSForm transport.

A surface may choose how to present or transport a value, but it must
not silently remove capability functionality. If a declared output
exists, generic result projection must make it addressable to ODK and to
other MethodMesh composition surfaces even when it is not normally shown
in the everyday UI.

Output field names, types and semantics are canonical. ODK namespaces,
media attachment handling, clipboard formatting and dashboard rendering
are projections of those canonical fields, not new field definitions.

## Icon key

Modules may expose an iconKey for generic surfaces such as widgets.

Good broad keys:

document ; location ; language ; hardware ; random ; schedule ; tool .

This is still generic. It does not teach the dashboard about a specific
capability.

# 7. Capability lanes

Capability lanes describe admission/workflow state. The explicit maturity and
connectivity tags in module metadata are the user-visible and machine-readable
authority for admitted modules.

## Explicit tags are authoritative

For code already admitted under `modules/`, do not reconstruct
Production/Development/Experimental state from Git history, source location,
file naming, Workbench placement or test presence. Read the declared tag.

Production results may rank first in normal discovery, but Development and
Experimental capabilities remain discoverable and visibly tagged unless the
user has explicitly filtered them out.

Workbench is an interaction surface/category, not a maturity value. A Workbench
tool still declares exactly one of Production, Development or Experimental.

## Incoming prototype

Prototype code from another chat or contributor that has not been
reviewed.

Location:

incoming_capability_prototypes/

Rules:

do not auto-discover it; do not assume it builds; do not trust its
architecture; treat docs as suggestions.

## Development

Builds and is admitted into modules/ , but is not yet production-reviewed or is
still undergoing material change.

Development capabilities remain discoverable in normal capability/search
surfaces and are visibly tagged **Development**. They may also appear in
Workbench where appropriate.

They must not claim Production status unless they pass the production
checklist.

## Experimental

An Experimental capability is an admitted prototype, proof-of-concept or
deliberately unstable feature that is useful enough to expose but whose
contract, behaviour or UX may still change substantially.

Experimental capability metadata is explicit. Experimental is not a synonym
for broken, and it is not inferred merely because a tool lives in Workbench.

## Production

A production capability:

builds; runs; has native UX checked; has preset UX checked; has
ODK/XLSForm checked; preserves state across rotation where relevant;
returns beef-first outputs; has module docs and focused XLSForm showcase coverage for independently callable ODK-representable capabilities; does not
violate the golden rule; has any required attribution/licence notes; has
a clear production method status.

## Workbench

Workbench contains tools that are useful, technical, diagnostic or
operational, but not normal field primitives.

Examples:

firmware installer; sensor provisioner; app inspector; Bluetooth
inspector; API definition editor; debug tools.

Workbench items can be stable without being “production capabilities” in
the end-user sense.

# 8. Settings and runtime inputs

Capability settings must be declared through MethodSetting .

Use:

BooleanSetting for toggles; ChoiceSetting for dropdown/radio-style
choices; MultiChoiceSetting for checkbox groups; IntSetting and
FloatSetting for numbers; TextSetting only for genuine free text.

Do not use raw text boxes for:

barcode formats;

language choices; output modes; yes/no settings; fixed enumerations;
source selectors; known device/service modes.

## Fixed, runtime and operational inputs

Each setting should conceptually be one of:

1. Fixed preset configuration.

2. Runtime input.

3. Operational control.

Fixed preset configuration is hidden when the preset runs natively.

Runtime input is asked before the action runs.

Operational controls may remain visible when genuinely necessary, such
as changing or reconnecting a Bluetooth device.

## Preset authoring

Preset authoring is a polished projection of the same capability configuration, not a second inferior text-box implementation.

Preferred flow:

```text
configure/test
    ↓
Create preset
    ↓
name + optional description
    ↓
choose Fixed versus Ask when run
    ↓
choose run behaviour
    ↓
choose completion behaviour
    ↓
choose returned-data scope
    ↓
optional persistent logging
    ↓
Save preset
```

The authoring surface SHOULD group those concerns explicitly:

- **Preset** — name and optional description;
- **Configuration** — capability-owned fields with each value clearly marked Fixed or Ask when run;
- **Run behaviour** — Auto / Show UI / Background;
- **After completion** — Return / Share / Save;
- **Returned data** — Result / + Audit / + Full JSON;
- **Logging** — explicit opt-in only.

Do not require a second naming dialog after the configuration is complete.

The raw saved-settings JSON is an advanced inspection surface, not the primary authoring UI. It may be available behind an Advanced/Technical details disclosure.

`CORE`, `AUDIT` and `FULL` remain valid compatibility/transport tokens, but they are not preferred user-facing labels. In the current output contract:

- **Result** (`CORE`) is the practical, caller-facing beef;
- **+ Audit** (`AUDIT`) includes result plus audit/provenance fields;
- **+ Full JSON** (`FULL`) keeps the practical result and exposes the complete structured representation as `methodmesh_full_json`.

Run behaviour and returned-data scope are independent. A background preset may return only Result, and an interactive preset may request Full JSON.

Preset returned-data preferences do not weaken the ODK transport invariant: every handled MethodMesh -> ODK roundtrip still returns/captures `methodmesh_full_json` as required by the ODK contract.

Where capability metadata can establish that unattended execution is impossible, the authoring UI SHOULD disable Background and explain why. Until such metadata is universally available, Background remains an explicit advanced choice and the canonical capability must fail clearly rather than disappearing or pretending to have completed.

# 9. Native run UX

Native MethodMesh is a toolbox. A production capability should feel like a small, purpose-built instrument, calculator, viewer, picker or control surface - not an automatically generated settings form followed by an automatically generated results form.

The preferred interaction model is:

**configure/interact -> see live current result -> Commit -> share/save/finish**

The capability should normally remain on one primary working screen while the user adjusts inputs and observes the current output. A second generic "results page" is not the default pattern.

## Capability-owned, relevant UI

The module owns the meaningful interaction surface for its capability. Use controls and visualisations that make sense for the task: steppers, sliders, segmented choices, pickers, maps, camera views, touch surfaces, charts, music notation, diagrams, previews, meters or other domain-appropriate representations.

The generic MethodSetting renderer is useful infrastructure and may be sufficient for genuinely simple capabilities, but it is not the target production UX for a capability whose task benefits from a richer interface. Do not expose a production capability as a row of raw text fields merely because the inputs can technically be represented that way.

Known enumerations should use suitable selectors rather than free text. Small bounded numbers should generally use steppers/sliders or another constrained control rather than requiring keyboard entry. Human-readable labels belong in the main UI; method IDs, raw field names, manifests and implementation detail belong under Technical details.

A direct single-capability run should not display protocol theatre such as "Step 1 of 1". Generic statuses such as "Ready" or "In progress" should appear only when they convey useful operational state.

The shared app may provide a consistent shell for generic actions such as Home, Cancel, Commit, share/save and Technical details. The module owns the capability-specific body. This preserves the golden rule: shared UI knows the action contract, not the bespoke facts of music, maps, sensors, scanners or any other module.

## Instrument dashboard UI standard

Instrument-like capabilities SHOULD feel like purpose-built instruments rather than generic settings forms. This profile applies to calculators, navigation instruments, sensing panels, scoring systems, timers and other capabilities whose primary interaction is a live or rapidly changing control surface.

The standard does **not** create a second execution model. The same canonical method, settings visibility rules, invocation context, live-working-result lifecycle, Commit boundary, preset/protocol behaviour and ODK/external contracts remain authoritative.

### One coherent working surface

- Prefer one primary screen for **configure/interact -> live current result -> Commit -> post-Commit actions / finish**.
- Do not navigate to a second screen merely to show a calculated result.
- Avoid wizard language such as `Step 1 of 1` for a direct single-capability run.
- Keep the current result visible while settings or instrument controls change.
- The capability-owned panel does not need to resemble the generic `MethodSetting` renderer.

### Instrument visual hierarchy

An instrument panel should normally read in this order:

1. compact instrument identity and current mode;
2. immediately visible major mode selection where switching mode is central to the task;
3. primary live result/readout;
4. task-specific controls and value entry;
5. working/secondary values;
6. transient interaction controls such as a keypad;
7. Commit/finalisation without competing with the live working surface.

Avoid repeated headings that restate information already obvious from the selected mode or active control.

### Visual language

- Prefer calm, technical surfaces with deliberate hierarchy over nested generic cards.
- A dark neutral instrument surface is appropriate where it materially improves legibility and identity, but is not mandatory.
- Use accent colour selectively for selection, active controls, successful state and actionable values; do not make every button equally loud.
- Thin borders and quiet inactive controls are preferred when many bounded choices must remain visible.
- Numeric readouts MAY use a monospaced treatment where this improves scanning and alignment.
- Large typography belongs to the primary value, not navigation or framework chrome.

The target is **technical, calm and field-ready**, not decorative dashboard chrome.

### Density, space and touch behaviour

Instrument dashboards should behave like instruments, not stacked forms. **Compactness means low clutter, not small everything.**

- Keep related controls adjacent and use spacing to communicate grouping rather than as decoration.
- Important modes SHOULD be visible without horizontal swiping where they can reasonably fit in a compact grid or row.
- Reflow a mode grid to additional rows before shrinking important labels below comfortable reading size.
- Do not turn every bounded choice into a large card.
- Visually compact selectors are encouraged, but the actual touch targets MUST remain reliable. High-frequency controls such as calculator keys SHOULD aim for roughly 48dp touch geometry where the available viewport permits it.
- When spare viewport area exists, spend it first on larger text, larger touch targets and clearer state separation rather than decorative whitespace.
- Primary numeric readouts SHOULD be visually dominant; on a normal handset, roughly 30–36sp is a reasonable starting range where layout permits. Expression/value readouts commonly benefit from roughly 20–24sp, while ordinary selector/key labels should normally remain around 13–14sp or larger. These are design ranges, not hardcoded cross-device constants.
- Tiny microtext is appropriate only for genuinely secondary status/audit annotations, not for core mode, unit, value or action labels.
- Android font scaling SHOULD be respected as far as practical. Fixed-height controls must leave enough vertical room to avoid clipping at ordinary accessibility font scales.
- Secondary/unselected controls should be visually quiet so the current state carries the visual emphasis.
- Paired controls belong on the same visual axis; for example, unit-conversion FROM and TO rows should share geometry and place swap within that pair.
- A single important input need not consume a full generic form row merely because the generic renderer would do so.
- Avoid decorative empty space. On a handset, the primary workflow should normally fit within one screen before the system keyboard is shown.

### Full-bleed instrument mode

A capability whose primary interaction is an instrument MAY request or implement a capability-owned full-bleed surface when the standard scaffold would spend more useful space on framework chrome than on the instrument.

In full-bleed instrument mode:

- the capability should use the available capability viewport efficiently beneath app-level navigation;
- generic step badges, repeated capability title/ID, version/maturity badges, Retry and large footer actions need not be duplicated inside the instrument;
- lifecycle actions still exist: Back, Cancel and Commit/Use may be projected as compact controls in the instrument header;
- live deterministic calculation normally removes the need for a Retry action;
- the capability MUST still respect setting visibility, invocation context, working-state preservation, Commit semantics, presets/protocols, ODK/external return behaviour and launch-origin closeout;
- styling is a presentation override, not a new execution path or private capability contract.

### Stable live readouts

Live result/readout bays MUST reserve their normal populated geometry from the start. Empty, calculating, failed and populated states should not make the readout change height or push surrounding controls.

Use stable one-line or deliberately bounded previews with ellipsis where necessary. The full value/working remains available through the normal copy interaction or technical/detail projection. A result appearing should feel like the display changed, not like the whole instrument reflowed.

### Live values, precision and direct copy

- Recalculate immediately when the operation is cheap and deterministic.
- The primary result remains directly tappable to copy its useful answer projection.
- A visible working/formula line may separately copy working plus final answer.
- Copy confirmation should be subtle and transient.
- Presentation controls that affect the current result, such as decimal precision, belong close to the readout and apply immediately.
- A generic Copy action after Commit remains valid even when individual live values are already tap-to-copy.

### Integrated calculator keypad profile

Calculator-style capabilities SHOULD prefer a capability-owned keypad when numeric entry is the primary interaction and this produces a better instrument than invoking the system keyboard.

- Keep the result/display visible near the top while the expression is entered.
- Reserve the lower working region for a keypad sized for reliable one-handed tapping.
- A general numeric keypad may support digits, decimal point, `+`, `-`, multiplication, division, parentheses, backspace, clear and `=`.
- Scientific/engineering entry MAY add an `EXP` key; radix-conversion modes SHOULD expose only digits valid for the selected base; SI-prefix entry MAY expose direct prefix keys. Contextual keypads are preferable to invoking the system keyboard merely because the input alphabet changes.
- Arithmetic MUST be parsed locally with a bounded safe parser and normal operator precedence; do not use `eval` or execute arbitrary code.
- Valid expressions may evaluate live; `=` may remain as an explicit calculator affordance but SHOULD NOT be required merely to reveal a deterministic result.
- The evaluated scalar then feeds the domain operation. Working should preserve both expression evaluation and the subsequent domain calculation where both matter.
- Numeric expression entry using the capability keypad SHOULD NOT summon the system keyboard. Date/text-specific modes may still use appropriate native inputs.

### Post-Commit action bay

A custom or full-bleed instrument does not lose the normal MethodMesh committed-result contract.

On manual/native **Commit**:

- freeze the canonical execution result and keep that committed primary result visible;
- do not silently let later working edits mutate the frozen result;
- reveal the applicable **Copy**, **Share**, **Save to Downloads**, **Include full JSON / audit**, **Done/Home**, and **Edit / new run** actions without forcing a generic result screen;
- where a transient working region such as a keypad is no longer needed after Commit, that region MAY become the compact post-Commit action bay;
- capability-specific styling MAY be used for the buttons, but communication and persistence MUST delegate to the shared MethodMesh committed-result projection/transport infrastructure rather than reconstructing receiver-specific Android intent behaviour inside the module;
- **Share** remains communication-oriented and beef-first; **Save to Downloads** remains the canonical explicit file-oriented persistence path; **Full JSON / audit** remains off by default and uses the canonical FULL projection when enabled;
- **Edit / new run** returns to an editable working state while preserving the distinction from the already committed payload;
- **Done/Home** follows launch-origin closeout and native-preset Return/Share/Save completion policy.

ODK/external automatic-return runs normally suppress this manual native action bay. Commit returns the canonical payload directly to the caller and lets the caller own persistence, unless an explicit external contract says otherwise.

### Contract boundary

A rich instrument dashboard is an aggregation/presentation surface, not an implementation boundary. Every operation and output that belongs to the canonical capability remains independently addressable through direct native use, presets, protocols, ODK/XLSForm, schedules, widgets and supported external invocation where technically representable.

Do not invent dashboard-only result fields, private copies of the calculation, or an instrument-only return schema merely to support the visual design.

## Live current result

Where outputs can be calculated, previewed or acquired during interaction, show the current result on the same screen and update it in real time or immediately after the relevant user action. Do not make the user press Calculate/Go merely to navigate to a second screen containing values that could have been shown in place.

Examples:

- changing a musical root, scale or accidental preference updates the scale/chord display immediately;
- changing polyrhythm pulse counts updates the ratio, pulse structure and visualisation on the same screen;
- changing calculator inputs updates derived values in place;
- moving a map or selector updates the current selected coordinate/Plus Code in place;
- sensor refresh updates the visible readings in place;
- a scan/capture action inserts the acquired result into the current capability screen rather than forcing an unrelated generic result layout.

Explicit Run/Scan/Measure/Refresh/Calculate buttons remain appropriate when the operation is expensive, asynchronous, permission-gated, physically meaningful, externally observable, or should not happen continuously. Even then, the result should normally appear in the same capability screen.

Live values are **working/current results** until committed. They may change as the user changes the configuration or repeats the operation.

## Runtime output projection

Native/runtime presentation is deliberately beef-first.

A capability MUST NOT default to a generic or arbitrary second "result screen".
Even when there is only one output, the result remains part of a polished
capability/toolkit dashboard. The interaction surface, current result,
committed result and relevant actions should feel like one coherent tool.

For file/media outputs, present a meaningful artefact card or equivalent with a
human filename/description and appropriate **Save**, **Share** and/or **Export**
actions. Do not present a raw Android URI or private filesystem path as the
useful result.

Structured/audit JSON remains available as salad, but is normally secondary or
optional in native runtime. Runtime UI should not force the user through JSON
or metadata merely to get the useful output.

For scalar/text outputs, every value displayed as a result is tap-to-copy using
its useful clipboard projection. For file/media outputs, tapping the visible
filename may copy the human-facing filename/identifier where useful, while the
primary actions remain Save/Share/Export rather than copying an internal URI.

## Tap-to-copy invariant

Any calculated or returned scalar/text value presented as a result in native MethodMesh should be directly tappable to copy its primary clipboard value. This applies on capability screens as well as dashboard cards. **Legacy/generic result pages are not exempt:** while they remain in the app, every displayed result value on the generic result surface must itself be tappable to copy rather than relying only on the page-level Copy action.

Copy the useful value, not the UI label or debug field name. For example, tapping a Plus Code copies the Plus Code itself, not `Plus Code: ...`. The capability may define whether a unit is part of the useful clipboard representation, but labels and surrounding prose are not.

Provide subtle confirmation such as a snackbar/toast or equivalent accessible feedback. Do not require a separate Copy button for every individual value when direct tap-to-copy is available. A generic Copy action may still copy the capability's primary committed result.

## Commit is the finalisation boundary

`Commit` is the normal native action that says: **this is the result I want to keep/return from this execution**. It is distinct from Run/Scan/Calculate, which may update the working result.

Before Commit, the result may remain mutable. On Commit, MethodMesh freezes the canonical payload for that execution, performs any final result construction needed by the capability, records final hashes/timestamps/audit material where applicable, and enters the committed state.

Commit should normally **not navigate to a second generic result page**. The same screen should transition cleanly into its committed state and reveal the appropriate post-commit actions:

- Share;
- Save to Downloads where meaningful;
- Copy primary result where meaningful;
- Include full JSON/audit toggle or equivalent advanced export control;
- Done/Home;
- Retry/Edit/New run where meaningful.

The committed primary result should remain visible. Technical details and JSON remain secondary/progressive disclosure.

If the user edits inputs after commitment, do not silently mutate the already committed payload. Either return to an explicit editable/new-run state or require Retry/Edit/New run so the distinction between the committed result and the next working result remains clear.

## Sharing and saving after Commit

Native **Share** and **Save/Export** are deliberately different transport contracts. Do not make one operation imitate the other merely because a storage app happens to appear in the Android Sharesheet.

### Native Share is communication-oriented

Share only the beef by default.

Examples:

barcode scan shares only the decoded payload; Plus Code capture shares only the Plus Code; translation shares only the translated text; image redaction shares the redacted image with useful human text where relevant; document scanner shares the chosen document/text output; sensor read shares the primary readings; conversation translator shares the transcript.

For ordinary scalar/text results, native Share MUST represent the useful human result in **two equivalent forms at the same time**:

- `Intent.EXTRA_TEXT`, so messaging/communication targets receive normal message text; and
- a caller-readable `text/plain` sidecar stream with a coherent run-specific filename (for example `methodmesh_random_number_20260911_162145_123Z_result.txt`), so file-oriented receivers in the Android Sharesheet have a real, identifiable file to persist.

The text sidecar is a receiver-compatibility projection of the same communication payload, not a second independent result. It MUST contain the same final text carried in `Intent.EXTRA_TEXT`. A text-only result therefore remains a communication share while also being saveable by file-oriented Sharesheet targets. The sidecar filename MUST identify the MethodMesh capability/run rather than using a bare generic name such as `result.txt` or `methodmesh_result.txt`. **Save to Downloads** remains the canonical explicit persistence operation and is not replaced by Sharesheet saving.

Relevant file/media beef is shared as actual typed streams, using readable `content://` URIs and read permission grants. **File-bearing shares are file-first:** real files precede any generated text sidecar in `EXTRA_STREAM` and `ClipData`, and `ClipData` advertises all included MIME types rather than only the first item. Useful summary text and optional canonical audit remain in the accompanying `text/plain` sidecar. Do NOT also set `Intent.EXTRA_TEXT` on a file-bearing share: receivers may take that competing message route and deliver only the filename/summary instead of the files. The simultaneous message-text plus text-file rule above applies to text-only results. Media MUST NOT be reduced to a URI/path string. This compatibility correction follows the user-reported scanner/trusted-timestamp file-sharing regression on 28 October 2026; it is shared policy, not a named-receiver exception.

Capability-owned domain artefacts such as a PDF, GPX, CSV, ZIP, template JSON/YAML or other file that is itself part of the useful result remain real typed attachments. This rule about debug JSON does not demote a genuine domain artefact merely because its file format happens to be JSON.

### Full JSON/audit on native Share and Copy

The **Include full JSON / audit** control is **off by default** for manual/native runs. Its main purpose is diagnostics, provenance inspection and debugging; it is not part of the normal human-facing result.

When the option is off:

- For text-only results, Share sends beef text in `Intent.EXTRA_TEXT` and materialises the same text as the `text/plain` result sidecar;
- For file-bearing results, Share sends the real files first and useful summary in a text sidecar, without a competing `EXTRA_TEXT` message;
- Copy copies the beef text;
- Save/Export writes the beef/text and relevant media/domain artefacts.

When the option is on:

- Share MUST keep exactly the same media/domain attachment set as it would with the option off;
- canonical FULL execution JSON is appended to the textual share payload, normally after a clear `metadata.json` marker;
- the `text/plain` result sidecar MUST contain that final beef-plus-JSON textual payload; text-only results also carry it in `EXTRA_TEXT`, while file-bearing results keep the file-first envelope without `EXTRA_TEXT`;
- generic Copy may append the same canonical FULL JSON as text where a clipboard representation is sensible;
- debug/audit JSON MUST NOT be added to the generic Android Share as a separate `application/json` stream, because doing so changes the share envelope and can cause messaging/media receivers to drop the useful attachments;
- the toggle MUST use the shared canonical FULL execution projection, not a module-private map or ad-hoc JSON substitute.

Modules MUST NOT special-case WhatsApp, Files by Google or another named receiver. Target compatibility policy belongs in shared transport code. Module-specific sharing is allowed only where the capability is deliberately delivering a domain artefact or workflow action distinct from generic committed-result sharing.

### Save/Export is file-oriented

**Save to Downloads** is the canonical persistence route for a manual committed run. The generic saved bundle uses one coherent, run-specific filename stem derived from the human capability/run label plus a UTC timestamp, for example `methodmesh_compass_20260911_162145_123Z`. Files belonging to that operation MUST remain recognisable when detached from their containing folder. The bundle is therefore:

- `<stem>_result.txt` when there is human-readable beef text;
- every relevant media/domain artefact as a real file with an appropriate MIME type, preferably `<stem>_<source-name>.<ext>` when a useful source/display name exists and otherwise `<stem>_media_<n>.<ext>`;
- saved media MUST preserve its specific media type/usable extension from resolver MIME metadata when a `content://` source does not expose a filename extension;
- `<stem>_metadata.json` only when **Include full JSON / audit** is enabled.

Bare generic filenames such as `result.txt`, `metadata.json`, `media_1.jpg` or `methodmesh_result.txt` MUST NOT be emitted by the generic manual Share/Save transport. Capability-owned domain artefacts with established meaningful filenames (for example GPX, CSV, PDF, proof ZIP or template files) MAY retain those domain-native filenames.

The JSON toggle therefore affects file persistence differently from communication sharing: Share appends debug JSON to human text, while Save materialises it as the `metadata.json` sidecar. A manual run MUST NOT save FULL JSON by default merely because the capability has it available internally.

A capability with a genuine domain export operation may additionally offer named exports such as CSV, GPX, ZIP or PDF. Those exports do not replace the generic committed-result contract unless the exported file is itself the complete primary beef for that capability.

### ODK/external return is a separate contract

ODK/external roundtrip MUST NOT inherit the user's native Share/Save toggle. On every handled ODK return, MethodMesh returns the capability data required by the declared contract, canonical `methodmesh_full_json`, and every applicable file/media attachment as a caller-readable `content://` attachment with the required URI grants/`ClipData` transport. ODK therefore always receives **data + canonical JSON + media/files**, even though FULL JSON is optional in manual/native Share and Save.

For a preset with an explicit persistent log, each completed invocation also updates the log bundle. This logging is independent of whether the user shares or saves that individual result.

Do not automatically save internal archive copies merely because the user committed a result. Commit finalises the execution; Share/Save are explicit communication/persistence actions.

## Origin-aware Home, Done and closeout

Home/Done/Commit closeout is determined by the launch origin, while the capability implementation remains the same:

- **Workbench launch:** Done/closeout returns to the originating Workbench surface and retains its selected module; gateway selection does not complete provisioning.
- **Normal app/direct/preset launch:** Home or Done returns to the MethodMesh dashboard.
- **Widget launch:** Home/Done after the action returns to the Android desktop.
- **ODK/external roundtrip:** Commit returns the canonical result through the external transport and finishes back to the caller; Cancel returns cancellation to the caller. Do not route through the dashboard or generic native share/save flow.
- **Protocol launch:** Commit closes the current step and returns control to the protocol runner so it can advance or present the next rail.
- **Schedule launch:** closeout returns control to the schedule engine; do not leave the schedule stuck on a capability result screen unless manual confirmation is explicitly required.

The old generic `Submit` label is not right for ordinary native completion. Use `Commit` for finalising the current capability result and `Done`/Home for leaving an already committed execution. Use domain-specific verbs such as Scan, Measure, Translate, Generate or Calculate for the operation itself where useful.

## Native run requirements

Native runs should:

- ask only what is needed;
- use a polished, capability-relevant interaction surface;
- show current results in-place as soon as they exist;
- preserve working and committed state across orientation changes;
- make displayed calculated/returned values tap-to-copy;
- use Commit as the explicit finalisation boundary;
- reveal share/save/export actions after commitment rather than forcing a generic result page;
- hide raw settings, method IDs, JSON and diagnostics behind Technical details where useful;
- avoid automatic internal saves;
- route Home/Done according to launch origin.

Native runs should not:

- default to settings page -> Go -> generic results page when an integrated live screen is feasible;
- dump huge JSON on the user by default;
- show raw output field names such as `music_polyrhythm_ratio_a` as the primary human-facing label;
- show fixed preset settings again unless the user explicitly enters Edit;
- make buttons act like checkboxes;
- use long verbose explanatory text where labels/visual structure suffice;
- display `Step 1 of 1` rails for an ordinary single capability run;
- jump to the wrong destination after closeout.


## Destructive actions

Deletion of persistent user/project objects requires explicit confirmation, including presets, protocols, schedules, registered devices, stored configuration, server-side form deletion and other irreversible persistent objects.

The dialog names the object and describes the consequence accurately. Cancel is the safe/default action. Back or tapping outside cancels.

Do not add destructive confirmation to reversible operations such as Archive, Hide, Disable, Pause, provider-specific Undeploy or access revocation unless that operation itself discards data.

Bulk deletion states the number of objects affected. If an object is referenced by protocols, schedules, widgets or other persistent objects, show the dependency before deletion.

# 10. ODK/XLSForm contract

ODK calls MethodMesh through Android intents, normally from an XLSForm
group.

Rules:

intent calls should be made via groups; inputs use input\_\* intent
parameters; return fields are group children; blank return fields must
not overwrite request parameters; ODK supplies its own UI and values;
MethodMesh should not force ODK callers through native setup dialogs;
MethodMesh should store nothing merely because it is handling an ODK
contract; MethodMesh returns data to ODK and lets ODK own the
submission.

ODK has its own route through the same capability contract. If ODK supplies all required inputs and no MethodMesh-side interaction is needed, execute directly and return the result without showing native setup or post-commit share/save UI.

If the capability requires MethodMesh-side interaction - for example a camera, map, drawing surface, hardware interaction or other visual selection - ODK may launch the normal polished capability screen in **external-roundtrip mode**. That screen uses the same live-result and Commit semantics, but Commit returns the canonical payload directly to ODK and finishes the MethodMesh activity. It does not send the user to the dashboard. Cancel returns cancellation cleanly to ODK.

ODK owns form persistence and submission. Native Share/Save controls are normally suppressed in external-roundtrip mode unless an explicit contract calls for them.

## Shared Artifact Service and generated module artifacts

The core Artifact Service owns file identity, resolution, provenance and handoff. Persistence is an independent decision: producing or selecting an artifact does not save it in Files. Origins are `BUNDLED`, `MANAGED` and `EXTERNAL`; lifecycles are independently `PERSISTENT`, `SESSION` and `TRANSIENT`. Generated derivatives have managed origin and record their parent and operation. Bundled inputs are read-only; edits create new artifacts.

`ArtifactRef` is an opaque `artifact://` identity. Capability adapters can pass it internally and resolve a byte stream without constructing module-private paths. Existing canonical result fields and ODK content-URI/read-grant contracts remain unchanged. A reference is not itself an Android attachment URI. The transport boundary must materialise or stream bytes and grant access using the existing Android transport machinery.

`ArtifactPickerRequest` is the shared MIME/origin/lifecycle/search contract. Selection returns a reference without persistence. `ArtifactPicker` supplies the reusable native selection surface. **Files** is a persistent view (`ArtifactStore`) over that service, with explicit import. ODK Forms retains its specialised deployment semantics while reading bundled bytes through the same service. Reference Library, Ink, TSA and other capability adapters can adopt this contract incrementally; this first implementation does not migrate their existing repositories or result contracts.

Every working artifact belongs to a caller-supplied session. The producer defaults to transient; explicit `persist` creates an immutable managed persistent copy. The coordinator releases working references only after all consumers have read them. Launching an Android share chooser is not confirmation that a recipient has consumed an attachment. `endSession` removes that session's working bytes, leaves persistent artifacts untouched and never deletes linked external files. Current in-flight references are process-scoped, survive activity recreation through the application-scoped service, and do not promise recovery after process death. Abandoned workspace eviction and durable workflow recovery remain follow-up work; callers must explicitly complete sessions.

### Generic transport substrate

MethodMesh messages exchanged with external devices use the generic core transport substrate. `MethodMeshTransportEnvelope` carries stable message identity, logical source and destination endpoints, message classification, optional module/capability routing, timestamps, correlation fields, an opaque versioned payload and bounded metadata. Transport-local addresses remain inside registered providers and bindings.

By default the runtime persists inbound messages before dispatch, suppresses duplicate message IDs, and persists outbound messages before provider delivery. Inbox and outbox states distinguish queued, sent, delivered, retryable, permanent, expired, received, dispatched, consumed and failed outcomes. Journals are bounded and prunable. Provider failures are isolated, and an unavailable provider leaves outbound work queued or retryable.

A provider MAY declare that it owns its own durability boundary when the generic journal would violate a stronger transport-specific invariant. In that case the provider MUST provide equivalent-or-stronger durable queueing, retry and deduplication itself, and core MUST NOT duplicate that provider's inbound or outbound plaintext into the generic journal. The ESP-NOW Field Transport provider uses this exception so only its E2E ciphertext is durable; decrypted envelopes are passed to consumers transiently in memory.

Modules register transport providers and consumers through the generic contract. **MethodMesh Field Transport (MFT)** is the field-oriented orchestration layer above those provider contracts; it owns transport-neutral logical addressing, traffic-class semantics and future route selection while concrete modules own BLE, serial, LAN, ESP-NOW, future LoRa/Internet/satellite bearers, provisioning, authentication and firmware lifecycle. MFT MUST NOT leak provider-local addresses into application identity. Transport delivery does not bypass capability Commit semantics, create a parallel ODK message path or imply Files persistence for every payload.

### Build-time module XLSForm projection

Module folders and their `docs/` XLSForms remain canonical, self-contained drag-and-drop packages. `generateMethodMeshArtifacts` uses Python 3 (standard library only) to discover workbooks, read row-oriented settings, hash and copy bytes, and generate `app/build/generated/methodmeshArtifacts/assets/methodmesh/artifacts/index.json`. No separate author-maintained central registry is required. Source workbooks are never moved or rewritten. Stable artifact identity uses the declared module ID and module-relative source path; `form_id`, title, version and content hash remain separate fields. Filename changes can change the artifact reference, but never silently change `form_id`.

The ODK Forms catalogue reads this generated index; each workbook is independently indexed, including structurally recognisable legacy names. Duplicate filenames in different modules cannot overwrite each other. Gradle tracks XLSForms, module metadata sources and the compiler as inputs, skips unchanged generation, and removes stale generated workbook copies when sources are removed. Changes to ordinary capability implementation files do not invalidate the artifact task. This initial task uses Gradle up-to-date checking; it does not claim remote build-cache support.

### Log bundles and Files

Persistent preset logs are first-class Files collections. The human-readable
summary is the primary preview and clipboard projection. The JSONL data and
media members remain available for inspection, export and audit. Copying a
preview copies only the readable summary; Save/Export and Share operate on
the complete bundle. A log member may be selected by its artifact reference,
but bundle export resolves the collection and includes all members.

Malformed XLSX archives fail generation with source attribution. Non-XLSForm workbooks are reported and excluded. Naming and policy findings remain in each indexed entry rather than silently hiding migration debt. The compiler performs preliminary structural/policy checks, not full pyxform conversion, provider validation or runtime method-contract resolution. `structural_checks_passed` is not a claim of canonical capability coverage or provider admission.

### v1.07 XLSForm policy applied to this projection

The supplied v1.07 XLSForm policy update supersedes older broader-example language in this edition: one canonical example demonstrates exactly one declared capability with exactly one MethodMesh invocation. Canonical examples use unprefixed declared return names, capture `methodmesh_status` and `methodmesh_full_json`, and do not require `methodmesh_return_namespace`. Namespace projection remains supported for intentionally composed user-authored forms.

Generic duplicate-name checks are group/repeat-scope aware. Kobo global-name collisions are separately attributed provider-compatibility findings. Canonical examples require globally unique nodes for unchanged portability. Existing multi-call/namespace examples are migration or archival artifacts, not canonical coverage. Indexing them does not promote them to conformance. Source migration, complete capability/output validation and provider testing remain required before claiming v1.07 compliance; build-time indexing must not silently repair or rename source forms.

Validation commands for this increment:

```sh
python3 -m unittest discover -s tools/artifacts -p 'test_*.py'
./gradlew :app:testDebugUnitTest --tests 'com.example.methodmesh.core.artifacts.*'
./gradlew :app:assembleDebug
```

The 2026-09-08 foundation increment built a debug APK, passed six artifact-service and three compiler tests, and verified byte-for-byte agreement for 366 source/generated/APK workbooks. Of these, 123 had preliminary policy findings. Unchanged Gradle indexing was confirmed up-to-date. The full unit suite had 195 tests and the same 16 failures recorded before this increment (189 baseline tests); those existing failures are not a passing release gate. Documentation hygiene reported zero errors and 30 warnings. No device-level signing, sharing or ODK roundtrip was exercised for this increment.

## ODK capability parity

ODK is a first-class invocation surface for the same MethodMesh
capability contract. It is not a reduced API containing only the outputs
currently used by example forms.

Anything MethodMesh can do through a declared capability must be
invokable from ODK where Android/ODK transport can represent the
interaction. Anything a declared capability can return must be
requestable/returnable to ODK, however obscure the field may be and
regardless of whether a real-world form is expected to use it.

This requirement applies to scalar values, structured values, hashes,
diagnostics/audit fields, media/file URIs, calculated values and other
declared outputs. Where a type requires transport machinery, such as
ClipData and read grants for binary artefacts, the transport layer
provides that machinery without changing capability semantics.

Example XLSForms are examples, not allow-lists. Adding a new capability
output does not require a bespoke ODK code path; the generic
projection/transport layer must expose it from the canonical output
contract.

## Direct and interactive ODK acquisition

ODK may satisfy a capability input directly from form state or deliberately ask
MethodMesh to acquire that input through the capability's polished native UI.

Examples include:

- ODK supplies a text value directly;
- ODK supplies a file attachment from an earlier form step;
- ODK launches MethodMesh text entry;
- ODK launches the MethodMesh file picker;
- ODK launches a camera/map/drawing/device interaction owned by the capability.

If ODK supplied the original text/file, MethodMesh normally returns only the
newly produced beef plus metadata; it MUST NOT gratuitously return a duplicate
copy of the caller's source.

If MethodMesh acquires the source on ODK's behalf, the acquired value becomes
part of the ODK roundtrip result: acquired text returns as text, and an acquired
file returns as an actual ODK attachment.

Optional operational inputs such as endpoint/TSA URL, timeout, precision,
quality or other modifiers remain declared canonical inputs. The Integration
Card distinguishes direct input fields from interactive acquisition modes.

## ODK Integration Card

Every module exposes a standard **ODK Integration Card**. A multi-capability
module contains one clearly separated block per independently callable
capability.

The card is both a user/developer aid and a review artefact. It MUST be
sufficient for an XLSForm author to call the capability and capture its
declared returns without reading Kotlin source.

Where possible the card is rendered from the canonical module/capability
descriptor rather than maintained as an unrelated second schema.

Each capability block contains, in this order:

```text
ODK INTEGRATION

Capability
<human display name>
<canonical method ID>

Tags
<Maturity: Production | Development | Experimental>
<Connectivity: Online only | Offline | Online/Offline>

ODK INPUTS
<canonical input key> | <ODK type> | <required/optional> | <meaning>
...
Interactive acquisition:
<MethodMesh UI acquisition modes, or None>

INTENT CALL
<exact copyable canonical intent call>

MODIFIERS
<modifier name> | <type> | <default/optional semantics> | <meaning>
or: None

CANONICAL RETURNS
<canonical return key> | <ODK type> | <always/conditional> | <meaning>
...
methodmesh_full_json | text/JSON | always | metadata/audit payload

RETURN FIELD PLACEMENT
<canonical key> -> <example XLSForm leaf/path>
Canonical example: unprefixed return keys, one MethodMesh call, no return namespace

FILE RETURN SEMANTICS
<which returns are actual ODK attachments and under what condition>

RUNTIME
Inputs: <canonical runtime inputs>
Beef: <primary runtime outputs/actions>
Metadata: JSON available secondarily/optionally
```

The exact intent call is directly copyable. Canonical field/key names should
also be directly copyable in UI where practical.

The card MUST distinguish:

- canonical MethodMesh input/output keys;
- XLSForm question/leaf placement;
- direct ODK inputs versus MethodMesh-side interactive acquisition;
- always-returned versus conditional returns;
- scalar/text/JSON values versus real submission attachments;
- modifiers from required inputs.

If no modifiers exist, the card says **Modifiers: None** rather than silently
omitting the section.

The card is part of review parity. If the card, descriptor, runtime code and
shipped XLSForms disagree, the module is not review-complete.

## Namespaces and XLSForm groups

Canonical return keys remain short, stable capability-contract keys.

ODK/JavaRosa can disambiguate repeated leaf names that live at different
instance/group paths, so repeated names in separate groups are not automatically
a generic XLSForm syntax error. Kobo's importer is stricter and may reject a
workbook when the same survey node name appears more than once anywhere in the
form.

Canonical MethodMesh examples therefore avoid the portability problem rather
than teaching namespace customisation:

- each canonical example contains exactly one MethodMesh capability invocation;
- canonical return fields use their ordinary unprefixed contract names;
- canonical examples MUST NOT set `methodmesh_return_namespace`;
- survey node names in a canonical example SHOULD be globally unique so the
  same workbook can be uploaded unchanged to ODK Central and Kobo where the
  underlying question/attachment features are supported.

`methodmesh_return_namespace` remains a supported **advanced composition
feature** for user-authored forms that deliberately combine several MethodMesh
calls or otherwise need a flat collision-free return map:

```text
methodmesh_return_namespace='photo'
```

The namespace projector then prefixes returned keys:

```text
redacted_image        -> photo_redacted_image
redacted_image_sha256 -> photo_redacted_image_sha256
methodmesh_full_json  -> photo_methodmesh_full_json
```

This advanced feature is part of the transport contract, but it is not part of
the canonical example contract. If a MethodMesh-supplied example needs a return
namespace merely to avoid collisions between several MethodMesh calls, split
the workbook into separate single-invocation examples instead.

Validation distinguishes these concerns. Group-scoped duplicate names may be
valid under generic ODK/XLSForm syntax, while a provider-portability check may
still flag global duplicates for Kobo. A global duplicate-name failure in a
canonical MethodMesh example is therefore an example-authoring/portability
defect, not a reason to silently rewrite the canonical workbook during upload.

## Flat + full JSON

The current ODK showcase pattern is:

```text
methodmesh_status + capability-relevant declared return fields + methodmesh_full_json
```

Every normal MethodMesh -> ODK roundtrip returns/captures
`methodmesh_full_json` as the standard metadata/audit JSON payload, including
when the useful beef is primarily a file or media attachment. A fatal Android
transport failure that prevents any result from being returned at all is the
obvious exception, not a different capability contract.

`methodmesh_full_json` is the shared complete execution/audit projection. A
showcase retains it even when useful scalar/media fields are also projected.
Every generated FULL envelope contains the shared versioned `time_assurance`
object described in the Output Contract. That object is injected centrally and
is not a capability-owned output field. Native runtime may keep the FULL JSON
secondary/optional; ODK always receives the metadata projection as part of a
successful/handled roundtrip.

The universal `time_assurance` object is policy-neutral evidence. Canonical
XLSForms MUST NOT duplicate the complete object into a synthetic family of
flat clock fields. A capability or governed workflow whose result genuinely
depends on time MAY additionally expose a small number of useful flat temporal
results, but its explicit temporal policy/decision remains separately recorded
from the underlying Clock Assurance evidence.

`methodmesh_status` is the shared transport status used by the showcase forms;
it is not a substitute for capability-specific success semantics where those
are separately declared.

For media-producing capabilities, the useful return set normally includes the
main attachment-compatible media field plus relevant scalar/hash fields and the
shared full JSON payload.

Example:

```text
methodmesh_status redacted_image_uri redacted_image_sha256 methodmesh_full_json
```

Do not manufacture a uniform capability-specific success field, timestamp or
`*_json` field in an XLSForm when the runtime does not declare one. The current
capability contracts are heterogeneous in those fields. Universal temporal
provenance is the deliberate exception: it is defined centrally inside the
canonical FULL envelope as `time_assurance`, not as invented XLSForm leaves.
Any other future universal success/capability-payload envelope must likewise be
defined centrally and projected consistently; it must not emerge as an
XLSForm-only convention.

## Binary artefacts and ODK attachments

When files/media are in play, the **ODK-visible result is an actual submission
attachment**. ODK MUST NOT be left with a raw URI or private/obscure filesystem
path that only makes sense inside MethodMesh or Android storage.

Android transport may internally use a temporary `content://` URI to move the
bytes between apps. The shared transport layer:

- places the URI in returned `ClipData` as required by the caller contract;
- adds `FLAG_GRANT_READ_URI_PERMISSION`;
- exposes/copies the bytes into the caller's attachment field;
- keeps transport plumbing central rather than capability-specific.

The XLSForm author should capture an attachment-compatible field, not an
internal MethodMesh URI string.

Internal temporary URIs/private paths are transport implementation details and
MUST NOT be presented as the useful ODK payload or as a substitute for the
attachment. New/reviewed ODK contracts should not expose obscure local paths in
metadata JSON either.

If a historical stable capability output includes a URI-named field, preserve
contract compatibility deliberately while migrating the ODK projection to a
real attachment; do not silently break a stable method contract merely to tidy
the name.

## No MethodMesh storage on ODK return

When handling ODK/external-app contracts, MethodMesh should not create
extra output-folder saves. It should return the actual value/attachment through
the caller contract and let the caller own persistence.

Temporary/cache files needed to expose an artefact through FileProvider
are acceptable as artefact source files. Extra “just in case” MethodMesh
archive copies are not.


## Browser/Enketo external call-out bridge

A stock browser-hosted Enketo form may invoke MethodMesh without modifying the
Enketo deployment. This is a **browser adapter over the same canonical capability
contract**, not a second capability API. A browser call selects the normal
`method_id` and supplies normal `input_*` values; `LaunchConfigParser` and the RIL
transport adapter resolve them through the same external workflow used by Android
callers.

The browser entry route is a user-initiated `methodmesh://` VIEW/BROWSABLE deep
link, commonly wrapped by Chrome's `intent://...#Intent;scheme=methodmesh;end`
syntax. The public intent router is transient and MUST NOT turn a browser call into
an ordinary MethodMesh navigation session. After the requested capability commits
or cancels, MethodMesh returns the user to the **existing browser task and live
form/tab**. It MUST NOT navigate to MethodMesh Home and MUST NOT relaunch the
browser in a way that creates a new tab or reloads the form.

Browser task-navigation flags such as `FLAG_ACTIVITY_NEW_TASK` are transport
metadata, not capability inputs. They MUST NOT be propagated across the internal
`startActivityForResult` boundary to the external workflow, because that can
separate the child workflow into another Android task and cause an immediate false
completion. URI grant flags may be preserved. **Non-browser Android/ODK callers
retain their existing Intent action/data/categories/extras/ClipData/flags and
Activity-result contract.** The browser bridge must not weaken or silently alter
the ODK path.

### Browser return modes

A stock web page cannot receive an Android `Activity` result from an arbitrary
native application and cannot allow that application to programmatically write
into a live HTML control. MethodMesh therefore uses an explicit browser return
adapter after capability completion:

- omitted `input_browser_return`, or `input_browser_return=clipboard`: copy the
  projected MethodMesh result to the Android clipboard as a versioned JSON
  envelope;
- `input_browser_return=clipboard_media`: do the clipboard return and also
  publish returned `content://` media through Android MediaStore so the user can
  choose it in the form's ordinary image/file picker;
- `input_browser_return=none`: perform the round trip but create no browser
  clipboard/media return.

Media publication is **opt-in**. The bridge MUST NOT create a public MediaStore
copy merely because a capability happened to return a content URI. This is the
browser exception to the normal transient-artifact rule and therefore requires an
explicit `clipboard_media` request.

The clipboard envelope is currently version 1 and contains at least:

```json
{
  "methodmesh_browser_return_v": 1,
  "status": "completed",
  "created_at": "...",
  "methods": ["<canonical method id>"],
  "request_ref": "<optional caller reference>",
  "fields": { "...": "..." },
  "media": [],
  "warnings": []
}
```

`status` follows external closeout (`completed` or `cancelled`). The `fields`
projection MUST respect the existing external return/payload contract; the browser
adapter MUST NOT widen a caller's selected scalar return scope merely because the
browser cannot receive an Android result directly. Existing external binary-return
semantics remain available to the adapter so requested media can be exported.
Cancellation SHOULD replace the clipboard with a cancellation envelope rather
than leave a stale successful payload from an earlier run.

The Android clipboard is a user-mediated interoperability channel, not a private
storage service. Browser forms handling sensitive results should request and paste
only the data they actually need, and callers should not treat clipboard presence
alone as authentication or provenance.

### Browser media hand-off

Web security prevents MethodMesh from silently filling an Enketo/HTML
`<input type="file">`. For `clipboard_media`, the bridge copies returned media
byte-for-byte into the appropriate public MediaStore collection and records the
published filename, MIME type, relative path and SHA-256 in the clipboard
envelope. Reference locations are:

- images -> `Pictures/MethodMesh`;
- video -> `Movies/MethodMesh`;
- audio -> `Music/MethodMesh`;
- other files -> `Downloads/MethodMesh`.

The user then selects the newly published object through the ordinary Android
picker used by the Enketo attachment question. The MediaStore SHA-256 can be
compared with a capability-declared hash where one exists. Stock Enketo cannot be
made to attach the file automatically without controlling or extending the web
application.

This browser media path is distinct from ODK Collect. ODK continues to receive the
original attachment through Activity-result extras/`ClipData`/URI read grants and
MUST NOT gain an extra MediaStore save because the browser bridge exists. Current
browser MediaStore publication requires Android 10/API 29 or later; failure to
publish media must be surfaced in the clipboard `warnings` rather than reported as
successful attachment.

### Capability neutrality

The browser bridge is generic. A browser form should normally call the same
canonical capability used by Dashboard, presets, protocols and ODK rather than
requiring a browser-specific reimplementation. Capability-specific browser helper
methods are permissible only where they provide a genuine additional canonical
operation or proof object; clipboard handling, browser-task return and MediaStore
publication belong to the shared transport layer.

The alpha integration has been exercised with local biometric confirmation and
with `visual.magnifier.capture`, demonstrating both scalar/structured return and a
media-producing capability without modifying the Enketo installation.

## ODK Forms library ownership and discovery

Example XLSForms are module-owned artefacts.

Canonical source:

```text
app/src/main/java/com/example/methodmesh/modules/<module>/docs/example_odk*.xlsx
```

The build may generate a packaged runtime catalogue/projection, but generated assets are not authoritative sources and must never replace the module copy.

The catalogue is one-to-many: `module -> zero/one/many XLSForms`.

Catalogue records preserve at least module ID, filename/source path, `form_id`, form title, version and content hash. Where possible, `form_id`, title and version are read from the XLSForm `settings` sheet rather than inferred from the filename.

### Build-time form catalogue projection

Android does not automatically package XLSForms stored beneath Kotlin source/module `docs/` directories. The build therefore projects module-owned forms into runtime assets.

Canonical source discovery includes:

```text
src/main/java/com/example/methodmesh/modules/<module>/docs/**/*.xlsx
```

New canonical examples use `example_odk_showcase_<purpose>.xlsx`. The generator
may also include legacy `example_odk_<purpose>.xlsx` files and other workbooks
that structurally look like XLSForms as a safety net, while emitting migration
or naming findings rather than silently hiding them. Active canonical examples
must satisfy the single-invocation policy; legacy multi-call workbooks are
migration candidates to split or archive, not a second canonical example
class.

Generated runtime projection:

```text
src/main/assets/methodmesh/odk_templates/index.json
src/main/assets/methodmesh/odk_templates/<module>/<form>.xlsx
```

The index includes source path, module ID, form metadata, SHA-256 and validation findings. Runtime module display names resolve against the canonical module registry rather than a second hand-maintained name list.

The app-module build hook is:

```kotlin
apply(from = "src/main/java/com/example/methodmesh/ui/integration/odk-template-assets.gradle.kts")
```

A repository build may force regeneration with:

```bash
./gradlew generateMethodMeshOdkTemplateAssets
```

The generator MUST run before Android merges assets. Catalogue parity tests SHOULD verify that every index entry has a packaged XLSX, multiple forms owned by one module remain distinct, settings metadata is projected where present, and ODK-plausible modules have an example or an explicit exemption.

## ODK Central rapid-test deployment

MethodMesh may hold an ODK Central connection profile for rapid capability/XLSForm testing.

The administrative API is authenticated as a Central web user. A password is used transiently to create a session and is never persisted. Persisted session material uses Android secure/Keystore-backed storage. The current session route is `POST /v1/sessions` with bearer authentication. The UI requires an HTTPS Central URL before accepting the password. Central deployments that require OpenID Connect/SSO need a future compatible connector rather than pretending password-session authentication will work.

The password field remains a password-class input to Android/IME even while the user explicitly reveals its contents. A restrained eye/eye-off action controls MethodMesh rendering; reveal state MUST NOT turn the field into ordinary composing text, enable suggestions/autocorrect, or cause the password to be persisted.

A connection profile identifies Central server, authenticated web-user identity, project and selected test App User.

For Central, the ordinary form-library toggle means **available to the selected test App User**.

Checking a form creates/updates its Draft where required, publishes it and grants the selected App User form access. Rapid-test publication MAY use a generated `mm-<timestamp>` test version so local iteration is not blocked solely because a module example's version has not yet been manually bumped. MethodMesh records the returned remote form identity and local SHA-256 so checked forms can be resynchronised.

Unchecking revokes that App User's access. It does not delete the form or submissions. If MethodMesh changes the selected test App User, it should revoke the previous MethodMesh-managed assignment before assigning the new tester.

Permanent remote deletion is a separate destructive action with explicit confirmation and, where available, submission/dependency context.

## Kobo rapid-test deployment

KoboToolbox is a separate provider with separate state. Authentication uses the Kobo API token. Where MethodMesh retrieves that token using a transient username/password login, the password is never stored and the returned token is encrypted at rest. The current provider integration uses the Kobo v2 asset/import/deployment model rather than pretending Central and Kobo share one server API.

Checking the Kobo control imports/updates and deploys/activates the form for collection.

Canonical MethodMesh examples are authored to be provider-portable rather than
mutated for Kobo: one MethodMesh call, canonical unprefixed return names, and no
return namespace. Kobo may reject global duplicate survey node names even where
ODK can disambiguate them by group path. If that occurs in a canonical
MethodMesh example, treat it as an example-authoring defect and split/fix the
source example; do not silently create a provider-specific namespaced variant.
Provider-specific repair remains permissible only for explicitly user-authored
composite forms, not as the normal MethodMesh example lifecycle.

Unchecking undeploys/deactivates the remote form and verifies the resulting server state. It does not delete the Kobo project or submissions.

KoboCollect normally uses manual blank-form download. A blank form already downloaded to a collector device remains local after server undeployment until it is removed on that device (unless the collector is deliberately configured for a server-mirroring update mode). Therefore MethodMesh MUST describe unchecking as **undeployed/not available for new server download**, not as "removed from KoboCollect". Collector-device cleanup is a separate device-side concern.

Permanent Kobo server deletion is a separate confirmed destructive action.

Provider state is independent so a form can be local-only, Central-only, Kobo-only or active on both. Share/Save always operate on the local module-owned template and are independent of either server copy.

SurveyCTO and CommCare use ODK Collect-compatible invocation/collection patterns and benefit from the canonical XLSForm/ODK transport contract. Future non-Collect ecosystems such as Survey123 should use explicit provider/collector adapters rather than capability-specific special cases.

## XLSForm batch validation

The ODK Forms surface includes a top-level batch validation function.

Validation operates over all discovered module-owned forms and produces clean/warning/error status, module/source attribution, individually copyable findings, per-form diagnostic reports and an exportable batch report.

MethodMesh structural/convention checks include workbook/sheet structure,
duplicate or missing names, group/repeat balance, `${field}` reference
integrity, choice-list integrity, duplicate `form_id` detection, settings
metadata, known JavaRosa/XPath incompatibilities and MethodMesh naming
conventions.

Generic duplicate-name syntax checks are scope-aware: reuse in different groups
is not automatically an ODK syntax error. Canonical-example conformance adds a
separate portability rule: a shipped MethodMesh example contains exactly one
MethodMesh capability invocation, uses no return namespace, and should not
contain global survey-node collisions that Kobo will reject.

ODK-compatible validation should use pyxform/ODK Validate where available and
surface Central/Kobo server diagnostics when deployment fails. Provider
warnings are advisory where the server can proceed; genuine import errors such
as Kobo `DuplicateNameException` remain blocking and should be translated into
specific authoring guidance.

Do not turn validation warnings into silent automatic rewrites. In particular,
do not silently change a deployed `form_id`, rename return fields or inject a
return namespace merely to satisfy a provider. Canonical example repairs happen
in the module-owned source workbook.

### MethodMesh XLSForm naming convention

New canonical module-owned examples use:

```text
example_odk_showcase_<purpose>.xlsx
```

Every such workbook is a focused capability-contract example containing exactly
one MethodMesh capability invocation. `<purpose>` should normally be a
filename-safe lower-snake-case projection of the canonical method ID; an
additional purpose token may distinguish genuinely different single-call
invocation modes. The filename does not rename the method contract.

Existing files named `example_odk_<purpose>.xlsx` remain valid discovery targets
for migration compatibility, but the filename is legacy rather than a second
canonical example class. If such a workbook contains several MethodMesh calls,
split it into separate `example_odk_showcase_<purpose>.xlsx` files or move it out
of the active canonical example library. Do not create new dashboard-oriented
or multi-capability MethodMesh example workbooks.

Use lower snake case for new filenames. Periods, spaces, mixed case and other
method-ID punctuation are normalized only in the filename token.

`form_id` is a stable external ODK identity. Once deployed, treat it as a
contract. Existing nonblank `form_id` values are preserved even where they
pre-date or do not satisfy current lower-snake-case recommendations. A filename
cleanup must never silently create a new ODK form identity.

For new showcase forms, prefer a unique lower-snake-case `form_id`, normally a
module/method-derived identity such as `<module>_<method>`. This is a form
identity convention, not a method-ID migration rule.

The `settings` sheet should use the standard row-oriented XLSForm layout and
provide nonblank `form_title`, `form_id` and `version` values. Repair malformed
settings structure deliberately and preserve recoverable existing identity.

Titles are human-readable and must not merely expose machine-token labels. A
showcase title may include the canonical method ID for traceability after a
human-readable module/capability label.

For new forms and intentional form-definition revisions, prefer a monotonically
increasing `YYYYMMDDrr` version string, where `rr` is a same-day revision
counter. Historical version strings may be retained when a form definition is
otherwise unchanged and rewriting the version solely for style would create
needless deployment churn.

Filename, title, version and `form_id` are distinct concerns. Where the XLSForm
`settings` sheet provides identity metadata, catalogue and deployment code use
that metadata rather than inferring identity from the filename.

Legacy/non-standard filenames are migration warnings, not grounds for excluding
a structurally valid form from the library. Naming/settings cleanup is separate
from substantive survey-logic repair: do not silently alter method IDs, intent
contracts, choices, calculations or return payloads merely while normalizing
names/metadata.

### Reviewed 2026-09-07 module XLSForm baseline

The reviewed module bundle on 2026-09-07 contained **423 XLSForms**: **147**
existing/broader examples plus **276** dedicated capability showcases across
**66 modules**. The showcase pass was additive: existing forms were preserved
and the focused showcase workbooks used distinct filenames.

That count is a historical migration baseline, not the v1.07 target state.
v1.07 supersedes the earlier additive multi-capability-example doctrine:
active canonical MethodMesh examples are single-invocation forms. Existing
broader files should be assessed during module refresh and split into
single-invocation examples or archived when they contain multiple MethodMesh
calls.

The legacy naming/identity cleanup renamed **118** files, cleaned title/version
metadata in **63** forms and repaired **4** malformed `settings` sheets. After
cleanup there were **0 filename convention violations**, **0 blank legacy
`form_id` values**, **0 duplicate legacy `form_id` values**, **0 blank legacy
titles**, **0 duplicate legacy titles**, **0 blank legacy versions**, and **0
machine-token legacy titles**.

Compatibility was intentionally preserved: **34** existing `form_id` values
remain outside the current lower-snake-case recommendation, and **10** otherwise
unchanged legacy forms retain historical version strings outside the
`YYYYMMDDrr` recommendation. Those are compatibility decisions, not validation
failures.

The **276** generated capability showcase forms passed the MethodMesh structural
and naming linter with **0 errors, 0 warnings and 0 naming issues**. That linter
checked workbook presence, field names, duplicate names, `${field}` references,
choice-list integrity, duplicate `form_id` values, JavaRosa `replace()` usage
and MethodMesh filename/form-ID/version conventions. `pyxform` / ODK Validate
was not available in that build environment, so this clean result does not
replace the optional second validation layer. Existing substantive findings in
legacy survey logic remain separate from this naming/identity cleanup and must
not be inferred to have been repaired by the clean naming report.

The showcase audit also identified a cross-cutting runtime contract gap: a
universally named scalar success indicator, time field and capability-owned JSON
field are not currently exposed consistently by every capability. The forms do
not invent those fields. They capture `methodmesh_status`,
`methodmesh_full_json`, and only capability-specific return fields resolved from
the existing runtime contract. The universal envelope question belongs in
shared MethodMesh transport architecture, not in individual XLSForms.

## Deployment diagnostics

Provider failures are attached to the exact form that failed.

A useful diagnostic report includes provider, HTTP status, provider/API error code, request method/endpoint, human-readable message, structured validation/import details, warnings and raw server response as fallback.

The complete report is copyable. On the current Forms surface, tapping **Why did this fail?** should both expand the diagnostic and copy the complete report to the clipboard; the explicit **Copy report** action remains available. Batch operations preserve separate diagnostics for each failed form and expand/flag modules containing failures.

# 11. Output contract

Every capability should define:

core result fields; optional audit/ALCOA fields; full JSON
representation; media/file fields where relevant; error fields.

## Cross-surface output invariant

Every declared output belongs to the capability contract, not to a UI
surface. A field may be hidden from the ordinary native result screen,
omitted from a compact dashboard card, or uncommon in presets, but it
remains addressable for protocols, pipes and ODK projection.

Beef-first governs presentation and defaults; it does not authorise
deleting salad or obscure outputs from the contract. Presentation can be
selective. Capability availability cannot.

## Core result

The core result is what most users care about.

Examples:

barcode_payload ; plus_code ; mlkit_translate_text ; redacted_image_uri
; redacted_image_sha256 ; document_scan_searchable_pdf_uri ;
document_scan_ocr_text ; lower_value , upper_value ;
conversation_transcript .

## Audit/ALCOA+ evidence

Audit fields provide evidence that can support ALCOA+ assessment. They MUST NOT be interpreted or labelled as a standalone claim that an execution, form or system is “ALCOA+ compliant”.

For a single MethodMesh execution, the strongest directly supportable dimensions are typically:

- **Attributable** — execution identity; caller context; distinct subject, operator and data-originator roles; and, where present, independently verified credential/biometric/signature evidence. Caller-supplied identifiers remain claims until bound to stronger evidence.
- **Contemporaneous** — observed wall time, trusted-time bounds where available, boot/session continuity and monotonic request/completion evidence. Wall time alone is never treated as authoritative.
- **Original** — hashes, byte commitments, source-signal references, device/source provenance and commitment recipes can identify the exact object or source observation that was acted upon. Whether a record is the regulatory “original” remains a workflow/source-system determination.
- **Accurate** — validation findings, quality metrics, direct acquisition metadata, calibration/configuration values and cryptographic integrity evidence can support later assessment of accuracy; MethodMesh does not infer accuracy merely because an execution succeeded.
- **Legible** — structured, versioned, machine-readable evidence plus human-interpretable metadata supports reconstruction and inspection.

The “plus” properties are predominantly system-level:

- **Complete** and **Consistent** require reconciliation across records, versions, queries, omissions and lifecycle events.
- **Enduring** and **Available** require controlled persistence, backup/archive, retention and retrieval outside the transient execution itself.

ODK, Sentinel, repository/archive and governance controls therefore remain part of the ALCOA+ assurance story. MethodMesh contributes bounded execution evidence rather than attempting to duplicate those responsibilities.

Common audit fields include:

time; method ID; execution ID; caller/record context; subject/operator/data-originator roles; device/source information; configuration values; selected cell/region definitions; hashes; manifests; status; diagnostics.

## Full JSON

Full JSON is the complete auditable payload.

It should be available as background data for verification workflows. On every
handled ODK/external roundtrip it MUST be returned as `methodmesh_full_json`,
independently of native sharing preferences. In manual/native runs it is a
default-off audit/debug option: Share/Copy append it as text when enabled, while
Save/Export materialises it as `metadata.json`.

Every generated FULL JSON payload MUST contain the universal versioned
`time_assurance` object described below. This is shared execution-envelope
infrastructure, not a capability-specific output and not an XLSForm convention.

Every generated FULL JSON payload MUST also identify the MethodMesh application build and the module/capability implementation that produced the execution. Application package ID, version name and version code, plus module/capability identity, are captured at execution completion and MUST NOT be looked up from the current installation at later export time.

Every generated FULL JSON payload MUST also contain a versioned `execution_provenance` object and a versioned `execution_timing` object. `execution_provenance` structures the execution identifier, caller, record context and distinct subject/operator/data-originator roles. These values retain their evidentiary basis: caller-supplied context MUST NOT be silently upgraded to authenticated identity. `execution_timing` captures request and completion boundaries and derives duration only from same-boot monotonic elapsed time.

It should not be the primary native result screen.

## Structured execution provenance

The canonical FULL envelope includes a top-level versioned `execution_provenance` object. This object exists to make audit interpretation deterministic and to avoid relying on a loose collection of flat return fields.

At minimum it carries:

- execution ID, requested method ID and completion status;
- caller identity/transport context where supplied;
- record context such as study, site, visit/event, form ID, form version, form instance ID and submission ID where known;
- distinct **subject**, **operator** and **data originator** roles.

These roles MUST remain semantically distinct. The subject is the entity the record concerns. The operator is the person operating the data-collection workflow. The data originator is the person, device, sensor or other source from which the datum originated. One actor may legitimately occupy more than one role, but the envelope MUST NOT assume that they are the same.

Context arriving from ODK, RIL, an Android intent or another caller is caller-declared evidence. The structured envelope therefore records its assertion basis as request context. A capability such as NFC credential verification, attestation or direct sensor acquisition may separately provide stronger evidence that authenticates or binds an actor/source. The global envelope MUST preserve that distinction rather than promoting a supplied identifier into an authenticated claim.

The standard context vocabulary includes `study_id`, `site_id`, `visit_id`, `event_id`, `form_id`, `form_version`, `form_instance_id`, `submission_id`, `subject_id`/`context_entity_id`, `operator_id`, `data_originator_type` and `data_originator_id`. Callers SHOULD populate only values they actually know. Missing context is preferable to invented provenance.

## Software execution provenance

The canonical FULL envelope schema includes the frozen application build plus the producing module and capability identity:

```json
{
  "methodmesh_envelope_schema_version": "3",
  "application": {
    "application_id": "com.example.methodmesh",
    "version_name": "1.25.0",
    "version_code": 12500
  },
  "execution_provenance": {
    "schema_version": "1",
    "execution_id": "...",
    "method_id": "attestation.create",
    "caller": "odk",
    "record_context": {
      "study_id": "TRIAL-01",
      "form_id": "ordinary_trial_form",
      "form_version": "20260922T181500+0100",
      "form_instance_id": "uuid:..."
    },
    "actors": {
      "subject": {"id": "participant/P0042", "type": "participant", "assertion_basis": "request_context"},
      "operator": {"id": "staff/ABC123", "type": "operator", "assertion_basis": "request_context"},
      "data_originator": {"id": "staff/ABC123", "type": "operator", "assertion_basis": "request_context"}
    }
  },
  "execution_timing": {
    "schema_version": "1",
    "started": {"observed_wall_time_iso": "...", "elapsed_realtime_ms": 58238001, "boot_session_id": "android_boot_count:42"},
    "completed": {"observed_wall_time_iso": "...", "elapsed_realtime_ms": 58239112, "boot_session_id": "android_boot_count:42"},
    "continuity": "same_boot",
    "monotonic_duration_ms": 1111
  },
  "module": {
    "id": "nfc",
    "name": "NFC",
    "version": "2.3.0",
    "maturity": "development"
  },
  "capability": {
    "id": "nfc_credential_verification",
    "name": "NFC credential verification",
    "version": "2.0.0",
    "maturity": "development"
  }
}
```

For a multi-capability combined workflow the envelope MAY additionally contain a `capabilities` array containing each distinct frozen capability identity together with its module identity. The primary `module`/`capability` pair identifies the primary/requested execution method.

Application build identity and capability version are mandatory historical provenance. Module/capability maturity is also snapshotted so later promotion from Experimental to Development/Production does not rewrite the state under which an old execution occurred.

The execution engine captures this software identity when the result completes. Output/share/export code serializes the frozen identity and MUST NOT silently replace it with current registry metadata after an upgrade. Legacy/manually constructed results that genuinely lack captured software identity MUST report that absence explicitly rather than guessing a historical version from the current registry.

ODK does not need synthetic flat `module_version`/`capability_version` leaves on every form. The canonical values travel in `methodmesh_full_json`; a capability MAY expose a convenient flat version field only where a workflow has a genuine need for it.

## Universal temporal provenance

Temporal provenance is part of the canonical MethodMesh execution evidence.
Every generated FULL execution envelope MUST contain a top-level versioned
`time_assurance` object describing the clock evidence available when that
execution was finalised/returned. This applies whether or not time affects the
scientific or operational meaning of the capability result.

The universal object is **policy-neutral evidence**. It MUST NOT call an
implicit capability policy merely to label an ordinary execution as acceptable
or unacceptable, fresh or stale. In particular, the caller-specific
`ClockAssurancePolicy` used for an expiry, eligibility, scheduling or governance
decision is distinct from the evidence snapshot carried by every sidecar.

In addition, every canonical execution created through the shared execution engine SHOULD capture a lightweight request boundary containing observed wall time plus the current monotonic elapsed-time/boot-session reading, followed by the full Clock Assurance snapshot when the execution completes. The FULL envelope serializes these boundaries in `execution_timing`. `monotonic_duration_ms` MUST be emitted only when both boundaries have usable monotonic readings from the same boot session and the completion reading is not earlier than the start reading. Reboot, unavailable boot identity or monotonic regression MUST be explicit rather than replaced by a wall-clock-derived duration. The request boundary is intentionally lightweight: it does not re-read or re-validate the trusted-time anchor merely to measure an execution interval.

A representative serialization is:

```json
{
  "time_assurance": {
    "schema_version": "1",
    "observed_wall_time_iso": "2026-09-22T08:37:14.218Z",
    "evidence_state": "trusted_interval_available",
    "monotonic": {
      "elapsed_realtime_ms": 58239112,
      "boot_session_id": "android_boot_count:42",
      "continuity": "same_boot"
    },
    "trusted_time": {
      "estimate_iso": "2026-09-22T08:37:13.991Z",
      "lower_bound_iso": "2026-09-22T08:37:13.742Z",
      "upper_bound_iso": "2026-09-22T08:37:14.240Z",
      "uncertainty_ms": 249
    },
    "anchor": {
      "source": "rfc3161",
      "evidence_hash": "...",
      "age_ms": 371991
    },
    "wall_clock": {
      "relation": "within_trusted_interval",
      "offset_from_trusted_interval_ms": 0
    },
    "reason": "Trusted same-boot interval is available."
  }
}
```

The exact field set is owned by shared Clock Assurance/output infrastructure
and evolves only through an explicit `time_assurance.schema_version`. The
object SHOULD retain the raw evidence required to understand the observation:
observed wall time; monotonic reading and boot/session continuity; trusted-time
estimate/bounds where available; uncertainty; anchor source/evidence
commitment/age where available; wall-clock comparison/anomaly state; and an
explanatory reason/status.

Absence of trusted time MUST be explicit rather than represented by omission.
For example, a device with no usable anchor may report
`evidence_state=wall_clock_only`; after a reboot that breaks monotonic
continuity it may report `reboot_unanchored`; corrupt/unusable anchor state may
be represented as indeterminate. `trusted_time` and `anchor` may then be null,
but `observed_wall_time_iso` and the reason for reduced assurance remain part
of the evidence.

Wall-clock anomaly and trusted-time evidence remain separate dimensions. A
rollback or forward divergence can be reported even where a same-boot trusted
interval remains available.

The sidecar is historical evidence. Its `time_assurance` object MUST describe
what MethodMesh knew when that execution occurred. It MUST NOT later be
silently regenerated or upgraded from a newer anchor. Sentinel or another
verifier may evaluate the retained evidence later, but the original envelope
remains unchanged.

### Time-dependent decisions

A capability or governed workflow whose result materially depends on time MUST
apply an explicit temporal policy and record that policy/decision separately
from universal evidence. A representative structure is:

```json
{
  "time_decision": {
    "schema_version": "1",
    "policy_id": "nfc_credential_validity_v1",
    "result": "within_window",
    "time_used_iso": "2026-09-22T08:37:13.991Z",
    "assurance_status": "trusted_fresh",
    "assurance_satisfied": true,
    "reason": "Credential validity interval is satisfied under the declared policy."
  }
}
```

`time_assurance` states **what temporal evidence existed**.
`time_decision` states **what a particular capability/workflow did with that
evidence**. Ordinary capabilities that do not use time semantically SHOULD omit
`time_decision` rather than inheriting a synthetic policy decision.

ODK canonical examples continue to capture `methodmesh_full_json` rather than a
large universal set of hidden clock fields. Where a workflow genuinely needs a
convenient scalar temporal return, the capability MAY expose declared fields
such as `clock_assurance_status`, `credential_time_status` or
`decision_time_iso`; those convenience fields do not replace the complete FULL
evidence.

## Hashes

Hashes should represent the actual object being committed.

Do:

hash final image bytes for image artefacts; hash exact UTF-8 bytes for
text commitments; hash exact recipe strings where the recipe itself is
part of the commitment; stream large files where possible.

Do not:

hash a URI string when the claim is about file bytes; hash
pretty-printed JSON if the commitment is to exact supplied JSON;
silently normalize, trim or rewrite commitment text unless the contract
says so.

# 12. Capability closeout, protocols and schedules

Capabilities need a closeout contract. Commit finalises a capability result; closeout hands that committed result back to the launch origin. Those are related but not identical operations.

A capability step should end with one of:

completed with payload; completed without payload; failed with diagnostic; cancelled; externally completed and manually confirmed; retry requested.

The launch context must be preserved so closeout can return to the correct owner: dashboard/app navigation, widget/desktop, ODK/external caller, protocol runner or schedule engine.

## Single native preset

A single manually run preset invokes the same canonical capability contract without protocol theatre.

Preset launch mode controls presentation:

- **Auto** uses the capability's normal presentation for that invocation;
- **Show UI** explicitly opens the capability's interactive surface;
- **Background** requests unattended execution without opening the capability UI.

Fixed preset settings remain hidden. Runtime inputs and operational controls appear where required. Interactive runs show current outputs in-place and retain the ordinary live-result -> Commit lifecycle.

Background execution is not a second implementation. It invokes the same capability method with the same settings/runtime contract and is appropriate only when the capability can finish without operator interaction.

Commit freezes the execution result and applies the preset's completion action and returned-data scope. User-facing completion language is **Return / Share / Save**. Return means hand control back to the launch origin; it does not mean “always open MethodMesh Home”.

Do not insert a generic result-only page merely because the launch came from a preset, and do not force every preset into headless execution merely because a caller is automated.

## Protocol step

Protocols should guide the user:

Previous step completed: barcode scanned Next step: random number Go

For external apps with no callback:

Next step: complete web form Go ... Did you complete the web form? Yes /
No / Cancel

If Yes, continue.

If No, offer retry.

If Cancel, confirm before killing the whole chain.

## Final protocol result

The final protocol result should collate the beef from all steps:

barcode: DKJDALSD999 random number: 0.233214 photo: redacted_image.jpg

Metadata should be available behind details/export, not tangled into the
main result list.

## Schedules

Schedules own **when** work happens. Presets and protocols own **what** happens.

New schedule authoring targets a preset action or a notifier action rather than duplicating capability-specific execution logic inside the scheduler. Existing legacy `ResearchSchedule` records may remain readable/editable for compatibility, but new schedule creation uses the composable schedule-plan model.

Current first-class schedule patterns are:

- **Once** — one occurrence now or at a selected date/time;
- **Interval** — every N minutes/hours/days from the activation anchor;
- **Daily** — at one or more local wall-clock times every day;
- **Weekly** — selected weekdays/times;
- **Monthly** — selected calendar-day/monthly rules;
- **Day sequence** — relative Day 1 / Day 2 / Day N patterns from an activation anchor;
- **Cron** — advanced calendar recurrence for cases that are awkward to express through the normal builders.

Cron is an advanced calendar representation, not required user vocabulary.

### Interval versus calendar recurrence

Elapsed intervals and calendar schedules are intentionally different.

If an hourly interval is started at 16:23 with “run immediately” enabled, occurrences are anchored to that trigger:

```text
16:23 now -> 17:23 -> 18:23 -> 19:23 ...
```

An interval is therefore based on elapsed duration from the activation anchor.

A Daily schedule started at 16:23 may run immediately and then recur at 16:23 **local wall-clock time** on following days. Daily/weekly/monthly rules preserve the intended local clock time across timezone/DST changes; they are not defined as repeated 24-hour durations.

### Start and stop policy

Schedule activation is an explicit part of the plan. Supported launch semantics include manual trigger/Day 1, start now and absolute date/time start.

Where a recurrence is anchored to the actual trigger time, “run immediately when started” is a first-class option. It means occurrence zero is due at activation and later occurrences are calculated from that same anchor.

Schedules must also know when to stop. Supported termination policies include a finite duration, a finite occurrence count and **Forever** where indefinite operation is genuinely intended.

### Scheduled preset presentation

A scheduled preset action has a presentation policy:

- **Follow preset** — default; respect the preset's Auto / Show UI / Background launch mode;
- **Show UI** — explicitly override this scheduled occurrence to interactive presentation;
- **Background** — explicitly request unattended execution for this scheduled occurrence.

The scheduler MUST NOT force every preset headless. A Weather dashboard, camera, picker or other operator-facing preset may need to open visibly; a supplied-input weather capture or other automation-capable preset may deliberately run in the background.

The override changes presentation only. It does not create a private copy of the capability and does not change the preset's returned-data or completion contract.

### Notifications and exact timing

A due interactive/notifier schedule may post a high-importance reminder to the notification shade and, subject to Android/user privacy settings, the lock screen. The reminder may carry a schedule-defined human message and a Run action.

Where exact user-requested timing is required on Android versions that gate exact alarms, MethodMesh declares/requests the platform **Alarms & reminders** access and re-arms schedules when that access becomes available. If exact-alarm access is unavailable, the UI must not silently imply second-perfect timing while Android is batching an inexact alarm.

### Modest transient launch

A notification-triggered interactive schedule is a transient interruption, not a request to take over the user's task stack.

Scheduled interactive work should run in a temporary task excluded from Recents where practical. On completion/cancel, that transient task is removed so Android reveals what the user was doing underneath:

```text
desktop -> scheduled preset -> finish -> desktop
other app -> scheduled preset -> finish -> other app
MethodMesh -> scheduled preset -> finish -> MethodMesh
```

The scheduler engine records/arms the next occurrence independently of this UI closeout.

Schedule widgets toggle/trigger schedules without becoming a second scheduler implementation.

## Scheduler shared-runtime contract

The canonical scheduler is a shared orchestration service over canonical targets.

Its timing primitives are:

- one-shot instant;
- elapsed interval;
- local-calendar recurrence (Daily/Weekly/Monthly and advanced Cron);
- relative day sequence.

Schedule plans persist timezone, activation/start policy, termination policy, lanes/actions and recurrence rules. Long/forever schedules may materialise future occurrences in rolling windows rather than constructing an unbounded alarm list.

A preset target is identified by preset ID and is resolved through `ProtocolLibraryRepository`; the scheduler dispatches the canonical preset rather than cloning its settings/implementation. A notifier action contains only notification behaviour.

Schedules are local to the device unless an explicit export/import or remote orchestration contract says otherwise. Export/import remains deterministic and integrity-checked where supported.

The architecture rule is now normative:

> **Presets/protocols own what. Scheduler owns when.**

Legacy scheduler target fields for direct ODK/web-form scheduling are compatibility artefacts, not the model for new schedule authoring. External forms/web actions should be represented by the preset/capability that already owns that action, then scheduled by reference.

# 13. Presets, protocols and pipes

Presets and protocols compose canonical capability contracts; they do not define alternate private implementations.

A preset carries orchestration metadata around the canonical method: configuration/runtime-input policy, run behaviour, completion action, returned-data scope and optional logging. Those dimensions remain distinct and travel with the preset when it is launched directly, from a protocol or from a schedule.

Protocol steps SHOULD normally follow the preset's run behaviour. An orchestration surface may explicitly override presentation where its contract permits, but that override must not mutate the saved preset or create a private capability implementation.

Presentation and data representation are independent. “Background” does not imply “Full JSON”; “Show UI” does not imply “Result only”.

A protocol-pipes layer may bind outputs from one step to inputs of another. The semantic model is defined before any visual editor.

Bindings may be Literal, RuntimeInput, ResultRef, Transform or Default/Coalesce.

Outputs and inputs use typed ports/sockets such as number, text, boolean, location, media, object and arrays/collections where required.

Compatible values connect directly:

```text
AHT20.temperature -> astronomy.temperature
AHT20.humidity    -> astronomy.humidity
```

Where schemas differ, use a bounded declarative transform palette such as join/split, text template, numeric formatting, type conversion, unit conversion, arithmetic, JSON/object construction and defaults/coalesce.

Do not permit arbitrary Kotlin, JavaScript or other general-purpose code execution as a protocol transform.

`ResultTree`/canonical structured outputs and stable result paths are the substrate. Do not flatten rich responses prematurely merely to make the first visual editor easier.

A later Scratch-like editor is a visual projection of this graph:

```text
[preset A] -> [transform] -> [preset B]
```

The visual canvas must not become the semantic architecture.

# 14. Online data and APIs

`api.get` remains the generic runtime capability for declared API definitions.
The bundled provider definitions also have named convenience capabilities in
the Web Actions module, so a field/lab operator can choose a useful data stream
without first understanding the definition registry. These named capabilities
reuse the same declarative executor and return the complete response through
the normal ODK `methodmesh_full_json` sidecar or native share/copy/save actions.

The generic definition registry remains the extension point for custom and
future provider definitions. It must not turn MethodMesh into a data log or
database: execution returns data to the caller or an explicitly chosen native
export action.

Web Actions owns an in-page online-data dashboard for selecting a function,
entering GPS/manual location, fetching, viewing a human-readable result and
using the normal commit/copy/share/save/FULL-JSON closeout. Browser/form tools
have a separate workflows dashboard and remain on the normal workflow host.
Location-aware API surfaces MUST offer both current GPS acquisition and manual
coordinate entry; GPS permission failure MUST NOT remove the manual path.

## Bundled APIs

Bundled APIs are useful where mature and stable.

They should:

be declarative; expose sensible inputs; show available result paths;
support selected/multi-field returns; show source/update age; cache
responses; refresh from network by default; fall back to cache if
offline or failed where policy allows.

## Location privacy

Where API calls use location, default to rounded disclosure when
appropriate.

Current accepted rule:

5 km rounded coordinates for declared third-party API providers

Do not silently send exact GPS to remote services.

## Credentials

Credential rules:

reference credentials, do not embed them in exported definitions; redact
credentials in display URLs/logs; do not include secrets in ODK
payloads, provenance or debug logs.

## RSS/Atom

RSS and Atom should share API/cache infrastructure but need a
specialised reader surface:

subscriptions; read/unread/saved; item identity; deduplication; offline
search; media policy.

Video auto-download is off by default.

# 15. Offline-first rule

MethodMesh should work offline where practically possible.

Offline-first does not mean online is forbidden. It means the core
useful operation should not depend unnecessarily on a proprietary or
remote service.

Examples:

Plus Codes are calculated locally. Conversation translation uses
downloaded ML Kit language packs. Image redaction is local. Document
scanning is local where ML Kit/device services allow. GPS navigation
works from coordinates or Plus Codes.

Sensor read/provisioning is local BLE/device work.

Online services may improve context:

map tiles; satellite imagery; weather/hazard APIs; TSA timestamping;
language pack downloads.

But if online fails, the app should fail clearly or fall back to
cached/local behaviour where possible.

## Downloaded offline resources versus disposable cache

MethodMesh SHOULD distinguish deliberately downloaded offline resources from disposable cache. Translation models, firmware, scientific rasters and future offline map/resource packs are user-selected resources, not merely "cache" in the product UX.

A shared resource view may report application size, downloaded resource classes and disposable cache separately, and provide management actions without deleting research-linked results or intentionally installed offline resources.

Specialist modules MAY initially own resource packs locally where necessary, but the long-term shared model is a generic resource-pack registry consumed by modules without capability-specific `HomeScreen` logic.

# 16. Shared device services

Settings owns shared device services.

## ML Kit language packs

Language packs are shared between language capabilities:

translation; conversation translation; future language/NLP tools.

Settings should show:

Downloaded English (En) \[size\] trash French (Fr) \[size\] trash

Tap to download Afrikaans (Af) down arrow Albanian (Sq) down arrow ...

Downloaded languages appear at the top.

Language names should be human-readable first, code second:

English (En) French (Fr) Swahili (Sw)

Use canonical ML Kit-supported language codes. Some language labels,
such as Chinese variants, may need careful canonical mapping rather than
assuming a colloquial label is a valid pack ID.

Download UI should show activity and debug/progress state clearly enough
to tell the difference between “network off” and “stuck”.

Respect Google attribution and terms for ML Kit features.

## Future map tiles

Offline map tile management should eventually follow a similar
shared-service pattern:

download; delete; region; size; attribution; online fallback; offline
availability.

## Clock assurance

MethodMesh has one shared **Clock Assurance** service for capabilities that make security, eligibility, validity, expiry or audit decisions based on time. Capability modules MUST NOT independently promote `Instant.now()`, `System.currentTimeMillis()` or another device wall-clock reading into trusted current time.

The same core service also supplies the policy-neutral temporal evidence snapshot embedded in every canonical FULL execution envelope. Universal evidence capture does not imply that the capability has made a time-sensitive decision and MUST NOT introduce a hidden default freshness/acceptance policy. Policy-dependent states such as whether an anchor is fresh enough for credential expiry, protocol eligibility or another governed action belong to an explicit `time_decision`/workflow evaluation.

The service keeps three concepts separate:

- **wall time** — the Android wall-clock observation, useful but user/network adjustable and therefore not inherently trusted;
- **monotonic elapsed time** — Android elapsed realtime, suitable for measuring elapsed duration only while the same boot session can be established;
- **trusted time anchor** — externally validated time evidence bound to a bounded monotonic acquisition window and retained with provenance.

A trusted anchor records the authority/source, a SHA-256 commitment to the validating evidence, the trusted UTC instant, the monotonic acquisition window, source precision and a boot-session discriminator. The persisted anchor lives in the app's non-backed-up storage and is authenticated with an Android-Keystore HMAC. An unreadable or unauthenticated persisted anchor is **indeterminate** and MUST NOT be silently trusted. A newly validated trusted anchor MAY replace such a damaged prior anchor because the new external evidence is independently authoritative.

Trusted current time is represented as an **interval**, not false point precision. Initial uncertainty includes at least half the external acquisition window plus declared source precision; uncertainty then grows with monotonic oscillator drift. The service exposes the midpoint estimate together with lower and upper trusted bounds. A capability evaluating an expiry/validity boundary MUST treat overlap between those bounds and the boundary as indeterminate/overlapping rather than manufacture a precise before/after answer.

Clock assurance and wall-clock anomaly are separate axes. While same-boot monotonic continuity survives, a trusted current-time interval may remain usable even if the Android wall clock has been moved backwards or forwards. The service therefore reports both an assurance state and an independent wall-clock state.

Canonical assurance states are:

- `trusted_fresh` — trusted monotonic estimate exists and is within the caller's declared age/uncertainty policy;
- `trusted_aged` — the trusted monotonic estimate still exists, but age or accumulated uncertainty exceeds the caller's preferred threshold;
- `wall_clock_only` — no trusted anchor exists;
- `reboot_unanchored` — a prior anchor exists but same-boot monotonic continuity can no longer be established;
- `indeterminate` — stored assurance evidence is unreadable/unauthenticated or otherwise cannot be interpreted safely.

Canonical wall-clock states are `consistent`, `diverged_forward`, `rollback_detected` and `not_comparable`. Divergence is measured against the trusted interval, not merely its midpoint.

There is deliberately no universal freshness threshold. A capability whose correctness depends on time declares the age, uncertainty and divergence policy appropriate to that operation. Shared code may provide named reusable policy presets, but no implicit default may silently determine whether `trusted_aged`, `wall_clock_only` or another state is acceptable.

Reboot is a hard assurance boundary. Monotonic elapsed time is not UTC and MUST NOT be extrapolated across a reboot merely because a new elapsed value happens to be larger than an old one. Clock Assurance uses a boot-session identity (Android boot count with a kernel boot-ID fallback) and degrades to `reboot_unanchored` until new trusted evidence establishes a fresh anchor.

Clock Assurance is offline-first. Once an anchor has been established, same-boot trusted time can advance without a network connection until caller policy says the anchor/uncertainty is too old. Network access is needed only to obtain new external evidence, not for every time-sensitive decision.

Shared infrastructure SHOULD maintain Clock Assurance opportunistically without turning refresh cadence into a hidden validity policy. The current Android implementation requests a network-constrained refresh when the app opens if no sufficiently recent anchor is already present, suppressing redundant foreground refreshes for approximately 15 minutes, and schedules an inexact periodic background refresh approximately every 6 hours. These are operational acquisition defaults, not universal freshness/acceptance thresholds for capabilities.

If connectivity is unavailable, refresh work SHOULD remain pending until Android reports usable network connectivity. The app MUST NOT notify the user merely because background trusted-time refresh cannot run, MUST NOT start a foreground service solely for that condition, MUST retain any existing valid anchor/evidence, and MUST NOT promote Android wall time to trusted time. A later successful refresh may replace or extend the shared trusted anchor through the normal validated acquisition path.

When time assurance materially affects an externally interpreted result, the capability SHOULD expose the time used, assurance state, wall-clock state and relevant anchor age/uncertainty in its canonical result or full JSON. ODK/Sentinel can then retain why MethodMesh accepted, rejected or qualified a time-sensitive action rather than receiving only a Boolean.

A successfully validated external time observation MAY refresh shared Clock Assurance immediately even when the producing capability's user-facing working result has not yet been Committed. This infrastructure update does not Commit, save or return that capability result; it only improves the process-wide evidence about current time.

### Workbench and Home Clock Assurance surfaces

Workbench provides the canonical human inspection/control surface for Clock Assurance. It SHOULD show, without applying a hidden workflow policy: observed wall time; current trusted estimate/bounds where available; anchor source and age; monotonic/boot continuity; wall-clock relation/divergence; evidence/model schema versions; and explanatory state. This is an inspector of evidence, not a second clock implementation.

Workbench provides an explicit **Sync trusted time** (or equivalently clear) action when a trusted-time acquisition provider is available. Manual sync obtains and validates a new external time observation through the same shared Trusted Timestamp/Clock Assurance admission path used elsewhere and may publish a new trusted anchor. It MUST NOT claim to set, correct or synchronize the Android operating-system clock. Failure to obtain trusted time leaves the prior evidence intact and reports the failure to the operator.

Automatic app-open and periodic background refresh use that same shared validated acquisition path. They are deliberately quiet: lack of connectivity or an unsuccessful background refresh does not generate a user notification. The Workbench inspector may show the resulting anchor age/source/state, but automatic refresh MUST NOT manufacture a separate 'good/bad' status or imply that its scheduling interval is a scientific or regulatory acceptance threshold.

Home MAY expose a discreet policy-neutral Time Assurance recency indicator such as the age of the most recent comparable trusted anchor or explicit `unanchored`/`reboot`/`check` state. Recency display MUST NOT invent a universal good/bad age threshold. Tapping the indicator SHOULD open the Workbench Time Assurance inspector. Material wall-clock divergence/rollback or unusable evidence may be visually distinguished, but the meaning must remain textual and policy-neutral.

# 16A. Shared Android capability surfaces

Capabilities may publish generic semantic state/actions for Android surfaces without teaching shared infrastructure capability-specific facts.

Potential shared surfaces include notification shade, heads-up notifications, foreground/ongoing notifications, progress/chronometer notifications, widgets, launcher shortcuts, Quick Settings tiles where appropriate, bubbles or picture-in-picture where appropriate, sound/vibration, deep links and managed-device/kiosk integration where explicitly supported.

Security/operational status may use semantic states such as **good**, **attention** and **alert**, rendered as green/amber/red where the Android surface permits. Do not promise arbitrary coloured status-bar indicators that Android does not expose.

Modules declare generic descriptors, state and actions. Shared Android infrastructure owns platform APIs, permissions, lifecycle and policy requirements.

# 17. Location tools

## Plus Code capture

Principle:

GPS → local/offline-capable map view → OLC grid → user selects cell →
store full Plus Code

Rules:

Open Location Code calculation must be local and deterministic. Do not
depend on Google APIs or what3words. Store full globally self-contained
Plus Codes. Basemaps are contextual only. Online maps may be default
while offline maps are not yet implemented. Street/satellite/grid modes
can help selection. Satellite imagery is useful for building selection.
Selected cell should map correctly to real-world OLC geometry, not
merely screen projection. ODK return should be Plus Code plus metadata
JSON.

Native share should be only the Plus Code.

## GPS target navigator

Rules:

target may be lat/lon or Plus Code; preset mode should ask for lat/lon
or Plus Code then start navigation; navigator points to target, not
north; distance must show current distance; AR camera should be a
separate view with crosshair/HUD; orientation should work upright as
required for AR, not only flat.

# 18. MethodMesh Devices and physical instrumentation

MethodMesh Devices is the project-wide architecture for physical instruments, sensors, peripherals and embedded devices.

The subsystem extends the existing MethodMesh capability runtime into the physical world without creating a parallel execution system.

## 18.1 Scope and architectural rule

MethodMesh Devices allows MethodMesh to:

1. describe a physical instrument declaratively;
2. validate whether a hardware configuration is coherent and safe enough to build;
3. resolve an appropriate firmware or external-instrument implementation;
4. obtain or build reproducible firmware where firmware is required;
5. install firmware directly from Android where supported;
6. provision device identity and operational credentials;
7. register physical device instances;
8. expose physical functions through the normal MethodMesh capability contract;
9. invoke those functions from native MethodMesh, ODK/Enketo, presets, protocols and other callers;
10. retain firmware, configuration, calibration and hardware provenance;
11. detect unexpected changes to device state;
12. support both MethodMesh-native and suitable third-party implementations.

**MM-DEV-001.** A physical device is a MethodMesh capability provider. It MUST NOT require a second execution/result architecture merely because the method is implemented outside Android.

The central rule is:

> **A physical device does not need to run MethodMesh-native firmware to be a MethodMesh device.**

MethodMesh owns the capability contract, device identity, integration boundary and provenance model. The implementation behind that boundary may be ESPHome, MethodMesh-native firmware, Meshtastic, OpenMQTTGateway, another curated firmware project, or an adapter around an existing commercial/scientific instrument.

The subsystem is not intended to replace ESPHome, Meshtastic or other mature projects; become a general home-automation system; maintain forks of every useful firmware project; or make unverified devices appear trustworthy.

## 18.2 Integration classes

Firmware/device integrations are classified as:

- **Native** - firmware maintained as part of MethodMesh and implementing MethodMesh protocols directly.
- **Adapted** - existing firmware retained substantially upstream, with a MethodMesh adapter translating its interface into MethodMesh capabilities.
- **Curated** - third-party firmware installed/managed by MethodMesh with minimal or no modification.
- **Component** - a third-party library, driver or protocol incorporated into MethodMesh-native firmware without adopting the full upstream firmware.

**MM-DEV-002.** MethodMesh SHOULD configure, adapt or consume upstream firmware rather than fork it when the required capability and trust model can be met without a fork.

ESPHome is the preferred initial backend for conventional ESP-based sensors and actuators when its behaviour, transport and security properties meet the requirement. ESP32/ESPHome is an implementation platform, not the architectural boundary.

## 18.3 Core artefacts

MethodMesh Devices defines distinct artefacts:

```text
Device Definition
      │
      ▼
Resolved Device Lock
      │
      ├── managed firmware → Firmware Build / Package → Installation Record
      │
      └── external instrument → adapter/binding resolution
      │
      ▼
Device Instance
```

**MM-DEV-003.** Device design, exact implementation/build resolution, produced firmware where applicable, installation/provisioning events and mutable physical-device state MUST remain distinct objects. A device that does not use MethodMesh-managed firmware MUST NOT be forced through a synthetic firmware-build step.

### Device Definition

Describes **what the device should be**.

Canonical schema:

```text
methodmesh.device/v1
```

Recommended extension:

```text
.mmdevice
```

It is suitable for source control, review, reuse, versioning and validation. It MUST NOT normally contain passwords, API keys, private keys, a physical Device ID, current calibration events or mutable runtime state.

A Device Definition MAY omit the `firmware` block when MethodMesh is binding directly to an existing external instrument whose firmware is not built or installed by MethodMesh. Such a device still resolves through the Device Lock so the exact hardware catalogue entry, capability binding, adapter/protocol and relevant dependency versions remain reproducible.

### Resolved Device Lock

Describes the exact dependency/configuration resolution used for a build.

Canonical schema:

```text
methodmesh.device-lock/v1
```

A flexible source definition such as `latest-tested` is useful for authoring but insufficient for reproducibility. Before a reproducible build, MethodMesh resolves the definition into an immutable lock.

### Firmware Package

Where MethodMesh manages firmware, the Firmware Package contains the exact produced artefacts plus the target-specific installation plan and provenance needed to install them correctly. External instruments that are not flashed by MethodMesh do not require a synthetic Firmware Package.

Canonical schema:

```text
methodmesh.firmware-package/v1
```

A package MUST NOT assume that every target consists of one `firmware.bin`.

### Installation Record

Records one concrete MethodMesh-managed firmware install/provision/verification event. A directly integrated external instrument may instead have registration/provisioning lifecycle evidence without a firmware Installation Record.

Canonical schema:

```text
methodmesh.device-installation/v1
```

### Device Instance

Represents one physical device and its lifecycle state.

Canonical schema:

```text
methodmesh.device-instance/v1
```

A physical Device ID is distinct from the source Device Definition, build ID and firmware package ID.

## 18.4 Device Definition

The canonical serialisation format for `methodmesh.device/v1` is YAML; JSON is an equivalent machine representation because structural validation uses JSON Schema.

A representative environmental instrument is:

```yaml
schema: methodmesh.device/v1

metadata:
  name: field-environmental-probe
  display_name: Field Environmental Probe
  description: Portable temperature, relative humidity and pressure instrument
  version: 1.0.0

hardware:
  catalogue_entry: espressif.esp32-s3-devkitc-1

buses:
  - id: environmental_i2c
    type: i2c
    pins:
      sda: GPIO8
      scl: GPIO9
    parameters:
      frequency_hz: 400000

peripherals:
  - id: environment
    model: bosch.bme280
    bus: environmental_i2c
    parameters:
      address: "0x76"

capabilities:
  - id: temperature
    method: measure.temperature
    contract_version: 1
    binding:
      type: peripheral-channel
      peripheral: environment
      channel: temperature
    acquisition:
      samples: 3
      aggregation: median

  - id: humidity
    method: measure.relative_humidity
    contract_version: 1
    binding:
      type: peripheral-channel
      peripheral: environment
      channel: humidity

  - id: pressure
    method: measure.pressure
    contract_version: 1
    binding:
      type: peripheral-channel
      peripheral: environment
      channel: pressure

firmware:
  provider: esphome
  version:
    policy: exact
    value: "2026.9.0"
  build:
    strategy: auto

transports:
  provisioning:
    - medium: usb
      protocol: espressif-rom-serial

  operation:
    - medium: wifi
      protocol: esphome-native-api

calibration:
  requirements:
    - capability: temperature
      required: false

security:
  package_integrity: required
  package_authenticity: preferred
  device_authentication: preferred
  device_attestation: optional

provenance:
  retain_definition: true
  retain_lock: true
  retain_generated_configuration: true
  retain_build_manifest: true
```

### Capability-first model

The definition states the MethodMesh capability separately from the physical implementation.

```text
measure.temperature
        │
        ├── BME280
        ├── SHT31
        ├── DS18B20
        ├── BLE thermometer
        ├── Modbus probe
        └── serial laboratory instrument
```

Capability semantics belong to the MethodMesh Capability Catalogue. A device binds its implementation to that contract; it MUST NOT silently redefine what a method ID means.

For example:

```yaml
method: measure.temperature
contract_version: 1
```

may resolve to a catalogue contract whose canonical machine unit is `Cel` and whose allowed conversions include Kelvin or degrees Fahrenheit.

### Bindings

Bindings describe how a MethodMesh capability maps to the implementation.

Examples include:

```text
peripheral-channel
adapter-endpoint
esphome-entity
modbus-register
serial-command
mqtt-topic
native-method
custom
```

A peripheral-channel binding may be:

```yaml
binding:
  type: peripheral-channel
  peripheral: environment
  channel: temperature
```

### Acquisition behaviour

Measurement semantics and acquisition procedure are separate concepts.

```yaml
acquisition:
  samples: 5
  interval_ms: 200
  settling_time_ms: 1000
  aggregation: median
```

Supported aggregation may include `single`, `mean`, `median`, `minimum`, `maximum` and provider-defined/custom behaviour.

## 18.5 Resolved Device Lock

A Device Definition may intentionally contain flexible policies. A build used for controlled/reproducible deployment MUST resolve those policies before compilation.

A Device Lock SHOULD identify at least:

- Device Definition hash;
- hardware catalogue revision and resolved hardware catalogue entry;
- peripheral catalogue revision;
- capability contract versions/revision;
- firmware provider and exact provider version;
- firmware source revision where applicable;
- framework/compiler/toolchain and versions;
- external component/dependency versions material to the build;
- build environment or container digest where used;
- generated configuration hash;
- relevant build/compiler options.

Example:

```json
{
  "schema": "methodmesh.device-lock/v1",
  "definition": {
    "sha256": "..."
  },
  "catalogues": {
    "hardware": { "revision": "..." },
    "peripherals": { "revision": "..." },
    "capabilities": { "revision": "..." }
  },
  "hardware": {
    "catalogue_entry": "espressif.esp32-s3-devkitc-1"
  },
  "firmware": {
    "provider": "esphome",
    "provider_version": "2026.9.0",
    "source_revision": "...",
    "toolchain": {
      "type": "...",
      "version": "..."
    }
  },
  "generated_configuration": {
    "format": "esphome-yaml",
    "sha256": "..."
  }
}
```

**MM-DEV-004.** Flexible source policies MUST resolve to an immutable Device Lock before a build is claimed to be reproducible. A later catalogue/provider update MUST NOT silently change an existing lock.

### Canonicalisation and hashing

Device Definitions MUST be parsed and canonicalised before hashing. Raw YAML bytes are not the semantic identity because whitespace, comments, quoting and key order may differ without changing meaning.

The canonicalisation algorithm MUST be versioned, for example:

```json
{
  "canonicalisation": "methodmesh-json-c14n/v1",
  "hash_algorithm": "sha256",
  "sha256": "..."
}
```

## 18.6 Catalogues and semantic validation

JSON Schema validates the structural shape of a Device Definition. MethodMesh MUST additionally perform semantic validation.

The validation pipeline is:

```text
Schema validation
       ↓
Reference validation
       ↓
Catalogue resolution
       ↓
Electrical validation
       ↓
Pin/bus validation
       ↓
Capability validation
       ↓
Firmware-provider validation
       ↓
Transport compatibility
       ↓
Security-policy validation
       ↓
Deployment-policy validation
       ↓
Resolved device plan
```

### Hardware catalogue

The versioned hardware catalogue SHOULD describe:

- canonical board ID;
- manufacturer/platform/chip;
- available buses/interfaces;
- available/reserved/bootstrap/input-only/output-only pins;
- USB interfaces and flashing paths;
- flash/RAM constraints;
- power characteristics where known;
- supported firmware backends;
- support state.

Support classifications SHOULD distinguish at least:

```text
validated
tested
experimental
expected-compatible
unsupported
```

### Peripheral catalogue

Peripheral entries SHOULD describe:

- canonical peripheral ID/model;
- supported buses;
- address ranges/options;
- required pins;
- electrical requirements;
- exposed channels;
- MethodMesh capability mappings;
- known constraints/conflicts;
- driver/provider support;
- tested boards or breakout variants where relevant.

### Capability catalogue

Capability contracts SHOULD define the semantic result type, canonical unit/vocabulary and contract version independently from any ESPHome or sensor-driver implementation.

### Electrical validation

Where catalogue information permits it, validation SHOULD detect or warn about:

- incompatible logic levels;
- inappropriate supply voltage;
- duplicate/incompatible pin use;
- bootstrapping pin hazards;
- input/output capability mismatch;
- bus/address conflicts;
- required pull-ups/level shifting;
- likely current/power problems.

USB connectivity and USB power are separate concerns. MethodMesh MUST NOT assume that every Android host can safely power every ESP/peripheral combination. A Device Manager may report `USB power expected sufficient`, `external power recommended`, `powered hub required` or `power requirement unknown` where information permits.

### Machine-readable validation

Validation MUST be capable of returning stable machine-readable findings, for example:

```json
{
  "valid": false,
  "errors": [
    {
      "code": "MMDEV-PERIPH-003",
      "path": "/peripherals/0/parameters/address",
      "message": "BME280 does not support I2C address 0x45."
    }
  ],
  "warnings": [
    {
      "code": "MMDEV-HW-014",
      "path": "/buses/0/pins/sda",
      "message": "Selected pin has boot-time behaviour that may affect this configuration."
    }
  ]
}
```

## 18.7 Firmware providers and build model

Where a Device Definition declares MethodMesh-managed firmware, that declaration is resolved through a provider interface rather than hard-wired into the Device Manager. Definitions for directly integrated external instruments may omit this build path and instead lock the selected adapter/protocol implementation.

Conceptually:

```kotlin
interface DeviceFirmwareProvider {
    val providerId: String

    fun evaluate(
        definition: DeviceDefinition
    ): SupportResult

    fun resolve(
        definition: DeviceDefinition,
        catalogues: CatalogueSet
    ): ResolvedDevicePlan

    fun generate(
        lock: DeviceLock
    ): GeneratedConfiguration

    suspend fun build(
        lock: DeviceLock,
        configuration: GeneratedConfiguration
    ): FirmwarePackage
}
```

Initial providers may include:

```text
EspHomeFirmwareProvider
MethodMeshEspFirmwareProvider
ExternalFirmwareProvider
```

Future providers may target other ecosystems such as Zephyr or RP2040-specific stacks without changing the Device Definition model.

### Build strategies

Supported strategies are:

- **Prebuilt** - approved firmware already exists for the resolved configuration. Preferred for common validated/offline configurations.
- **Remote** - a controlled build worker compiles the locked configuration and returns a package.
- **Developer** - a local/developer/CI build uses the same package/manifest contract.
- **Auto** - resolve to the safest supported strategy according to policy.

The Android app SHOULD NOT initially host the complete ESPHome compilation environment. Android responsibilities are to define, validate, resolve, obtain, verify, flash, provision, verify and operate the device. Compilation may occur through a prebuilt catalogue, controlled build service, developer workstation or CI pipeline.

### Build and package manifests

A build manifest SHOULD record:

- build ID;
- Device Definition hash;
- Device Lock hash;
- provider/version/source revision;
- compiler/toolchain/build environment;
- generated configuration hash;
- build timestamp;
- produced artefacts and hashes;
- build result;
- package-signature information.

Build ID and physical Device ID MUST remain distinct.

A firmware package may contain application, bootloader, partition table, OTA image, filesystem image or other target-specific components. Its manifest MUST describe the actual installation operations. Flash offsets/roles come from the package/backend and MUST NOT be guessed by generic Android code.

## 18.8 ESPHome integration

ESPHome SHOULD be the preferred initial implementation for conventional ESP-based sensors/actuators where it satisfies the capability, timing, transport and security requirements.

MethodMesh generates ESPHome configuration from typed validated objects rather than concatenating arbitrary YAML fragments.

```text
.mmdevice
     ↓
validation
     ↓
resolution
     ↓
.mmdevice.lock
     ↓
ESPHome configuration generator
     ↓
generated YAML
     ↓
ESPHome compiler
     ↓
firmware package
```

Generated ESPHome configuration SHOULD be retained where required for provenance.

**MM-DEV-005.** ESPHome is an implementation backend. MethodMesh capability contracts and the `.mmdevice` schema MUST NOT become an ESPHome schema by another name.

Using ESPHome as the firmware provider does not imply a runtime transport. A common reference combination is:

```text
ESPHome firmware
      +
Wi-Fi
      +
ESPHome native API
```

MethodMesh MUST NOT assume that `ESPHome + USB` or `ESPHome + BLE` automatically provides a MethodMesh operational protocol. Any USB/BLE operational path must explicitly define compatible firmware behaviour, protocol and adapter.

## 18.9 Transport model

Connectivity is not interoperability.

A runtime/provisioning transport consists conceptually of:

```text
medium
+
protocol
+
adapter
```

For example:

```yaml
medium: wifi
protocol: esphome-native-api
adapter: esphome
```

or:

```yaml
medium: usb
protocol: methodmesh-serial-v1
adapter: methodmesh-native
```

**MM-DEV-006.** Physical medium, application protocol and adapter MUST remain separate concepts.

Initial media may include:

```text
usb
uart
ble
wifi
ethernet
lora
esp-now
rs485
can
```

Initial protocol identifiers may include:

```text
espressif-rom-serial
usb-serial-jtag
methodmesh-serial-v1
methodmesh-ble-v1
esphome-native-api
mqtt
http
modbus-rtu
modbus-tcp
meshtastic-api
openmqttgateway-mqtt
```

Custom protocols MUST use stable namespaced identifiers.

### Provisioning and operation are independent

A device may use USB to install/provision and Wi-Fi to operate:

```yaml
transports:
  provisioning:
    - medium: usb
      protocol: espressif-rom-serial

  operation:
    - medium: wifi
      protocol: esphome-native-api
```

Another device may use USB for both stages with different protocols:

```yaml
transports:
  provisioning:
    - medium: usb
      protocol: espressif-rom-serial

  operation:
    - medium: usb
      protocol: methodmesh-serial-v1
```

USB MUST NOT be treated solely as a firmware-installation mechanism; offline/secure laboratory instruments may legitimately expose normal capabilities over USB.

## 18.10 Native Android USB installation

The normal MethodMesh installer SHOULD be native Android rather than an embedded WebView.

```text
Compose UI
   ↓
Device Manager
   ↓
Firmware Flasher
   ↓
Android USB Host
   ↓
USB transport driver
   ↓
target bootloader/flashing protocol
   ↓
physical device
```

Android USB transport drivers and target flashing protocols are separate layers. Potential USB transport paths include native USB Serial/JTAG, CDC-ACM, CP210x, CH34x/CH9102 and FTDI. A board catalogue entry SHOULD identify known supported paths.

The existing ESP32-C3 implementation constraints in the Workbench chapter remain normative until migrated behind these generic interfaces.

### Firmware flasher abstraction

Conceptually:

```kotlin
interface FirmwareFlasher {
    suspend fun probe(connection: DeviceConnection): ProbeResult
    suspend fun enterBootloader(target: FlashTarget): BootloaderResult
    suspend fun flash(target: FlashTarget, package: FirmwarePackage): FlashResult
    suspend fun verify(target: FlashTarget, package: FirmwarePackage): VerificationResult
    suspend fun reboot(target: FlashTarget): RebootResult
}
```

The first generic implementation SHOULD target supported Espressif devices. The core interface MUST allow future RP2040, STM32, nRF or other targets without placing ESP-specific assumptions in the Device Manager.

### Bootloader entry

Supported strategies may include:

- automatic DTR/RTS control;
- native USB bootloader;
- USB Serial/JTAG;
- board-specific manual BOOT/RESET instructions.

### Flash safety

Before flashing, MethodMesh MUST where technically possible:

1. enumerate and identify the attached USB device;
2. request Android permission;
3. probe the target;
4. compare the observed target to package compatibility metadata;
5. show unresolved compatibility warnings;
6. prevent known-incompatible installation unless an explicit developer override exists;
7. record any override as an auditable installation event.

Firmware installation success remains verification-gated. ROM/write acknowledgements alone are insufficient.

## 18.11 Identity, provisioning and trust

### Device identity

Every MethodMesh-managed physical device MUST have a MethodMesh Device ID, for example:

```text
MM-DEV-01K...
```

The Device ID is independent of human-readable name, MAC address, firmware build, study assignment and current location.

Observed identifiers such as ESP chip identity, USB serial number or MAC address may aid recognition but MUST NOT automatically be treated as cryptographic proof of identity.

### Generic firmware, unique devices

Where possible, multiple physical devices SHOULD run identical generic firmware while receiving unique identity/credentials during provisioning:

```text
Firmware package ABC
       │
       ├── Device A → unique identity/key
       ├── Device B → unique identity/key
       └── Device C → unique identity/key
```

This preserves binary reproducibility without sharing device identity.

### Provisioning

Post-flash provisioning MAY include:

- MethodMesh Device ID;
- display name;
- cryptographic identity;
- Wi-Fi/network credentials;
- API encryption/authentication material;
- deployment/study/site identifiers;
- adapter-specific operational settings.

Secrets SHOULD be introduced after generic firmware compilation wherever possible. Literal secrets MUST NOT appear in normal `.mmdevice` fields.

Secret sources may include `user`, `android-keystore`, `deployment-store`, `generated-on-device`, `generated-by-methodmesh` or another explicitly configured secret provider. Private device keys SHOULD be generated on-device where the hardware/security design supports it.

### Integrity, authenticity, authentication and attestation

These properties are distinct:

- **Package integrity** - the bytes match the expected cryptographic hash.
- **Package authenticity** - the package/manifest was signed by a trusted key or equivalent authority.
- **Device authentication** - the physical device proves possession of an expected identity credential.
- **Device attestation** - the device produces stronger evidence about identity and relevant running state/configuration.

**MM-DEV-007.** A SHA-256 match MUST NOT be described as proof of package authorship, device identity or attestation.

A Device Instance SHOULD represent each relevant trust state separately, for example `verified`, `unverified`, `unsupported`, `failed` or `unknown` for package integrity, package authenticity, device authentication, device attestation, transport security, secure boot and flash encryption.

### Threat model

The subsystem SHOULD explicitly consider at least:

- malicious/malformed USB devices;
- firmware substitution;
- compromised build environments;
- device impersonation;
- configuration drift;
- network/radio interception or modification;
- credential leakage;
- catalogue compromise leading to unsafe hardware or incorrect firmware resolution.

Security controls SHOULD map to explicit threats rather than a single generic `verified` flag.

## 18.12 Device Registry and lifecycle

The Device Registry records physical instances and is the source for live Device Manager state.

A conceptual instance record is:

```json
{
  "schema": "methodmesh.device-instance/v1",
  "device_id": "MM-DEV-01K...",
  "display_name": "Clinic 3 Environmental Probe",
  "definition": {
    "schema": "methodmesh.device/v1",
    "sha256": "..."
  },
  "lock": {
    "schema": "methodmesh.device-lock/v1",
    "sha256": "..."
  },
  "hardware": {
    "catalogue_entry": "espressif.esp32-s3-devkitc-1",
    "observed_identifiers": {
      "chip_id": "...",
      "usb_serial": "..."
    }
  },
  "installation": {
    "package_id": "MM-FW-...",
    "package_manifest_sha256": "...",
    "installed_at": "...",
    "flash_verified": true
  },
  "capabilities": [
    {
      "method": "measure.temperature",
      "contract_version": 1
    }
  ],
  "lifecycle_state": "active"
}
```

Core lifecycle states SHOULD include:

```text
discovered
provisioning
active
maintenance
suspended
recovery-required
retired
```

Verification/configuration state SHOULD be represented separately from lifecycle state.

### Configuration drift

MethodMesh SHOULD detect unexpected differences between expected and observed state where the implementation can expose enough evidence.

Drift may include:

- firmware changed outside MethodMesh;
- unexpected OTA update;
- configuration changed;
- cryptographic identity changed;
- physical hardware identifiers changed;
- registered capability set changed.

Possible state:

```text
matched
drift-detected
verification-unavailable
verification-failed
```

**MM-DEV-008.** Unexpected state MUST be surfaced as evidence. The registry MUST NOT silently mutate expected state to make an unplanned change appear compliant.

Retired devices SHOULD remain available to provenance lookup where historical executions refer to them.

## 18.13 Runtime adapters and capability execution

Firmware/protocol-specific behaviour is isolated behind adapters.

Initial architecture:

```text
DeviceAdapter
│
├── MethodMeshNativeAdapter
├── ESPHomeAdapter
├── MeshtasticAdapter
├── OpenMQTTGatewayAdapter
├── ModbusAdapter
└── SerialInstrumentAdapter
```

The adapter translates between external protocol semantics and MethodMesh capability semantics.

### ESPHome adapter

For the native ESPHome API:

```text
MethodMesh
    ↓
ESPHomeAdapter
    ↓
ESPHome native protocol
    ↓
IP transport
    ↓
ESPHome device
```

The adapter is responsible for entity discovery/mapping, connection lifecycle, configured security, state/action interaction, error translation and evidence returned to the MethodMesh execution engine.

### Capability discovery

Capabilities may resolve from:

- registered Device Definition;
- firmware/package manifest;
- adapter configuration;
- device runtime discovery;
- signed on-device manifest;
- a controlled combination of these.

Runtime claims MUST NOT silently override the expected registered capability set. Unexpected runtime capabilities should be reported as unregistered functionality or drift.

### Multiple devices implementing one capability

MethodMesh MUST support multiple devices exposing the same method, for example:

```text
measure.temperature
     │
     ├── Room probe
     ├── Vaccine refrigerator
     └── Laboratory probe
```

Resolution may use explicit Device ID, caller/deployment context, configured default or interactive selection. Regulated/controlled workflows SHOULD use deterministic bindings rather than ambiguous automatic choice.

### Execution contract

Physical-device methods use the existing execution engine:

```text
Enketo / ODK / native caller
      ↓
MethodMesh invocation
      ↓
Execution ID
      ↓
Capability Resolver
      ↓
Device Adapter
      ↓
Physical device
      ↓
MethodMesh result envelope
```

A result may carry evidence such as:

```json
{
  "device_id": "MM-DEV-01K...",
  "capability": {
    "method": "measure.temperature",
    "contract_version": 1
  },
  "measurement": {
    "value": 23.71,
    "unit": "Cel"
  },
  "device_evidence": {
    "firmware_package": "MM-FW-...",
    "configuration_hash": "...",
    "calibration_status": "current"
  }
}
```

The canonical final output remains the normal MethodMesh result/FULL envelope; device evidence extends rather than replaces existing execution provenance.

## 18.13A MethodMesh Devices over MethodMesh Field Transport

MethodMesh Field Transport (MFT) is a valid operational path for a MethodMesh Device, but MFT and MethodMesh Devices remain different layers. MFT moves authenticated application traffic between logical endpoints; the Device subsystem decides what a physical instrument is, which canonical MethodMesh capabilities it is allowed to provide, how those capabilities are invoked, and what device/provenance evidence belongs in the final result.

The intended boundary is:

```text
MethodMesh capability invocation
          ↓
Capability Resolver
          ↓
Device binding / Device Instance
          ↓
MFT Device Adapter
          ↓
MethodMeshTransportRuntime
          ↓
MFT provider / route
          ↓
physical MethodMesh Device endpoint
```

**MM-DEV-MFT-001.** An MFT-reachable physical device MUST enter MethodMesh through the normal Device Adapter and capability-execution architecture. Application modules MUST NOT call ESP-NOW, BLE gateway APIs, radio MAC addresses or ESP-mesh firmware commands directly merely because the selected device happens to be reachable through MFT.

**MM-DEV-MFT-002.** MFT reachability is not device identity. A provisioned physical endpoint uses its MethodMesh Device ID as the stable device identity. Radio-node IDs, BLE addresses, ESP-NOW MAC addresses, gateway addresses and route/interface identifiers remain transport-local evidence.

**MM-DEV-MFT-003.** MFT is not itself a physical `medium` in the Device Definition transport model. A Device Definition continues to declare the physical medium or media the device can use, the device-facing application protocol, and the adapter. MFT performs route/provider selection above those physical links.

A MethodMesh-native ESP-NOW field device may therefore declare:

```yaml
transports:
  operation:
    - medium: esp-now
      protocol: methodmesh.mft-device/v1
      adapter: methodmesh-mft-device
```

A later device that can expose the same application protocol over more than one bearer may list more than one compatible operational medium. Runtime route choice does not alter the capability contract or Device ID.

### Infrastructure nodes versus capability-providing devices

A pure MFT relay, handset gateway, store node or route bridge is transport infrastructure. It does not become a normal MethodMesh Device merely because MethodMesh can inspect its packet counters, queue pressure, battery state or radio health.

```text
MFT node
├── relay only                         → MFT infrastructure
├── handset gateway only                → MFT infrastructure
├── store/route bridge only             → MFT infrastructure
└── exposes canonical device capability → may also be a MethodMesh Device
```

A transport-only node belongs in MFT topology/diagnostics and may have transport-management identity and provenance without inventing a user-facing research capability.

If the same physical board also implements a real MethodMesh capability — for example `measure.temperature`, `location.gnss`, `display.message` or a defined actuator method — that capability-providing physical function may be registered as a Device Instance. Transport role and device capability remain separate facts.

**MM-DEV-MFT-004.** Do not create synthetic research capabilities such as `relay.packet.forward` merely to force transport infrastructure into the Device capability model.

### Current implementation alignment and migration boundary

The current source already provides the two halves required for this bridge:

- `MethodMeshTransportRuntime` owns logical `TransportEndpoint` binding, provider registration, consumer dispatch and durable transport submission;
- `MethodMeshTransportProvider` isolates concrete providers;
- `TransportCapabilities` publishes provider limits and supported traffic classes;
- the current ESP mesh provider owns its encrypted durability and exposes bounded store-and-forward over the persistent BLE ↔ ESP-NOW path;
- the existing `DeviceRegistry`, `DeviceSignalService` and `DeviceServiceRegistry` are earlier transport-oriented scaffolding and do not yet implement the complete Chapter 18 Device Instance/Adapter model.

The Chapter 18 architecture is authoritative over that scaffolding.

**MM-DEV-MFT-005.** New MFT device work MUST NOT extend the old device-service layer by treating `ESP_NOW`, `MFT`, a BLE gateway, or one specific mesh provider as a monolithic `DeviceTransport`. The production bridge belongs behind a Device Adapter and uses `MethodMeshTransportRuntime` for field delivery.

**MM-DEV-MFT-006.** New managed physical devices MUST use the canonical MethodMesh Device ID model. Legacy registry UUIDs or transport addresses may be retained as migration aliases/evidence but MUST NOT become the permanent identity of newly provisioned Chapter 18 Device Instances.

The existing transport runtime currently exposes the following useful implementation seams:

```text
TransportEndpoint(kind, id)
MethodMeshTransportEnvelope
MethodMeshTransportRuntime.bind(...)
MethodMeshTransportRuntime.registerConsumer(...)
MethodMeshTransportRuntime.send(...)
TransportCapabilities
```

The MFT Device Adapter SHOULD build on those seams rather than introducing a second radio-specific dispatcher.

The current ESP-NOW provider has a substantially smaller accepted object ceiling than the generic transport envelope permits. Device traffic MUST therefore consult the selected provider's declared `TransportCapabilities` and provider admission checks. A payload that is legal in the generic core envelope is not automatically legal on a constrained field bearer.

### Canonical MFT device application protocol

The canonical MethodMesh-native application protocol for a capability-providing device carried over MFT is:

```text
methodmesh.mft-device/v1
```

This is an **application protocol carried by MFT**. It is not an ESP-NOW radio format, BLE GATT protocol, routing protocol or replacement for the canonical MethodMesh capability contract.

The protocol uses ordinary `MethodMeshTransportEnvelope` delivery. A provisioned device endpoint is addressed conceptually as:

```text
TransportEndpoint(
    kind = "device",
    id = "MM-DEV-01K..."
)
```

The MethodMesh-side adapter uses a stable service endpoint, for example:

```text
TransportEndpoint(
    kind = "service",
    id = "methodmesh.device-runtime"
)
```

Exact in-code endpoint constants may differ, but endpoint kinds/IDs MUST remain logical rather than radio-local.

The protocol reserves these semantic message families:

```text
DEVICE_ADVERTISE
DEVICE_DESCRIBE_REQUEST
DEVICE_DESCRIBE_RESULT
DEVICE_INVOKE
DEVICE_ACCEPTED
DEVICE_RESULT
DEVICE_EVENT
DEVICE_STATE
DEVICE_ERROR
DEVICE_CANCEL
```

A later protocol revision may add message families without changing the meaning of existing v1 messages.

`DEVICE_INVOKE` and `DEVICE_RESULT` are the core capability-execution path. `DEVICE_EVENT` and `DEVICE_STATE` support asynchronous observations/state where the declared capability or device-management contract permits them. `DEVICE_ADVERTISE`/`DESCRIBE_*` support bounded discovery and drift checking; they do not grant new capability authority.

### Envelope and correlation rules

For an invocation:

- the envelope `message_id` is the stable transport message identity;
- `destination` identifies the physical Device ID;
- `capability_id` identifies the canonical MethodMesh method being invoked;
- `correlation_id` SHOULD carry the MethodMesh execution ID or another execution-scoped correlation token;
- `reply_to` on the response SHOULD identify the request message being answered;
- `payload_type` identifies the versioned MFT-device payload representation;
- provider-local addresses and retry counters remain outside the application payload.

A representative request is:

```json
{
  "message_id": "9d81f267-...",
  "schema_version": 1,
  "source": {
    "kind": "service",
    "id": "methodmesh.device-runtime"
  },
  "destination": {
    "kind": "device",
    "id": "MM-DEV-01K..."
  },
  "message_type": "DEVICE_INVOKE",
  "capability_id": "measure.temperature",
  "correlation_id": "MM-EXEC-...",
  "payload_type": "application/vnd.methodmesh.mft-device.invoke+json;v=1",
  "payload": "{\"schema\":\"methodmesh.mft-device-invoke/v1\",\"method\":\"measure.temperature\",\"contract_version\":1,\"invocation_id\":\"...\",\"inputs\":{}}",
  "metadata": {}
}
```

A representative device response is:

```json
{
  "message_id": "35a70db3-...",
  "schema_version": 1,
  "source": {
    "kind": "device",
    "id": "MM-DEV-01K..."
  },
  "destination": {
    "kind": "service",
    "id": "methodmesh.device-runtime"
  },
  "message_type": "DEVICE_RESULT",
  "capability_id": "measure.temperature",
  "correlation_id": "MM-EXEC-...",
  "reply_to": "9d81f267-...",
  "payload_type": "application/vnd.methodmesh.mft-device.result+json;v=1",
  "payload": "{\"schema\":\"methodmesh.mft-device-result/v1\",\"invocation_id\":\"...\",\"method\":\"measure.temperature\",\"contract_version\":1,\"status\":\"completed\",\"result\":{\"value\":23.71,\"unit\":\"Cel\"},\"observation\":{\"sequence\":481,\"time_source\":\"device-untrusted\"}}",
  "metadata": {}
}
```

The MFT Device Adapter validates the returned method, contract version, output structure, units/vocabulary and Device ID against the expected MethodMesh capability/Device Instance before handing the result to the canonical execution engine.

**MM-DEV-MFT-007.** `DEVICE_RESULT` is not a second MethodMesh result format. It is adapter input. The final committed result remains the normal canonical MethodMesh result/FULL envelope with device evidence attached.

### Transport acceptance versus device execution

Transport delivery and physical-device execution are distinct states.

For example:

```text
MFT local durable acceptance
        ≠
remote ESP durable acceptance
        ≠
arrival at device endpoint
        ≠
DEVICE_ACCEPTED
        ≠
physical action/measurement complete
        ≠
DEVICE_RESULT validated by MethodMesh
        ≠
MethodMesh result committed
```

**MM-DEV-MFT-008.** No transport-layer state such as `LOCAL_DURABLE`, `REMOTE_DURABLE`, link transmission or destination receipt may be presented as proof that a physical measurement was taken or an actuator changed state.

`DEVICE_ACCEPTED` means only that the endpoint has authenticated/validated the request sufficiently to accept it for execution. It MUST NOT be treated as completion.

### Idempotency and at-least-once field delivery

MFT durable delivery is at least once. Device execution therefore requires application-level duplicate handling.

Every `DEVICE_INVOKE` MUST include a stable `invocation_id`. For a retry of the same logical invocation, MethodMesh MUST reuse the same `invocation_id`; it MUST NOT generate a new side-effecting command merely because a transport ACK was lost.

A device endpoint SHOULD retain a bounded recent invocation ledger sufficient to recognise replayed/retried invocations. For a duplicate invocation it SHOULD return the already known acceptance/result where safe rather than execute the physical action again.

**MM-DEV-MFT-009.** Side-effecting device methods MUST be idempotent by construction, protected by a stable invocation ledger, or explicitly declared unsafe for durable/retry delivery. At-least-once transport MUST NOT become repeated actuation.

### Device advertisement, description and drift

A provisioned MFT device SHOULD advertise a compact authenticated summary rather than broadcasting an unlimited full manifest continuously.

A representative advertisement is:

```json
{
  "schema": "methodmesh.mft-device-advertisement/v1",
  "protocol": "methodmesh.mft-device/v1",
  "device_id": "MM-DEV-01K...",
  "definition_sha256": "...",
  "configuration_sha256": "...",
  "capability_set_sha256": "...",
  "firmware": {
    "implementation": "methodmesh-native",
    "version": "..."
  },
  "boot_session": "...",
  "sequence": 481
}
```

The advertisement MUST NOT contain private keys, API secrets, group keys or credentials.

`DEVICE_DESCRIBE_RESULT` may return bounded detail such as protocol version, firmware/configuration evidence and the claimed capability set:

```json
{
  "schema": "methodmesh.mft-device-description/v1",
  "device_id": "MM-DEV-01K...",
  "protocol": "methodmesh.mft-device/v1",
  "capabilities": [
    {
      "method": "measure.temperature",
      "contract_version": 1
    },
    {
      "method": "measure.relative_humidity",
      "contract_version": 1
    }
  ],
  "configuration_sha256": "...",
  "firmware": {
    "package_id": "MM-FW-...",
    "version": "..."
  }
}
```

A newly flashed generic endpoint that has not yet been provisioned does not yet possess a canonical MethodMesh Device ID. It MAY advertise a temporary provisioning identifier or hardware observation sufficient for Device Manager enrolment, but that identifier MUST NOT be promoted to a Device ID merely because it is visible on the network.

The registered Device Definition/Lock/Instance remains authoritative for the capability set expected from a managed device.

**MM-DEV-MFT-010.** Runtime advertisement MAY confirm expected capabilities; it MUST NOT silently create new canonical capability bindings. An unexpected method, contract version, firmware identity, configuration digest or endpoint identity is drift/unregistered functionality and MUST be surfaced as such.

### Device Definition binding

An MFT-capable Device Definition SHOULD use the normal `adapter-endpoint` or another catalogue-defined binding; the Device Definition MUST NOT embed the later physical Device ID.

For example:

```yaml
capabilities:
  - id: temperature
    method: measure.temperature
    contract_version: 1
    binding:
      type: adapter-endpoint
      endpoint: temperature
      parameters:
        protocol: methodmesh.mft-device/v1

transports:
  operation:
    - medium: esp-now
      protocol: methodmesh.mft-device/v1
      adapter: methodmesh-mft-device
```

The physical Device Instance supplies the Device ID and current route/binding evidence at provisioning/runtime. This preserves reusable generic definitions while keeping unique device identity out of source-controlled `.mmdevice` files.

### Endpoint security and the existing ESP-mesh trust boundary

The existing ESP-mesh phone-to-phone E2E group key is deliberately **phone-only**. ESP gateways and relay nodes do not receive it.

That security invariant must remain true.

A physical MFT device that must itself understand a MethodMesh request cannot simply decrypt the existing phone-to-phone group ciphertext, because doing so would require placing the human-messaging group key into embedded firmware and would collapse two separate trust domains.

MFT device endpoints therefore require a distinct **device endpoint security context**.

**MM-DEV-MFT-011.** The ESP radio-network key, phone-to-phone E2E field-group key and device endpoint application credential are separate credentials with separate purposes. Possession of one MUST NOT be interpreted as possession of the others.

A first MethodMesh-native implementation MAY use a random per-device 256-bit symmetric application key provisioned after generic firmware installation:

```text
generic firmware
      ↓
provision Device ID
      ↓
provision per-device endpoint key / key ID
      ↓
store protected credential on device
      ↓
store/wrap corresponding credential through Android Keystore/deployment secret store
```

This is an implementation starting point, not a claim of device attestation. Future endpoint security MAY use asymmetric device identity/session establishment without changing the capability contract.

Intermediate gateways/relays SHOULD see only the minimum routing metadata and endpoint-protected payload required to transport the message. They do not gain device-application plaintext merely because they route it.

Read/observe authority and command/actuation authority MAY require distinct credentials/scopes. A deployment that uses one symmetric endpoint key for both has deliberately granted the same key holders both authorities and MUST NOT describe that as fine-grained authorization.

**MM-DEV-MFT-012.** Network membership never grants actuator authority. An authenticated MFT participant that can route packets is not thereby authorised to invoke a physical side effect.

### ESP mesh provider wire-profile requirement

The current ESP mesh implementation is intentionally phone-to-phone. `EspMeshTransportProvider.send()` encrypts the complete `MethodMeshTransportEnvelope` with the phone-only field-group key into the current secure wire, and the ESP firmware validates/stores/forwards that opaque wire. A remote phone decrypts it; an ESP node cannot.

That is correct for human messaging and MUST NOT be weakened by copying the phone group key into device firmware.

It also means the current provider cannot yet execute `methodmesh.mft-device/v1` at an embedded destination without a deliberate provider extension.

The ESP mesh provider MUST therefore gain an endpoint-protection seam before it is used as the MFT Device transport. The preferred direction is a general opaque routed-wire model with an explicit protection profile/key ID, conceptually:

```text
routed header
    message ID
    logical source/destination
    origin/return identity
    expiry / hop budget
    protection profile
    key ID
        +
opaque protected payload
```

Reference protection profiles may include:

```text
phone-group-aead/v1        existing human messaging
device-endpoint-aead/v1    MethodMesh Device traffic
```

The names are conceptual until implemented/versioned.

The radio-network authentication layer remains outside both profiles and continues to protect ESP-NOW membership/fragment traffic separately.

For a device-directed wire:

```text
phone
  ↓ encrypt for Device ID using device endpoint credential
ESP gateway/relay
  ↓ sees route + opaque ciphertext only
target ESP Device endpoint
  ↓ matches its logical Device ID
  ↓ decrypts device-endpoint payload
  ↓ executes method
  ↓ encrypts result for authorised MethodMesh recipient
mesh
  ↓
phone / MFT Device Adapter
```

A relay that is not the destination MUST continue to store/forward ciphertext without acquiring the endpoint key.

The existing phone-to-phone wire/profile SHOULD remain backward compatible. Generalising the routed-wire layer MUST NOT cause old human messages to become readable by ESP firmware.

**MM-DEV-MFT-012A.** The first Device-over-ESP-mesh implementation MUST NOT route a device command by wrapping it only in the existing phone-group ciphertext and then placing the phone group key on the target ESP. It MUST introduce a distinct endpoint-protection path.

The current ESP firmware also treats received durable wires primarily as phone-bound spool records. A capability endpoint firmware/profile therefore needs explicit local-destination handling:

```text
if logical destination is this Device ID
    → authenticate/decrypt as device endpoint
    → invoke local device protocol
else
    → retain normal relay/store-and-forward behaviour
```

This local-consumption path is application behaviour at the destination, not a routing privilege granted to every relay.

### Current traffic-class implementation gap

The MFT architecture requires semantic traffic classes, and `TransportCapabilities` already declares provider support, but the current `MethodMeshTransportEnvelope`/`send()` contract does not yet carry an explicit traffic-class field. Device work MUST treat this as a core transport migration item rather than permanently encoding traffic class in arbitrary string metadata.

Until the core envelope/API is upgraded, the first read-only MFT Device vertical slice MAY use the existing durable path for request/result traffic because its semantics genuinely require durable delivery. It MUST NOT claim that general `TELEMETRY` or `ALERT` dispatch is implemented merely because those enum values/capability hooks exist.

### Freshness and delayed side effects

Store-and-forward is beneficial for sensor observations, messages and many display updates. It can be dangerous for stale physical commands.

A relay or low-cost endpoint may not have trustworthy wall time. A `not_after` timestamp is therefore not independently enforceable by every device merely because the phone that created it had good time.

For side-effecting methods, the Device Adapter/device protocol MUST use an explicit freshness policy appropriate to the risk. Suitable mechanisms may include:

- target-validated trusted time plus an authenticated expiry;
- a recently negotiated device challenge/session nonce;
- an interactive/immediate-only command path that is not accepted for delayed replay;
- a method-specific idempotent state target where delayed application is explicitly safe;
- another reviewed freshness mechanism.

**MM-DEV-MFT-013.** A potentially hazardous or materially time-sensitive actuator MUST NOT be enabled for arbitrary durable delayed execution merely because MFT can store and forward the command.

The first MFT-device implementation SHOULD therefore prioritise read-only sensing/status and persistent-output operations with safe idempotent semantics. Low-risk actuation may follow once endpoint authorization, idempotency, acknowledgement and freshness are implemented and tested.

### Sensors and observations

A sensor capability remains a normal canonical MethodMesh method such as:

```text
measure.temperature
measure.relative_humidity
measure.pressure
measure.weight
```

A device observation/result SHOULD preserve, where available:

- physical Device ID;
- canonical method and contract version;
- value and canonical unit/vocabulary;
- acquisition sequence;
- observation time;
- time source/quality;
- sensor/acquisition quality;
- calibration state/evidence reference;
- firmware/configuration evidence required by policy;
- route/provider evidence as bounded provenance rather than identity.

If the endpoint lacks trustworthy wall time, it MUST NOT fabricate a precise UTC observation time. It may return boot-session identity, monotonic time/sequence and other local evidence; MethodMesh separately records authenticated receipt/execution time evidence available on Android.

Unsolicited periodic readings use `DEVICE_EVENT` only where the canonical capability/device policy permits event publication. Telemetry persistence is producer/policy-driven; a high-frequency stream MUST NOT become durable by accident.

### Actuators

Actuation is a normal MethodMesh capability with stronger execution requirements, not a generic "send bytes to relay" facility.

An actuator invocation SHOULD separate:

```text
requested target state
accepted/rejected state
physical execution state
confirmed observed state
failsafe/timeout state
```

Where feedback hardware exists, the confirmed state SHOULD come from observation rather than assuming that issuing an output command changed the physical world.

Actuator firmware MUST enforce local safety constraints that remain valid even when the phone, gateway or network misbehaves. Examples may include bounded run time, valid operating range, interlocks, fail-safe default state and refusal of malformed/expired/unauthorised commands.

Transport ACK, `DEVICE_ACCEPTED` and physical-state confirmation MUST remain visibly distinct.

### Persistent displays and e-ink endpoints

Persistent displays are a particularly suitable MFT Device class because low-bandwidth durable delivery can be useful even when connectivity later disappears.

Candidate canonical methods include:

```text
display.message
display.status
signal.visual
```

A display update SHOULD carry a stable content/update ID and monotonic revision/version. The device SHOULD report both:

```text
received update
applied/rendered update
```

where the hardware permits that distinction.

A stale update MUST NOT overwrite a newer applied revision merely because it arrives later through store-and-forward.

E-ink/persistent endpoints SHOULD retain the last valid rendered state across network loss and reboot where hardware/storage permits. A device that cannot prove that rendering completed MUST NOT report a transport ACK as "display updated".

### Location beacons, mobile tags and trackers

Location-capable MethodMesh Devices may expose canonical methods such as:

```text
location.gnss
track.gnss
```

or future registered location/presence methods.

A mobile tag/collar may combine:

- Device ID;
- last authenticated network contact;
- GNSS fix when available;
- motion state;
- battery/power state;
- coarse radio-derived position where implemented.

`last_seen` is connectivity evidence, not a location measurement. RSSI-derived positioning remains uncertainty-bearing and MUST NOT be represented as GPS precision.

Where a perimeter/anchor system estimates position from relative radio observations, the result SHOULD retain the method used — for example strongest anchor, weighted centroid, fingerprint model or tracking filter — plus an uncertainty/quality estimate and the anchor observations needed by policy for provenance.

### Infrastructure telemetry

MFT infrastructure may expose operational telemetry such as queue pressure, power state, radio contact, packet counts or gateway health. Such data primarily belongs to MFT diagnostics.

If an infrastructure board also hosts a separately meaningful physical-instrument capability — for example measuring water level, generator voltage or cold-chain temperature — that measurement may be registered through MethodMesh Devices.

Do not convert every internal network statistic into a globally discoverable MethodMesh capability.

### MFT Device Adapter responsibilities

The `methodmesh-mft-device` adapter is responsible for:

1. resolving the selected Device Instance and expected capability binding;
2. obtaining the device's logical MFT endpoint;
3. selecting/binding an eligible MFT provider/route through the transport runtime;
4. applying endpoint security/authentication appropriate to the Device Instance;
5. encoding `methodmesh.mft-device/v1` requests;
6. enforcing provider size/traffic-class limitations before submission;
7. correlating replies to execution/invocation IDs;
8. deduplicating safe retries;
9. validating returned Device ID, method, contract version and output;
10. mapping device/application errors into normal MethodMesh execution errors;
11. attaching device/route/security/calibration/configuration evidence to the canonical result;
12. updating Device Registry last-contact/drift evidence without silently mutating expected state.

Conceptually:

```kotlin
interface MftDeviceAdapter : DeviceAdapter {
    suspend fun describe(device: DeviceInstance): MftDeviceDescription

    suspend fun invoke(
        device: DeviceInstance,
        capability: CapabilityBinding,
        invocation: DeviceInvocation
    ): DeviceInvocationResult
}
```

This is an architectural interface sketch, not a required source signature.

### Device Manager and Workbench surfaces

The user-facing split is:

```text
Devices / Device Manager
    physical instrument identity
    capabilities
    firmware/configuration
    calibration
    current availability
    capability test
    drift/recovery

Workbench → Field Transport
    gateways
    relays/store nodes
    queues
    routes/interfaces
    network provisioning
    packet/link diagnostics
    provider health
```

A Device Manager card MAY show bounded route information such as:

```text
Available via Field Transport
Provider: ESP mesh
Last authenticated contact: ...
Route state: available / unavailable / unknown
```

but the route/provider is secondary operational state. Changing gateway, route or radio address does not create a new Device Instance.

### MFT device traffic classes

Capability execution must select delivery semantics deliberately.

A reference mapping is:

- control/discovery/description coordination → `CONTROL` where the provider supports a suitable control-data API, otherwise a bounded durable control envelope;
- ordinary request/result exchanges → `DURABLE` when store-and-forward semantics are appropriate;
- safety/urgent device alerts → `ALERT` once implemented and tested;
- periodic observations/state → `TELEMETRY` once implemented and tested;
- true low-latency ephemeral streams → `LIVE`;
- large artefacts → `BULK` only through the future resumable object layer.

The current generic `MethodMeshTransportEnvelope`/provider API does not yet expose all traffic classes as independent send paths, and the current ESP mesh provider implements only a subset. General device telemetry/alert semantics are therefore an implementation gap, not something the Device Adapter may fake by relabelling durable messages in the UI.

### Reference ESP-NOW device path

The first MethodMesh-native field-device vertical slice SHOULD use existing inexpensive ESP32-C3 hardware and the current ESP-NOW MFT provider rather than introducing a second radio architecture.

A reference path is:

```text
ODK / native / preset / protocol
              ↓
     MethodMesh execution engine
              ↓
        Device capability
              ↓
      methodmesh-mft-device
              ↓
   MethodMeshTransportRuntime
              ↓
        ESP mesh provider
              ↓
Phone BLE gateway ESP32-C3
              ↓
           ESP-NOW
              ↓
     relay/store node(s)
              ↓
   capability endpoint ESP32-C3
              ↓
       sensor / display
```

The gateway and relay may remain pure MFT infrastructure. The final capability endpoint is the MethodMesh Device.

### First implementation slice

The first MFT Device Adapter milestone SHOULD be deliberately narrow:

1. migrate/extend the runtime Device Instance representation sufficiently to address one canonical `MM-DEV-*` physical device;
2. implement `methodmesh.mft-device/v1` encoding/decoding and endpoint consumer registration;
3. generalise the ESP mesh routed-wire/provider boundary so it can carry a distinct device-endpoint protection profile without exposing the phone-only field-group key to firmware;
4. add a generic MethodMesh-native ESP32-C3 endpoint firmware profile with post-flash Device ID and endpoint-key provisioning plus local logical-destination consumption;
5. support bounded authenticated `DEVICE_ADVERTISE`/`DEVICE_DESCRIBE_*`;
6. expose one read-only canonical sensor capability through the normal Capability Resolver;
7. invoke it through `MethodMeshTransportRuntime` over the existing ESP mesh provider using genuinely durable request/result semantics;
8. validate the result and commit it through the normal MethodMesh execution/FULL-envelope path;
9. repeat the same invocation from ODK/Enketo;
10. power-cycle/reconnect a gateway/relay without changing Device ID;
11. demonstrate duplicate request suppression and safe response replay;
12. demonstrate that an unexpected capability/configuration digest becomes visible drift rather than silently changing the registered device;
13. add explicit transport traffic-class carriage to the core envelope/API before claiming general TELEMETRY/ALERT device traffic.

Only after this slice is reliable should the implementation add:

- asynchronous telemetry/events;
- persistent e-ink/display outputs;
- low-risk idempotent actuators;
- location anchors/mobile tags;
- richer power-aware/device-aware routing.

### Acceptance demonstration

A successful first end-to-end demonstration is:

```text
Phone / MethodMesh
      │
      │ canonical capability invocation
      ▼
MFT Device Adapter
      │
      │ durable endpoint-protected request
      ▼
local ESP gateway
      │
      ├──── ESP-NOW relay/store node
      │
      ▼
remote ESP capability endpoint
      │
      ▼
physical sensor
      │
      ▼
DEVICE_RESULT
      │
      ▼
canonical MethodMesh result + device evidence
```

The test passes only when:

- the physical endpoint has a stable MethodMesh Device ID independent of radio addresses;
- the same canonical capability contract is used natively and from ODK/Enketo;
- intermediate ESP nodes do not require device-application plaintext credentials;
- a transport ACK cannot masquerade as a measurement result;
- the result records the Device ID and relevant firmware/configuration/calibration/security evidence;
- duplicate/retried delivery does not duplicate physical execution;
- temporary gateway/relay loss does not corrupt identity or silently lose accepted durable work;
- runtime capability/configuration mismatch is surfaced as drift;
- the application code above the Device Adapter does not know or care that the current provider is ESP-NOW.

## 18.14 Calibration

Calibration requirements belong to the Device Definition or deployment policy. Calibration events belong to the physical Device Instance/Sentinel lifecycle.

Example requirement:

```yaml
calibration:
  requirements:
    - capability: weight
      required: true
      policy: methodmesh.calibration.weight/v1
      maximum_age_days: 365
```

A calibration event MAY record:

- event ID and timestamp;
- method/policy;
- operator/evidence of operator where appropriate;
- reference instrument/material;
- raw observations;
- coefficients;
- attachments/evidence;
- validity period.

Calibration state may include:

```text
valid
due-soon
expired
missing
not-required
unknown
```

Where deployment policy requires valid calibration, expired/missing calibration MAY block execution. This is policy-driven rather than a universal hard-coded rule.

## 18.15 Sentinel and provenance

MethodMesh Devices supplies physical-device evidence to the wider MethodMesh/Sentinel provenance model.

The trace may become:

```text
Study observation
      ↓
Form instance
      ↓
MethodMesh execution ID
      ↓
Capability contract/version
      ↓
Device ID
      ↓
Calibration state/event
      ↓
Installation/provisioning evidence
      ↓
Firmware package (where MethodMesh-managed)
      ↓
Device Lock
      ↓
Device Definition
      ↓
Physical hardware identity/evidence
```

**MM-DEV-009.** Device provenance MUST extend the canonical execution evidence rather than create a separate audit universe. Historical execution evidence MUST NOT be silently rewritten from later firmware, calibration or registry state.

OTA updates are update mechanisms, not trust mechanisms. Controlled OTA updates SHOULD generate equivalent lifecycle/provenance information to USB updates: previous/new package, configuration, update method, time, result and verification state.

Recovery SHOULD support bootloader detection, known-good reinstallation, recreation of non-secret configuration and reassociation to an existing Device Instance only where identity can be established. A reflashed board MUST NOT silently inherit a former Device ID when identity cannot be verified.

## 18.16 Reference devices

The initial architecture SHOULD be validated against deliberately heterogeneous reference devices rather than many near-identical sensors.

### Environmental probe

```text
ESP32-S3 + BME280 (or SHT31)
```

Capabilities:

```text
measure.temperature
measure.relative_humidity
measure.pressure
```

Preferred first implementation: ESPHome, USB installation, Wi-Fi + ESPHome native API operation.

### Weight instrument

```text
ESP32 + HX711 + load cell
```

Capability:

```text
measure.weight
```

This reference MUST exercise calibration, tare/zero behaviour, stability/acquisition policy and units.

### NFC/RFID instrument

```text
ESP32 + PN532
```

Candidate capabilities include `identify.nfc` and `read.nfc`. Reading a UID, reading tag contents and cryptographically authenticating a credential are distinct operations and MUST NOT be conflated.

### GNSS instrument

Candidate capabilities:

```text
location.gnss
time.gnss
track.gnss
```

Structured results SHOULD retain relevant quality metadata such as fix state/accuracy/satellites/timestamp.

### Industrial instrument gateway

```text
existing scientific/industrial instrument
        ↓
Modbus RTU/TCP or serial
        ↓
ESP/bridge where required
        ↓
MethodMesh capability
```

This validates that MethodMesh Devices is not limited to sensors directly wired to ESP GPIO buses.

### Meshtastic

Meshtastic is a reference adapted third-party firmware path:

```text
MethodMesh → MeshtasticAdapter → Meshtastic → LoRa mesh
```

MethodMesh should not replace its mature radio stack merely to make the device "native".

### OpenMQTTGateway

OpenMQTTGateway is a reference multi-protocol gateway integration for existing BLE/RF/IR/LoRa-style ecosystems. MethodMesh consumes useful capabilities through an adapter rather than taking ownership of every underlying driver.

### Output/status device

An ESPHome display, WLED node or MethodMesh-native display can demonstrate physical output/actuation through methods such as `display.message`, `display.status` or `signal.visual`.

### MFT field endpoint

A MethodMesh-native ESP32-C3 field endpoint is the reference device for validating the Devices ↔ MFT bridge:

```text
MethodMesh
    ↓
MFT Device Adapter
    ↓
existing ESP mesh provider
    ↓
ESP-NOW
    ↓
ESP32-C3 capability endpoint
```

The first reference SHOULD expose a read-only physical measurement before adding actuation. It MUST use a canonical MethodMesh Device ID and separate device-endpoint application credential rather than inheriting the phone-to-phone E2E group key or ESP radio-network key. The endpoint is expected to prove that low-cost field nodes can participate in MethodMesh Devices without making ESP-NOW itself the device model.

## 18.17 Implementation sequence and acceptance test

### Phase 1 - contracts and registries

Implement:

```text
methodmesh.device/v1
methodmesh.device-lock/v1
methodmesh.firmware-package/v1
methodmesh.device-installation/v1
methodmesh.device-instance/v1
```

plus catalogue/provider/adapter interfaces.

### Phase 2 - Android USB foundation

Implement USB host detection/permission/interface enumeration, supported serial/native USB paths, ESP target probing, safe bootloader entry, flashing and independent verification using a fixed known package.

### Phase 3 - ESPHome environmental reference device

Implement the full:

```text
ESP32-S3 + BME280 + ESPHome
```

flow: `.mmdevice` → lock → generated ESPHome configuration → firmware package → USB install → provision → register → connect → capability execution.

### Phase 4 - execution integration

Demonstrate:

```text
Enketo
  ↓
MethodMesh
  ↓
measure.temperature
  ↓
Device Manager
  ↓
ESPHome device
  ↓
result
  ↓
Enketo
```

using the existing external-workflow bridge and execution-ID/FULL-envelope model.

### Phase 4A - MFT Device Adapter reference path

Implement the Devices ↔ MFT bridge defined in §18.13A:

```text
canonical MethodMesh capability
        ↓
MFT Device Adapter
        ↓
MethodMeshTransportRuntime
        ↓
existing ESP mesh provider
        ↓
MethodMesh-native ESP32-C3 capability endpoint
```

Begin with one read-only sensor capability. Provision Device ID and endpoint application security after generic firmware installation, validate runtime description against the registered Device Instance, and return the observation through the canonical execution/FULL-envelope path. Prove the same invocation from native MethodMesh and ODK/Enketo before adding telemetry, displays or actuation.

### Phase 5 - heterogeneous devices and calibration

Add HX711/load cell, PN532, GNSS and Modbus/serial integration.

### Phase 6 - third-party adapters

Add Meshtastic and OpenMQTTGateway reference adapters.

### Phase 7 - controlled build infrastructure

Add prebuilt package catalogue, exact build locking, controlled ESPHome build worker/CI, signing and artefact retention.

### Phase 8 - Sentinel-grade lifecycle

Add calibration ledger, installation/maintenance history, stronger device authentication/attestation where justified, controlled update policy, validation reports and fleet-level provenance.

### Acceptance test

The first major milestone is complete when all of the following work end-to-end:

1. An unconfigured supported ESP32-S3 is attached to Android by USB.
2. MethodMesh detects the USB device and probes the target sufficiently to assess package compatibility.
3. The user selects an environmental probe with BME280 and appropriate I²C pins.
4. MethodMesh creates a valid `methodmesh.device/v1` definition.
5. Semantic validation passes.
6. MethodMesh resolves an immutable `methodmesh.device-lock/v1`.
7. A compatible ESPHome firmware package is selected or built from that lock.
8. Package integrity is verified; authenticity is verified where deployment policy requires it.
9. MethodMesh flashes the target through Android USB using the package's target-specific flash plan.
10. Flash contents are independently verified to the degree supported by the target.
11. MethodMesh provisions unique device identity and operational credentials.
12. The device boots and MethodMesh connects through the declared operational protocol.
13. A Device Instance is registered.
14. `measure.temperature`, `measure.relative_humidity` and `measure.pressure` resolve to the device.
15. A physical capability can be invoked through the normal MethodMesh execution engine.
16. The result records the physical Device ID and relevant device evidence.
17. Device ID resolves to its current installation/provisioning evidence; managed-firmware installations resolve to the exact package; all device instances resolve to the lock, definition and exact implementation/build dependencies.
18. The same capability can be invoked from the existing Enketo external-workflow bridge.
19. Sentinel can reconstruct the complete observation → execution → capability → device → calibration → installation → package → lock → definition → hardware chain.

## 18.18 Normative core JSON Schema

The structural schema for `methodmesh.device/v1` is JSON Schema Draft 2020-12. Semantic hardware/peripheral/provider validation remains an additional layer.

```json
{
  "$schema": "https://json-schema.org/draft/2020-12/schema",
  "$id": "https://methodmesh.org/schema/device/v1.json",
  "title": "MethodMesh Device Definition v1",
  "type": "object",
  "additionalProperties": false,
  "required": [
    "schema",
    "metadata",
    "hardware",
    "capabilities",
    "transports"
  ],
  "properties": {
    "schema": {
      "const": "methodmesh.device/v1"
    },
    "metadata": {
      "$ref": "#/$defs/metadata"
    },
    "hardware": {
      "$ref": "#/$defs/hardware"
    },
    "buses": {
      "type": "array",
      "items": {
        "$ref": "#/$defs/bus"
      },
      "default": []
    },
    "peripherals": {
      "type": "array",
      "items": {
        "$ref": "#/$defs/peripheral"
      },
      "default": []
    },
    "capabilities": {
      "type": "array",
      "minItems": 1,
      "items": {
        "$ref": "#/$defs/capability"
      }
    },
    "firmware": {
      "$ref": "#/$defs/firmware"
    },
    "transports": {
      "$ref": "#/$defs/transports"
    },
    "calibration": {
      "$ref": "#/$defs/calibration"
    },
    "security": {
      "$ref": "#/$defs/security"
    },
    "provisioning": {
      "$ref": "#/$defs/provisioning"
    },
    "provenance": {
      "$ref": "#/$defs/provenance"
    },
    "extensions": {
      "type": "object",
      "propertyNames": {
        "pattern": "^[a-z0-9]+(?:[.-][a-z0-9]+)+$"
      },
      "additionalProperties": true
    }
  },
  "$defs": {
    "identifier": {
      "type": "string",
      "pattern": "^[a-z][a-z0-9._-]*$",
      "minLength": 1,
      "maxLength": 128
    },
    "catalogueIdentifier": {
      "type": "string",
      "pattern": "^[a-z0-9]+(?:[.-][a-z0-9]+)+$",
      "minLength": 3,
      "maxLength": 200
    },
    "metadata": {
      "type": "object",
      "additionalProperties": false,
      "required": ["name"],
      "properties": {
        "name": { "$ref": "#/$defs/identifier" },
        "display_name": {
          "type": "string",
          "minLength": 1,
          "maxLength": 200
        },
        "description": {
          "type": "string",
          "maxLength": 4000
        },
        "version": {
          "type": "string",
          "minLength": 1,
          "maxLength": 100
        },
        "author": {
          "type": "string",
          "maxLength": 200
        },
        "licence": {
          "type": "string",
          "maxLength": 100
        },
        "tags": {
          "type": "array",
          "uniqueItems": true,
          "items": {
            "type": "string",
            "minLength": 1,
            "maxLength": 100
          }
        }
      }
    },
    "hardware": {
      "type": "object",
      "additionalProperties": false,
      "required": ["catalogue_entry"],
      "properties": {
        "catalogue_entry": { "$ref": "#/$defs/catalogueIdentifier" },
        "parameters": {
          "type": "object",
          "additionalProperties": true
        }
      }
    },
    "bus": {
      "type": "object",
      "additionalProperties": false,
      "required": ["id", "type"],
      "properties": {
        "id": { "$ref": "#/$defs/identifier" },
        "type": {
          "enum": [
            "i2c",
            "spi",
            "uart",
            "onewire",
            "can",
            "rs485",
            "gpio",
            "adc",
            "dac",
            "i2s",
            "custom"
          ]
        },
        "pins": {
          "type": "object",
          "additionalProperties": {
            "oneOf": [
              { "type": "string" },
              { "type": "integer" }
            ]
          }
        },
        "parameters": {
          "type": "object",
          "additionalProperties": true
        }
      }
    },
    "peripheral": {
      "type": "object",
      "additionalProperties": false,
      "required": ["id", "model"],
      "properties": {
        "id": { "$ref": "#/$defs/identifier" },
        "model": { "$ref": "#/$defs/catalogueIdentifier" },
        "bus": { "$ref": "#/$defs/identifier" },
        "pins": {
          "type": "object",
          "additionalProperties": {
            "oneOf": [
              { "type": "string" },
              { "type": "integer" }
            ]
          }
        },
        "parameters": {
          "type": "object",
          "additionalProperties": true
        }
      }
    },
    "capability": {
      "type": "object",
      "additionalProperties": false,
      "required": [
        "id",
        "method",
        "contract_version",
        "binding"
      ],
      "properties": {
        "id": { "$ref": "#/$defs/identifier" },
        "method": {
          "type": "string",
          "pattern": "^[a-z][a-z0-9_]*(?:\\.[a-z][a-z0-9_]*)+$"
        },
        "contract_version": {
          "type": "integer",
          "minimum": 1
        },
        "binding": { "$ref": "#/$defs/binding" },
        "acquisition": { "$ref": "#/$defs/acquisition" },
        "parameters": {
          "type": "object",
          "additionalProperties": true
        }
      }
    },
    "binding": {
      "type": "object",
      "additionalProperties": false,
      "required": ["type"],
      "properties": {
        "type": {
          "enum": [
            "peripheral-channel",
            "adapter-endpoint",
            "esphome-entity",
            "modbus-register",
            "serial-command",
            "mqtt-topic",
            "native-method",
            "custom"
          ]
        },
        "peripheral": { "$ref": "#/$defs/identifier" },
        "channel": { "$ref": "#/$defs/identifier" },
        "endpoint": {
          "type": "string",
          "maxLength": 500
        },
        "parameters": {
          "type": "object",
          "additionalProperties": true
        }
      }
    },
    "acquisition": {
      "type": "object",
      "additionalProperties": false,
      "properties": {
        "samples": {
          "type": "integer",
          "minimum": 1
        },
        "interval_ms": {
          "type": "integer",
          "minimum": 0
        },
        "settling_time_ms": {
          "type": "integer",
          "minimum": 0
        },
        "aggregation": {
          "enum": [
            "single",
            "mean",
            "median",
            "minimum",
            "maximum",
            "custom"
          ]
        },
        "parameters": {
          "type": "object",
          "additionalProperties": true
        }
      }
    },
    "firmware": {
      "type": "object",
      "additionalProperties": false,
      "required": ["provider"],
      "properties": {
        "provider": { "$ref": "#/$defs/identifier" },
        "version": { "$ref": "#/$defs/versionPolicy" },
        "profile": { "$ref": "#/$defs/identifier" },
        "build": {
          "type": "object",
          "additionalProperties": false,
          "properties": {
            "strategy": {
              "enum": [
                "auto",
                "prebuilt",
                "remote",
                "developer"
              ],
              "default": "auto"
            }
          }
        },
        "parameters": {
          "type": "object",
          "additionalProperties": true
        }
      }
    },
    "versionPolicy": {
      "type": "object",
      "additionalProperties": false,
      "required": ["policy"],
      "properties": {
        "policy": {
          "enum": [
            "exact",
            "catalogue",
            "latest-tested",
            "compatible"
          ]
        },
        "value": {
          "type": "string",
          "maxLength": 100
        }
      }
    },
    "transports": {
      "type": "object",
      "additionalProperties": false,
      "required": ["operation"],
      "properties": {
        "provisioning": {
          "type": "array",
          "minItems": 1,
          "items": { "$ref": "#/$defs/transport" }
        },
        "operation": {
          "type": "array",
          "minItems": 1,
          "items": { "$ref": "#/$defs/transport" }
        }
      }
    },
    "transport": {
      "type": "object",
      "additionalProperties": false,
      "required": ["medium", "protocol"],
      "properties": {
        "medium": {
          "enum": [
            "usb",
            "uart",
            "ble",
            "wifi",
            "ethernet",
            "lora",
            "esp-now",
            "rs485",
            "can",
            "custom"
          ]
        },
        "protocol": {
          "type": "string",
          "minLength": 1,
          "maxLength": 200
        },
        "adapter": { "$ref": "#/$defs/identifier" },
        "optional": {
          "type": "boolean",
          "default": false
        },
        "parameters": {
          "type": "object",
          "additionalProperties": true
        }
      }
    },
    "calibration": {
      "type": "object",
      "additionalProperties": false,
      "properties": {
        "requirements": {
          "type": "array",
          "items": { "$ref": "#/$defs/calibrationRequirement" }
        }
      }
    },
    "calibrationRequirement": {
      "type": "object",
      "additionalProperties": false,
      "required": ["capability", "required"],
      "properties": {
        "capability": { "$ref": "#/$defs/identifier" },
        "required": { "type": "boolean" },
        "policy": {
          "type": "string",
          "maxLength": 200
        },
        "maximum_age_days": {
          "type": "integer",
          "minimum": 1
        }
      }
    },
    "security": {
      "type": "object",
      "additionalProperties": false,
      "properties": {
        "package_integrity": { "$ref": "#/$defs/requirement" },
        "package_authenticity": { "$ref": "#/$defs/requirement" },
        "device_authentication": { "$ref": "#/$defs/requirement" },
        "device_attestation": { "$ref": "#/$defs/requirement" },
        "secure_boot": { "$ref": "#/$defs/requirement" },
        "flash_encryption": { "$ref": "#/$defs/requirement" },
        "encrypted_transport": { "$ref": "#/$defs/requirement" }
      }
    },
    "requirement": {
      "enum": [
        "required",
        "preferred",
        "optional",
        "disabled"
      ]
    },
    "provisioning": {
      "type": "object",
      "additionalProperties": false,
      "properties": {
        "secrets": {
          "type": "array",
          "items": { "$ref": "#/$defs/secretRequirement" }
        },
        "parameters": {
          "type": "object",
          "additionalProperties": true
        }
      }
    },
    "secretRequirement": {
      "type": "object",
      "additionalProperties": false,
      "required": ["id", "purpose"],
      "properties": {
        "id": { "$ref": "#/$defs/identifier" },
        "purpose": {
          "type": "string",
          "minLength": 1,
          "maxLength": 500
        },
        "source": {
          "enum": [
            "user",
            "android-keystore",
            "deployment-store",
            "generated-on-device",
            "generated-by-methodmesh",
            "external-secret-provider"
          ]
        },
        "required": {
          "type": "boolean",
          "default": true
        }
      }
    },
    "provenance": {
      "type": "object",
      "additionalProperties": false,
      "properties": {
        "retain_definition": {
          "type": "boolean",
          "default": true
        },
        "retain_lock": {
          "type": "boolean",
          "default": true
        },
        "retain_generated_configuration": {
          "type": "boolean",
          "default": true
        },
        "retain_build_manifest": {
          "type": "boolean",
          "default": true
        },
        "retain_firmware_package": {
          "type": "boolean",
          "default": false
        }
      }
    }
  }
}
```

The schema defines structure. Reference integrity, hardware/electrical compatibility, capability semantics, provider support, deployment policy and security policy remain semantic-validation responsibilities.

## 18.19 Architectural invariants

The following invariants guide implementation and review:

1. **Capability semantics belong to MethodMesh.** Firmware does not redefine MethodMesh method contracts.
2. **Device design is not device state.** `.mmdevice` describes a design; Device Registry records describe physical instances.
3. **Resolution is explicit.** Flexible source policies resolve into an immutable lock before reproducible builds.
4. **Managed firmware is optional and is not assumed to be one binary.** External instruments may have no MethodMesh firmware package; where MethodMesh does manage firmware, the package describes actual target artefacts and flash operations.
5. **Connectivity is not interoperability.** Medium, protocol and adapter are separate.
6. **Installation and operation are separate transports.** USB flashing does not imply USB runtime communication.
7. **Hashing is not authentication.** Integrity, authenticity, device authentication and attestation remain distinct.
8. **ESPHome is an implementation backend.** It is not the MethodMesh device schema or capability model.
9. **Third-party firmware remains third-party firmware.** MethodMesh records provenance rather than obscuring upstream ownership/licensing.
10. **Unexpected state is evidence.** Configuration drift must be surfaced rather than normalised away.
11. **Physical devices use the canonical execution/result path.** Device evidence extends the FULL envelope rather than creating another audit format.
12. **The core remains hardware-family neutral.** ESP32 is the first implementation family, not a permanent assumption in generic interfaces.

13. **Field transport is a route, not a device model.** MFT-connected physical instruments bind through Device Adapters and stable Device IDs; relays/gateways remain transport infrastructure unless they independently provide a canonical MethodMesh capability.

The intended long-term abstraction is:

```text
Research workflow
        ↓
MethodMesh capability
        ↓
Device binding
        ↓
Physical instrument
        ↓
Structured result
        ↓
Device identity
        ↓
Firmware/configuration/calibration evidence
        ↓
Sentinel provenance
```

MethodMesh Devices is therefore not a collection of ESP projects. It is a reproducible interoperability and provenance layer between MethodMesh workflows and physical instrumentation.

# 19. Attestation and audit commitments

The current attestation direction is:

ODK constructs canonical commitment string ODK hashes it ODK sends
event_payload_hash + commitment_recipe to MethodMesh MethodMesh
signs/timestamps those commitments Verifier reconstructs later

MethodMesh should not require ODK to send every raw field value into
attestation.create .

## attestation.create

Inputs:

event_payload_hash ; commitment_recipe ; verification method/evidence;
timestamp policy; optional study/operator/subject/event metadata.

Rules:

ODK owns payload construction. MethodMesh validates event_payload_hash
as SHA-256 hex. MethodMesh validates commitment recipe JSON. MethodMesh
calculates commitment_recipe_sha256 . The signed canonical attestation
binds event_payload_hash and commitment_recipe_sha256 . Large objects do
not pass through attestation. Media artefacts are represented by byte
hashes, such as redacted_image_sha256 .

## NFC credential evidence, issuer identity and central reconciliation

MethodMesh NFC credential assurance is **evidence-first**. Three questions are deliberately separate:

```text
cryptographically valid
        ≠
study issued / recognised
        ≠
acceptable at the event time
```

A successful field verification establishes only the first of these unless the workflow has independent evidence for more. Ordinary study verification MUST verify the portable credential structure, decrypt/verify it with the entered PIN, validate the embedded issuer signature, derive the issuer identity from the actual embedded public key, and return the resulting evidence. It MUST NOT treat a caller-supplied issuer label or fingerprint as authoritative.

The canonical issuer identity is:

```text
issuer_public_key_fingerprint_sha256 = SHA-256(PublicKey.encoded)
issuer_key_id = first 16 hexadecimal characters of that fingerprint
```

The full 64-character fingerprint is the durable issuer identity for registry matching and later validation. `issuer_key_id` is retained for compact display and backwards compatibility and MUST NOT replace the full fingerprint where identity matters. The public key itself may also be returned/exported so a later verifier can independently reproduce the fingerprint.

Canonical successful NFC credential verification evidence includes, as applicable:

- `credential_id`;
- `credential_subject_id`;
- `credential_envelope_hash`;
- `issuer_key_id`;
- `issuer_public_key_fingerprint_sha256`;
- `issuer_public_key_base64`;
- `issuer_signature_valid`;
- `pin_verified`;
- `tag_uid_hex`;
- `verification_evidence_format`;
- `verification_evidence_hash`;
- the execution ID and canonical FULL JSON/provenance envelope.

The current credential-verification evidence format is versioned as `methodmesh_nfc_credential_verification_v1`. Its evidence hash binds the observed tag UID, credential identity, credential-envelope hash, full issuer fingerprint and successful issuer-signature/PIN verification. Verification output MUST fail rather than silently emit a blank or malformed canonical issuer fingerprint.

The tag UID is useful audit evidence and is bound into the verification evidence where present, but the current portable credential signature does not itself sign the physical tag UID into the credential. Documentation and UI MUST therefore not claim that the present format provides cryptographic clone resistance merely because a UID was recorded.

### Local trust versus study authorisation

A caller MAY explicitly request an optional local/legacy issuer allow-list check for a specialised workflow. Such a check is a local policy evaluation only. Ordinary study XLSForms and the standard evidence-first verification path MUST NOT distribute or depend on a field-device issuer allow-list as the study trust anchor. In that ordinary mode `issuer_trust_status` may legitimately be `not_checked` even though the credential signature and PIN are valid.

Study authorisation is established later by reconciliation against controlled study records, normally including at least:

- a **provisioning-device registry** keyed by the full issuer fingerprint, with device/site/status/commissioning and retirement or revocation state as governed by the study;
- an **issued-credential registry** keyed by credential ID, with the expected issuer fingerprint and credential lifecycle/status metadata.

A downstream verifier can therefore distinguish, for example, a cryptographically valid credential produced by an unregistered MethodMesh installation from a credential actually issued by a registered study provisioning device. Typical derived states may include `recognised`, `unknown_issuer`, `unknown_credential`, `issuer_mismatch`, `revoked` and `invalid_evidence`; the exact governance vocabulary belongs to the consuming study/verifier rather than the portable credential itself.

MethodMesh does not require a runtime connection to that later reconciliation system in order to capture valid field evidence. The submission carries enough immutable issuer/credential evidence for the central system to make the study-authorisation decision afterwards.

### Provisioning-device issuer certificate/bundle

Workbench exposes `nfc_issuer_identity` as a technical provisioning/validation tool. It exports this installation's public issuer identity using the versioned `methodmesh_nfc_issuer_certificate_v1` bundle. The bundle contains the full public-key fingerprint, short key ID, Base64 public key, signature algorithm and schema/format identity, with a copyable JSON representation.

This bundle is a MethodMesh public-key identity certificate/bundle, not an X.509 CA certificate. It contains no private key and does not by itself prove that the installation is study-authorised. Study authorisation arises when the full fingerprint/certificate is admitted to the study's controlled provisioning-device registry under the relevant governance process.

Provisioning and credential verification MUST derive issuer identity through the same canonical public-key resolver so that provisioning output, Workbench export and later credential verification cannot drift onto different fingerprint conventions.

### NFC evidence in attestation

When `attestation.create` uses a prior NFC credential-verification execution as operator/verification evidence, attestation MUST independently retrieve and validate that referenced execution rather than trusting caller-supplied copies of its fields. It MUST require successful credential, PIN and issuer-signature verification and reconstruct the source `verification_evidence_hash` from the recorded NFC execution fields.

The attestation evidence binding includes the source execution identity plus credential ID/subject, credential-envelope hash, full issuer fingerprint, tag UID and source verification-evidence format/hash. The current attestation-side NFC evidence format is `methodmesh_nfc_credential_execution_sha256_v2`.

A local `issuer_trust_status` MAY be retained as evidence about what the field device checked, but it MUST NOT promote the attestation assertion basis into a claim that the credential is study-authorised. The attestation assertion basis for this path remains `nfc_credential_pin_signature_verified`; later central reconciliation determines whether that cryptographically verified issuer and credential were recognised and acceptable for the study at the relevant event time.

## Commitment recipe

Recipe schema:

methodmesh.commitment_recipe.v1

Canonicalization:

ordered-kv-v1

Hash:

SHA-256

Supported commitment types:

value ; artifact-bytes-sha256 ; text-utf8-sha256 ; json-utf8-sha256 .

The recipe is declarative. Do not execute expressions, XPath,
JavaScript, ODK calculations or arbitrary code inside it.

## Trusted timestamp

RFC 3161 trusted timestamping may be:

disabled; preferred; required.

If required and unavailable, the attestation should fail clearly rather
than silently creating an incomplete trusted timestamp claim.

Trusted Timestamp and Clock Assurance are distinct. Trusted Timestamp creates and validates portable RFC 3161 evidence about when exact bytes existed. Clock Assurance may consume suitable externally validated time evidence to maintain a reusable current-time estimate. Neither substitutes for the other.

An RFC 3161 result MUST NOT become a shared clock anchor merely because its CMS signature is internally consistent. For a configured trusted authority, the validating path must bind the token signer to the configured/pinned signer material, validate the configured certificate chain and certificate validity at the token generation time, require the critical RFC 3161 `id-kp-timeStamping` EKU, and retain a SHA-256 commitment to the timestamp evidence. A custom/unconfigured TSA may still produce portable proof according to its capability contract, but it MUST NOT silently become a trusted Clock Assurance source.

The current Trusted Timestamp module may refresh Clock Assurance only when its configured trust evaluation returns `trusted_registry_match`. The acquisition is bracketed by monotonic snapshots so network/certificate-fetch latency expands uncertainty instead of being mistaken for exact local time.

### Shared timestamping service for capability outputs

MethodMesh provides one shared core timestamping service for capabilities that
need portable RFC 3161 evidence for an output. A capability supplies the exact
SHA-256 digest, byte count and a human-readable subject name for the bytes it
has produced. It does not upload the source bytes merely to obtain a timestamp.
The service performs the timestamp request, validates the response through the
configured authority trust path, creates the portable proof bundle, and may
publish the validated evidence to Clock Assurance.

The conceptual API is:

```kotlin
TrustedTimestampService.timestamp(
    TrustedTimestampService.Request(
        source = TimestampSubject(
            displayName = outputName,
            sizeBytes = outputSize,
            sha256 = outputSha256
        ),
        sha256 = outputDigest,
        authorityUrl = configuredAuthority,
        publishClockAnchor = true
    )
)
```

The returned value contains the validated RFC 3161 evidence, a proof bundle,
and the independent Clock Assurance publication outcome. `publishClockAnchor`
only controls the shared time-evidence update; it does not change whether the
portable timestamp proof is valid. A timestamp proves that the exact digest
was presented to and accepted by the configured timestamp authority. It does
not attest who produced the bytes, whether a domain-specific claim is true,
or whether a workflow should accept the result.

Capabilities MUST timestamp the final committed bytes and preserve the exact
digest alongside their result. They MUST NOT independently implement TSA
requesting, certificate trust checks, or local-clock promotion. Attestation,
NFC credential verification, and other domain policies remain separate layers
that may reference timestamp evidence without being conflated with it.

External callers MAY request this shared operation with `timestamp=true` in the
ODK/Android invocation. `timestamp=false` (or omission) is the default and
means `timestamping.status = "not_requested"`. A capability or workflow may
also expose `timestamp=required` when failure to obtain a trusted timestamp
must fail the operation rather than return an un-timestamped result. Native
screens should expose the same choice as an explicit timestamp toggle or
policy control; the default remains off unless the capability contract says
otherwise.

When timestamping succeeds, the proof bundle is a real returned file
attachment, delivered through the normal Android content-URI/ClipData grant
transport. The `content://` value is only the transport handle; it must not be
stored in an ODK text question or presented as the proof itself. The FULL JSON
sidecar records the timestamping policy, status, subject digest, authority,
timestamp time, token digest, proof filename and any failure reason. A failed
or offline `preferred` request returns an explicit unavailable/failed status
and preserves the original result; a `required` request may fail the result.

Attestation timestamp evidence is not automatically a Clock Assurance anchor. Any attestation or future source that wishes to publish a clock anchor must pass the same shared externally-validated-anchor contract rather than relying on a weaker module-local timestamp check.

# 20. Documentation rules

The single-resource rule in §2A is normative. Do not create new standalone project-wide manuals when the content belongs here.

Module-specific documentation stays with the owning module and should be concise, current and implementation-facing.

Every admitted capability should have module-local docs. All of those
documents live inside the returned module's `docs/` directory; there is
no parallel top-level documentation handoff.

For a module exposing several capabilities, documentation is
capability-addressable: each method must be identifiable in the docs and each
independently callable capability must have a focused ODK showcase that
exercises its canonical contract.

Minimum for an independently callable ODK-representable capability:

- `docs/README_<Capability>.md`
- one or more `docs/example_odk_showcase_<purpose>.xlsx` files as needed to
  demonstrate distinct single-call invocation modes.

Canonical examples do not combine several MethodMesh calls. Existing
`docs/example_odk_<purpose>.xlsx` files are migration artefacts and remain in
the active library only when they already satisfy the same single-invocation
rule.

Recommended:

- `docs/VALIDATION.md`
- `docs/ROADMAP_NOTE.md`
- `docs/THIRD_PARTY_NOTICES.md`
- `docs/ATTRIBUTION.md`

Capability README should cover:

purpose; method ID;

lane/status; native UX; preset behaviour; ODK/XLSForm behaviour;
inputs/settings; runtime inputs; outputs; core result fields; audit
fields; full JSON field; media/attachment rules; permissions;
offline/online behaviour; dependencies; examples; validation notes;
attribution/licensing.

Capability documentation must explicitly state that the dashboard is one
projection of the capability contract and must identify how each
individual capability is exposed for direct native use, presets,
protocols and ODK/XLSForm.

README output tables should distinguish “normally shown” from
“contractually available” where helpful, but all declared outputs must
remain part of the canonical contract.

## Example XLSForms

Canonical capability examples MUST:

- invoke exactly one resolved canonical MethodMesh capability contract exactly
  once;
- use a grouped intent call and the canonical MethodMesh execute action;
- use only declared/relevant input parameters for that call;
- request `input_payload_mode=FULL` where the resolved contract supports it;
- capture `methodmesh_status` and `methodmesh_full_json`;
- capture capability-specific scalar, media, status, time and JSON return fields
  only where those fields are actually declared/resolved for that capability;
- use canonical unprefixed return field names;
- NOT set `methodmesh_return_namespace`;
- avoid unrelated JSON leaves from other capabilities in the same module;
- use globally unique survey node names where needed for unchanged
  ODK Central/Kobo portability;
- use attachment-compatible ODK question types for returned media;
- use human-readable titles, labels and hints while retaining the canonical
  method ID for traceability; and
- demonstrate realistic usage rather than a synthetic debug-only call.

A canonical example is an executable demonstration of the existing capability
contract, not a second schema and not a workflow-composition tutorial. If a
desirable field is absent from the runtime contract, record the gap; do not
manufacture the field in the workbook.

If a capability has materially different direct, file, interactive or other
invocation modes that cannot be demonstrated cleanly in one call, provide
separate example workbooks. Do not place several MethodMesh calls into one
canonical example merely to reduce file count.

`methodmesh_return_namespace` remains supported for advanced user-authored
composite forms. Canonical examples intentionally do not teach or depend on it.

Existing broader/multi-call examples are migration artefacts. During maintenance
they should be split into single-invocation examples or moved to archive/reference
material; they are not normal active MethodMesh example-library content.


# 20A. Module Review and Refresh Standard

This section absorbs and supersedes the separate **MethodMesh v1.05 Module Review and Refresh Manual**.

The same rules used to author a new module are used to review an existing module. Review is a migration/quality task, not a greenfield redesign.

## Module Reviewer role

**Module Reviewer** is the standard MethodMesh role for working through modules
one by one and reconciling them with the current Master Book.

The reviewer begins by obtaining the module ZIP and asking the owner to declare
the intended contract for each independently callable capability in five
categories:

1. **ODK inputs** - values ODK may supply directly and any MethodMesh-side
   interactive acquisition modes ODK may invoke;
2. **ODK outputs** - beef returned to the form, conditional source returns,
   attachment semantics and metadata JSON;
3. **runtime inputs** - native/preset/protocol/direct inputs;
4. **runtime outputs** - the complete canonical output contract, including
   which outputs are primary beef and which metadata/JSON is secondary;
5. **tags** - exactly one maturity tag and exactly one connectivity tag.

The reviewer then works through the module rather than treating those answers
as documentation-only notes. The review updates/reconciles:

- canonical method/input/output descriptors;
- capability implementation and runtime behaviour;
- polished native capability/dashboard UI;
- preset/protocol/direct invocation parity;
- ODK intent transport and external-roundtrip behaviour;
- module-owned XLSForms, including focused showcases;
- the ODK Integration Card;
- module-local documentation and tests where appropriate.

Established method IDs, deployed ODK `form_id` values and stable input/output
semantics are preserved unless genuinely broken. A review MUST NOT invent
XLSForm-only fields to create superficial uniformity.

Module Reviewer applies these additional output rules:

- ODK always receives the standard metadata JSON (`methodmesh_full_json`) on a
  handled roundtrip;
- native/runtime presentation is beef-first, with JSON secondary/optional;
- ODK receives real attachments rather than obscure Android URIs/paths;
- if ODK supplied a source file/text, do not return a gratuitous duplicate;
- if MethodMesh acquired the source on ODK's behalf, return that acquired
  source to ODK (file as attachment, text as text);
- native results remain on a polished capability/toolkit dashboard rather than
  a random generic result screen;
- every displayed scalar/text runtime result is tap-to-copy;
- file/media runtime results expose meaningful Save/Share/Export actions.

The principal handoff from Module Reviewer is one clean ZIP that opens directly
to the finished module root. It does not contain a whole-app tree or unrelated
shared work.

## Review input

Normally review receives the existing module folder, this Master Book, and optional build errors/screenshots/known issues/reference artefacts.

Begin by understanding the module. Do not immediately rewrite it.

## Preserve established contracts

Preserve stable module IDs, method IDs, input keys, output keys, semantics and external contracts unless they are genuinely broken, unsafe or internally inconsistent.

Aesthetic preference is not sufficient reason to break a contract.

If a breaking change is unavoidable, document the reason and migration impact explicitly.

## Capability inventory

Before editing, inventory module ID/display name, all canonical methods, settings, runtime inputs, outputs, native screens, dashboard exposure, preset/protocol/ODK behaviour, schedules/widgets where applicable, state requirements, permissions/dependencies and module-owned XLSForms/docs.

Do not accidentally lose a less-visible capability while polishing the main dashboard.

## Canonical surface parity review

For every capability verify the same canonical contract remains reachable through all applicable surfaces: direct native use, module dashboard, presets, protocols, ODK/XLSForm, schedules, widgets and supported external invocation.

A rich dashboard is an aggregation surface, not an implementation boundary.

If an operation or output exists in MethodMesh, it remains independently addressable through the capability contract where technically representable.

## Native UX review

Production native UI should look and behave like the task. A compass should look like a compass; a navigator like a navigation instrument; a scanner like a scanner; a counter like a counter.

Generic `MethodSetting` forms are infrastructure/fallbacks, not the default production aesthetic.

Put the tool/interacting surface first and configuration beneath or around it as appropriate.

Remove framework clutter such as raw method IDs, machine field names, `Step 1 of 1`, redundant transport wording and generic result-page detours from normal production UI.

## Working result and Commit review

Verify the lifecycle:

```text
configure/interact
    -> live current result
    -> Commit
    -> post-commit actions / origin-aware closeout
```

Working state and committed state are distinct. Rotation/recomposition preserves meaningful working state. Commit freezes the canonical return payload. Editing after Commit does not silently mutate the committed payload.

## Tap-to-copy review

Every displayed calculated/returned scalar or text result exposes its useful clipboard projection. Copy the value, not the decorative label.

## Preset review

Verify that intentional fixed settings persist; fixed settings do not reappear as runtime questions; runtime inputs remain runtime; and one-off run text is not accidentally saved.

Verify all first-class preset policies independently:

- run behaviour is Auto / Show UI / Background and is stored as preset metadata rather than hidden in settings JSON;
- Auto remains the compatibility-safe default for presets created before launch-mode metadata existed;
- Background is explicit and succeeds only for capabilities that can actually complete without operator interaction;
- interactive preset launch uses the same canonical capability UI;
- completion action is Return / Share / Save and returns to the correct launch origin;
- returned-data scope is Result / + Audit / + Full JSON and does not get conflated with presentation mode;
- optional persistent logging is opt-in and does not become implicit capability storage.

Preset authoring should be coherent, progressively disclosed and capability-aware. Raw JSON is an advanced inspection view, not the primary setup interface.

## Protocol review

Protocols invoke canonical methods/presets rather than private copies; current step/prior outcome/next action are explicit; retry/cancel/continue rails exist where needed; step results remain available; final combined results do not destroy individual canonical outputs; launch-origin context survives.

## ODK/XLSForm review

ODK parity is mandatory.

For every declared input/output verify intent key/name, type/semantics,
direct versus interactive acquisition, canonical return key, XLSForm
group/field placement, binary attachment handling where relevant,
`methodmesh_full_json` on the ODK roundtrip, and correct caller return after
Commit/Cancel. Verify that each shipped canonical example contains exactly one
MethodMesh call, uses canonical unprefixed return fields and does not set
`methodmesh_return_namespace`. Verify that the module's ODK Integration Card is
sufficient to implement the call and agrees with the descriptor, runtime and
shipped XLSForms.

The supplied XLSForms are part of the module contract. A module is not complete merely because native execution works.

Run batch XLSForm validation and address genuine errors. Validate each
single-invocation canonical example independently. Existing broader/legacy
forms are migration candidates rather than a parallel canonical class; if they
contain multiple MethodMesh calls, split or archive them. Naming/convention
warnings may be migrated deliberately, but deployed identities are never
changed silently. Do not resolve contract ambiguity by inventing return fields
or provider-specific namespaces in the XLSForm; record shared/runtime gaps and
fix them at the appropriate contract layer.

## Widget/schedule review

Where applicable, widgets/schedules invoke the same canonical capability/preset/protocol contract and preserve launch-origin closeout.

Verify schedule timing semantics rather than only checking that an alarm eventually fires: elapsed intervals are anchored to the actual start trigger; Daily/Weekly/Monthly preserve local wall-clock intent; immediate-first-run behaviour is explicit; and finite/forever end policies behave as authored.

Scheduled preset execution follows the preset's launch mode by default and may explicitly override to Show UI or Background. Universal forced-headless execution is a defect.

Where exact timing is promised, verify Android exact-alarm access/permission handling and re-arming. Verify lock-screen/shade notifications subject to platform settings.

Widget completion normally returns to Android desktop. A notification-launched interactive scheduled task is transient and, after completion/cancel, reveals the app/desktop that was underneath rather than routing gratuitously to MethodMesh Home. Background scheduled work records completion and arms the next occurrence without showing unnecessary UI.

## Media/maps review

Media, documents, charts and maps expose appropriate share/save/full-screen actions. Maps support pan/zoom and preserve state. Binary returns use correct Android URIs/grants.

## Persistent-state review

Long-running or multi-entity tools may need temporary persistent state. Persistence solves a real operational need and does not become an accidental duplicate data store.

## Module-local ownership review

Capability-specific UI, settings, algorithms, examples, dependencies, docs and XLSForms belong in the module.

Shared infrastructure may know generic contracts and surface descriptors but must not gain special-case knowledge of a capability.

## Shared-framework changes

A module migration should normally be deliverable as one self-contained module folder.

If a genuine shared-framework change is required, keep the module self-contained as far as possible, document the shared dependency separately, do not return a whole repository tree merely to deliver one module, and do not solve a module problem by hard-coding the module into shared UI.

## Handoff structure

Canonical handoff is exactly one module root:

```text
<module_name>/
    ...
    docs/
        README_*.md
        example_odk*.xlsx
        validation/review notes where genuinely useful
```

The ZIP opens directly to that module root.

Do not include `app/`/repository wrappers, `build/`, `.gradle/`, IDE metadata, APKs, unrelated modules or generated/intermediate files.

## Review severity

- **Blocking** — build/runtime failure, data loss, contract break, unsafe behaviour or impossible required roundtrip.
- **Major** — missing surface parity, broken lifecycle/state, materially misleading UI or invalid supplied XLSForm.
- **Minor** — polish, naming/convention or non-blocking documentation/UX cleanup.

Do not over-redesign a stable module merely to make it look different.

## Review passes

Use three passes rather than polishing before contract failures are understood.

**Pass A - contract correctness:** find dashboard-only capabilities, missing preset/protocol/ODK exposure, duplicated implementations, broken IDs and inconsistent outputs. Fix these first.

**Pass B - interaction quality:** find generic settings -> result detours, deterministic results hidden behind unnecessary Calculate actions, machine labels, unclear Commit semantics, missing tap-to-copy and poor task-specific visual hierarchy.

**Pass C - field robustness:** find rotation/session loss, accidental storage, unclear offline failure, media URI/grant problems, navigation traps, widget/ODK closeout failures, inaccessible controls and excessive verbosity.

## Documentation update during review

The module README SHOULD describe actual current behaviour, including purpose, method IDs/capability list, lane/status, dashboard/direct/preset/protocol/ODK behaviour, widgets/schedules where relevant, settings/runtime inputs, outputs (primary/secondary/audit/full JSON/media), offline/online behaviour, permissions, persistence, dependencies, attribution/licensing and validation status.

Do not document aspirational behaviour as implemented.

## Example XLSForms during review

Where ODK use is plausible, include working module-owned XLSForm examples.

Every active canonical example is single-invocation: exactly one MethodMesh
capability call per workbook. Use `example_odk_showcase_<purpose>.xlsx`, with
`<purpose>` normally reflecting the canonical method ID in filename-safe lower
snake case. If one capability needs separate demonstrations for materially
different invocation modes, use separate workbooks rather than several
MethodMesh calls in one form.

A showcase XLSForm is a demonstration of the existing MethodMesh contract, not
a second schema and not a place to invent missing runtime behaviour. It uses the
canonical method ID, declared inputs, canonical unprefixed return fields and
only return fields that the runtime actually declares/resolves for that call.
Canonical showcases do not set `methodmesh_return_namespace`.

Showcases capture `methodmesh_status` and `methodmesh_full_json`. The latter is
the shared complete structured/audit projection. Capability-specific status,
success, time, JSON, scalar and media fields are included only where they are
actually exposed by the capability/shared transport contract. Unrelated module
JSON leaves are not added merely because they exist elsewhere in the module.

Do not invent a success field, timestamp field, capability-owned JSON field or
other return merely to make XLSForms look uniform. Where a desirable universal
return envelope is absent or heterogeneous across capabilities, record that as
a shared contract gap and resolve it centrally in MethodMesh rather than
independently inside XLSForms.

Canonical examples should upload unchanged to ODK Central and Kobo where the
underlying question/attachment features are supported. Global duplicate node
names that Kobo rejects are therefore a canonical-example authoring defect even
when ODK can disambiguate those names by group path.

Existing broader or multi-call forms are migration artefacts. Split them into
single-invocation examples or move them to archive/reference material; do not
preserve them in the active example library merely because they previously
carried dashboard/workflow coverage.

## Do not over-redesign

A refresh does not change the module's purpose by default. Do not invent unrelated capabilities, remove niche capabilities because they seem obscure, simplify away outputs, replace local/offline functionality with cloud services, introduce central special-casing, rename stable contracts gratuitously or redesign the whole app unless explicitly requested. New scope belongs in module roadmap notes or a separate project decision.

## Definition of Done

A reviewed module is done when it builds in target context where build access exists; stable contracts are preserved or migrations documented; every capability remains discoverable; dashboard/direct/preset/protocol/ODK parity is verified; schedule/widget parity is verified where applicable; explicit maturity/connectivity tags are present; native UI is capability-appropriate and does not detour through a generic result screen; live-result -> Commit is correct where relevant; launch-origin closeout works; meaningful working state survives ordinary lifecycle changes; displayed scalar/text outputs are tap-to-copy; full canonical outputs remain available; ODK always captures metadata JSON on a handled roundtrip; ODK file outputs are real attachments rather than obscure URIs/paths; the ODK Integration Card matches implementation/XLSForms; module-owned XLSForms are discovered and validate or intentional warnings are documented; module docs reflect actual behaviour; shared shell special-casing has not been introduced unnecessarily; handoff is one clean module folder.

## Required final self-review

Before handoff check:

1. Did I remove or rename any established method/input/output contract?
2. Can each individual capability still run without going through the dashboard?
3. Can each capability be used in presets and protocols?
4. Can ODK call it and receive every declared output?
5. Do supplied XLSForms validate?
6. Is native UI task-specific rather than a generic settings/result detour?
7. Does Commit freeze the actual canonical payload?
8. Does Done/Cancel return to the correct launch origin?
9. Does rotation/state restoration behave sensibly?
10. Can displayed useful scalar/text values be copied directly?
11. Does native execution stay on a polished capability/toolkit dashboard rather than a generic result screen?
12. Does every ODK call capture `methodmesh_full_json` and every file return become a real ODK attachment?
13. Does the ODK Integration Card show exact inputs, intent call, modifiers, canonical return keys, group/namespace guidance and return semantics?
14. Are exactly one maturity tag and one connectivity tag declared?
15. Did I add capability-specific knowledge to shared code?
16. Is the handoff exactly one clean module folder?

## Required module-review response format

For a module migration/review task, the principal deliverable is the updated module folder. Keep the final explanation concise. A short note may identify compatibility decisions, a genuine shared-framework dependency or anything that could not be tested, but do not substitute a long report or whole-app tree for the folder.

For a large migration programme, maintain a scorecard with at least: module, capability count, contract parity, UI migration, ODK/XLSForm verification, persistence/state verification, tests/build status and any shared-framework dependency.

# 21. Testing rules

Run tests proportional to risk.

For focused changes:

add focused tests at the contract boundary; run those tests; run
:app:assembleDebug .

Examples of contract-boundary tests:

every registered capability is exposed to preset discovery; every
registered capability is exposed to protocol discovery; every registered
capability is representable to ODK transport; every declared output can
be projected by ODK; output names/types/semantics are unchanged across
projections; dashboard aggregation does not suppress underlying
capability discovery; namespace projection preserves keys; binary
artefact returns include ClipData/read grant; hash is computed over
final bytes; recipe validation rejects malformed input; preset fixed
settings hide at runtime; live result remains on the capability screen; Commit freezes the canonical payload; post-commit actions are revealed without a mandatory generic results page; displayed result values expose a clipboard projection; origin-aware closeout routes app/widget/ODK/protocol/schedule launches correctly; orientation preserves working and committed state.

For capability promotion:

Contract-parity tests should be generic wherever possible: enumerate
registered methods and declared outputs, then assert that dashboard
discovery, preset discovery, protocol discovery and ODK projection are
derived from the same canonical metadata rather than separate
hand-maintained lists.

build debug APK; exercise the dashboard presence; exercise direct native run; verify the production screen is capability-relevant rather than a raw generic form where richer UI is warranted; verify current results update in-place; verify tapping displayed results copies the intended value; verify Commit freezes the payload and reveals post-commit actions without forcing a generic result page; verify Home/Done routing for app and widget origins; verify ODK interactive and non-interactive routes return cleanly to ODK; verify every individual capability appears in preset creation;
verify every individual capability appears in protocol creation;
exercise native preset run; verify ODK can invoke each method and
project every declared output; exercise each single-invocation capability
showcase where possible; verify canonical examples contain no return namespace
and are provider-portable to both ODK Central and Kobo where supported; treat
legacy multi-call forms as migration work rather than required workflow
coverage; check canonical field names/types/semantics match across
surfaces; check share/copy/save behaviour; check no golden-rule or
contract-parity violation.


For Clock Assurance changes, test at minimum: no-anchor wall-clock-only state; trusted-anchor monotonic advancement; acquisition-window uncertainty; oscillator-drift growth; wall-clock rollback and forward divergence without destroying a valid monotonic trusted timeline; reboot/boot-ID discontinuity even when the new elapsed-realtime value is numerically larger; validity-boundary overlap; rejection of same-boot trusted-time regression; unauthenticated/corrupt persisted anchor handling; safe replacement by fresh externally validated evidence; and refusal to publish anchors from unconfigured or incompletely validated time authorities.

## Cross-surface parity tests

Where feasible, tests verify that the same canonical method ID/input/output semantics are observed through direct execution, presets, protocols and ODK adapters.

## XLSForm validation tests

The repository-level form validator is runnable in batch and makes invalid
module-owned examples visible before deployment. Validation attributes each
finding to the exact module/workbook and distinguishes generic XLSForm syntax
from MethodMesh canonical-example/provider-portability conformance.

At minimum, repository checks cover workbook/sheet structure, duplicate/missing
field names, group/repeat balance, `${field}` references, choice integrity,
`form_id` uniqueness/settings metadata, MethodMesh naming/version conventions,
known JavaRosa hazards such as unsupported XPath 2.0 `replace()` usage, exactly
one MethodMesh capability invocation per canonical example, absence of
`methodmesh_return_namespace` from canonical examples, and provider-portability
findings such as global duplicate survey node names that Kobo rejects.

A clean MethodMesh linter result is not equivalent to an ODK Validate result.
Use `pyxform`/ODK Validate as a second layer where available. A failing
Central/Kobo upload is not an acceptable primary validation workflow; server
diagnostics are a useful later line and remain visible/copyable.

# 22. Build, release and git hygiene

Common build:

./gradlew :app:assembleDebug

Common test/build:

./gradlew :app:testDebugUnitTest ./gradlew :app:assembleDebug

Release process normally includes:

update docs/release notes; run relevant tests; build debug; commit;
push; tag; GitHub release.

## Dirty worktree rule

The MethodMesh worktree is often busy.

Before committing:

inspect status; stage only the coherent intended set; do not
accidentally stage prototypes, .idea , firmware backups or unrelated
docs; preserve user/other-chat changes unless explicitly asked to clean
them up.

## Destructive cleanup

Do not delete, reset or archive broad sets of files without explicit
confirmation.

Archiving old docs should be done as a deliberate pass after this Master
Book is reviewed.

# 23. Third-party and attribution rules

Capabilities using third-party libraries, data or services must
document:

provider; licence/terms; attribution requirements; offline/online
dependency; data sent off-device; credentials/API keys; privacy
implications.

Important known areas:

Google ML Kit translation/vision/document scanning; Open Location Code /
Plus Codes; OpenFreeMap; Esri World Imagery; OpenStreetMap-derived
tiles; Open-Meteo; GDACS; World Bank Indicators; exchange-rate
providers; RFC 3161 timestamp authorities.

OpenStreetMap volunteer tile servers should not be used in a way that
violates tile usage policy. Prefer appropriate tile providers or offline
packs.

# 24. Implementation status and roadmap

This chapter is informative. It records project-wide status/direction and MUST NOT be used to infer that a particular module is Production-ready. Production/Development/Experimental status and connectivity are derived from current module/capability metadata and review evidence; module-specific issues belong in that module's docs.

## 24.1 Status is dynamic

Presence in source is not Production status. Explicit maturity metadata distinguishes Production, Development and Experimental modules/capabilities. A module/capability is promoted only after the applicable contract, UX, parity, hardware/physical-device and ODK/XLSForm checks have passed.

The Master Book deliberately does not maintain a hand-written list of every Production method because such a list would drift from runtime metadata.

## 24.2 Project-wide roadmap directions

Current project-wide directions distilled from the former roadmap are:

- keep the Dashboard minimal and use module control-centres only where they remain compact;
- continue improving plain-language capability/preset/protocol/ODK-form discovery;
- finish robust origin-aware closeout for protocols and schedules;
- implement typed protocol pipes on top of canonical structured results before building a visual editor;
- implement the generic MethodMesh Device Manager and migrate the current ESP32-C3 installer/sensor paths behind the Chapter 18 Device Definition / Device Lock / Firmware Package / Device Instance contracts;
- make Device Registry more live/observable and expose firmware/configuration/calibration/verification state rather than only sensor names/values;
- use ESPHome as the preferred configurable backend for ordinary supported ESP sensors/actuators, while retaining firmware/provider neutrality and native/adapted paths where required;
- improve shared offline-resource management and distinguish intentional downloads from disposable cache;
- continue shared `ResultTree`-based online-data infrastructure and, where needed, generic API-definition tooling; keep named bundled data streams discoverable through Web Actions;
- keep Android desktop widgets as first-class launch origins;
- evaluate sideload-first capability packs only after measuring APK-size drivers and without undermining the single capability contract;
- consider a future declarative capability-package format for capabilities expressible without new Android code;
- keep the underlying provider definitions generic; named Web Actions capabilities are deliberately thin, fixed-input convenience wrappers rather than separate HTTP implementations.

## 24.3 Capability packaging direction

A future modular-delivery design may use a small permanent core plus signed/version-compatible capability packs distributed outside Google Play. Such packs would be precompiled; compilation on the Android device is not part of the design. Any split-APK solution must respect Android package/signing/version constraints.

This is a roadmap direction, not the current module handoff contract. Current module development continues to use one self-contained module folder in the app source tree.

## 24.4 Known cross-project implementation gaps

Known cross-project concerns retained from current documentation include:

- capability maturity/connectivity tags and related filters/ranking must derive consistently from current metadata;
- Home/Done routing has had regressions and remains subject to the launch-origin rules in this book;
- protocol/schedule completion should achieve the same clean final-result semantics as single-capability runs;
- online-data/provider UX continues to evolve around the generic API-definition model;
- the existing ESP32-C3 installer and sensor registry predate the full MethodMesh Devices contracts and require staged migration behind the generic flasher/provider/adapter/registry interfaces without regressing their current verified flashing behaviour;
- hardware/peripheral/capability/firmware catalogues and `methodmesh.device-lock/v1` do not yet exist as complete runtime artefacts;
- documentation sprawl is being retired by this v1.06 consolidation.

Old module-specific bugs and feature ideas from the former root roadmap are not reproduced here; they belong with their owning module when still relevant.

# 25. Troubleshooting and diagnostic reasoning

## A capability exists but is missing from a surface

Treat this as a parity/discovery problem first. Dashboard, direct capability discovery, presets, protocols and ODK SHOULD derive from the same canonical module/method metadata rather than separate lists.

## ODK returns the wrong fields

Check the canonical method ID, XLSForm group/path placement,
`methodmesh_full_json`, and whether the module actually declares the output.
Canonical MethodMesh examples use one call and unprefixed return fields, so
`methodmesh_return_namespace` should not be involved. Namespace troubleshooting
belongs to advanced user-authored composite forms, not the shipped example
contract.

## An XLSForm will not validate/upload

Use the batch XLSForm validator first, then inspect provider diagnostics. A
Central/Kobo HTTP failure is not a substitute for local validation. Preserve the
exact form/module/error attribution and copyable diagnostic report.

For Kobo `DuplicateNameException`, distinguish a provider warning from a genuine
import failure. In a canonical MethodMesh example, a global duplicate node name
or several MethodMesh calls means the example needs source repair/splitting; do
not silently namespace or mutate the workbook during upload. In an explicitly
user-authored composite form, advanced return namespaces may be appropriate.

## Binary output cannot be opened

Verify the XLSForm target is an attachment-compatible field and that the shared transport uses `ClipData` plus read grants to let ODK import the bytes. The ODK-visible result should be the attachment, not a raw MethodMesh URI/path.

## Done goes to the wrong place

Check launch-origin preservation: app/preset -> Dashboard; widget -> desktop; ODK -> ODK; protocol/schedule -> their runners.

## A module is present in source but not Production

That can be intentional. Presence in source does not imply promotion. Inspect current method metadata and review evidence.

## Documentation conflicts

The Master Book wins for project-wide doctrine. Current source/tests determine implementation facts. Module docs determine module-local facts. Archived/website/prototype material is not a competing authority.

# 26. Contributor/AI-chat quick rules

If another AI chat is writing a capability, give it these rules:

1. Work from the GitHub repo and this Master Book.

2. Return exactly one module folder - not a whole-app/repository tree, not app scaffolding, and not unrelated shared files. State any genuinely required framework integration separately.

3. Make that returned folder itself `<module_name>/`. If zipped, the ZIP must contain exactly that one top-level folder - no `app/`, `modules/`, repository wrapper, or second handoff wrapper.

4. Follow the canonical return structure in Section 6: module entry point and capability code at the folder root; all documentation and ODK examples under `docs/`; optional repositories/helpers only when justified; no build/IDE/OS junk.

5. For a multi-capability module, include clearly identifiable per-capability method implementations and documentation/ODK coverage. Dashboard aggregation must not collapse those capabilities into a single inaccessible private implementation.

6. Put docs and ODK XLSForms inside that folder. Every canonical XLSForm
example contains exactly one MethodMesh capability invocation. Provide one or
more focused `example_odk_showcase_<purpose>.xlsx` files where needed for
distinct single-call modes. Do not create new multi-capability example forms;
legacy `example_odk_<purpose>.xlsx` files are migration artefacts.

7. Do not edit HomeScreen for capability-specific logic.

8. Do not add central capability registration.

9. Declare settings with MethodSetting .

10. Use toggles/dropdowns/checkboxes for fixed choices.

11. Implement one canonical capability contract and project it into every required surface; do not implement separate dashboard/native/preset/protocol/ODK versions.

12. Always provide shared Capabilities-catalogue presence. Add a curated
dashboard only where it provides a real multi-capability summary or control
surface; never make that dashboard the only way to invoke a capability.

13. Expose every individual capability independently for preset creation and protocol creation, even when the dashboard aggregates several capabilities.

14. Make every declared capability and every declared output available to the
ODK/XLSForm roundtrip; examples are not allow-lists. Each canonical showcase
uses exactly one MethodMesh call, canonical unprefixed return fields, no
`methodmesh_return_namespace`, and must not invent success/time/JSON or other
returns merely for uniformity.

15. Every admitted module/capability resolves to exactly one canonical maturity state (`Production`, `Development`, `Experimental`) and exactly one connectivity tag (`ONLINE_ONLY`, `OFFLINE`, `ONLINE_OFFLINE`). Do not infer these from location or UI surface.

16. Every module provides the standard ODK Integration Card with exact
copyable intent call, canonical ODK inputs, direct/interactive acquisition
modes, modifiers, canonical returns, canonical single-example XLSForm
field/group placement, attachment semantics, runtime inputs/outputs and the two
status tags. Return namespaces may be documented separately as advanced
composition, not as part of the canonical example.

17. Keep method IDs and input/output field names, types and semantics canonical across all surfaces; only presentation/transport may differ.

18. Return beef first, JSON/audit second in native runtime. Native Share is receiver-compatible: text-only beef uses `EXTRA_TEXT` plus the same `text/plain` sidecar; file-bearing results send real typed files first, with summary/optional FULL JSON in a text sidecar and no competing `EXTRA_TEXT`. Save/Export is file-oriented (`result.txt` + media/domain files + optional `metadata.json`). ODK always receives `methodmesh_full_json` plus applicable data/media on a handled roundtrip. Presentation selectivity must not remove obscure outputs from the contract.

19. Give production capabilities a polished, task-relevant native interface. Generic MethodSetting forms are infrastructure, not an excuse for debug-looking UI where the task benefits from a purpose-built surface.

20. Keep current calculated/acquired results on the same capability screen and update them live or immediately after the relevant action. Do not default to settings -> Go -> a generic/random result page; even a one-result capability should feel like a coherent toolkit dashboard.

21. Make every displayed calculated/returned scalar or text value tap-to-copy using its primary clipboard projection. File/media results expose meaningful Save/Share/Export actions rather than raw URI/path text.

22. Use Commit as the native finalisation boundary. Commit freezes the canonical payload and reveals share/save/copy/JSON/Done actions on the same screen where feasible.

23. Preserve launch origin. App/preset Home/Done returns to the MethodMesh dashboard; widget closeout returns to the Android desktop; ODK Commit/Cancel returns to ODK; protocol/schedule closeout returns to its runner.

24. Preserve working and committed state across rotation where relevant and do not auto-save internal files by default.

25. Include attribution/permissions/offline notes.

26. Start as Development unless explicitly promoted.

27. If it cannot build the app, put the result in incoming_capability_prototypes/ .

28. Expect Work-mode review before admission.

29. Before handoff, verify dashboard + direct capability + preset + protocol + ODK are all projections of the same contract and that none has a private feature or output schema.

# 27. The MethodMesh taste test

Before merging any change, ask:

Is the module and every capability present in the shared Capabilities
catalogue? If a curated dashboard exists, does it provide a real summary or
control surface without making itself the implementation boundary? Can every individual capability still be
selected for a preset? Can every individual capability still be selected
as a protocol step? Can ODK invoke the same method and request every
declared output? Are all of those surfaces using one canonical contract
rather than parallel schemas? Is the handoff itself exactly one
self-contained `<module_name>/` folder with code at its root and all
module docs/ODK examples beneath `docs/`? If zipped, does it extract to
exactly that one top-level folder? Are exceptional shared-framework
changes called out separately rather than embedded in a fake whole-app
tree?

Does the native capability look and behave like the task it performs rather than a generated debug form? Are current outputs visible in-place while the user works? Can every visible calculated/returned value be tapped to copy? Does Commit finalise the current payload and reveal export actions without an unnecessary generic result page? Does Home/Done return to the correct destination for app, widget, ODK, protocol and schedule origins?

Does this make the phone more useful in the field? Does it keep the UI
simple? Does it return the beef first? Does it keep audit data available
without making it obnoxious? Does it work offline where it reasonably
should? Does it respect ODK’s constraints? Does it avoid storing things
MethodMesh does not need to store? Does it preserve the golden rule?
Does it compose with presets, protocols, schedules and widgets? Would a
tired fieldworker understand what to press next?

If yes, it probably belongs.

If no, it probably needs more MethodMesh-ing.


# 28. Normative requirement register

These IDs are stable anchors for module reviews, migration scorecards and tests. They summarize - rather than replace - the detailed normative prose.

## Documentation

- **`MM-DOC-001`** - Master Book is the sole normative project-wide documentation resource.
- **`MM-DOC-002`** - Documentation-like artefacts are classified as project-wide, module-owned, or archive/legacy/projection.
- **`MM-DOC-003`** - Project-wide changes update the Master Book; module-local changes stay with the module.

## Architecture

- **`MM-ARCH-001`** - Shared MethodMesh UI/infrastructure contains no capability-specific special cases unless the change is genuinely generic.
- **`MM-ARCH-002`** - Implementations preserve the Entity/Observation/Assertion/Method/Intent conceptual distinctions.
- **`MM-ARCH-003`** - MethodMesh remains knowledge-first.
- **`MM-ARCH-004`** - Knowledge, orchestration and implementation concerns remain separated.
- **`MM-ARCH-005`** - Capability discovery is metadata/registry driven rather than a hand-written central list.
- **`MM-ARCH-006`** - Public contracts evolve through extension rather than casual breaking changes.
- **`MM-ARCH-007`** - Conceptual meaning remains implementation/technology independent.

## Capability

- **`MM-CAP-001`** - One canonical capability contract is projected through all applicable surfaces.
- **`MM-CAP-002`** - Stable method IDs, input/output names, types and semantics are preserved unless a breaking migration is explicitly justified.
- **`MM-CAP-003`** - Dashboard aggregation never becomes the only invocation path for an individual capability.
- **`MM-CAP-004`** - Capability-specific code, UI, settings, docs and examples remain module-owned.
- **`MM-CAP-005`** - Every admitted module/capability declares exactly one maturity tag (Production/Development/Experimental) and exactly one connectivity tag (Online only/Offline/Online/Offline); status is not inferred from location or surface.

## Surfaces

- **`MM-SURF-001`** - Every applicable capability remains discoverable for direct use, presets, protocols and ODK/XLSForm.
- **`MM-SURF-002`** - Top-level Back from a non-Dashboard section returns to Dashboard; nested Back unwinds nested state first.

## UX

- **`MM-UX-001`** - Production UI is task-specific where the task benefits from a purpose-built surface.
- **`MM-UX-002`** - Current working results are displayed in-place/live where feasible.
- **`MM-UX-003`** - Useful displayed scalar/text return values are tap-to-copy.
- **`MM-UX-004`** - Commit freezes the canonical payload and separates working from committed state.
- **`MM-UX-005`** - Editing after Commit does not silently mutate the committed payload.
- **`MM-UX-006`** - Meaningful working/committed state survives ordinary lifecycle changes.
- **`MM-UX-007`** - Closeout returns to the correct launch origin.
- **`MM-UX-008`** - Native results remain on a polished capability/toolkit surface rather than detouring to an arbitrary generic result screen; file/media beef exposes appropriate Save/Share/Export actions.

## Safety

- **`MM-SEC-001`** - Irreversible deletion of persistent objects requires explicit confirmation.
- **`MM-SEC-002`** - Passwords/secrets are not embedded in exports/logs/docs/results; provider passwords are not persisted when a secure session/token mechanism is available.

## ODK

- **`MM-ODK-001`** - ODK/XLSForm invokes the same canonical method contract as native/preset/protocol use.
- **`MM-ODK-002`** - Every declared output remains addressable through ODK transport where technically representable.
- **`MM-ODK-003`** - Interactive ODK launches return directly to the calling form after Commit/Cancel.
- **`MM-ODK-004`** - Binary returns use proper content URIs, ClipData/read grants and attachment-compatible form fields.
- **`MM-ODK-005`** - ODK owns returned study data unless a capability has an independent persistence reason.
- **`MM-ODK-006`** - `methodmesh_full_json` is the shared complete structured/audit return for ODK calls and remains available independently of any capability-owned `*_json` field; every generated FULL envelope includes centrally defined versioned `time_assurance` evidence rather than XLSForm-invented universal clock fields.
- **`MM-ODK-007`** - Every handled MethodMesh -> ODK roundtrip returns/captures `methodmesh_full_json`; native runtime may keep JSON secondary/optional.
- **`MM-ODK-008`** - ODK file/media results are actual caller-owned submission attachments; raw private filesystem paths or obscure MethodMesh/Android URIs are never the useful ODK return.
- **`MM-ODK-009`** - ODK/JavaRosa may allow repeated leaf names at distinct group paths, while stricter providers such as Kobo may require global node-name uniqueness; provider portability is a separate conformance concern from generic ODK syntax.
- **`MM-ODK-010`** - Every module exposes a standard ODK Integration Card showing exact inputs, interactive acquisition modes, copyable intent call, modifiers, canonical returns, canonical single-example XLSForm field/group placement, attachment semantics, runtime contract and status tags. Return namespaces are an advanced composition feature, not a canonical-example requirement.

## XLSForm

- **`MM-XLS-001`** - Module-owned docs may contain zero, one or many XLSForms; each discovered form is catalogued independently, but every active canonical example contains exactly one MethodMesh capability invocation.
- **`MM-XLS-002`** - New canonical examples use `example_odk_showcase_<purpose>.xlsx`; `example_odk_<purpose>.xlsx` is a legacy/migration filename and is warned rather than silently excluded.
- **`MM-XLS-003`** - `form_id` is a stable external identity and is never silently renamed for filename/style cleanup.
- **`MM-XLS-004`** - Batch validation reports form/module-specific structural, JavaRosa/ODK, naming and provider-portability findings and supports copy/export.
- **`MM-XLS-005`** - Central access state, Kobo deployment state and collector-device state are represented separately.
- **`MM-XLS-006`** - A canonical showcase XLSForm demonstrates one resolved declared MethodMesh capability contract exactly once; it does not invent inputs, outputs, success fields, timestamps, JSON fields or other runtime behaviour.
- **`MM-XLS-007`** - Filename, human-readable title, version and `form_id` are distinct concerns; identity metadata from the standard row-oriented XLSForm `settings` sheet is authoritative where present.
- **`MM-XLS-008`** - New forms and intentional revisions prefer monotonically increasing `YYYYMMDDrr` versions; historical version strings may be retained where gratuitous rewriting would create deployment churn.
- **`MM-XLS-009`** - Active canonical MethodMesh examples are single-invocation forms. Existing broader/multi-call examples are migration artefacts to split or archive, not a parallel canonical example class.
- **`MM-XLS-010`** - Canonical showcases capture `methodmesh_status`, `methodmesh_full_json` and only capability-specific return fields declared/resolved for that call; unrelated module leaves and synthetic uniformity fields are excluded.
- **`MM-XLS-011`** - Canonical showcases use canonical unprefixed return keys, MUST NOT set `methodmesh_return_namespace`, and SHOULD avoid global survey-node collisions so the same workbook can be uploaded unchanged to ODK Central and Kobo where supported.
- **`MM-XLS-012`** - `methodmesh_return_namespace` remains supported for advanced user-authored composite forms but is not taught or required by canonical MethodMesh examples.

## Outputs

- **`MM-OUT-001`** - Native presentation may hide metadata but cannot remove canonical outputs from the contract.
- **`MM-OUT-002`** - `methodmesh_full_json` remains available as the shared complete structured/audit projection, including for ODK capability calls even when no capability-owned JSON field exists, and every generated FULL envelope contains versioned universal `time_assurance` evidence.
- **`MM-OUT-003`** - Hashes identify the final bytes/canonical content they claim to identify.
- **`MM-OUT-004`** - Native presentation is beef-first: useful files/media are Save/Share/Export artefacts, scalar/text results are tap-to-copy, and JSON/audit metadata is secondary unless explicitly requested.
- **`MM-OUT-005`** - Native Share is receiver-compatible: text-only beef is carried in `Intent.EXTRA_TEXT` **and** mirrored into a caller-readable `text/plain` result sidecar. File-bearing results deliver real files first in `EXTRA_STREAM`/`ClipData`, advertise all stream MIME types and do not carry competing `EXTRA_TEXT`; useful summary/optional FULL audit remains in a text sidecar. Generic debug/audit JSON is never added as a separate JSON share stream. Audit does not change the real file set or bytes. Shared policy MUST NOT branch on named receiver packages.
- **`MM-OUT-006`** - Native Save/Export is file-oriented: generic committed-run persistence writes coherently named run-specific text/media files and a run-specific metadata JSON sidecar only when full JSON/audit inclusion is enabled.
- **`MM-OUT-007`** - A module MUST NOT implement receiver-specific contracts for WhatsApp, Files by Google or another named target. Generic receiver interoperability is owned by shared transport; module-local share logic is reserved for genuine domain artefacts/workflow actions.
- **`MM-OUT-008`** - Manual/native JSON inclusion never governs ODK. Every handled ODK roundtrip returns canonical `methodmesh_full_json` and applicable data/media attachments regardless of the native toggle.
- **`MM-OUT-009`** - Generic manual Share/Save filenames are self-identifying outside their folder: use one `methodmesh_<capability-or-run>_<UTC timestamp>` stem per operation, suffix result/metadata/media roles coherently, preserve useful source filenames where available, and reserve bare generic names only for legacy/migration artefacts.
- **`MM-OUT-010`** - Universal `time_assurance` is injected by shared execution/output infrastructure for every generated FULL envelope; capability modules and XLSForms MUST NOT independently reconstruct or shadow it.
- **`MM-OUT-011`** - Universal `time_assurance` is policy-neutral evidence. A separate `time_decision` is recorded only where a capability/workflow materially depends on time and applies an explicit policy.
- **`MM-OUT-012`** - The `time_assurance` object is historical execution evidence and MUST NOT be silently recomputed or upgraded from anchors obtained after the execution.
- **`MM-OUT-013`** - Every generated canonical FULL envelope records the frozen producing module/capability identity, version and maturity. Software provenance is captured at execution completion and MUST NOT be re-resolved from newer registry metadata when historical results are exported later.
- **`MM-OUT-014`** - Capability version is mandatory reproducibility provenance. Multi-capability combined workflows retain each distinct producing capability identity/version in the canonical envelope.

## Offline

- **`MM-OFF-001`** - Capabilities work offline where reasonably possible; online dependencies are explicit.

## NFC credential assurance

- **`MM-NFC-001`** - Ordinary NFC credential verification is evidence-first: verify credential structure/signature and PIN, derive the actual issuer identity from the embedded public key, and return immutable evidence; do not require a study issuer allow-list for the ordinary path.
- **`MM-NFC-002`** - The canonical issuer identity is the full SHA-256 digest of the DER/SubjectPublicKeyInfo bytes exposed as `PublicKey.encoded`. The first 16 hexadecimal characters are a display/backwards-compatibility key ID only.
- **`MM-NFC-003`** - Successful verification MUST NOT emit a blank, malformed or caller-trusted canonical issuer fingerprint. The verifier recomputes issuer identity from the embedded verified key.
- **`MM-NFC-004`** - Cryptographic validity, study recognition/issuance and event-time acceptability are distinct states. No field-device cryptographic success or optional local trust-list match may silently collapse those states into one Boolean.
- **`MM-NFC-005`** - Ordinary study XLSForms MUST NOT distribute issuer allow-lists as authoritative study trust anchors. Explicit allow-list checking may remain an optional specialised/local compatibility policy.
- **`MM-NFC-006`** - Verification evidence is versioned and binds at least the credential identity, credential-envelope hash, full issuer fingerprint, successful signature/PIN verification and observed tag UID where required by the evidence format.
- **`MM-NFC-007`** - Recording/binding a tag UID MUST NOT be described as cryptographic clone resistance when the portable credential signature itself does not bind that UID.
- **`MM-NFC-008`** - Workbench `nfc_issuer_identity` exports public issuer identity for provisioning-device registration, including the canonical full fingerprint and copyable `methodmesh_nfc_issuer_certificate_v1` bundle. It MUST NOT expose private-key material.
- **`MM-NFC-009`** - A MethodMesh issuer certificate/bundle is public-key identity evidence, not proof of study authorisation. Study authorisation is established by controlled registration/reconciliation outside the portable credential.
- **`MM-NFC-010`** - Downstream study reconciliation SHOULD compare the actual full issuer fingerprint with the controlled provisioning-device registry and the credential ID/expected issuer/lifecycle with the issued-credential registry; unknown issuers/credentials and mismatches remain distinguishable from invalid cryptography.
- **`MM-NFC-011`** - NFC-backed attestation independently resolves and validates the referenced NFC execution and source verification-evidence hash; it MUST NOT trust caller-supplied copies of credential/issuer evidence as equivalent.
- **`MM-NFC-012`** - NFC-backed attestation binds the full issuer fingerprint and source verification evidence but does not convert a locally checked trust status into a study-authorisation claim; later reconciliation owns that decision.

## Clock assurance

- **`MM-CLOCK-001`** - Security-, validity-, expiry- and audit-sensitive capabilities use the shared Clock Assurance service rather than treating device wall time as inherently trusted.
- **`MM-CLOCK-002`** - Trusted current time is a bounded interval derived from externally validated evidence plus same-boot monotonic elapsed time; initial acquisition uncertainty and accumulated oscillator drift remain explicit.
- **`MM-CLOCK-003`** - Reboot/boot-session discontinuity breaks monotonic trust continuity. Old elapsed realtime MUST NOT be bridged to a new boot by numeric comparison alone.
- **`MM-CLOCK-004`** - Clock assurance state and wall-clock anomaly state are independent; wall-clock rollback/divergence does not erase an otherwise valid same-boot trusted interval.
- **`MM-CLOCK-005`** - Persisted clock anchors are non-backed-up, integrity/authenticity protected, and fail closed when unreadable or unauthenticated; fresh externally validated evidence may establish a replacement anchor.
- **`MM-CLOCK-006`** - Externally supplied time becomes a trusted anchor only after the producing source's configured trust contract is satisfied. Cryptographic self-consistency or an unconfigured TSA is insufficient.
- **`MM-CLOCK-007`** - Capabilities declare the freshness/uncertainty policy appropriate to their own decision and return/retain material assurance evidence when it changes interpretation; shared infrastructure does not manufacture a universal Boolean validity answer.
- **`MM-CLOCK-008`** - A time-sensitive decision whose trusted uncertainty interval overlaps its validity boundary is reported as overlapping/indeterminate rather than coerced to before/within/after by midpoint alone.
- **`MM-CLOCK-009`** - Every generated canonical FULL execution envelope carries a versioned, policy-neutral `time_assurance` snapshot from shared core infrastructure, regardless of whether the capability uses time semantically.
- **`MM-CLOCK-010`** - Universal `time_assurance` records raw temporal evidence (wall observation, monotonic/boot continuity, trusted bounds/uncertainty when available, anchor provenance/age, wall-clock comparison and explanatory state) rather than manufacturing a universal accept/reject decision.
- **`MM-CLOCK-011`** - Missing, stale, reboot-broken, corrupt or otherwise insufficient trusted-time evidence is represented explicitly in the sidecar; absence of assurance MUST NOT be represented by silently omitting temporal provenance or promoting wall time to trusted time.
- **`MM-CLOCK-012`** - Policy-dependent labels and decisions belong to the explicit capability/workflow temporal policy. Methods whose outcome materially depends on time record that evaluation separately as `time_decision` or an equivalent versioned decision object.
- **`MM-CLOCK-013`** - Sentinel or another later verifier MAY evaluate historical `time_assurance` under governance policy, but MUST preserve the original execution snapshot and MUST NOT rewrite it using later clock anchors or server time.
- **`MM-CLOCK-014`** - Workbench is the canonical Clock Assurance inspection/control surface and MAY request a fresh trusted anchor through the shared validated acquisition path; this action MUST NOT be represented as setting Android system time.
- **`MM-CLOCK-015`** - Home MAY show compact policy-neutral anchor recency/evidence state and SHOULD link that indicator to the Workbench inspector; it MUST NOT manufacture a universal freshness threshold.
- **`MM-CLOCK-016`** - Shared Android infrastructure SHOULD request opportunistic trusted-time refresh on app open and schedule periodic background refresh through network-constrained OS scheduling; operational refresh cadence is not a universal capability freshness/acceptance policy.
- **`MM-CLOCK-017`** - If network connectivity is unavailable, automatic trusted-time refresh waits quietly until connectivity returns. Failure or deferral MUST NOT generate a user notification solely for refresh absence, MUST NOT require a foreground service solely for that condition, and MUST NOT discard an existing valid anchor.
- **`MM-CLOCK-018`** - Automatic and manual refresh use the same validated Clock Assurance admission path and MUST NOT set Android system time or silently promote wall-clock observation to trusted time.

## Online data

- **`MM-API-001`** - External APIs are declarative definitions consumed by generic execution infrastructure rather than bespoke shared-UI special cases.
- **`MM-API-002`** - Structured provider responses remain ResultTree-like structures and are not prematurely flattened.
- **`MM-API-003`** - Credentials are referenced/secured and not exported or logged in plaintext.
- **`MM-API-004`** - Location disclosure is minimized to the precision required by the task.

## Android surfaces

- **`MM-AND-001`** - Modules publish generic surface state/actions; shared Android infrastructure owns platform rendering/lifecycle/permissions.
- **`MM-AND-002`** - Persistent/urgent surfaces remain quiet by default and require deliberate configuration/eligibility.

## Preset execution

- **`MM-PRESET-001`** - A preset stores configuration/runtime-input policy, run behaviour, completion action and returned-data scope as distinct first-class concerns over the canonical capability.
- **`MM-PRESET-002`** - `AUTO` is the compatibility-safe launch default; Background is explicit; universal forced-headless preset execution is forbidden.
- **`MM-PRESET-003`** - User-facing data choices are Result / + Audit / + Full JSON while `CORE` / `AUDIT` / `FULL` may remain compatibility/transport tokens.
- **`MM-PRESET-004`** - Direct, protocol and scheduled preset launches preserve the canonical capability contract and origin-aware closeout; presentation overrides do not create private implementations.

## Protocols

- **`MM-PROT-001`** - Protocols invoke canonical capabilities/presets and preserve per-step results and explicit operator rails.
- **`MM-PROT-002`** - Protocol dataflow uses typed references/transforms; arbitrary code execution is not an allowed transform mechanism.

## Scheduling

- **`MM-SCHED-001`** - Schedules use canonical targets/contracts and preserve origin-aware completion.
- **`MM-SCHED-002`** - Presets/protocols own what; the scheduler owns when and references canonical targets rather than cloning their implementation.
- **`MM-SCHED-003`** - Elapsed intervals are anchored to the actual activation trigger, while Daily/Weekly/Monthly calendar recurrences preserve intended local wall-clock time.
- **`MM-SCHED-004`** - Scheduled preset presentation follows the preset by default and may explicitly override to Show UI or Background; the scheduler does not universally force headless execution.
- **`MM-SCHED-005`** - Where exact timing is promised, Android exact-alarm access is handled explicitly; notification-launched interactive schedule work is transient and returns to the underlying launch origin after closeout.

## Devices and physical instrumentation

- **`MM-DEV-001`** - A physical device is a normal MethodMesh capability provider; device-backed methods use the canonical execution/result architecture rather than a parallel runtime.
- **`MM-DEV-002`** - Prefer configuration/adapters/upstream contribution over firmware forks when the required capability and trust model can be met without a fork.
- **`MM-DEV-003`** - Device Definition, immutable Device Lock, managed Firmware Package/build where applicable, installation/provisioning evidence and physical Device Instance are distinct artefacts with distinct identities; external instruments are not forced through synthetic firmware builds.
- **`MM-DEV-004`** - Flexible device/firmware policies resolve to an immutable lock before a build is claimed to be reproducible; later catalogue/provider changes do not silently rewrite an existing lock.
- **`MM-DEV-005`** - ESPHome is an implementation backend, not the MethodMesh capability/device schema; generated ESPHome configuration is derived from validated typed device definitions.
- **`MM-DEV-006`** - Transport medium, application protocol and adapter are separate; provisioning/install transport is independent from operational transport.
- **`MM-DEV-007`** - Firmware/package integrity, package authenticity, physical-device authentication and device attestation are distinct trust properties and MUST NOT be collapsed into one `verified` state.
- **`MM-DEV-008`** - Unexpected firmware/configuration/identity/capability state is surfaced as drift or verification evidence and MUST NOT be silently normalised into the expected registry state.
- **`MM-DEV-009`** - Device identity, firmware/configuration, installation and calibration evidence extend the canonical MethodMesh/Sentinel execution provenance; later device state MUST NOT silently rewrite historical execution evidence.
- **`MM-DEV-010`** - Where MethodMesh manages firmware, firmware packages describe actual target artefacts and target-specific flash operations; Android code MUST NOT assume one firmware binary or hard-code generic flash offsets.
- **`MM-DEV-011`** - Firmware installation success is verification-gated; successful transport/ROM acknowledgements alone are insufficient to report an installed device.
- **`MM-DEV-012`** - Literal deployment secrets do not belong in normal `.mmdevice` source definitions; secrets are provisioned through explicit secret sources after generic build where feasible.

## Modules

- **`MM-MOD-001`** - Canonical handoff is exactly one clean <module_name>/ root, not a whole application tree.
- **`MM-MOD-002`** - New/unverified prototypes do not break auto-discovery; admission follows build/review.
- **`MM-MOD-003`** - Module/capability maturity and connectivity are explicit module-owned metadata projected generically across UI/search/filter surfaces.
- **`MM-MOD-004`** - Every admitted module exposes a nonblank module version and every independently callable capability exposes a nonblank capability version; capability version is authoritative for reproducibility of an individual execution.
- **`MM-MOD-005`** - Maturity is a typed canonical value (`Production`, `Development`, `Experimental`), not arbitrary prose; shared UI and execution-envelope serialization consume the same canonical metadata and MUST NOT maintain capability-specific status tables.
- **`MM-MOD-006`** - Until a legacy module owns independent semantic release versioning, shared infrastructure MAY deterministically derive its module display/audit version from contained capability versions; this compatibility rule does not replace the authoritative per-capability version.

## Review

- **`MM-REV-001`** - Review begins with capability inventory and preserves established contracts unless genuinely broken.
- **`MM-REV-002`** - Review verifies dashboard/direct/preset/protocol/ODK parity plus schedules/widgets where applicable.
- **`MM-REV-003`** - Supplied XLSForms are part of module completeness and must be discovered/validated.
- **`MM-REV-004`** - Module Reviewer begins from owner-declared ODK inputs, ODK outputs, runtime inputs, runtime outputs and the two status tags, then reconciles implementation, UI, descriptors, XLSForms, Integration Card and docs before returning one clean module ZIP.

## Testing

- **`MM-TEST-001`** - Contract-boundary tests verify parity and output semantics generically where feasible.
- **`MM-TEST-002`** - Promotion requires representative native/preset/protocol/ODK and relevant device/hardware validation.

# 29. Source-specification reconciliation notes

This edition absorbs the July 2026 specification set identified by `SPEC_STATUS.md`. The following source inconsistencies are recorded rather than silently invented away:

- `MethodMesh JSON Representation v0.02.md` is named as v0.02 by `SPEC_STATUS.md` and its filename, but its internal version line says **0.01 (Draft)** and its shared-envelope example includes an `ros:` identifier prefix. v1.06 adopts the object structures as the current source snapshot while recording that metadata/prefix inconsistency for later cleanup.
- `MethodMesh_Trait_Registry_0.02.md` in the reviewed corpus is empty. This book therefore does not invent a Trait schema. Traits remain a referenced supporting concept pending an explicit registry definition.
- `RIL_Core_Verbs_v0.02.md` fully defines `CREATE` but leaves `OBSERVE` and `MEASURE` as placeholders. RIL v0.03 lists typical action examples but states that the complete permitted vocabulary comes from the Core Verbs specification. The core-verb registry is therefore incomplete; implementations MUST NOT treat this book as inventing the missing definitions.
- Several absorbed specification documents still label themselves Draft. Their conceptual content is retained here because `SPEC_STATUS.md` marked those versions current. The Master Book v1.06, not the old standalone draft label, is now the project-wide authority.

Open questions preserved from those specifications remain informative research/design questions rather than hidden conformance requirements.

# 30. Absorbed conceptual and interoperability specifications

The following material was previously maintained as separate project-wide specifications. It is reproduced inside the Master Book so those standalone files can be archived without losing their substantive content. Where introductory wording in an absorbed source referred to another separate specification as authoritative, v1.06 supersedes that document hierarchy: all of the material now sits under this book.

# Appendix A. MethodMesh Philosophy (absorbed source v0.01)

## Purpose

MethodMesh is founded on the principle that scientific research is fundamentally concerned with understanding the world through evidence.

Rather than modelling research as a collection of software workflows or datasets, MethodMesh models the process by which scientific understanding is created, refined and preserved.

This document describes the philosophical principles that underpin the platform.

---

## The Scientific Process

Research begins with things that exist in the world.

Researchers make claims about those things.

Those claims are supported by evidence obtained through observation.

Scientific understanding evolves as new evidence strengthens, refines or replaces previous claims.

MethodMesh represents this process directly.

```text
                    Entity
                  (the thing)

                       │
             described by

                       ▼

                  Assertion
                 (the claim)

                       ▲
            supported by

                       │

                 Observation
                 (the evidence)
```

Methods obtain observations.

Observations support assertions.

Assertions describe entities.

Knowledge emerges through the continual accumulation of evidence-supported assertions.

---

## Principles

### Reality precedes knowledge

Research begins with entities that exist independently of the researcher.

MethodMesh represents those entities rather than creating them.

---

### Knowledge is provisional

Scientific understanding is never absolute.

Assertions represent the current state of knowledge rather than immutable truth.

Assertions may be strengthened, revised, superseded or withdrawn as new evidence becomes available.

---

### Evidence underpins knowledge

Assertions should be supported by observations wherever appropriate.

The quality of scientific knowledge depends upon the quality of the supporting evidence.

---

### Methods generate evidence

Methods do not create knowledge directly.

They obtain observations from which knowledge is derived.

---

### Provenance creates trust

Every observation and assertion should retain sufficient provenance to permit independent interpretation, verification and reproduction.

Trust arises through transparency rather than authority.

---

### Knowledge evolves

MethodMesh records the evolution of scientific understanding.

Knowledge grows through the accumulation of evidence rather than replacement of previous records.

Historical understanding remains an important part of the scientific record.

---

### Implementation is secondary

The conceptual model is independent of programming language, storage technology and software architecture.

Graphs, relational databases, document stores and append-only logs are implementation choices rather than conceptual foundations.

---

## Vision

MethodMesh is not intended simply to execute research.

Its purpose is to represent scientific understanding in a form that is transparent, reproducible and extensible across disciplines.

By separating entities, assertions and observations, MethodMesh provides a common conceptual language capable of supporting laboratory science, epidemiology, social science, environmental research, engineering and future disciplines that have yet to emerge.

The platform therefore aims to become not only an operating system for research, but a durable representation of scientific knowledge itself.

# Appendix B. MethodMesh Conceptual Model (absorbed source v0.03)

## 1. Purpose

The MethodMesh Conceptual Model defines the fundamental concepts used to represent scientific research independently of implementation, programming language or storage technology.

MethodMesh is not primarily a workflow engine or data collection platform.

It is a conceptual framework for representing scientific understanding.

The model distinguishes between:

- the world being studied;
- the claims made about that world;
- the evidence supporting those claims.

All higher-level components of MethodMesh derive from these concepts.

---

## 2. The Scientific Model

Scientific research begins with things that exist in the world.

Researchers make claims about those things.

Those claims are supported by observations obtained using scientific methods.

MethodMesh represents this process directly.

```text
                    ENTITY
                  (the thing)

                       │
             described by

                       ▼

                  ASSERTION
                 (the claim)

                       ▲
            supported by

                       │

                 OBSERVATION
                 (the evidence)
```

The scientific process extends this model by obtaining observations through repeatable methods.

```text
                 OBSERVATION

                       ▲

               produced by

                       │

                    METHOD
```

MethodMesh therefore distinguishes four fundamental concepts:

- **Entities** represent the things being studied.
- **Assertions** represent what is currently believed about those things.
- **Observations** provide evidence supporting those beliefs.
- **Methods** obtain observations.

Scientific knowledge emerges through the accumulation of evidence-supported assertions.

---

## 3. Conceptual Layers

The MethodMesh conceptual model is organised into five layers.

### Layer 1 – Reality

Reality consists of the entities that become the subjects of research.

MethodMesh does not create these entities.

It represents them.

### Layer 2 – Knowledge

Knowledge consists of assertions concerning entities.

Assertions describe current scientific understanding.

Observations provide the evidence supporting those assertions.

Knowledge evolves through the continual refinement of assertions as additional evidence becomes available.

### Layer 3 – Acquisition

Methods obtain observations.

Methods do not create knowledge directly.

They create evidence from which knowledge is derived.

### Layer 4 – Orchestration

Research activities are coordinated through operational concepts including:

- Intent
- Policy
- Signals

These concepts govern execution rather than scientific understanding.

### Layer 5 – Trust

Provenance explains the origin, history and justification of observations and assertions.

It provides transparency, traceability and reproducibility throughout the research lifecycle.

---

## 4. Core Concepts

### Entity

An Entity is defined as:

> **A distinct object that may become the subject of observation, description, measurement or reasoning within a research context.**

Entities possess identity.

Entities may exist in one of three Modes:

- Physical
- Digital
- Conceptual

Entities may participate in assertions.

---

### Assertion

An Assertion is defined as:

> **A timestamped claim describing a characteristic, state or relationship concerning one or more Research Entities.**

Assertions represent scientific understanding rather than immutable truth.

Assertions may be supported, strengthened, revised, superseded or withdrawn as new observations become available.

---

### Observation

An Observation is defined as:

> **Evidence obtained through the application of a Method.**

Observations support assertions.

Observations should retain sufficient provenance to permit independent interpretation and verification.

---

### Method

A Method is defined as:

> **A repeatable procedure used to obtain observations.**

Methods may involve:

- human activity;
- laboratory procedures;
- computational analysis;
- simulation;
- data transformation.

Methods create observations.

Observations support assertions.

Assertions describe entities.

---

## 5. Supporting Concepts

The following concepts support the core scientific model.

| Concept | Purpose |
|----------|---------|
| Intent | Requests one or more Methods |
| Policy | Constrains the execution of Methods |
| Provenance | Explains the origin and history of Observations and Assertions |
| Signal | Communicates changes to other components |

These concepts support the generation, governance and communication of scientific knowledge but are not themselves part of the core knowledge model.

---

## 6. Concept Relationships

The central MethodMesh model is summarised below.

```text
                    Entity
                       ▲
               described by
                       │
                  Assertion
                       ▲
               supported by
                       │
                 Observation
                       ▲
                produced by
                       │
                    Method
```

Supporting concepts interact with this model as follows.

```text
Intent ─────────────► Method

Policy ─────────────► Method

Provenance ─────────► Observation
               └────► Assertion

Signal ─────────────► External systems
```

---

## 7. Design Principles

The MethodMesh Conceptual Model follows the following principles.

### Scientific

The model represents scientific understanding rather than software implementation.

### Entity-centred

Research begins with identifiable entities.

Everything else exists to describe, understand or investigate those entities.

### Evidence-based

Assertions should be supported by observations wherever appropriate.

### Temporal

Scientific understanding changes over time.

MethodMesh records the evolution of understanding rather than replacing previous knowledge.

### Minimal

The model defines the smallest set of concepts necessary to represent scientific research.

### Extensible

New scientific disciplines should be representable without modification of the conceptual model.

### Implementation-independent

The conceptual model is independent of storage technology, programming language and execution environment.

---

## 8. Open Questions

The following areas remain under active development.

- Should Properties remain a separate primitive or become specialised Assertions?
- What canonical assertion vocabulary should MethodMesh define?
- How should uncertainty, confidence and evidence strength be represented?
- Which concepts belong to the conceptual model and which belong exclusively to the execution architecture?

---

## 9. Summary

MethodMesh represents scientific understanding rather than scientific data.

Research begins with Entities.

Researchers make Assertions about those Entities.

Observations provide evidence supporting those Assertions.

Methods obtain Observations.

The continual accumulation of evidence-supported Assertions represents the evolving scientific understanding of the research world.

# Appendix C. MethodMesh Architecture Standard (absorbed source v1.02)

## 1. Purpose

The MethodMesh Architecture Standard defines the engineering principles governing the implementation of MethodMesh.

It complements, but does not replace, the MethodMesh Philosophy, Conceptual Model and Registry specifications.

Where those documents define *what* MethodMesh represents, the Architecture Standard defines *how* those concepts should be implemented.

This standard establishes architectural consistency across applications, services and libraries forming part of the MethodMesh ecosystem.

---

## 2. Relationship to Other Standards

The MethodMesh documentation is organised into complementary layers.

```text
MethodMesh Philosophy
        │
MethodMesh Conceptual Model
        │
Registry Specifications
(Entity, Observation, Assertion, Intent, ...)
        │
Architecture Standard
        │
JSON Object Model
        │
Software Implementations
```

Each layer depends upon the layers above it.

Architectural decisions shall remain consistent with the Conceptual Model and Registry specifications.

Implementation details shall not redefine conceptual meaning.

---

## 3. Scope

This standard defines:

- architectural principles;
- service boundaries;
- implementation patterns;
- interoperability requirements;
- extension mechanisms;
- engineering conventions.

This standard does not redefine scientific concepts already specified elsewhere.

## 4. Architectural Principles

All MethodMesh implementations shall conform to the following architectural principles.

### Knowledge-first

MethodMesh is fundamentally a knowledge system.

Applications, user interfaces, workflows and services exist to create, transform, query and communicate scientific knowledge.

The core knowledge model consists of:

- Entities
- Observations
- Assertions

These concepts are defined by their respective Registry specifications and shall not be redefined by implementations.

---

### Separation of Concerns

MethodMesh separates conceptual knowledge from orchestration and implementation.

```text
Knowledge Layer
---------------
Entity
Observation
Assertion

Orchestration Layer
-------------------
Intent
RIL
Method Selection

Implementation Layer
--------------------
Services
Applications
Storage
Transport
User Interfaces
```

Each layer communicates through well-defined interfaces.

Responsibilities shall not leak between layers.

---

### Registry-driven

Canonical behaviour shall be defined by Registry specifications rather than embedded within application code.

Implementations should consume Registry definitions rather than duplicate conceptual knowledge.

---

### Service-oriented

MethodMesh capabilities shall be implemented as independent services wherever practical.

Services communicate through canonical MethodMesh objects rather than direct application-specific interfaces.

Services should remain independently deployable and reusable across projects.

---

### Technology-independent

The conceptual architecture shall remain independent of programming language, database technology, cloud provider or deployment model.

Alternative implementations should remain interoperable provided they conform to the Registry specifications and Architecture Standard.

---

### Extensible

MethodMesh shall support extension through new Registry entries, Methods, Services and Applications without modification of the core conceptual architecture.

Extensions should compose with the existing architecture rather than replace it.

## 5. Architectural Components

MethodMesh implementations are constructed from a small number of architectural component types.

Each component has a clearly defined responsibility and communicates through canonical MethodMesh objects.

### Applications

Applications provide user-facing functionality.

Applications may create Intents, display knowledge, visualise data and coordinate user interaction.

Applications should not embed scientific knowledge or implementation-specific business logic that belongs elsewhere.

---

### Services

Services implement discrete capabilities.

A Service accepts one or more canonical MethodMesh objects as input and produces one or more canonical MethodMesh objects as output.

Services should remain independently deployable and reusable.

---

### Methods

Methods define repeatable scientific or operational procedures.

Methods fulfil Intents by performing work that may produce one or more Observations.

Methods are implementation-independent and may be realised by software, hardware, people or combinations thereof.

---

### Registries

Registries define the canonical vocabulary used throughout MethodMesh.

Applications and Services should consume Registry definitions rather than duplicate them.

Registries form the authoritative source of conceptual meaning.

---

### Knowledge Store

The Knowledge Store preserves MethodMesh objects and their relationships.

Implementations may use relational, document, graph or hybrid storage technologies provided the conceptual model is preserved.

The storage technology is an implementation decision rather than an architectural requirement.

---

### Interfaces

Interfaces provide communication between architectural components.

Interfaces should exchange canonical MethodMesh objects rather than application-specific data structures.

Implementations may expose APIs, message queues, files or other transport mechanisms without changing the underlying conceptual architecture.


## 6. Interoperability

MethodMesh is designed as an interoperable ecosystem rather than a single application.

Independent applications, services and organisations should be able to exchange knowledge and capabilities without requiring shared implementation technologies.

### Canonical Objects

All communication between architectural components should use canonical MethodMesh objects.

Canonical objects preserve conceptual meaning independently of implementation.

---

### Stable Interfaces

Public interfaces should remain stable across implementation revisions wherever practical.

Evolution should occur through extension rather than breaking existing interfaces.

---

### Loose Coupling

Applications should communicate through canonical interfaces rather than direct implementation dependencies.

No application should require knowledge of another application's internal architecture.

---

### Capability Discovery

Services should expose their capabilities through declarative metadata.

Applications should discover available capabilities dynamically rather than relying on hard-coded integrations.

---

### Registry Conformance

Applications and services shall interpret canonical concepts consistently with the relevant Registry specifications.

Registries remain the authoritative source of conceptual meaning.

---

### Extensible Ecosystem

Third-party applications, methods and services should be able to participate within the MethodMesh ecosystem without modification of the core architecture.

Compliance with the Architecture Standard and Registry specifications is sufficient for interoperability.

## 7. Extension Model

MethodMesh is designed to evolve through extension rather than modification of its core architecture.

Extensions shall conform to the Conceptual Model, Registry specifications and Architecture Standard.

Extensions may include:

- new Applications;
- new Services;
- new Methods;
- new Registry entries;
- new Entity types;
- new Observation types;
- new Assertion types;
- new RIL verbs and domain vocabularies where appropriate.

Extensions shall not alter the conceptual meaning of existing canonical concepts.

Backward compatibility should be maintained wherever practical.

---

## 8. Conformance

An implementation conforms to the MethodMesh Architecture Standard if it:

- preserves the MethodMesh Conceptual Model;
- interprets Registry specifications consistently;
- exchanges canonical MethodMesh objects;
- maintains separation between knowledge, orchestration and implementation;
- supports interoperability through stable interfaces;
- remains extensible without modification of the core architecture.

Conformance does not require any particular programming language, database technology, operating system or deployment model.

Alternative implementations are encouraged provided they preserve the architectural principles defined by this standard.

---

## 9. Summary

The MethodMesh Architecture Standard defines the engineering principles governing the implementation of MethodMesh.

Conceptual meaning is defined by the Philosophy, Conceptual Model and Registry specifications.

The Architecture Standard defines how those concepts should be realised as interoperable software systems.

MethodMesh separates:

- conceptual knowledge;
- orchestration;
- implementation.

This separation enables independent evolution of scientific concepts, engineering infrastructure and software implementations while preserving interoperability across the MethodMesh ecosystem.

# Appendix D. Canonical JSON Object Model (absorbed current source labelled v0.02)

## 1. Purpose

The MethodMesh JSON Object Model defines the canonical JSON representation of core MethodMesh objects.

It translates the MethodMesh Conceptual Model and Registry specifications into implementation-facing structures that can be exchanged between applications, services, methods and storage systems.

The Object Model does not redefine conceptual meaning.

Conceptual meaning is defined by the Philosophy, Conceptual Model and Registry specifications.

This specification defines how those concepts are represented in JSON for interoperability.

---

## 2. Scope

This specification defines JSON structures for:

- Entity
- Observation
- Assertion
- Intent
- Method reference
- Provenance reference
- Policy reference
- Registry reference

It also defines shared conventions for:

- identifiers;
- timestamps;
- object types;
- metadata;
- references;
- provenance links;
- extension fields.

This specification does not define storage technology, API behaviour, database schema or runtime execution.

---

## 3. Design Principles

### Conceptual alignment

Every JSON object must correspond to a concept defined in the MethodMesh Conceptual Model or Registry specifications.

### Interoperability

Objects should be exchangeable between applications, services and storage systems without loss of conceptual meaning.

### Minimal core

Each object should define a small required core with optional extension fields.

### Explicit references

Relationships between objects should be represented using explicit object references rather than implicit naming conventions.

### Provenance-ready

Objects should support links to provenance without requiring every provenance model detail to be embedded directly.

### Extensible

Domain-specific fields should be added through namespaced extensions rather than modification of the core object model.

## 4. Shared Object Envelope

All MethodMesh JSON objects use a common envelope.

The envelope provides consistent identity, typing, versioning and extension behaviour across all object types.

Individual object specifications define the contents of the `attributes`, `relationships` and `extensions` fields.

```json
{
  "id": "ros:entity:participant-001",
  "object_type": "entity",
  "schema_version": "0.01",
  "created_at": "2026-07-03T14:30:00Z",
  "updated_at": "2026-07-03T14:30:00Z",
  "attributes": {},
  "relationships": {},
  "provenance": [],
  "extensions": {}
}
```

#### 4.1 Common Object Fields

Every MethodMesh object contains a common set of fields that provide identity, typing and lifecycle information.

| Field | Required | Description |
|---------|:--------:|-------------|
| **id** | Yes | Unique identifier for the object. |
| **object_type** | Yes | Canonical MethodMesh object type. |
| **schema_version** | Yes | Version of the JSON Object Model used by the object. |
| **created_at** | Yes | Timestamp when the object was created. |
| **updated_at** | No | Timestamp when the object was last modified. |
| **attributes** | Yes | Object-specific descriptive properties. |
| **relationships** | No | References to other MethodMesh objects. |
| **provenance** | No | References describing the origin or history of the object. |
| **extensions** | No | Additional namespaced fields defined outside the core specification. |

The common object fields provide a consistent structure across all MethodMesh object types while allowing each object type to define its own attributes and relationships.

---

#### 4.2 Canonical Object Types

The JSON Object Model defines canonical representations for the core concepts of the MethodMesh conceptual model.

The initial object types are:

| Object Type | Represents |
|-------------|------------|
| **Entity** | A thing that may become the subject of scientific investigation. |
| **Observation** | Evidence acquired about one or more Entities. |
| **Assertion** | Scientific understanding describing one or more Entities. |
| **Intent** | A declarative request for research work to be performed. |
| **Method** | A repeatable procedure capable of fulfilling an Intent. |
| **Policy** | Rules or constraints governing execution or behaviour. |
| **Provenance** | Information describing the origin, lineage or history of an object. |
| **Registry Entry** | A canonical definition contained within a MethodMesh Registry. |

Additional object types may be introduced in future versions provided they remain consistent with the MethodMesh Conceptual Model and Architecture Standard.

## 5. Canonical Object Definitions

The following sections define the canonical JSON representation of each MethodMesh object type.

The examples are illustrative rather than exhaustive.

Implementations may include additional fields provided they remain consistent with this specification and the MethodMesh Architecture Standard.

---

### 5.1 Entity Object

The Entity Object represents a single Entity within the MethodMesh knowledge graph.

It provides identity together with the descriptive attributes and relationships required to reference the Entity from other MethodMesh objects.

#### Fields

| Field | Required | Type | Description |
|---------|:--------:|------|-------------|
| id | Yes | String | Unique identifier. |
| object_type | Yes | String | Always `"entity"`. |
| schema_version | Yes | String | JSON Object Model version. |
| created_at | Yes | Timestamp | Creation timestamp. |
| updated_at | No | Timestamp | Last modification timestamp. |
| attributes | Yes | Object | Entity properties. |
| relationships | No | Object | Links to related objects. |
| provenance | No | Array | Provenance references. |
| extensions | No | Object | Additional namespaced fields. |

#### Minimal Representation

```json
{
  "id": "entity:participant-001",
  "object_type": "entity",
  "schema_version": "0.01",
  "created_at": "2026-07-03T15:30:00Z",
  "attributes": {
    "entity_type": "Person"
  }
}
```

#### Notes

Scientific knowledge describing an Entity is represented through Assertion objects rather than embedded directly within the Entity itself.

### 5.2 Observation Object

The Observation Object represents evidence acquired, derived or simulated within MethodMesh.

It records observation content together with the Entity being observed, the property or phenomenon of interest, and the Method used to obtain the Observation.

#### Fields

| Field | Required | Type | Description |
|---------|:--------:|------|-------------|
| id | Yes | String | Unique identifier. |
| object_type | Yes | String | Always `"observation"`. |
| schema_version | Yes | String | JSON Object Model version. |
| created_at | Yes | Timestamp | Creation timestamp. |
| updated_at | No | Timestamp | Last modification timestamp. |
| attributes | Yes | Object | Observation-specific fields. |
| relationships | Yes | Object | Links to related objects. |
| provenance | No | Array | Provenance references. |
| extensions | No | Object | Additional namespaced fields. |

#### Minimal Representation

```json
{
  "id": "observation:height-001",
  "object_type": "observation",
  "schema_version": "0.01",
  "created_at": "2026-07-03T15:35:00Z",
  "attributes": {
    "observation_mode": "direct",
    "property": "height",
    "content": {
      "value": 172,
      "unit": "cm"
    }
  },
  "relationships": {
    "entity": "entity:participant-001",
    "method": "method:height-measurement"
  }
}
```

### 5.3 Assertion Object

The Assertion Object represents a timestamped claim describing one or more Entities.

It records the claim being made, the Entity or Entities described by that claim, and any Observations that may support it.

#### Fields

| Field | Required | Type | Description |
|---------|:--------:|------|-------------|
| id | Yes | String | Unique identifier. |
| object_type | Yes | String | Always `"assertion"`. |
| schema_version | Yes | String | JSON Object Model version. |
| created_at | Yes | Timestamp | Creation timestamp. |
| updated_at | No | Timestamp | Last modification timestamp. |
| attributes | Yes | Object | Assertion-specific fields. |
| relationships | Yes | Object | Links to related objects. |
| provenance | No | Array | Provenance references. |
| extensions | No | Object | Additional namespaced fields. |

#### Minimal Representation

```json
{
  "id": "assertion:height-001",
  "object_type": "assertion",
  "schema_version": "0.01",
  "created_at": "2026-07-03T15:40:00Z",
  "attributes": {
    "assertion_type": "has_value",
    "property": "height",
    "claim": {
      "value": 172,
      "unit": "cm"
    }
  },
  "relationships": {
    "entity": "entity:participant-001",
    "supported_by": [
      "observation:height-001"
    ]
  }
}
```
### 5.4 Intent Object

The Intent Object represents a declarative request for research work to be performed.

An Intent expresses *what* is requested rather than *how* it should be carried out. MethodMesh fulfils an Intent by selecting and executing one or more appropriate Methods.

#### Fields

| Field | Required | Type | Description |
|---------|:--------:|------|-------------|
| id | Yes | String | Unique identifier. |
| object_type | Yes | String | Always `"intent"`. |
| schema_version | Yes | String | JSON Object Model version. |
| created_at | Yes | Timestamp | Creation timestamp. |
| updated_at | No | Timestamp | Last modification timestamp. |
| attributes | Yes | Object | Intent-specific fields. |
| relationships | No | Object | Links to related objects. |
| provenance | No | Array | Provenance references. |
| extensions | No | Object | Additional namespaced fields. |

#### Minimal Representation

```json
{
  "id": "intent:measure-height-001",
  "object_type": "intent",
  "schema_version": "0.01",
  "created_at": "2026-07-03T15:45:00Z",
  "attributes": {
    "verb": "measure",
    "target": "entity:participant-001",
    "property": "height"
  }
}
```

#### Notes

An Intent does not itself perform work.

Execution is performed by one or more Method objects capable of fulfilling the requested action.

The outcome of an Intent may include one or more Observation objects, which in turn may support one or more Assertions.

### 5.5 Method Object

The Method Object represents a repeatable procedure capable of fulfilling one or more Intents.

A Method defines how work may be performed. Method execution may produce one or more Observation objects.

#### Fields

| Field | Required | Type | Description |
|---------|:--------:|------|-------------|
| id | Yes | String | Unique identifier. |
| object_type | Yes | String | Always `"method"`. |
| schema_version | Yes | String | JSON Object Model version. |
| created_at | Yes | Timestamp | Creation timestamp. |
| updated_at | No | Timestamp | Last modification timestamp. |
| attributes | Yes | Object | Method-specific fields. |
| relationships | No | Object | Links to related objects. |
| provenance | No | Array | Provenance references. |
| extensions | No | Object | Additional namespaced fields. |

#### Minimal Representation

```json
{
  "id": "method:height-measurement",
  "object_type": "method",
  "schema_version": "0.01",
  "created_at": "2026-07-03T15:50:00Z",
  "attributes": {
    "method_type": "measurement",
    "name": "Height measurement"
  }
}
```

## 6. Common Relationship Patterns

MethodMesh objects are connected through explicit object identifiers.

Relationships should be represented using stable field names inside the `relationships` object.

The following relationship names are canonical for the initial JSON Object Model.

| Relationship | Source Object | Target Object | Meaning |
|---|---|---|---|
| `entity` | Observation, Assertion, Intent | Entity | The Entity being observed, described or targeted. |
| `method` | Observation | Method | The Method used to produce the Observation. |
| `supported_by` | Assertion | Observation | Observations that may support the Assertion. |
| `requests` | Intent | Method | Method requested or selected to fulfil the Intent. |
| `produces` | Method | Observation | Observation produced by a Method. |
| `supersedes` | Assertion, Intent | Assertion, Intent | Earlier object replaced or superseded by this object. |
| `derived_from` | Observation | Observation | Source Observation used to derive another Observation. |

Relationships should use object identifiers rather than embedded objects.

This keeps objects independently serialisable while allowing the MethodMesh graph to be reconstructed from object references.

### Example

```json
{
  "relationships": {
    "entity": "entity:participant-001",
    "method": "method:height-measurement"
  }
}
```

## 7. Implementation Considerations

The JSON Object Model defines a canonical representation of MethodMesh objects for interoperability.

It does not prescribe implementation technology, storage architecture or transport protocols.

Implementations may:

- store objects in relational, document, graph or hybrid databases;
- exchange objects using REST, GraphQL, message queues, files or other protocols;
- extend objects through the `extensions` field;
- introduce additional object types consistent with the MethodMesh Conceptual Model.

Implementations should not alter the semantic meaning of canonical object types or relationships defined by this specification.

---

## 8. Conformance

An implementation conforms to the MethodMesh JSON Object Model if it:

- represents canonical MethodMesh concepts using the object structures defined in this specification;
- preserves object identity through stable identifiers;
- maintains explicit object relationships;
- preserves compatibility with the MethodMesh Conceptual Model, Registry specifications and Architecture Standard;
- supports extension without modification of the core object definitions.

Conformance does not require any particular programming language, database, messaging protocol or software framework.

---

## 9. Summary

The MethodMesh JSON Object Model provides a canonical JSON representation of the core MethodMesh concepts.

It bridges the gap between the conceptual architecture and software implementation by defining how MethodMesh objects are serialised for storage, exchange and processing.

The Object Model preserves the separation between:

- **Entities**, representing the things under study;
- **Observations**, representing scientific evidence;
- **Assertions**, representing scientific understanding;
- **Intents**, representing requested work; and
- **Methods**, representing repeatable procedures.

Together with the Registry specifications and Architecture Standard, the JSON Object Model provides the implementation foundation for interoperable MethodMesh applications and services.

# Appendix E. Research Intent Language - RIL (absorbed source v0.03)

## Abstract

The Research Intent Language (RIL) is a platform-independent language for requesting research operations.

Rather than describing how an operation should be performed, RIL describes **what** should happen, **when** it should occur, **where** it should occur, **how** execution should be governed, and **what result** should be returned.

RIL forms the interoperability layer of the MethodMesh platform. It provides a common contract between research workflows, applications, services and the MethodMesh execution engine, allowing research operations to be expressed independently of programming language, operating system or transport mechanism.

The language is intentionally declarative, human-readable and machine-parseable.

---

## 1. Introduction

MethodMesh is a platform for executing digital research workflows.

The platform separates research execution into a number of complementary layers, each with a distinct responsibility.

The Architecture Standard (AS1.00) defines the internal execution model of MethodMesh.

The Research Intent Language (RIL) defines the external language used to request research operations.

Future specifications, including the Protocol Definition Language (PDL), will define workflow orchestration and protocol execution.

Together these specifications provide a platform-independent framework for digital research.

```
      RIL (Research Intent Language)

                 WHAT

                 WHEN

                WHERE

                 HOW

                RESULT

                  ↓

                Action

                Intent

               Resource

                 Type

              Parameters
                  ↓

           MethodMesh Runtime

                  ↓

             Provenance
```

## 2. Definitions

The following definitions apply throughout this specification.

### 2.1 Action

An **Action** is the smallest executable unit within a RIL request.

Each action represents a single research operation and is executed independently.

Actions may be chained together to form more complex workflows.

---

### 2.2 Intent

An **Intent** is the verb describing the operation to be performed.

Examples include:

- measure
- capture
- ask
- verify
- retrieve
- submit

The complete vocabulary of permitted intents is defined by the **Core Verbs Specification**.

---

### 2.3 Resource

A **Resource** is the entity upon which an intent operates.

Resources represent research entities, system entities or external objects.

Examples include:

- participant
- sample
- image
- device
- protocol
- dataset
- notification

The complete vocabulary of resources is defined by the **Core Resources Specification**.

---

### 2.4 Type

A **Type** refines the meaning of an intent, a resource, or both.

Types provide additional specificity without changing the underlying intent.

Examples include:

- thermal
- fingerprint
- temperature
- QR
- enrolled

The complete vocabulary of types is defined by the **Core Types Specification**.

---

### 2.5 Parameter

A **Parameter** is a named configuration value associated with an action.

Parameters modify the behaviour of an action without changing its semantic meaning.

Examples include:

- duration
- accuracy
- timeout
- cadence
- resolution

Parameter definitions are specific to individual intents, resources or types.

---

### 2.6 Policy

A **Policy** defines a constraint governing execution.

Policies specify how MethodMesh should execute an action, including execution behaviour, validation requirements, authentication, storage and error handling.

Policies do not alter the meaning of an action.

---

### 2.7 Signal

A **Signal** is a discrete observation generated by a Method, Device Service, the operating system, or another component of MethodMesh.

Signals represent changes in state that may be consumed by actions, workflows or execution policies.

Examples include:

- NFC tag detected
- fingerprint verified
- GPS updated
- battery level changed
- motion detected
- workflow completed

Signals are defined by the Architecture Standard (AS1.00).

---

### 2.8 Trigger

A **Trigger** is a temporal condition that initiates execution.

Triggers evaluate one or more signals and begin execution when defined conditions become true.

Examples include:

- NFC tag detected
- battery level > 20%
- previous action completed
- scheduled time reached
- motion detected

Triggers are defined within the **WHEN** section of a RIL request.

---

### 2.9 Provenance

**Provenance** is the record describing how a result was produced.

Provenance may include execution history, timestamps, validation outcomes, authentication events, protocol deviations, environmental context and other information required to support reproducibility, traceability and audit.

MethodMesh records provenance independently of whether provenance is returned to the calling application.

### 2.10 Request

A **Request** is the complete unit of work submitted to MethodMesh.

A request consists of one or more actions together with their temporal, spatial, execution and result specifications.

Every request is composed of five sections:

- WHAT
- WHEN
- WHERE
- HOW
- RESULT

---

## 3. Scope

This specification defines the semantics of the Research Intent Language.

Specifically, it defines:

- the conceptual model of a RIL request;
- the responsibilities of each section of a request;
- the execution model;
- the action model;
- provenance behaviour;
- transport independence;
- implementation conformance.

This specification does **not** define:

- JSON syntax;
- Android Intent structures;
- REST endpoints;
- SDK interfaces;
- platform-specific implementation details.

These are defined by separate binding specifications.

---

## 4. Relationship to the MethodMesh Platform

MethodMesh is composed of a family of complementary specifications.

```text
Research Protocol
        ↓
Protocol Definition Language (PDL)
        ↓
MethodMesh Orchestrator
        ↓
Research Intent Language (RIL)
        ↓
Architecture Standard (AS1.00)
        ↓
Platform Runtime
        ↓
Android • iOS • Desktop • Server • Embedded
```

Each layer has a single responsibility.

| Layer | Responsibility |
|--------|----------------|
| Research Protocol | Defines the scientific protocol. |
| PDL | Defines workflow behaviour. |
| MethodMesh Orchestrator | Executes protocol workflows. |
| RIL | Defines research operations. |
| AS1.00 | Executes research operations. |
| Platform Runtime | Provides operating-system services. |

The specifications are intentionally independent.

Changes to one specification should require minimal or no changes to the others.

---

## 5. Purpose

MethodMesh is an execution engine for research workflows.

RIL is the language used to request work from that engine.

Every RIL request answers five questions.

| Question | Responsibility |
|----------|----------------|
| **What** | What operations should be performed? |
| **When** | Under what temporal conditions should they execute? |
| **Where** | Under what spatial or contextual constraints should they execute? |
| **How** | How should execution be governed? |
| **Result** | What should be returned to the caller? |

These five concepts form the semantic foundation of the language.

Everything within RIL exists to answer one of these five questions.

---

## 6. Design Philosophy

The Research Intent Language follows several fundamental design principles.

### Declarative

Requests describe the desired outcome rather than the implementation steps required to achieve it.

For example:

> Measure GPS position with an accuracy of 10 metres.

rather than:

> Enable GPS, collect fixes every second until accuracy is less than 10 metres, then stop.

MethodMesh determines how the requested outcome is achieved.

---

### Platform Independent

RIL describes research operations rather than operating-system APIs.

The same request should execute consistently across Android, iOS, desktop and server implementations.

---

### Transport Independent

RIL is independent of transport mechanism.

The same request may be conveyed using Android Intents, HTTP APIs, QR codes, NFC, deep links, audio signalling or future transports without changing its meaning.

---

### Human Readable

Requests should be understandable by researchers without specialist programming knowledge.

---

### Machine Parseable

Requests shall have a deterministic representation suitable for automated execution.

---

### Provenance by Design

Execution provenance is an integral part of MethodMesh.

All actions may generate provenance.

Callers determine how much provenance is returned.

---

### Stable Vocabulary

RIL defines deliberately small and stable vocabularies of intents, resources and types.

New functionality should normally be introduced through new resources, types, policies or modules rather than by creating additional intents.

---

### Orthogonality

RIL separates distinct concepts into independent components.

These include:

- intents;
- resources;
- types;
- parameters;
- execution context;
- execution policy.

Each concept has a single responsibility and should evolve independently.

---

### Composability

Complex workflows are created by chaining simple actions.

---

### Extensibility

The language shall be extensible without breaking existing requests.

---

## 7. Conceptual Model

Every RIL request consists of five orthogonal sections.

```text
WHAT
↓
WHEN
↓
WHERE
↓
HOW
↓
RESULT
```

Each section has exactly one responsibility.

| Section | Responsibility |
|----------|----------------|
| WHAT | Defines the requested actions. |
| WHEN | Defines temporal behaviour. |
| WHERE | Defines spatial and contextual constraints. |
| HOW | Defines execution policies. |
| RESULT | Defines the information returned to the caller. |

Changing one section must not alter the semantics of the others.

This separation is fundamental to the design of the language.

### The WHAT Grammar

The WHAT section itself follows a simple grammar.

```text
WHAT
↓
Action
↓
Intent
↓
Resource
↓
Type
↓
Parameters
```

Each component has a distinct responsibility.

| Component | Responsibility |
|-----------|----------------|
| Action | A single executable operation. |
| Intent | The operation to perform (verb). |
| Resource | The entity operated upon (noun). |
| Type | Refines the meaning of the intent, the resource, or both. |
| Parameters | Configuration values controlling execution. |

This grammar allows MethodMesh to express complex behaviour while maintaining a small and stable language.

---
## 8. Language Grammar
```
Request
↓
WHAT
WHEN
WHERE
HOW
RESULT
```

```
WHAT
↓
Action+
↓
Intent
↓
Resource+
↓
Type?
↓
Parameters*
```
```
* + = one or more
* * = zero or more
* ? = optional
```

---



---

### Separation of Concerns

RIL separates actions from their execution context.

The **WHAT** section defines *what* should happen.

The **WHEN**, **WHERE** and **HOW** sections define the temporal, spatial and execution context in which those actions should occur.

The **RESULT** section defines the information returned to the caller.

This separation of concerns is fundamental to the design of the language.


## 9. WHAT

The WHAT section defines the research operations requested of MethodMesh.

It describes what work should be performed independently of when, where or how that work is executed.

The WHAT section consists of one or more ordered actions.

---

### 9.1 Actions

An action is the fundamental executable unit of RIL.

Each action represents a single research operation.

Each action consists of:

- an intent;
- one or more resources;
- an optional type;
- optional parameters;
- optional execution metadata.

Each action SHOULD have a single responsibility.

Complex behaviour SHOULD be expressed by chaining multiple actions rather than creating specialised compound actions.

---

### 9.2 Intents

The intent defines the operation to perform.

An intent is a verb describing a fundamental research operation.

Typical examples include...

```text
measure

capture

scan

identify

verify

retrieve

submit
```

The complete vocabulary of permitted intents is defined by the Core Verbs Specification.

Implementations MUST NOT invent new intents without extending that specification.

---

### 9.3 Resources

Resources are the entities upon which intents operate.

Typical examples include...

```text
participant

sample

household

visit

protocol

workflow

timeline

dataset

image

device

location

notification
```

Some intents operate on a single resource.

Others naturally involve multiple resources.

For example:

```text
link

participant

household
```

or

```text
compare

dataset A

dataset B
```

---

### 9.4 Types

Types refine the meaning of an intent, a resource, or both.

Typical examples include...

```text
measure

resource = environment

type = temperature
```

```text
capture

resource = image

type = thermal
```

```text
retrieve

resource = participant

type = enrolled
```

New functionality SHOULD normally be introduced through new types rather than new intents.

---

### 9.5 Parameters

Parameters provide action-specific configuration.

Typical examples include...

- accuracy;
- duration;
- cadence;
- timeout;
- units;
- limits;
- resolution.

Parameter definitions are resource and type specific.

Unknown parameters SHOULD be ignored unless declared mandatory by the implementation.

---

### 9.6 Action Chains

Actions execute sequentially by default.

Outputs produced by one action may be consumed by subsequent actions.

Example:

```text
scan
↓
identify
↓
verify
↓
ask
↓
measure
↓
submit
```

Complex workflows SHOULD be composed from small reusable actions.

---

### 9.7 Inputs and Outputs

Each action may:

- consume outputs from previous actions;
- produce outputs for subsequent actions;
- return outputs directly to the caller.

The mechanism used to bind outputs between actions is implementation-independent.

Concrete bindings are defined by transport specifications.

---

### 9.8 Execution Order

Unless otherwise specified:

- actions execute sequentially;
- later actions begin only after earlier actions complete successfully;
- failures terminate execution.

Alternative behaviour is defined within the HOW section.

---

### 9.9 Atomicity

Each action is considered atomic.

MethodMesh SHOULD either:

- complete the action successfully; or
- report failure.

Partial completion SHOULD NOT occur unless explicitly permitted by execution policy.

---

### 9.10 Action Identity

Each action SHOULD have a stable internal identifier throughout execution.

Action identifiers support:

- provenance;
- logging;
- error reporting;
- dependency resolution;
- result mapping.

Action identifiers are implementation details and need not be exposed to callers.

---

### Informative Note

RIL follows a deliberately simple linguistic model.

- The **intent** is the verb.
- The **resource** is the noun.
- The **type** refines the resource or operation.
- **Parameters** configure execution.

Everything else belongs elsewhere in the language:

- **WHEN** defines temporal behaviour.
- **WHERE** defines spatial constraints.
- **HOW** defines execution policy.
- **RESULT** defines the information returned to the caller.

Keeping these concerns separate allows the language to remain compact, extensible and easy to understand while supporting a wide variety of research workflows.

## 10. WHEN

The **WHEN** section defines the temporal behaviour of a RIL request.

It specifies when actions become eligible for execution, what events initiate execution, how frequently execution should occur, and under what conditions execution should terminate.

The WHEN section governs **time**, not location or execution policy.

---

### 10.1 Temporal Model

The temporal model consists of five independent concepts.

```text
Activation
↓
Schedule
↓
Trigger
↓
Cadence
↓
Completion
```

Each concept has a single responsibility.

| Component | Responsibility |
|----------|----------------|
| Activation | How execution begins. |
| Schedule | When execution is eligible to occur. |
| Trigger | Events that initiate execution. |
| Cadence | How frequently execution repeats. |
| Completion | When execution ends. |

---

### 10.2 Activation

Activation defines how execution begins.

Supported activation modes include:

- immediate
- manual
- scheduled
- triggered
- continuous

Examples:

```text
immediate
```

```text
manual
```

```text
after previous_action
```

---

### 10.3 Schedule

Schedules define when execution is permitted.

Typical examples include...

- specific date
- specific time
- recurring schedule
- relative time
- protocol day
- visit number

Examples:

```text
day 7
```

```text
every Monday
```

```text
08:00 daily
```

---

### 10.4 Triggers

Triggers initiate execution when one or more conditions become true.

Triggers are signal-based.

Signals may originate from:

- device services;
- methods;
- previous actions;
- workflow state;
- external requests.

Typical examples include...

```text
signal
    motion.detected
```

```text
signal
    nfc.tag_present
```

```text
signal
    bluetooth.rssi > -60
```

```text
signal
    wifi.connected
```

```text
signal
    battery.level > 20
```

```text
signal
    sound.level > 80 dB
```

```text
signal
    previous_action.completed
```

Multiple trigger conditions MAY be combined according to implementation policy.

---

### 10.5 Cadence

Cadence specifies how frequently observations occur.

Examples:

```text
every 5 minutes
```

```text
every second
```

Cadence is independent of duration.

---

### 10.6 Duration

Some actions execute over a period of time.

Examples:

```text
10 hours
```

```text
30 seconds
```

---

### 10.7 Completion

Completion defines when execution terminates.

Completion conditions include:

- duration reached;
- required accuracy achieved;
- target count reached;
- workflow completed;
- participant cancelled;
- timeout exceeded.

---

### 10.8 Design Principles

WHEN defines temporal behaviour only.

It MUST NOT define:

- spatial constraints;
- execution policy;
- returned information.

These are defined separately by WHERE, HOW and RESULT.

---

### Informative Note

The same action may execute:

- immediately;
- tomorrow morning;
- every five minutes;
- when a participant scans an NFC tag;
- whenever motion is detected;
- until ten hours have elapsed.

The action itself does not change.

Only its temporal behaviour changes.

---

## 11. WHERE

The **WHERE** section defines the spatial constraints under which a RIL request may execute.

WHERE answers one question:

> **Where may this action execute?**

It does not describe time, execution policy or device capability.

---

### 11.1 Spatial Relationships

RIL defines a small set of geometric relationships.

| Relationship | Description |
|--------------|-------------|
| inside | Execute only inside a region. |
| outside | Execute only outside a region. |
| within_distance | Execute within a specified distance of an object or location. |
| beyond_distance | Execute only beyond a specified distance. |

These relationships are implementation-independent.

---

### 11.2 Spatial Objects

Spatial relationships operate on one or more spatial objects.

Typical examples include...

- point
- polygon
- circle
- study site
- clinic
- participant home
- household
- healthcare facility
- named region

---

### 11.3 Relative Location

Relationships may reference dynamic objects.

Typical examples include...

```text
within_distance

5 m

participant
```

```text
inside

household
```

```text
inside

study_site
```

---

### 11.4 Spatial Quality

Spatial requests may specify minimum positioning quality.

Typical examples include...

- horizontal accuracy;
- vertical accuracy;
- confidence radius.

Required positioning quality is an execution policy and is therefore defined in the HOW section.

---

### 11.5 Constraint Evaluation

Spatial constraints evaluate to one of three states.

- satisfied
- not satisfied
- unknown

Unknown states include:

- location unavailable;
- positioning unavailable;
- insufficient positioning quality.

---

### 11.6 Constraint Behaviour

When spatial constraints are not satisfied, MethodMesh may:

- wait;
- retry;
- request override;
- terminate execution.

The selected behaviour is defined in the HOW section.

---

### 11.7 Design Principles

WHERE defines spatial relationships only.

It MUST NOT define:

- execution policy;
- temporal behaviour;
- returned information.

---

### Informative Note

Typical examples include...

```text
inside study_site
```

```text
inside participant_home
```

```text
within_distance 10 m of participant
```

```text
outside exclusion_zone
```

These constraints describe where execution is permitted.

Signals such as Wi-Fi connectivity, Bluetooth signal strength, battery level and NFC detection are not spatial relationships and are therefore represented as trigger conditions within the WHEN section.

---

## 12. HOW

The **HOW** section defines the execution constraints governing a RIL request.

Execution constraints determine how MethodMesh performs the requested action, without changing the action itself.

The HOW section governs execution only.

It does not define:

- what action is requested;
- when execution occurs;
- where execution occurs;
- what information is returned.

---

### 12.1 Execution Model

Execution constraints are organised into four independent groups.

```text
Requirements

↓

Execution

↓

Interaction

↓

Outcomes
```

Each group has a single responsibility.

| Group | Responsibility |
|------|----------------|
| Requirements | Conditions that must be satisfied before execution. |
| Execution | Rules governing how execution proceeds. |
| Interaction | How users participate in execution. |
| Outcomes | What should happen after execution. |

---

## 12.2 Requirements

Requirements define prerequisites for execution.

If requirements are not satisfied, execution behaviour is determined by the configured execution policies.

Requirement policies include:

- Permission
- Authentication
- Validation
- Device
- Connectivity

#### Permission Policy

Examples:

- request automatically;
- explain requirement;
- open system settings;
- fail immediately.

---

#### Authentication Policy

Examples:

- fingerprint;
- PIN;
- facial recognition;
- operator authentication;
- participant confirmation.

---

#### Validation Policy

Defines minimum acceptance criteria.

Examples:

- GPS accuracy < 5 m;
- image resolution;
- minimum recording duration;
- barcode checksum;
- signal quality.

---

#### Device Policy

Examples:

- NFC required;
- camera required;
- microphone required;
- battery > 20%;
- charging required.

---

#### Connectivity Policy

Examples:

- online required;
- offline permitted;
- Wi-Fi preferred;
- cellular permitted.

---

## 12.3 Execution

Execution policies govern how actions are performed.

#### Execution Policy

Examples:

- timeout;
- retries;
- retry interval;
- sequential;
- parallel;
- stop on first error;
- continue on failure.

---

#### Acquisition Policy

Defines how observations are acquired.

Typical examples include...

- first valid;
- stable value;
- average;
- median;
- rolling average;
- maximum;
- minimum.

Applies equally to measurements, media capture and sensor observations.

---

#### Sampling Policy

Defines sampling behaviour for repeated observations.

Typical examples include...

- fixed interval;
- adaptive interval;
- event-driven;
- burst sampling.

---

## 12.4 Interaction

Interaction policies define how users participate in execution.

#### Actor Policy

Examples:

- participant;
- operator;
- supervised;
- unattended.

---

#### User Interface Policy

Examples:

- show progress;
- hide progress;
- allow cancel;
- disable cancel;
- allow retry;
- require confirmation;
- fullscreen;
- background execution.

---

#### Accessibility Policy

Examples:

- high contrast;
- large controls;
- voice prompts;
- vibration.

---

## 12.5 Outcomes

Outcome policies define what happens following execution.

#### Storage Policy

Examples:

- temporary;
- persistent;
- encrypted;
- retain until submission;
- retain until expiry.

---

#### Provenance Policy

Examples:

- record locally only;
- return summary;
- return full provenance;
- include timestamps;
- include execution history.

---

#### Override Policy

Examples:

- never allow;
- require reason;
- require supervisor approval;
- continue with warning.

Protocol deviations SHOULD be included within provenance.

---

#### Error Policy

Examples:

- retry;
- abort;
- skip;
- continue;
- request operator decision.

---

#### Security Policy

Examples:

- encrypt outputs;
- signed execution;
- trusted caller only;
- secure transport required.

---

### 12.6 Design Principles

Execution constraints modify execution behaviour only.

They MUST NOT redefine:

- requested actions;
- temporal behaviour;
- spatial constraints;
- returned information.

Implementations MAY introduce additional policy groups provided they preserve the conceptual model.

---

### Informative Note

The action

capture
resource = image
type = thermal

may execute under many different execution constraints.

For example:

- fingerprint authentication;
- GPS accuracy below 5 metres;
- background execution;
- retries on failure;
- encrypted local storage;
- return full provenance.

The requested action remains identical.

Only the execution constraints change.

---

## 13. RESULT

The **RESULT** section defines the information returned to the caller following execution.

It specifies what outputs should be returned and the level of detail required.

The RESULT section governs returned information only.

It does not influence how execution occurs.

---

### 13.1 Result Model

Results are organised into five independent components.

```text
Status

↓

Data

↓

Provenance

↓

Metadata

↓

Diagnostics
```

Each component has a single responsibility.

| Component | Responsibility |
|-----------|----------------|
| Status | Whether execution succeeded. |
| Data | Requested outputs. |
| Provenance | How those outputs were produced. |
| Metadata | Execution identifiers and descriptive information. |
| Diagnostics | Errors, warnings and protocol deviations. |

---

### 13.2 Status

Status describes the overall outcome of execution.

Typical values include:

- success
- partial_success
- failed
- cancelled
- skipped
- timed_out

Implementations MAY define additional status values.

---

### 13.3 Data

Data are the primary outputs requested by the caller.

Data may include:

- scalar values;
- text;
- media;
- files;
- vectors;
- traces;
- time series;
- structured objects.

The caller defines which outputs should be returned.

Example

```text
return

temperature

participant_id

photo
```

---

### 13.4 Provenance

Provenance records how results were obtained.

MethodMesh records provenance independently of whether it is returned.

Callers specify how much provenance should be returned.

Typical levels include:

- none;
- summary;
- full.

Returned provenance MAY include:

- timestamps;
- execution history;
- authentication events;
- operator identity;
- signals;
- validation results;
- overrides;
- protocol deviations.

Example

```text
provenance

summary
```

---

### 13.5 Metadata

Metadata describe the execution rather than the research data.

Typical examples include...

- execution identifier;
- request identifier;
- workflow identifier;
- protocol identifier;
- duration;
- software version;
- method version.

Metadata SHOULD remain stable across implementations where possible.

---

### 13.6 Diagnostics

Diagnostics describe problems encountered during execution.

Typical examples include...

- errors;
- warnings;
- retries;
- validation failures;
- unmet requirements;
- skipped actions.

Diagnostics SHOULD provide sufficient information for reproducibility and debugging.

---

### 13.7 Output Mapping

Callers define how returned values are mapped into the receiving system.

Example

```text
temperature

↓

body_temperature_c
```

```text
execution_id

↓

methodmesh_execution_id
```

Output mappings are transport-specific and are therefore defined by binding specifications.

---

### 13.8 Data Shapes

Returned data may have different structures.

Typical examples include...

- scalar;
- list;
- object;
- vector;
- trace;
- time series;
- media.

Example

```text
temperature

scalar
```

```text
accelerometer

time series
```

```text
photo

media
```

---

### 13.9 Design Principles

The RESULT section defines returned information only.

It MUST NOT redefine:

- requested actions;
- temporal behaviour;
- spatial constraints;
- execution behaviour.

MethodMesh SHOULD separate returned research data from provenance and execution metadata.

---

### Informative Note

The same action may produce very different results depending upon caller requirements.

For example:

```text
measure

resource = environment

type = temperature
```

may return:

- only the temperature value;
- the temperature and timestamp;
- the temperature with full provenance;
- the complete execution record including validation, authentication and diagnostics.

The requested action remains identical.

Only the returned information differs.

# Appendix F. RIL Core Verbs (absorbed source v0.02)

### Core Verbs v0.02

---

## 1. Purpose

The Research Intent Language defines the canonical verbs used to express requests for action within MethodMesh.

RIL sits in the orchestration layer of the MethodMesh conceptual model.

An Intent requests one or more Methods.

Methods produce Observations.

Observations may support Assertions.

Assertions describe Entities.

RIL therefore does not define scientific knowledge directly.

It defines the action language through which research activities are requested, coordinated and executed.

The Core Verbs Registry defines the stable vocabulary of verbs recognised by RIL.

New functionality should normally be introduced by defining new types, targets, parameters or policies rather than inventing new verbs.

## 2. The Role of Core Verbs

Core verbs express what a user, system or Method is asking MethodMesh to do.

They are part of the orchestration layer rather than the scientific knowledge model.

RIL verbs do not themselves create scientific understanding.

They request actions that may lead to Method execution.

Methods may then produce Observations.

Observations may support Assertions.

Assertions describe Entities.

```text
Intent
    requests
Method
    produces
Observation
    may support
Assertion
    describes
Entity
```

Within the MethodMesh conceptual model:

- Intents express requested action.
- Core verbs define the canonical action language.
- Methods perform the requested work.
- Observations, Assertions and Entities remain part of the scientific knowledge model.

RIL therefore separates the language of action from the language of scientific understanding.

## 3. Design Principles

The RIL Core Verbs Registry follows the following principles.

### Minimal

The core verb vocabulary should remain as small as possible.

New capabilities should normally be expressed through targets, parameters, policies or methods rather than by introducing additional verbs.

---

### Consistent

Each core verb should have a single, well-defined meaning.

A verb should not perform different conceptual operations depending on context.

---

### Composable

Complex research activities should be expressed by combining multiple simple intents rather than creating increasingly specialised verbs.

---

### Domain-independent

Core verbs should remain applicable across all scientific disciplines.

They describe actions rather than discipline-specific concepts.

---

### Human-readable

RIL statements should be understandable by researchers without requiring knowledge of implementation details.

The language should resemble ordinary scientific instruction wherever practical.

---

### Machine-interpretable

Every core verb should possess a precise operational meaning that can be interpreted consistently by MethodMesh.

---

### Extensible

The Core Verbs Registry provides a stable foundation upon which higher-level domain vocabularies may be constructed without modifying the core language itself.

## 4. Core Verb Registry

The RIL Core Verb Registry defines the stable vocabulary of actions recognised by MethodMesh.

Each verb represents a single conceptual operation.

The meaning of a verb is independent of the Entity, Method or scientific discipline to which it is applied.

Additional behaviour is expressed through targets, parameters, policies and composition rather than by introducing new verbs.

Each registry entry contains the following fields.

| Field | Description |
|--------|-------------|
| **Verb** | Canonical RIL verb |
| **Purpose** | Conceptual meaning of the verb |
| **Typical Target** | Entity, Method, Observation, Assertion or other MethodMesh object |
| **Parameters** | Common parameters accepted by the verb |
| **Result** | Expected outcome of successful execution |
| **Examples** | Informative examples |

The Core Verb Registry is descriptive rather than prescriptive.

It defines the meaning of each verb independently of any particular implementation.

The following sections define the canonical RIL verbs recognised by MethodMesh.

## 5. Core Verb Definitions

Each RIL core verb is defined using a common structure.

| Field | Description |
|--------|-------------|
| **Verb** | Canonical RIL verb |
| **Purpose** | Conceptual meaning of the verb |
| **Behaviour** | Expected behaviour when executed |
| **Typical Targets** | Common MethodMesh objects acted upon |
| **Typical Parameters** | Common parameters accepted |
| **Result** | Expected outcome |
| **Examples** | Informative examples |

The following sections define the canonical RIL verbs.

---

### CREATE

**Purpose**

Create a new MethodMesh object.

**Behaviour**

Creates a new object of the requested type and returns its identifier.

**Typical Targets**

- Entity
- Method
- Observation
- Assertion
- Project
- Dataset

**Typical Parameters**

- Type
- Parent
- Metadata

**Result**

A new object exists within MethodMesh.

**Examples**

```ril
CREATE ENTITY Person
CREATE PROJECT "Malaria Study"
```

---

### OBSERVE

...

---

### MEASURE

...

## 6. Composition

Complex research activities should be expressed through combinations of simple verbs rather than introducing additional specialised verbs.

Examples...

---

## 7. Summary

The RIL Core Verbs Registry defines the stable action vocabulary of MethodMesh.

Core verbs express intent.

Methods execute intent.

Scientific knowledge remains represented through Entities, Observations and Assertions.

The core verb vocabulary should remain stable and minimal.

# Appendix G. Entity Registry (absorbed source v0.02)

## 1. Purpose

The Entity Registry defines the canonical vocabulary used by MethodMesh to represent the things that become the subject of scientific research.

Entities form the foundation of the MethodMesh knowledge model.

Observations provide evidence concerning Entities.

Assertions describe Entities.

This registry defines the classes of Entities recognised by MethodMesh.

It does not prescribe implementation, storage technology or execution behaviour.

## 2. The Role of Entities

Research begins with entities.

An Entity represents a distinct thing that exists, has existed, may exist, or may be conceived within the scope of scientific enquiry.

Entities form the foundation of the MethodMesh knowledge model.

Research seeks to understand Entities by making observations and developing evidence-supported assertions concerning them.

```text
                Entity
             (the thing)

                   ▲
             described by

              Assertion

                   ▲
             supported by

             Observation
```

Within the MethodMesh conceptual model:

- Entities are the subjects of research.
- Observations provide evidence concerning Entities.
- Assertions describe Entities.
- Methods obtain Observations concerning Entities.

Entities exist independently of the observations or assertions made about them.

MethodMesh therefore represents Entities separately from the scientific knowledge accumulated about them.

## 3. Definition

An Entity is defined as:

> **A distinct thing that exists, has existed, may exist, or may be conceived, and which may become the subject of scientific observation, description, measurement or reasoning.**

Entities possess identity independently of any observations or assertions made about them.

MethodMesh represents Entities separately from the scientific knowledge accumulated about them.

Entities may exist in one of three Modes:

- Physical
- Digital
- Conceptual

Entities may possess one or more Traits describing their characteristics.

Entities may become the subject of one or more Observations.

One or more Assertions may describe an Entity.

Entities participate in the MethodMesh knowledge model by serving as the subjects about which scientific understanding is developed.

## 4. Design Principles

The Entity Registry follows the following principles.

### Reality

Entities exist independently of the observations or assertions made about them.

MethodMesh represents Entities rather than creating them.

---

### Identity

Every Entity possesses a persistent identity that distinguishes it from every other Entity.

Identity is independent of names, labels or descriptions.

---

### Entity-centred

Research begins with Entities.

Observations provide evidence concerning Entities.

Assertions describe Entities.

Scientific understanding develops by accumulating evidence-supported assertions about Entities.

---

### Mode-independent

Entities may exist in different Modes without changing their conceptual identity.

MethodMesh currently recognises three Entity Modes:

- Physical
- Digital
- Conceptual

Mode describes how an Entity exists rather than what it is.

---

### Observable

An Entity is capable of becoming the subject of scientific observation, description, measurement or reasoning.

Not every Entity can be observed directly, but every Entity may become the subject of scientific investigation.

---

### Extensible

The Entity Registry defines a stable conceptual framework capable of representing entities from any scientific discipline.

New Entity types may be added without modification of the underlying conceptual model.

---

### Implementation-independent

The conceptual definition of an Entity is independent of programming language, storage technology or software architecture.

The same Entity model may be represented using relational databases, graph databases, document stores or other implementation technologies.

## 5. Registry Entry Model

Each Entity definition within the Entity Registry follows a common structure.

The registry defines the canonical characteristics of each Entity class rather than individual instances.

Each registry entry contains the following fields.

| Field | Description |
|--------|-------------|
| **Name** | Canonical Entity name |
| **Description** | Short definition |
| **Typical Mode** | Typical Entity Mode (Physical, Digital or Conceptual) |
| **Typical Status** | Typical lifecycle state (optional) |
| **Typical Traits** | Common characteristics associated with the Entity |
| **Common Assertions** | Assertions frequently used to describe the Entity (informative only) |
| **Examples** | Informative examples |

The Registry Entry Model is descriptive rather than prescriptive.

It defines the common characteristics of an Entity class without restricting how individual Entities may be represented within specific research projects.

Research projects may extend Entity definitions with additional Traits, Assertions or implementation-specific metadata provided these extensions remain consistent with the MethodMesh conceptual model.

## 6. Canonical Entity Types

The Entity Registry defines a canonical vocabulary of Entity types that may become the subject of scientific research.

These definitions provide a common conceptual language across disciplines while remaining sufficiently general to support extension within individual research projects.

The categories described below are informative rather than restrictive.

An individual Entity belongs to one canonical Entity type.

Entity types may share common Traits, participate in similar Assertions and be investigated using similar Methods.

The following sections define the current canonical Entity types recognised by MethodMesh.

## 7. Relationships

Entities occupy the central position within the MethodMesh knowledge model.

They participate in the conceptual model as follows.

```text
              Entity
                 ▲
          described by
                 │
            Assertion
                 ▲
          may be supported by
                 │
           Observation
                 ▲
          produced by
                 │
              Method
```

An Entity may be described by zero, one or many Assertions.

An Assertion may describe one or more Entities.

An Entity may become the subject of zero, one or many Observations.

Methods obtain Observations concerning Entities.

MethodMesh preserves these relationships together with their associated provenance.

---

## 8. Open Questions

The following areas remain under consideration.

- Should additional Entity Modes be recognised in future versions?
- Should the canonical Entity taxonomy evolve through extension registries or revision of the core registry?
- Which Traits should remain universal and which should be domain-specific?
- Should Entity lifecycle states become a separate registry?

---

## 9. Summary

Entities represent the things that become the subject of scientific research.

They exist independently of observations, assertions and scientific interpretation.

MethodMesh represents Entities separately from the knowledge accumulated about them.

Methods obtain Observations concerning Entities.

Observations may support Assertions.

Assertions describe Entities.

Together these concepts provide the foundation of the MethodMesh knowledge model.

# Appendix H. Observation Registry (absorbed source v0.01)

## 1. Purpose

The Observation Registry defines the canonical model used by MethodMesh to represent scientific evidence.

Observations are the evidential foundation of scientific knowledge.

They provide the evidence upon which assertions are made, tested and refined.

This registry defines what constitutes an Observation and how observations relate to the wider MethodMesh conceptual model.

---

## 2. The Role of Observations

MethodMesh distinguishes between three fundamental concepts.

```text
                Entity
             (the thing)

                   │
         described by claims

                   ▼

              Assertion
             (the claim)

                   ▲
        supported by evidence

                   │

            Observation
            (the evidence)
```

Methods obtain observations.

Observations may support Assertions.

Assertions describe entities.

Scientific understanding therefore emerges from evidence rather than from observations alone.

---

## 3. Definition

An Observation is defined as:

> **A timestamped record of evidence obtained through observation, measurement, computation or simulation concerning one or more Research Entities.**

Observations are evidence.

They are not scientific conclusions.

Observations may be direct, indirect, derived or simulated depending upon how they relate to the phenomenon being studied.

An Observation may represent a direct measurement, an indirect proxy, a derived quantity or a simulated output, provided its method and provenance are preserved.

---

## 4. Principles

The Observation Registry follows the following principles.

### Evidence

Observations provide evidence rather than interpretation.

### Method-based

Every Observation should originate from one or more Methods.

### Temporal

Observations occur at a specific point or interval in time.

### Reproducible

Equivalent methods applied under equivalent conditions should produce comparable observations.

### Persistent

Observations form part of the permanent scientific record.

### Independent

Observations remain valid independently of the assertions they support.

---

## 5. Observation Modes

Every Observation represents evidence concerning a phenomenon of interest.

Observation Mode describes how directly that evidence relates to the phenomenon being investigated.

The Observation Mode characterises the evidential pathway rather than the Observation itself.

MethodMesh currently recognises four Observation Modes.

---

### 5.1 Direct

A Direct Observation records the phenomenon of interest without requiring an intermediate proxy.

Examples include:

- Height measured using a tape measure.
- Weight measured using calibrated scales.
- Geographic coordinates obtained using GNSS.
- Molecule counts measured using digital PCR.

---

### 5.2 Indirect

An Indirect Observation records evidence through a measurable proxy.

The recorded value is an observation.

Interpretation is required to infer the underlying phenomenon.

Examples include:

- PCR cycle threshold (Ct).
- ELISA optical density.
- Blood pressure.
- Fluorescence intensity.
- Questionnaire response.
- Accelerometer counts.

Indirect observations remain observations.

Only their interpretation differs.

---

### 5.3 Derived

A Derived Observation is calculated from one or more existing observations using a defined method.

The resulting value remains evidence provided the derivation process is transparent and reproducible.

Examples include:

- Viral load estimated from Ct.
- Body Mass Index.
- Household wealth index.
- Composite clinical scores.
- Mean daily temperature.
- Risk scores.

Derived observations should retain links to the observations from which they were calculated.

---

### 5.4 Simulated

A Simulated Observation is generated by a computational model rather than direct interaction with the phenomenon.

Examples include:

- Forecast disease incidence.
- Climate projections.
- Agent-based simulation outputs.
- Counterfactual scenarios.

Simulated observations provide evidence within the assumptions of the generating model.

Their provenance should include the model, parameters and input observations.

## 6. Observation Metadata

Every Observation should be capable of recording the following metadata.

| Field | Description |
|--------|-------------|
| **Observation ID** | Unique identifier for the Observation |
| **Entity** | The Entity being observed |
| **Property** | The characteristic or phenomenon being observed |
| **Value** | The observed or computed value |
| **Data Type** | The representation of the Observation Content. |
| **Units** | Units of measurement where applicable |
| **Observation Mode** | Direct, Indirect, Derived or Simulated |
| **Method** | Method used to obtain the Observation |
| **Observation Source** |Person, instrument, software or system responsible for producing the Observation. |
| **Timestamp** | Time or interval during which the Observation was obtained |
| **Location** | Optional spatial context of the Observation |
| **Conditions** | Relevant environmental or experimental conditions |
| **Provenance** | Information describing origin and processing history |
| **Quality Indicators** | Optional indicators of quality, uncertainty or confidence |

Observation metadata should provide sufficient information to allow the Observation to be interpreted, reproduced and evaluated independently.

The minimum metadata required for any Observation are:

- Entity
- Property
- Observation Content
- Observation Mode
- Method
- Timestamp


## 7. Relationships

Observations participate in the MethodMesh conceptual model as follows.

```text
Method

    produces

Observation

    may support

Assertion

    describes

Entity
```

An Observation may support zero, one or many Assertions.

An Assertion may be supported by zero, one or many Observations.

Observations may also be used as inputs to the derivation of other Observations.

MethodMesh preserves these relationships together with their associated provenance.

## 8. Open Questions

The following areas remain under consideration.

- Should uncertainty be represented as Observation metadata or as a separate Observation?
- Should all quantitative observations include explicit uncertainty?
- Should Derived Observations retain explicit links to all source Observations?
- Should Observations be immutable once recorded?
- How should streaming or continuously updated Observations be represented?

## 9. Summary

Observations represent scientific evidence.

MethodMesh recognises four Observation Modes:

- Direct
- Indirect
- Derived
- Simulated

Observation Mode describes how the recorded evidence relates to the phenomenon being investigated.

Methods produce Observations.

Observations may support Assertions.

Assertions describe Entities.

Together these concepts provide the evidential foundation of the MethodMesh conceptual model.

# Appendix I. Assertion Registry (absorbed source v0.02)

## 1. Purpose

The Assertion Registry defines the canonical language used by MethodMesh to represent scientific understanding.

Assertions describe Entities.

They express the current scientific understanding of those Entities based upon available evidence.

Observations may support Assertions.

This registry defines the classes of Assertions recognised by MethodMesh.

It does not prescribe implementation, storage technology or execution behaviour.

## 2. The Role of Assertions

Research seeks to understand Entities.

This understanding is represented through Assertions.

An Assertion expresses a claim concerning one or more Entities.

Observations may provide evidence supporting those Assertions.

```text
                Entity
             (the thing)
                   ▲
             described by
              Assertion
                   ▲
          may be supported by
             Observation
```

Within the MethodMesh conceptual model:

- Assertions describe Entities.
- Assertions represent the current scientific understanding of those Entities.
- Observations may provide evidence supporting Assertions.
- Methods obtain Observations from which Assertions may be developed or refined.

Assertions do not represent immutable truth.

They represent the current state of scientific understanding based upon the available evidence.

MethodMesh therefore represents Assertions separately from both the Entities they describe and the Observations that may support them.

## 3. Definition

An Assertion is defined as:

> **A timestamped claim describing a characteristic, state or relationship concerning one or more Entities.**

Assertions represent scientific understanding rather than immutable truth.

They express what is currently understood about an Entity based upon the available evidence.

Assertions may be supported, strengthened, revised, superseded or withdrawn as additional Observations become available.

Assertions do not replace previous understanding.

Instead, MethodMesh preserves the evolution of scientific understanding through the accumulation of timestamped Assertions.

Assertions may describe:

- characteristics;
- states;
- relationships;
- classifications;
- interpretations.

Assertions participate in the MethodMesh knowledge model by describing Entities and linking scientific understanding to the Observations that may support it.

## 4. Design Principles

The Assertion Registry follows the following principles.

### Scientific

Assertions represent scientific understanding.

They describe what is currently understood about an Entity based upon the available evidence.

---

### Evidence-based

Assertions should be supported by one or more Observations wherever appropriate.

The strength of an Assertion depends upon the quality and quantity of the supporting evidence rather than the Assertion itself.

---

### Temporal

Assertions exist at a point in time.

Scientific understanding evolves through the creation of new Assertions rather than modification of previous Assertions.

MethodMesh preserves this historical record.

---

### Independent

Assertions are conceptually independent of the Observations that may support them.

An Assertion may be supported by multiple Observations.

An Observation may support multiple Assertions.

---

### Minimal

Each Assertion should express a single scientific claim.

Complex understanding should emerge from multiple Assertions rather than compound statements.

---

### Extensible

The Assertion Registry defines a stable conceptual framework capable of representing scientific understanding across disciplines.

New Assertion types may be added without modification of the underlying conceptual model.

---

### Implementation-independent

The conceptual definition of an Assertion is independent of programming language, storage technology or software architecture.

The same Assertion model may be represented using relational databases, graph databases, document stores or other implementation technologies.

## 5. Registry Entry Model

Each Assertion definition within the Assertion Registry follows a common structure.

The registry defines the canonical characteristics of each Assertion class rather than individual assertions recorded within research projects.

Each registry entry contains the following fields.

| Field | Description |
|--------|-------------|
| **Name** | Canonical Assertion name |
| **Description** | Short definition |
| **Assertion** | Human-readable statement expressed by the Assertion |
| **Source Entity Type** | Entity types from which the Assertion may originate |
| **Target** | Target Entity types or literal values described by the Assertion |
| **Evidence** | Typical Observation types that may support the Assertion |
| **Examples** | Informative examples |

The Registry Entry Model is descriptive rather than prescriptive.

It defines the common characteristics of an Assertion class without restricting how individual Assertions may be represented within specific research projects.

Research projects may extend Assertion definitions with additional metadata or domain-specific semantics provided these extensions remain consistent with the MethodMesh conceptual model.

## 6. Canonical Assertion Types

The Assertion Registry defines a canonical vocabulary of Assertion types used to represent scientific understanding within MethodMesh.

These definitions provide a common conceptual language for describing Entities across scientific disciplines while remaining sufficiently general to support extension within individual research projects.

The categories described below are informative rather than restrictive.

Each Assertion represents a single scientific claim concerning one or more Entities.

Assertion types may be supported by different forms of Observation and may be applied across multiple domains of research.

The following sections define the current canonical Assertion types recognised by MethodMesh.

## 7. Relationships

Assertions occupy the central position within the MethodMesh knowledge model.

They connect scientific understanding with both the Entities being studied and the Observations that provide supporting evidence.

```text
              Entity
                 ▲
          described by
                 │
            Assertion
                 ▲
       may be supported by
                 │
           Observation
                 ▲
          produced by
                 │
              Method
```

An Assertion may describe one or more Entities.

An Entity may be described by zero, one or many Assertions.

An Assertion may be supported by zero, one or many Observations.

An Observation may support zero, one or many Assertions.

MethodMesh preserves these relationships together with their associated provenance.

---

## 8. Open Questions

The following areas remain under consideration.

- Should confidence be represented as part of an Assertion or separately from the Assertion itself?
- Should MethodMesh define a canonical vocabulary for common scientific Assertions?
- How should conflicting Assertions concerning the same Entity be represented?
- Should assertions always retain explicit links to their supporting Observations?

---

## 9. Summary

Assertions represent scientific understanding.

They describe the characteristics, states, relationships and interpretations associated with one or more Entities.

Assertions do not represent immutable truth.

They represent the current state of scientific understanding based upon the available evidence.

Methods produce Observations.

Observations may support Assertions.

Assertions describe Entities.

Together these concepts provide the knowledge layer of the MethodMesh conceptual model.

# Appendix J. Intent Registry (absorbed source v0.02)

## 1. Purpose

The Intent Registry defines the canonical vocabulary used by MethodMesh to represent requested actions.

An Intent expresses what a user, application or automated system wishes MethodMesh to do.

Intent belongs to the orchestration layer of the MethodMesh conceptual model.

An Intent requests one or more Methods.

Methods produce Observations.

Observations may support Assertions.

Assertions describe Entities.

The Intent Registry defines the canonical Intent vocabulary recognised by MethodMesh.

It does not prescribe implementation, execution behaviour or transport mechanisms.

## 2. The Role of Intent

Research begins with an intention to perform work.

Within MethodMesh, that intention is represented as an Intent.

An Intent expresses a requested action.

It does not itself perform work or create scientific knowledge.

Instead, an Intent requests one or more Methods.

Methods perform the requested work.

Methods may produce Observations.

Observations may support Assertions.

Assertions describe Entities.

```text

Intent

    requests

Method

    produces

Observation

    may support

Assertion

    describes

Entity

```

Within the MethodMesh conceptual model:

- Intent expresses requested action.

- Methods execute requested work.

- Observations provide scientific evidence.

- Assertions represent scientific understanding.

- Entities are the subjects of scientific investigation.

MethodMesh therefore separates orchestration from scientific knowledge.

Intent belongs to the orchestration layer.

Entities, Observations and Assertions belong to the knowledge layer.

## 3. Definition

An Intent is defined as:

> **A declarative request for one or more research actions to be performed.**

An Intent expresses *what* is requested rather than *how* it should be performed.

MethodMesh interprets an Intent by selecting one or more appropriate Methods capable of fulfilling the requested action.

An Intent may originate from:

- a researcher;
- a participant;
- an automated workflow;
- an external system;
- another Method.

An Intent does not itself produce scientific evidence.

Instead, it initiates work that may result in one or more Observations.

Those Observations may support Assertions.

Those Assertions contribute to scientific understanding of Entities.

An Intent participates in the MethodMesh conceptual model by providing the entry point through which research activities are requested and orchestrated.

## 4. Design Principles

The Intent Registry follows the following principles.

### Declarative

An Intent describes what work is requested rather than how it should be performed.

The selection and execution of appropriate Methods is the responsibility of MethodMesh.

---

### Independent

An Intent is independent of any particular implementation, workflow engine or execution environment.

The same Intent may be fulfilled using different Methods under different circumstances.

---

### Composable

Complex research activities should be expressed through combinations of simple Intents rather than increasingly specialised instructions.

---

### Reproducible

Equivalent Intents executed under equivalent conditions should produce comparable outcomes through equivalent Methods.

---

### Extensible

The Intent Registry defines a stable conceptual framework capable of supporting research activities across scientific disciplines.

New Intent types may be added without modification of the underlying conceptual model.

---

### Traceable

Each Intent should remain linked to the Methods selected to fulfil it and the resulting Observations that were produced.

MethodMesh therefore preserves a complete record of requested work and its execution.

---

### Implementation-independent

The conceptual definition of an Intent is independent of programming language, storage technology, workflow engine or communication protocol.

The same Intent model may be represented using JSON, APIs, message queues or other implementation technologies.

## 5. Intent Model

Every Intent represented within MethodMesh follows a common conceptual structure.

An Intent expresses a requested action independently of how that action is ultimately fulfilled.

Each Intent contains the following information.

| Field | Description |
|--------|-------------|
| **Intent ID** | Unique identifier for the Intent |
| **Verb** | Canonical RIL verb describing the requested action |
| **Target** | Entity, Method or other MethodMesh object to which the Intent applies |
| **Parameters** | Additional information required to fulfil the Intent |
| **Policy** | Optional constraints governing execution |
| **Priority** | Optional execution priority |
| **Requester** | Person, system or workflow that created the Intent |
| **Timestamp** | Time the Intent was created |
| **Status** | Current execution status |
| **Result** | Reference to the resulting Method execution or outcome |

The Intent Model is declarative rather than procedural.

It specifies what work is requested without prescribing how that work should be carried out.

MethodMesh remains responsible for selecting appropriate Methods capable of fulfilling the Intent while respecting any applicable Policies.

## 6. Relationships

Intent forms the entry point to the MethodMesh orchestration layer.

It participates in the conceptual model as follows.

```text
Intent
   │
requests
   ▼
Method
   │
produces
   ▼
Observation
   │
may support
   ▼
Assertion
   │
describes
   ▼
Entity
```

An Intent may request one or more Methods.

A Method may fulfil one or more Intents.

The execution of an Intent may produce zero, one or many Observations.

MethodMesh preserves these relationships together with their associated provenance.

---

## 7. Open Questions

The following areas remain under consideration.

- Should Intent cancellation and supersession be represented explicitly?
- Should Intents be immutable once submitted?
- How should long-running or continuously executing Intents be represented?
- Which execution metadata belongs to the Intent and which belongs to Method execution?

---

## 8. Summary

Intent represents requested work.

It belongs to the orchestration layer of the MethodMesh conceptual model.

Intent expresses what should happen.

Methods determine how the requested work is performed.

Methods may produce Observations.

Observations may support Assertions.

Assertions describe Entities.

Together these concepts separate research orchestration from scientific knowledge while preserving complete traceability between requested actions and the knowledge they ultimately produce.

# Appendix K. Trait Registry status

`MethodMesh_Trait_Registry_0.02.md` was listed as current by `SPEC_STATUS.md` but the file in the reviewed corpus contains no text. v1.06 therefore records only the source-supported fact that Entities may possess Traits describing characteristics. No canonical Trait entry model or registry vocabulary is specified here.

This is an explicit documentation gap to be resolved by a future Master Book revision rather than by inference.

# Appendix L. v1.06 documentation consolidation record

v1.06 was produced from the reviewed 2026-09-07 documentation corpus. The corpus contained 1,456 documentation candidates. Semantic review reduced the active project-wide set substantially by distinguishing source documentation from module-local material, generated/reference projections and historical/ResearchOS-era files.

Project-wide source families absorbed into this book include:

- Master Book v1.05;
- Module Review and Refresh Manual v1.05;
- capability-writing and capability-review guidance;
- current Architecture/Conceptual/RIL/JSON/registry specifications identified by `SPEC_STATUS.md`;
- online-data architecture;
- scheduler shared-runtime documentation;
- Dashboard/search/Android-surface UI design notes;
- ODK Forms template-library, Central/Kobo deployment, validation and diagnostics notes;
- protocol-pipes design;
- current website source pages for getting started, installation, surfaces, native lifecycle, output contract, ODK/XLSForm, presets/protocols, schedules/widgets, module authoring, testing and troubleshooting.

The former root roadmap was split conceptually: project-wide roadmap directions were retained in Chapter 24; capability-specific issue lists belong with their modules rather than in the canonical project-wide book.

Generated website output, packaged XLSForm assets, mirrored module reference pages and third-party environment documentation are not active documentation authorities and are not reproduced as doctrine here.

Standalone source documents should only be archived after the repository reorganisation dry-run confirms their final disposition.

# Appendix M. Version history

## v1.32 - 2026-09-26

- Corrected ESP-NOW bench interoperability by pinning every bundled mesh node to radio channel 6 before ESP-NOW starts; nodes no longer depend on an unspecified prior/default Wi-Fi channel.
- Added non-secret ESP transport-key ID and active radio-channel telemetry so field setup can verify that both nodes share the same radio configuration without exposing the key.
- Preserved validated CONFIG_ACK completion across screen/process reopening for the same BLE gateway, while invalidating the saved confirmation when live gateway identity or network state differs.
- Added typed on-demand mesh-join QR enrollment carrying the network ID plus both authorized group credentials; scanning loads the existing provisioning flow, while Android Keystore wraps the exportable keys at rest and CONFIG_ACK remains the only completion signal.
- Replaced the ESP mesh setup console with a four-stage guided Workbench flow: connect/auto-select a node, create a named mesh or join by QR with automatic key handling, share the join QR, and confirm radio operation through the existing encrypted message test path. Manual credentials and recovery diagnostics remain available only in the advanced section.
- Advanced the ESP mesh capability, bundled source/image and installer profile to `methodmesh-espmesh-0.4.6`. USB diagnosis identified `WiFi Out of Memory` in the prior MicroPython 1.28 ESP32-C3 base. The image now uses hardware-verified MicroPython 1.29, reserves ESP-NOW and BLE during `boot.py` before the larger runtime is compiled, preserves the active radio through provisioning, uses the 528-byte receive buffer required for BLE coexistence, and reports explicit startup/send errors. BLE service advertisements now run every 100 ms and fragmented notifications are paced; Android uses low-latency filtered scanning, immediate candidate selection, MTU/service-discovery fallback, bounded HELLO retries and automatic recovery from incomplete handshakes.
- Allowed the guided QR and mesh-test stages to open for an already configured node when its live network and ESP key identity match the phone's saved credentials. Capability completion still requires a validated CONFIG_ACK.

## v1.31 - 2026-09-25

- Corrected ESP mesh bench provisioning: gateway selection only connects; a validated CONFIG_ACK matching the pending request and network is required for the provisioned capability result. HELLO/SYNC telemetry cannot substitute for that confirmation.
- Capped firmware downlink notifications at 180 bytes including the typed BLE fragment wrapper, gated by MTU/HELLO payload information, and retained the same gateway v2/provider, radio fragmentation, durability, E2E security and ephemeral voice contracts.
- Required visible connected/ready, gateway identity, network, firmware, spool and background-service state; clarified connected-gateway scan absence and Workbench-origin closeout.
- Advanced the bundled ESP mesh source/image and installer profile to `methodmesh-espmesh-0.4.1`; the image builder now writes/remount-verifies LittleFS files instead of requiring a fixed source-file size. The base firmware, flash layout and other sensor images remain unchanged.

## v1.30 - 2026-09-25

- Formalised evidence-first NFC credential assurance: field verification proves credential structure/signature and PIN and records the actual embedded issuer identity; cryptographic validity is explicitly separate from study recognition/issuance and event-time acceptability.
- Defined the canonical issuer identity as the full SHA-256 fingerprint of `PublicKey.encoded`, with the first 16 hexadecimal characters retained only as the compact/backwards-compatible `issuer_key_id`; provisioning, verification and Workbench export use the same derivation.
- Removed ordinary study dependence on field-device issuer allow-lists from the canonical architecture while retaining explicit local/legacy allow-list checking as an optional specialised policy.
- Defined versioned NFC verification evidence (`methodmesh_nfc_credential_verification_v1`) and strengthened NFC-backed attestation (`methodmesh_nfc_credential_execution_sha256_v2`) to reconstruct/bind credential identity, envelope hash, full issuer fingerprint, tag UID and source evidence hash without upgrading local trust status into study authorisation.
- Added Workbench `nfc_issuer_identity` provisioning-device identity export and copyable `methodmesh_nfc_issuer_certificate_v1` public certificate/bundle; clarified that it is not X.509, contains no private key and becomes study-authorised only through controlled provisioning-device registration.
- Documented downstream central reconciliation against provisioning-device and issued-credential registries, including explicit unknown-issuer, unknown-credential, issuer-mismatch, revoked and invalid-evidence classes as possible verifier outcomes rather than field-device cryptographic verdicts.
- Added quiet Clock Assurance maintenance: app-open refresh is suppressed when a sufficiently recent anchor already exists, the current implementation schedules approximately six-hourly inexact background refresh, network absence leaves work pending without notifications, and all automatic refresh uses the same validated anchor-admission path as manual sync.

## v1.29 - 2026-09-23

- Integrated the normative **MethodMesh Devices ↔ MethodMesh Field Transport** bridge into the v1.28 authority without replacing the v1.27/v1.28 Instrument Dashboard UI work.
- Added `methodmesh.mft-device/v1` as the MethodMesh-native field-device application protocol profile, with logical device/service endpoints, invocation/result/event/state families, correlation, duplicate suppression and strict separation between transport acceptance and physical execution.
- Clarified that pure relay/gateway/store nodes remain MFT infrastructure rather than synthetic research devices; a field node enters MethodMesh Devices only when it independently provides a canonical physical capability.
- Defined bounded authenticated device advertisement/description and drift handling; runtime capability claims confirm but never silently override the registered Device Definition/Lock/Instance.
- Added a distinct device-endpoint security context, preserving separation from both the ESP radio-network credential and the existing phone-only E2E field-group key; network membership does not grant actuator authority.
- Recorded the current ESP-mesh implementation blocker exposed by source review: the provider currently wraps durable envelopes exclusively in the phone-group secure wire and endpoint ESP firmware treats durable wires as opaque relay/phone-spool records; Device traffic therefore requires a separate endpoint-protection wire profile/local-consumption path rather than copying the phone group key into firmware.
- Recorded the core traffic-class migration gap: provider capabilities define traffic classes, but the current transport envelope/send API does not yet carry an explicit class; general TELEMETRY/ALERT claims remain blocked until that seam is implemented.
- Added explicit store-and-forward safety rules for device execution, including stable invocation IDs, idempotency/replay handling and freshness requirements for delayed side effects.
- Added field-device semantics for sensors, actuators, persistent/e-ink displays, location tags/anchors and infrastructure telemetry, while retaining canonical capability/result contracts.
- Added the ESP32-C3 **MFT field endpoint** reference device and Phase 4A implementation slice using the existing `MethodMeshTransportRuntime` and ESP mesh provider rather than a new radio-specific execution path.
- Recorded the current-code migration boundary: legacy `DeviceRegistry`/`DeviceSignalService` scaffolding must migrate behind Chapter 18 Device Adapter/Instance contracts rather than being extended into a second MFT architecture.

## v1.28 - 2026-09-23

- Clarified that instrument density means low clutter rather than tiny typography; spare viewport area should be spent on legibility and touchability before further compression.
- Added practical accessibility guidance for dominant readouts, expression/value text, selector/key labels, approximately 48dp high-frequency touch targets and Android font scaling.
- Required mode grids to reflow before important labels become too small.
- Extended the integrated calculator-keypad profile to cover contextual scientific/engineering `EXP`, SI-prefix and binary/octal/hexadecimal key sets without falling back to the system keyboard.

## v1.27 - 2026-09-23

- Absorbed the Instrument Dashboard UI standard into the canonical Master Book so calculator-, navigation-, sensing-, timing- and other instrument-like capabilities can use dense purpose-built surfaces without creating a parallel execution model.
- Defined compact/full-bleed instrument presentation, space/density rules, stable live-readout geometry and calculator-owned keypad behaviour.
- Required custom instrument surfaces to preserve the canonical live working result -> Commit -> post-Commit lifecycle, including Copy, Share, Save to Downloads, optional Full JSON/audit, Edit/new run and launch-origin-aware Done/Home actions.
- Required custom post-Commit controls to delegate communication and persistence to shared MethodMesh result projection/transport services rather than rebuilding receiver-specific Android sharing logic.
- Reaffirmed that native-preset Return/Share/Save policy and ODK/external automatic-return behaviour remain canonical when an instrument uses a custom/full-bleed surface.

## v1.26 - 2026-09-23

- Established **MethodMesh Devices** as the canonical physical-instrument architecture: physical devices are normal MethodMesh capability providers and may use native, adapted, curated or component-based implementations.
- Added the versioned `methodmesh.device/v1`, `methodmesh.device-lock/v1`, `methodmesh.firmware-package/v1`, `methodmesh.device-installation/v1` and `methodmesh.device-instance/v1` artefact model, including the normative core Device Definition JSON Schema; the generic hardware key is catalogue-based rather than board-specific and managed firmware is optional for direct external-instrument integrations.
- Added exact build locking between declarative device design and firmware build, separating reproducible source/configuration from the exact produced binary.
- Generalised firmware installation around target-specific multi-artefact Firmware Packages and flash plans; preserved the existing ESP32-C3 transport/ROM/verification constraints as the current implementation profile.
- Separated transport medium, protocol and adapter; separated provisioning/install transport from operational transport; clarified that ESPHome does not itself imply USB or BLE runtime interoperability.
- Added native Android Device Manager/USB flashing architecture, hardware/peripheral/capability/firmware catalogues, semantic/electrical validation, device lifecycle/drift, calibration, package integrity/authenticity, device authentication/attestation and Sentinel provenance requirements.
- Established ESPHome as the preferred initial configurable backend for ordinary ESP sensors/actuators while retaining firmware/provider neutrality; defined environmental, load-cell, NFC, GNSS, Modbus, Meshtastic, OpenMQTTGateway and output-node reference devices.

## v1.25 - 2026-09-22

- Added Workbench as the canonical Clock Assurance inspector/control surface, including policy-neutral evidence inspection and explicit trusted-time refresh through the validated shared acquisition path; clarified that MethodMesh does not set Android system time.
- Added a discreet Home Time Assurance recency/evidence indicator that links to Workbench without inventing a universal freshness threshold.
- Made module and capability version/maturity universal metadata projected through shared UI, including compact version and Production/Development/Experimental badges.
- Required every independently callable capability to declare a nonblank implementation version and canonicalized legacy maturity labels to the typed Production/Development/Experimental vocabulary.
- Added FULL-envelope software provenance: module/capability ID, version and maturity are frozen when execution completes so later upgrades cannot rewrite historical sidecars; capability version is the authoritative reproducibility identifier.
- Raised the canonical FULL execution envelope schema to v2 for the software-provenance projection while retaining the independently versioned `time_assurance` schema.

## v1.24 - 2026-09-22

- Made temporal provenance universal in the canonical FULL execution envelope: every generated `methodmesh_full_json` now carries a versioned `time_assurance` object supplied centrally by shared Clock Assurance/output infrastructure.
- Separated universal policy-neutral clock evidence from capability/workflow `time_decision` records so ordinary capabilities do not inherit a hidden freshness/acceptance policy.
- Required explicit representation of wall-clock-only, reboot-broken, indeterminate and other reduced-assurance states rather than omission or silent promotion of device wall time.
- Made temporal sidecars historical execution evidence that later Sentinel/server evaluation may interpret but must not silently rewrite from newer anchors.
- Clarified ODK/XLSForm behaviour: canonical forms continue to capture `methodmesh_full_json`; they do not explode the complete clock object into synthetic universal flat leaves, although time-sensitive capabilities may declare convenient scalar temporal returns.

## v1.23 - 2026-09-22

- Established shared Clock Assurance as the project-wide basis for security-, validity-, expiry- and audit-sensitive current-time decisions.
- Separated Android wall-clock observation, same-boot monotonic elapsed time and externally validated trusted time anchors; made reboot a hard trust-continuity boundary.
- Defined trusted current time as bounded lower/upper intervals with acquisition-window, source-precision and oscillator-drift uncertainty rather than false point precision.
- Added independent clock-assurance and wall-clock anomaly states, including explicit rollback/divergence detection without discarding a still-valid monotonic trusted timeline.
- Required non-backed-up, Android-Keystore-authenticated anchor persistence with fail-closed corruption handling and safe recovery from fresh externally validated evidence.
- Tightened RFC 3161 clock-anchor admission: configured signer pinning must be bound to the token signer, certificate chain/time/use must validate, and unconfigured/custom TSAs do not silently establish Clock Assurance.
- Made capability-specific freshness/uncertainty policy and boundary-overlap handling normative, with evidence retained for ODK/Sentinel interpretation where time changes the decision.

## v1.22 - 2026-09-15

- Added the generic stock-browser/Enketo call-out bridge over the existing canonical capability contract; browser forms use the normal `method_id` and `input_*` semantics rather than a parallel API.
- Defined transient BROWSABLE deep-link task behaviour: browser task flags are stripped only at the internal browser workflow boundary, the exact live browser task/tab is revealed after completion, and non-browser Android/ODK Intent/result contracts are preserved unchanged.
- Added versioned clipboard JSON return for browser calls, including explicit cancellation payloads so stale successful clipboard data is not mistaken for the current run.
- Added opt-in `input_browser_return=clipboard_media`, publishing returned `content://` media through MediaStore for user-mediated selection by stock HTML/Enketo file inputs; ordinary browser return remains clipboard-only and ODK retains its direct attachment/URI-grant contract with no extra save.
- Required browser return projection to respect the existing external return/payload scope rather than widening to every capability field.
- Recorded the validated alpha round trips for local biometric confirmation and `visual.magnifier.capture` as evidence of scalar and media interoperability, while retaining the browser security boundary that prevents automatic native-to-form field/file injection.

## v1.21 - 2026-09-13

- Made preset launch presentation a first-class contract with `AUTO`, `INTERACTIVE` and `BACKGROUND`; existing/imported presets without the field default safely to Auto.
- Advanced the protocol/preset library export schema to bundle v2 for first-class `launch_mode`; current imports remain backward-compatible with integrity-checked v1 bundles and migrate missing launch mode to Auto.
- Reframed preset authoring around separate Configuration, Run behaviour, After completion, Returned data and optional Logging sections; raw settings JSON is advanced detail rather than the primary UI.
- Retained `CORE`/`AUDIT`/`FULL` compatibility values while standardising user-facing returned-data language as Result / + Audit / + Full JSON.
- Clarified that `HOME` is the stored compatibility token for the user-facing Return completion behaviour and that Return means launch-origin closeout rather than unconditional navigation to MethodMesh Home.
- Made scheduled preset presentation follow the preset by default, with explicit Show UI / Background overrides; removed universal forced-headless scheduling as a valid design.
- Made **presets/protocols own what; scheduler owns when** normative and documented Once, Interval, Daily, Weekly, Monthly, Day sequence and advanced Cron schedule patterns.
- Distinguished elapsed interval anchors from local wall-clock calendar recurrence, including immediate-first-run and daylight-saving semantics.
- Documented exact-alarm permission/re-arming expectations, high-priority reminder behaviour and transient scheduled tasks that return to the app/desktop underneath after closeout.

## v1.20 - 2026-09-12

- Established **MethodMesh Field Transport (MFT)** as the transport-neutral field communications layer above concrete providers; ESP-NOW remains the first implemented field-radio provider.
- Separated stable MethodMesh device/node/group/channel/service identity from BLE, ESP-NOW, IP, USB and other link-local addressing.
- Reserved transport-neutral envelope concepts for traffic class/priority, logical addressing, hop budget, crypto suite/key ID, integrity/size metadata and delivery requirements without embedding provider-specific locators.
- Generalised traffic semantics to CONTROL, LIVE, ALERT, DURABLE, TELEMETRY and BULK, while explicitly marking non-implemented classes as architectural hooks rather than release claims.
- Added provider capability descriptors and multi-interface node semantics so future routing can select links by size, latency, live-stream support, persistence, cost and power characteristics rather than hard-coded feature-to-radio assumptions.
- Generalised store-and-forward semantics across storage engines and retained at-least-once delivery, stable message-ID deduplication, bounded fail-closed persistence and explicit durable states.
- Reserved a resumable manifest/chunk object-transfer layer for large media, ODK attachments, maps and firmware instead of forcing large objects through ordinary message envelopes.
- Added crypto-agility requirements separating transport membership, sender identity and content encryption, with room for key rotation/revocation and future asymmetric device/session identity.
- Defined disconnected-clock doctrine, topology/presence hooks, node-role and power-policy hooks, stream-versus-message APIs, Internet-as-route semantics and a required future field-transport simulator/conformance harness.
- Renamed the detailed current mesh sections as the **ESP-NOW provider** contract to make clear what is implemented now versus what belongs to the provider-neutral MFT architecture.

## v1.19 - 2026-09-11

- Added ephemeral E2E-encrypted ESP-mesh walkie-talkie traffic as a distinct high-priority transport class rather than durable message traffic.
- Added a global press-and-hold PTT overlay across the MethodMesh app shell plus persistent Listen/Mute state and a selected logical voice channel.
- Required live voice to be non-persistent: no Android durable queue, ESP LittleFS spool, automatic recording or delayed replay when a phone was not listening.
- Added a phone-side 8 kHz/20 ms G.711 mu-law reference codec, domain-separated AES-256-GCM live-voice encryption, keyed pseudonymous source/channel tags and nonce construction from random talk-session ID plus sequence.
- Added compact separately network-authenticated ESP-NOW live packets, bounded TTL relay and duplicate suppression so voice remains within one current 250-byte radio frame.
- Added live/control priority over durable backlog: high-priority Android BLE writes and ESP firmware deferral/throttling of durable radio retries while speech is active.
- Made Listen/Mute affect only BLE delivery to the associated phone; a battery-powered ESP continues radio relay and durable mesh participation while muted or phone-absent.
- Added background audio-receive lifecycle support by starting the persistent service as `connectedDevice` and dynamically adding `mediaPlayback` only while speech is actually received/played; microphone capture remains tied to visible PTT interaction.
- Required single-ATT-write BLE voice frames after MTU negotiation and bounded the live BLE queue so congestion drops stale speech instead of replaying it late.
- Advanced ESP-NOW firmware to `methodmesh-espmesh-0.4.0`; the verified flash writer and AHT20/LD2410C images remain unchanged.

## v1.18 - 2026-09-11

- Recast ESP mesh as a persistent Workbench transport subsystem rather than a screen-scoped messaging capability.
- Added the normative battery/USB-independent lifecycle: a configured BLE gateway is reconnected in the background with bounded backoff; USB is optional and never the transport lifeline.
- Defined durable encrypted phone outbox/inbox queues, a bounded persistent ESP LittleFS store-and-forward spool, explicit LOCAL_STORED/REMOTE_STORED/PHONE_STORED states, authenticated E2E delivery ACKs and reconnect HELLO/SYNC reconciliation.
- Required fail-closed bounded queues: undelivered records may not be silently evicted, malformed persisted records may not be silently skipped/re-written, and accepted records must remain recoverable across ordinary phone-process or ESP power interruption.
- Added the phone-to-phone E2E security boundary: AES-256-GCM group encryption before BLE, Android-Keystore wrapping at rest, visible routing metadata (including originating transport phone identity for return ACK routing) authenticated as AAD, and strict separation between the phone-only E2E group key and the ESP radio-network key.
- Required ESPs to store/forward ciphertext only; the E2E key never enters firmware, ESP spool or radio traffic.
- Added the secure-provider durability exception to the generic transport runtime so core does not create a second plaintext journal for ESP mesh.
- Versioned the Android↔gateway bridge as typed protocol v2 with bounded BLE fragmentation, while retaining authenticated ESP-NOW fragmentation/reassembly and v1.17 rejected-frame diagnostics.
- Demoted `espmesh.message.send` to a Workbench transport test harness; transport operation and backlog receipt no longer depend on that screen being open.
- Advanced the ESP-NOW firmware to `methodmesh-espmesh-0.3.1`; AHT20/LD2410C images and the verified ESP32-C3 flash writer remain outside this redesign.

## v1.17 - 2026-09-11

- Made ESP mesh BLE framing failures directly inspectable from the gateway UI.
- Required rejected-frame diagnostics to retain characteristic UUID, byte length, UTF-8 text, raw hex and the exact parser exception.
- Added the `MethodMeshEspMesh` logcat tag for the same bounded rejected-frame evidence.
- Left firmware, radio forwarding and provisioning behaviour unchanged pending evidence from the rejected frame itself.

## v1.16 — ESP-NOW two-phone bridge

- Fixed ESP-NOW mesh-node BLE advertising by separating the 128-bit service UUID from the scan-response device name.
- Defined and implemented the canonical Phone → BLE → ESP-NOW → BLE → Phone bridge.
- Added automatic ESP-NOW broadcast fallback for same-network nodes when no explicit peer list is configured.
- Added Android large-MTU negotiation, ESP-NOW fragmentation/reassembly for the 250-byte MicroPython radio limit, network configuration acknowledgement and a bounded recent-inbound message view.
- Kept ESP-NOW radio addressing transport-local; normal provisioning requires only a shared network ID/key, not user-entered MAC addresses.

## v1.15 - 2026-09-11

- Corrected the ESP32-C3 ROM flash protocol used by the Android installer: C3 extended `FLASH_BEGIN`, canonical ROM block sizing, explicit SPI flash attachment/parameters and correct parsing of ROM status/error bytes rather than reserved trailing bytes.
- Made firmware-install success fail-closed. Complete-image installs now perform ROM flash-MD5 verification against the bundled source image before success is returned.
- Added block retry/error propagation so a ROM-reported write failure cannot be presented as a successful installation.
- Kept the bundled AHT20, LD2410C and ESP-NOW image contents unchanged.

## v1.14 - 2026-09-11

- Fixed ESP32 image installation on fresh boards connected through USB-serial bridges by routing CP210x, CH340/CH9102 and FTDI bootloader traffic through the Android USB-serial driver instead of assuming USB CDC semantics.
- Retained the established Espressif native-USB flash path and added explicit transport reporting to the install log.
- Kept AHT20 and LD2410C bundled images byte-for-byte unchanged; the ESP-NOW mesh image remains a complete 4 MB image using the same base firmware/partition layout.

## v1.13 - 2026-09-11

- Consolidated ESP32-C3 firmware installation around one **Install ESP32 image** Workbench capability rather than separate role-specific installers.
- Defined BLE sensor nodes and ESP-NOW mesh nodes as selectable complete image roles within the same installer.
- Required the ESP-NOW mesh node to have a bundled complete flash image, with post-install network provisioning handled by the ESP mesh gateway rather than by the BLE sensor provisioner.
- Clarified that recovery/debug wipe/runtime-upload code may remain internally but must not reappear as parallel normal Workbench installation surfaces.

## v1.11 - 2026-09-11

- Made the existing tap-to-copy invariant explicit for the legacy generic result surface: every displayed result value must itself be tappable to copy while that surface remains in use.
- Required generic result fields, including expanded input/settings detail values, to expose a visible copy affordance and brief confirmation after copying.
- Reaffirmed that file/media results copy only a useful human-facing filename/identifier where appropriate rather than exposing an internal Android URI as the clipboard result.
- No change to the v1.10 Share/Save/ODK transport contracts.

## v1.10 - 2026-09-11

- Refined native Share receiver compatibility after device testing with messaging and file-oriented Sharesheet targets.
- Required the final human-readable Share payload to be represented simultaneously in `Intent.EXTRA_TEXT` and as a caller-readable `text/plain` result sidecar.
- Required that sidecar to mirror the exact final communication text, including appended FULL debug JSON when the manual JSON toggle is enabled.
- Continued to prohibit generic FULL JSON as a separate `application/json` Share stream, preserving media attachment behaviour.
- Kept Save/Export as the canonical explicit persistence path with separate `result.txt`, media/domain files and optional `metadata.json`.

## v1.09 - 2026-09-11

- Made the native post-Commit transport split explicit: Share is communication-oriented; Save/Export is file-oriented.
- Required scalar/text beef to use `Intent.EXTRA_TEXT` for Share and prohibited manufacturing a text sidecar solely for file-manager share targets.
- Required media/domain artefacts to remain typed streams with content URIs/read grants.
- Defined manual FULL JSON as a default-off debug/audit option: appended as text for Share/Copy, materialised as `metadata.json` for Save, and never added as a competing generic JSON share stream.
- Clarified that genuine domain JSON/YAML/CSV/ZIP/PDF artefacts remain shareable files when they are themselves useful outputs.
- Prohibited module-level receiver-specific behaviour for named apps such as WhatsApp or Files by Google.
- Reaffirmed ODK as an independent transport contract that always returns declared data, canonical `methodmesh_full_json`, and applicable file/media attachments.

## v1.08 - 2026-09-09

- defined optional persistent preset logs while keeping capability outputs
  transient by default;
- defined log bundles with a human-readable summary, complete JSONL data and
  UUID-linked media artifacts;
- defined idempotent result logging, explicit media-error recording and
  complete bundle export/share behaviour in Files;
- clarified that copy exposes the readable summary while export/share carries
  the complete bundle.

## v1.07 - 2026-09-08

- made canonical MethodMesh XLSForm examples single-invocation by rule: exactly
  one MethodMesh capability call per workbook;
- removed return-namespace customisation from the canonical example contract;
  examples use canonical unprefixed return fields;
- retained `methodmesh_return_namespace` as an advanced user-authored
  composition feature rather than a normal example pattern;
- added cross-provider portability doctrine: canonical examples should upload
  unchanged to ODK Central and Kobo where their underlying features are
  supported;
- distinguished generic ODK group-scoped duplicate-name validity from Kobo's
  stricter global node-name import constraint;
- made legacy broader/multi-call examples migration artefacts to split or
  archive rather than a parallel canonical example class;
- aligned module authoring, review, validation, troubleshooting, contributor
  guidance and normative XLSForm requirements with the single-invocation
  policy.

## v1.06 amendment - 2026-09-08

- restored explicit module/capability maturity tags: Production, Development or Experimental;
- added mutually exclusive connectivity tags: Online only, Offline or Online/Offline;
- defined the standard Module Reviewer role and its five owner-declared review inputs;
- defined the standard ODK Integration Card, including exact copyable intent calls, modifiers, canonical return keys, XLSForm group/field placement and runtime contract summary;
- clarified that repeated XLSForm leaf names are valid in separate groups and that `methodmesh_return_namespace` is optional collision-avoidance for flat projections rather than mandatory for repeated capability calls;
- made `methodmesh_full_json` the mandatory metadata JSON return for handled ODK roundtrips while retaining beef-first/JSON-secondary native presentation;
- strengthened file-return semantics so ODK receives real submission attachments rather than obscure Android URIs/private paths;
- reinforced the no-generic-result-screen toolkit-dashboard rule and tap-to-copy/native Save/Share/Export behaviour.

## v1.06 - 2026-09-07

- established the Master Book as the sole normative project-wide resource;
- absorbed the module-review manual and capability-writing guidance;
- added ODK Forms as a first-class top-level surface;
- added ODK Central and Kobo rapid-test deployment semantics;
- added XLSForm discovery, naming, batch validation and diagnostics standards;
- aligned XLSForm doctrine with the 2026-09-07 module audit: 147 existing examples retained, 276 focused capability showcases across 66 modules, stable form identities preserved during naming cleanup, and runtime contract ambiguities explicitly kept out of XLSForm-only schema invention;
- added destructive-action confirmation rules;
- formalised minimalist shell/search/back-navigation direction;
- formalised shared Android capability surfaces;
- formalised typed protocol-pipes design direction;
- integrated getting-started, build/install and troubleshooting guidance;
- absorbed the current conceptual/architecture/RIL/JSON/registry specification set;
- recorded known source-specification inconsistencies instead of silently correcting them;
- removed the hand-maintained Production capability list from normative doctrine;
- moved module-specific roadmap issues out of project-wide doctrine in principle.

## v1.05 - 2026-09-06

Introduced the live-working-result -> Commit lifecycle, tap-to-copy, origin-aware completion, capability-specific production UI and strengthened cross-surface/ODK parity.

## v1.04 and earlier

Established the module-folder handoff contract, one canonical capability contract across multiple interaction surfaces, ODK transport/output rules and the earlier consolidated MethodMesh architecture baseline. Historical copies remain archival provenance only.


## v1.12 filename contract update — 2026-09-11

Generic native Share/Save outputs now use a coherent `methodmesh_<capability-or-run>_<UTC timestamp>` filename family. Result text, optional metadata JSON and saved media remain recognisable when removed from their containing folder; meaningful domain-native artefact names remain permitted.

## v1.20 implementation tidy-up — 2026-09-12

The ESP-NOW work now has a transport-neutral implementation seam in the core:
providers declare traffic classes, limits, fragmentation and durability; logical
nodes can later expose multiple provider interfaces; and secure providers retain
ownership of encrypted durability. The generic runtime distinguishes local
durable acceptance from link and destination delivery, serializes provider
lifecycle changes, and fails closed on missing consumers, corrupt journals and
full queues. These changes prepare heterogeneous links and handover without
making them current features.

Module-owned in-app overlays are contributed through module metadata and ordered
by the shared shell. The shell contains no ESP-specific overlay registration or
module ID. Current ESP mesh remains the implemented provider; automatic route
selection, topology maps and additional bearers remain architectural hooks.
