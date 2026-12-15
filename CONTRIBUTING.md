# Contributing to GIcode

Thank you for helping improve GIcode. Focused bug fixes, reproducible reports, tests and documentation are welcome.

## Before opening an issue

1. Search existing issues and pull requests.
2. Include the app version, device model, Android version and edition (Redmi 9A or Universal).
3. Describe expected and actual behavior.
4. Add minimal reproduction steps and relevant, redacted logs.
5. Remove API keys, tokens, personal data and private workspace contents.

## Development environment

- JDK 17
- Android SDK Platform 35
- Android Build Tools 35.0.0
- Gradle 8.9

Build and test locally:

```bash
gradle --no-daemon testRedmi9aDebugUnitTest testUniversalDebugUnitTest assembleRedmi9aDebug assembleUniversalDebug
```

Build release variants for local verification:

```bash
gradle --no-daemon assembleRedmi9aRelease assembleUniversalRelease
```

The Redmi 9A flavor targets `armeabi-v7a`. Preserve Android 10 (API 29) minimum compatibility unless a change is explicitly discussed and tested.

## Pull request process

1. Create a focused branch from `main`.
2. Keep changes small and explain the reason for each behavior change.
3. Add or update tests when practical.
4. Run the build/test commands above.
5. Update README or release notes when user-visible behavior changes.
6. Open a pull request using the template and complete its checklist.
7. Respond to review feedback and keep the branch up to date.

CI must pass before a change is considered ready to merge. Do not merge unrelated formatting, generated APKs or local build outputs.

## Code and security guidelines

- Follow existing Kotlin and Android conventions.
- Preserve explicit approval gates for write, delete and external actions.
- Do not introduce arbitrary shell execution or reflection-based tool dispatch.
- Do not weaken SAF workspace boundaries or secret-storage protections.
- Validate remote input and cap downloaded or processed content sizes.
- Do not commit secrets, keystores, signing passwords or personal information.
- Respect MIT and all third-party dependency/skill licenses.

## Scope

By contributing, you agree that your contributions are submitted under the repository's MIT License, unless a separate written agreement says otherwise.
