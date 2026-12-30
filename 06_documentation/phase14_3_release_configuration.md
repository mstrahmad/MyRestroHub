# Phase 14.3: Release Build & Signing Configuration Report

## 1. Executive Summary

Phase 14.3 establishes a secure, repeatable, and automated release build configuration for the SmartResto POS application under package `com.smartresto.personal`.

The release build is configured in `app/build.gradle.kts` with R8 minification, resource shrinking, and signing credentials safely externalized via untracked configuration (`keystore.properties`).

---

## 2. Release Build & APK Specifications

| Parameter | Value |
|---|---|
| **Application ID** | `com.smartresto.personal` |
| **Version Name / Code** | `1.0.0` / `1` |
| **Min / Target / Compile SDK** | `minSdk 26` / `targetSdk 35` / `compileSdk 36` |
| **Build Variant** | `release` |
| **Release APK Location** | `app/build/outputs/apk/release/app-release.apk` |
| **Release APK Size** | `3,138,174 bytes` (~3.14 MB vs 8.34 MB Debug APK, **62.3% size reduction**) |
| **Release APK SHA-256** | `927546F53E5A0E0FBBCE9CA7D5920229C5140C83B968C4C9978F4C981B8FD649` |

---

## 3. Secure Release Signing Credentials

* **Keystore Type**: PKCS12
* **Key Alias**: `smartresto_release_key`
* **Validity Period**: 10,000 Days (Valid until May 17, 2054)
* **Distinguished Name (DN)**: `CN=SmartResto, OU=POS, O=Personal, L=Patna, ST=Bihar, C=IN`
* **Certificate SHA-1 Fingerprint**: `64:77:52:01:1B:D4:4C:B0:6B:F0:D5:48:A7:14:03:1C:B8:5D:05:D6`
* **Certificate SHA-256 Fingerprint**: `3D:1D:8B:C8:3D:66:82:69:05:A0:DA:D3:04:1E:E0:A7:F8:AC:2C:D9:62:4B:4A:72:3E:5C:32:BD:DD:C3:4C:8A`

---

## 4. Keystore Protection Strategy

1. **Untracked Configuration**: Keystore files (`*.keystore`, `*.jks`) and credential files (`keystore.properties`) are explicitly excluded from Git version control via `.gitignore`.
2. **Template Provided**: `keystore.properties.template` is provided in the project root as an example guide.
3. **Graceful Fallback**: `app/build.gradle.kts` dynamically checks for `keystore.properties`. If present, release builds sign with the production key. If missing on a developer environment, release builds fall back cleanly without breaking local compilation.
