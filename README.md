# Radblatt

[Deutsche Anleitung](README.de.md) · [Download the signed APK](https://github.com/JoeSann/Radblatt/releases/latest)

Turn sheet music pages quietly with the wheel of an inexpensive JX-11 Bluetooth ring. Radblatt translates wheel steps into Page Up and Page Down while MobileSheets is active. The pointer stays still. The ring firmware stays unchanged.

![Pair the ring, start Shizuku, grant access in Radblatt and open MobileSheets](docs/setup.svg)

## Set up a tablet

1. Pair the JX-11 in Android Bluetooth settings. Leave the ring in its normal power-on mode. Stop any previous ADB ring bridge.
2. Install and start [Shizuku](https://shizuku.rikka.app/guide/setup/) using a computer or wireless debugging on Android 11 and later. Restart Shizuku after each tablet reboot.
3. Install the release APK. The interface is in German. Tap **Zugriff erlauben** and approve the Shizuku prompt. Only grant this powerful shell access to a build you trust.
4. Tap **Verbundene Ringe aktualisieren**. Leave **Erster verbundener JX-11** selected or pick one address if several rings are connected. One ring is active per tablet.
5. Tap **Steuerung starten**, then **MobileSheets öffnen**. Allow about three seconds. Map Page Up to previous page and Page Down to next page in MobileSheets. Open the middle of a multi-page score and turn the wheel down to advance, then up to go back.

## Assign wheel directions and buttons

Pause control before updating. Install the signed APK over the previous version. Choose a key for **Links** (left), **Mitte** (centre) and **Rechts** (right) and both wheel directions under **Rad und Tasten**. Swap wheel assignments with **Radbelegungen tauschen**. **Auf Standard zurücksetzen** restores wheel up/down to Page Up/Down and resets all three buttons while keeping the ring and interval. Start control to save. The left, centre and right buttons default to Page Up, off and Page Down. Try F1, F2 and F3 for separate pedal actions in MobileSheets.

Side buttons respond to zoom and previous/next track events. The centre slot handles volume up/down and play/pause. Physical click patterns depend on the ring mode. Each key-down event triggers one command. Direction reversal and repeat filtering apply only to the wheel.

## Choose the pace

Tap **Steuerung pausieren**, choose an interval, then start again. Try **220 ms** for browsing or **150 ms** for faster turns. Start with **320 ms** for performance and increase to **450 or 600 ms** if one turn skips pages. The interval filters repeats in the same direction. It does not delay the first turn or a change of direction.

## Compatibility

| Environment | Result |
| --- | --- |
| Galaxy Tab S5e (SM-T725), Android 11, JX-11 | Both directions and pointer suppression tested |
| Other Android 10+ devices | Untested. Vendors may restrict input access or key injection |
| MobileSheets | Targets `com.zubersoft.mobilesheetspro` |
| Other rings | Untested. The decoder expects ABS_Y changes of +20 and −30 |

If the ring sleeps, wake it and wait for Bluetooth to reconnect. If Android stops the service, restart Shizuku and Radblatt as needed. Check both directions before performing. When reporting compatibility, include the tablet model, Android version and wheel behaviour. Omit device addresses and serial numbers.

## Access and limitations

A Shizuku user service checks window focus and input devices locally with `dumpsys`. It takes exclusive input from the selected ring while the MobileSheets main activity or pedal setup has focus, including some menus. It also maps previous/next media and zoom button events and suppresses other ring input. Switching apps may take a moment to release the ring. Pause Radblatt to restore ordinary ring behaviour. The app requests no Internet permission. Shizuku grants broad shell privileges. Root was unnecessary on the tested tablet.

## Build and test

Use JDK 17, Gradle 8.9 (installed separately), Android SDK 35, NDK 27.3.13750724 and CMake 3.22.1. Set ANDROID_HOME and run `gradle :app:assembleDebug`. CI builds a debug APK. It uses a different signing key, so it cannot update the release installation.

Run the decoder tests without Android:

```sh
javac -encoding UTF-8 -d checks app/src/main/java/de/radblatt/ring/Decoder.java tests/DecoderTest.java
java -cp checks de.radblatt.ring.DecoderTest
```

The v0.2.0 APK carries Android version 0.2.0 (code 4) and was built directly with Android Build Tools 35.0.1, JDK 17 and NDK r27d.

[MIT license](LICENSE) · [Shizuku API 13.1.5 license](app/src/main/assets/Shizuku-API-LICENSE.txt). Install the Shizuku manager separately. Radblatt is an independent project.
