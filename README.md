# Kigaketto Hibi

[English](README.md) | [日本語](README.ja.md)

Thoughtful tools, in your pocket.

An Android app that gathers ten tools for small everyday hassles.
Offline, no ads, no account, and no external dependencies (Java only).
Data stays in on-device local storage (SharedPreferences) and the app
makes no network requests at all.

- Package name: `jp.kigaketto.hibi`
- Version: 0.1.0
- Requires: Android 8.0 (API 26) or later

## Features

Each tool is reached from a single menu screen.

1. **Medicine supply calculator** — From the remaining amount, daily
   dose, and next appointment date, computes how many full days the
   supply lasts, the day it starts running short, and how much is
   missing by the appointment.
2. **Expiry date list** — Register item names and expiry dates by hand
   and see remaining days in soonest-first order. Camera OCR date
   reading is not supported.
3. **Receipt item splitting** — Assign amounts and people per item and
   settle up. Remainder yen are handed out one by one from the first
   person, so the total matches the receipt.
4. **Laundry symbol guide** — Pick a symbol type and see the washing
   instructions in Japanese (JIS labeling standard).
5. **Parking memo** — Record a location note, floor, and pillar number
   plus a time-limit timer, and see the remaining time.
6. **Parcel pickup memo** — Store a pickup deadline, box number, and
   PIN on the device only, with the deadline attached.
7. **Impulse-buy cooldown** — Register something you want and why; after
   72 hours it comes back for a second look.
8. **Phone-opening brake** — Enter the app you want to open and why, then
   wait 10 seconds. It cannot block other apps from launching.
9. **Earphone left/right check** — Plays test tones for the left, right,
   and both ears (440/660/880 Hz).
10. **Forgotten-item departure check** — Check off a packing list; a
    warning appears while anything is still unchecked.

## Building

Gradle is not used. With the Android SDK (build-tools 34 series,
platform android-34) and JDK 17, `build.sh` alone runs the tests,
builds the APK, and verifies the signature.

```bash
./build.sh
# Output: dist/kigaketto-hibi.apk
```

- The SDK location can be set with the `ANDROID_SDK` or `ANDROID_HOME`
  environment variable (when unset, `~/workspace/android-sdk` is used).
- Releases are signed with the official release key (certificate SHA-256:
  `D3:58:05:AB:A5:21:67:C4:65:DC:D3:53:06:A0:46:BB:6C:AC:8C:4E:7B:9E:9E:2D:C0:F2:5B:99:F5:8F:C5:11`). Local builds use a debug signature; if no key exists,
  `signing/debug.keystore` is generated automatically. Release-key builds
  cannot update over debug-signed ones; uninstall first.
- On-device data (medicine, expiry, notes, etc.) is excluded from automatic
  backup (`allowBackup=false`) and does not carry over to a new device.
- Icon PNGs are bundled. To regenerate them, install Pillow and run
  `python3 tools/make_icon.py`.

## Limitations

- The expiry date list is manual entry only; camera OCR is not
  supported.
- The phone-opening brake cannot block other apps from launching. It is
  a tool to stop by before opening them.
- The parking memo, impulse-buy cooldown, and departure check send no
  notifications. You check them when you open the screen.
- Parcel pickup PINs are stored unencrypted in the app's private
  on-device area. Delete them as soon as you have picked the parcel up.
- Medicine calculations are a guide only. Consult a doctor or pharmacist
  about changing how you take medicine or about appointments.

## License

MIT License (see `LICENSE`).
