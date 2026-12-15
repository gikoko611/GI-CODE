# GIcode — Android-first AI Agent Workspace

[![Android CI](https://github.com/gikoko611/GI-CODE/actions/workflows/ci.yml/badge.svg)](https://github.com/gikoko611/GI-CODE/actions/workflows/ci.yml)
[![APK Build](https://github.com/gikoko611/GI-CODE/actions/workflows/android-apk.yml/badge.svg)](https://github.com/gikoko611/GI-CODE/actions/workflows/android-apk.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Android 10+](https://img.shields.io/badge/Android-10%2B-brightgreen.svg)](#device-editions)

GIcode is an Android-first AI agent workspace focused on mobile coding assistance, provider-connected chat, local project workspaces and extensible skills.

> **Project status:** GIcode is under active development. The repository contains working application modules and architecture for integrations that are still being implemented. A registered tool, roadmap item or skill does not imply that an end-to-end runtime is available. See the capability table below and verify each build's release notes.

## Device editions

| Edition | Intended devices | ABI filters | Application ID |
|---|---|---|---|
| Redmi 9A | Xiaomi Redmi 9A / compatible 32-bit ARM devices | `armeabi-v7a` | `com.gikoko.gicode.redmi9a` |
| Universal | Other supported Android devices | `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` | `com.gikoko.gicode.universal` |

Both variants currently declare Android 10 (API 29) as their minimum and target API. The APKs are intended for direct installation/testing; this target configuration is **not a Google Play publication claim**. Play distribution requires a separate target-SDK and behavior-compatibility review.

## Current capability matrix

| Area | Implemented capability / limitation |
|---|---|
| AI chat | OpenAI-compatible chat-completions provider integration |
| Model discovery | Provider model-list lookup where supported |
| Agent modes | Ask, Plan, Code, Debug, Review and Refactor |
| Skills | Bundled/imported skill instructions and SkillMD text discovery |
| Workspace | Android Storage Access Framework-based file operations |
| Chat history | Local conversation persistence |
| Secret storage | Android Keystore-backed encrypted values |
| Universal Tool System | Tool definitions, risk classification, approval checks and bounded audit history |
| Termux | App handoff; a full command execution bridge is not yet generally available |
| MCP / GitHub / media | Integration architecture or guidance; verify runtime availability in each build |
| Blender | Scripting assistance; local rendering requires an external Blender runtime |

Skills are instruction documents. They do not independently grant Android permissions or execute downloaded scripts. Review third-party skill content and licensing before importing it.

## Install and releases

1. Visit [GitHub Releases](https://github.com/gikoko611/GI-CODE/releases).
2. Select the APK matching the device.
3. On a Redmi 9A, choose the **Redmi9A ARMv7** asset.
4. Review the release notes and SHA-256 checksum before installation.

If no release is listed, use the Actions artifacts from a successful [APK Build](https://github.com/gikoko611/GI-CODE/actions/workflows/android-apk.yml) run. Workflow artifacts are temporary CI outputs, not permanent releases.

## Build from source

Requirements: JDK 17, Android SDK Platform 35, Android Build Tools 35.0.0 and Gradle 8.9.

```bash
gradle --no-daemon testRedmi9aDebugUnitTest testUniversalDebugUnitTest assembleRedmi9aDebug assembleUniversalDebug
```

To build the release variants:

```bash
gradle --no-daemon assembleRedmi9aRelease assembleUniversalRelease
```

GitHub Actions runs the automated checks and builds both device editions. Pull requests run the CI workflow. Pushes to `main` and version tags run the APK build workflow.

## Security and privacy

- Workspace access is based on user-selected Android Storage Access Framework folders.
- Destructive workspace operations are intended to require explicit confirmation.
- Provider credentials are intended to use Android Keystore-backed encryption; do not place API keys in source files, issues or pull requests.
- Network integrations use HTTPS endpoints in the current registry client.
- Treat remote skills, prompts, model output and repository content as untrusted input.
- Accessibility automation, when enabled, must be explicitly granted by the device owner and used transparently.
- See [SECURITY.md](SECURITY.md) to report a vulnerability privately.

## Contributing

Bug reports, reproducible test cases, documentation improvements and focused pull requests are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request. Please do not submit secrets, private user data, generated build outputs or unlicensed third-party content.

## Roadmap

- [x] Android application shell and device-specific APK flavors
- [x] Provider settings and model discovery
- [x] Agent modes and local chat history
- [x] SAF workspace and encrypted secret storage
- [x] Skill library and remote text discovery
- [x] Tool registry, risk levels and approval model
- [ ] Complete provider-neutral tool-calling loop
- [ ] Explicit Termux command bridge with user-configurable allowlist
- [ ] Production MCP client and server configuration
- [ ] GitHub repository operations runtime
- [ ] FFmpeg media execution and render queue
- [ ] Persistent private release signing and upgrade-safe production releases

Roadmap checkboxes describe project status, not a guarantee or release date.

## Project configuration

| Setting | Value |
|---|---|
| Namespace | `com.gikoko.gicode` |
| Current version | `0.0.1` |
| Minimum Android | API 29 / Android 10 |
| Compile SDK | 35 |
| Java / Kotlin target | 17 |
| Gradle | 8.9 |
| License | MIT |

## Release signing

The current CI fallback uses the Android debug signing configuration so test APKs can be installed. Debug signing is **not a durable production signing identity**: future APKs signed with a different key cannot update an existing installation. Before distributing upgradeable production releases, configure a private release keystore and credentials in GitHub Actions Secrets, update the release signing configuration, and verify key continuity. Never commit keystores or passwords.

## Maintainer

Maintained by [@gikoko611](https://github.com/gikoko611).

## License

GIcode is distributed under the [MIT License](LICENSE). Third-party dependencies, imported skills and bundled upstream materials may have separate license and attribution terms.

---

**GIcode — Think. Build. Automate.**  
*Powered by I KO KO*
