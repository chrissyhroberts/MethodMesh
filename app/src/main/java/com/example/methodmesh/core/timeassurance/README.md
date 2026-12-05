# Shared Clock Assurance

Clock Assurance is core infrastructure. A capability that validates external
time evidence may publish it through `TrustedTimestampClockAnchor` after its
own trust path has returned `trusted_registry_match`:

```kotlin
val published = TrustedTimestampClockAnchor.publishIfTrusted(
    evidence = validatedEvidence,
    acquisitionStarted = started,
    acquisitionCompleted = completed
)
```

The acquisition window must be bracketed with same-boot `MonotonicSnapshot`
values. A `null` result means the evidence was not admitted as trusted; a
non-null result reports whether the shared anchor accepted it. The API updates
shared temporal evidence only. It does not commit, save, or return the
capability's working result, and it never changes Android system time.

Capabilities must not promote `Instant.now()` or another device wall-clock
reading into trusted time, and must not duplicate the RFC 3161 trust logic.
