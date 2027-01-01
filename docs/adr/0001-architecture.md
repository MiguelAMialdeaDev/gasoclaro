# 1. Shared Kotlin Multiplatform code with a pure domain

Status: accepted, January 2027

## Context

One person builds the app for Android first and iPhone later. The value is in the rules that decide
whether a detour pays off and in how honestly the data is shown, and both must behave the same on
the two platforms.

## Decision

- Logic and UI are shared with Kotlin and Compose Multiplatform. Widgets, maps and purchases will be native.
- Dependencies point inwards:

  ```
  androidApp -> shared -> core:data -> core:network -> core:domain
  ```

- `core:domain` is plain Kotlin: no Ktor, Compose or Android. Its rules run in milliseconds on the JVM.
- The platform is injected as interfaces through Koin. There is no `expect`/`actual` so far.
- Screens follow one direction: an immutable state goes down and intents go up. There is no MVI
  library: a `StateFlow` and a `when` are enough for one screen.
- Modules appear when they have code. There is a module per layer, not one per screen.

## Consequences

- iOS breaks are caught on every change, because CI compiles the shared code for iOS.
- SwiftUI users will see a Compose interface. If scrolling or VoiceOver are not good enough on a real
  iPhone, screens move to SwiftUI and the domain and data stay as they are.
