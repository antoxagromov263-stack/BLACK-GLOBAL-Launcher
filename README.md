# BLACK GLOBAL Launcher

Android launcher starter for the Black Russia integration project.

## Current stage: 0.1.0

- Kotlin + Jetpack Compose Android application.
- Black/red launcher home screen.
- Bottom navigation UI.
- Placeholder actions for install and update.
- Launch integration scaffold using Android package manager.
- GitHub Actions workflow builds a debug APK on pushes to `main`.

## Build

GitHub Actions runs on every push to `main` and can also be started manually from the Actions tab.

The workflow uploads `app-debug.apk` as an Actions artifact.

## Integration requirements

The actual game integration is intentionally not guessed. Before enabling installation, update checks, or game launch, obtain and verify:

1. The official game's Android application ID.
2. An official APK distribution source and permission to redistribute or link it.
3. An HTTPS update manifest endpoint.
4. Version metadata and SHA-256 hashes for distributed files.
5. The supported installation/update flow.

Android requires user/system confirmation for installing or updating another app in normal launcher scenarios. This project does not bypass client protections or silently replace the official game.

## Signing

The debug APK is for development/testing. A release APK requires a signing key. Store signing credentials only in GitHub Actions Secrets; never commit keystores or passwords.

## Configuration JSON

Client JSON configuration files can be added under `app/src/main/assets/client-configs/` once their intended use and redistribution rights are confirmed.
