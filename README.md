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

## Two ring modes

The JX-11 can stay in its power-on mode. Radblatt recognizes its swipe gestures and the direct wheel signals after switching. Both modes share your existing assignments by default.

1. Pause control and enable **Modi getrennt belegen** under **Rad und Tasten**. The first time, Radblatt copies your current assignments into the second profile.
2. Choose both wheel directions and all three buttons separately for each mode. For example, turn pages in mode 1 and assign F1/F2 in MobileSheets to switch songs in mode 2.
3. Start control to save. Swap and reset apply only to their own profile. Both profiles share the ring selection and repeat interval.

The switch configures Radblatt. Change hardware modes on the ring as usual. After switching, use the wheel or a swipe/zoom button first. That action already uses the matching profile. Volume and media events alone cannot identify the mode, so they use the last detected profile, initially mode 1.

Turning the option off applies profile 1 to both modes and preserves profile 2 for later. Other recognized MobileSheets screens suppress ring input while Radblatt has exclusive control.

## Assign wheel directions and buttons

Pause control before updating. Install the signed APK over the previous version. Choose a key for **Links** (left), **Mitte** (centre) and **Rechts** (right) and both wheel directions under **Rad und Tasten**. Swap wheel assignments with **Radbelegungen tauschen**. **Auf Standard zurücksetzen** restores wheel up/down to Page Up/Down and resets all three buttons while keeping the ring and interval. Start control to save. The left, centre and right buttons default to Page Up, off and Page Down. Try F1, F2 and F3 for separate pedal actions in MobileSheets.

Side buttons respond to zoom and previous/next track events. The centre slot handles volume up/down and play/pause. Physical click patterns depend on the ring mode. Each key-down event triggers one command. Direction reversal and repeat filtering apply only to the wheel.

## Choose the pace

Tap **Steuerung pausieren**, choose an interval, then start again. Try **220 ms** for browsing or **150 ms** for faster turns. Start with **320 ms** for performance and increase to **450 or 600 ms** if one turn skips pages. The interval filters repeats in the same direction. It does not delay the first turn or a change of direction.

## Compatibility

| Environment | Result |
| --- | --- |
| Galaxy Tab S5e (SM-T725), Android 11, JX-11 | Both directions and pointer suppression tested |
| Honor Pad (HEY3-W00), Android 16, JX-11 | Both ring modes confirmed with the 0.3.1 beta, including the wheel and side buttons |
| Other Android 10+ devices | Untested. Vendors may restrict input access or key injection |
| MobileSheets | Targets `com.zubersoft.mobilesheetspro` |
| Other rings | Untested. The decoder expects JX-11 swipe patterns or ABS_Y changes of +20 and −30 |

On the Honor Pad, Android exposes one JX-11 as three input devices. From version 0.3.1, Radblatt groups the matching channels automatically. Pair the ring only once.

If the ring sleeps, wake it and wait for Bluetooth to reconnect. If Android stops the service, restart Shizuku and Radblatt as needed. Check both directions before performing. When reporting compatibility, include the tablet model, Android version and wheel behaviour. Omit device addresses and serial numbers.

## Access and limitations

A Shizuku user service checks window focus and input devices locally with `dumpsys`. It takes exclusive input from the selected ring while a recognized MobileSheets window has focus, including some menus. It also maps previous/next media and zoom button events and suppresses other ring input. Switching apps may take a moment to release the ring. Pause Radblatt to restore ordinary ring behaviour. The app requests no Internet permission. Shizuku grants broad shell privileges. Root was unnecessary on the tested tablet.

## Build and test

Use JDK 17, Gradle 8.9 (installed separately), Android SDK 35, NDK 27.3.13750724 and CMake 3.22.1. Set ANDROID_HOME and run `gradle :app:assembleDebug`. CI builds a debug APK. It uses a different signing key, so it cannot update the release installation.

Run the decoder tests without Android:

```sh
javac -encoding UTF-8 -d checks app/src/main/java/de/radblatt/ring/Decoder.java tests/DecoderTest.java
java -cp checks de.radblatt.ring.DecoderTest
```

The v0.3.1 APK carries Android version 0.3.1 (code 9) and was built directly with Android Build Tools 35.0.1, JDK 17 and NDK r27d.

[MIT license](LICENSE) · [Shizuku API 13.1.5 license](app/src/main/assets/Shizuku-API-LICENSE.txt). Install the Shizuku manager separately. Radblatt is an independent project.
