# Radblatt

[English](README.md) · [APK herunterladen](https://github.com/JoeSann/Radblatt/releases/latest)

Mit dem leisen Drehrad des JX-11 in MobileSheets blättern.

![JX-11 koppeln, Shizuku starten, Radblatt freigeben, MobileSheets öffnen](docs/setup.svg)

## Zwei Ringmodi, eine oder zwei Belegungen

Der JX-11 kann im Startmodus bleiben. Radblatt erkennt die simulierten Wischgesten und die direkten Radsignale nach dem Umschalten. Standardmäßig gilt dieselbe Belegung in beiden Modi. Vorhandene Einstellungen bleiben beim Update erhalten.

1. **Steuerung pausieren** und unter **Rad und Tasten** den Schalter **Modi getrennt belegen** einschalten. Beim ersten Einschalten kopiert Radblatt die erste Belegung in die zweite.
2. Rad hoch, Rad runter, Links, Mitte und Rechts je Modus einstellen. Beispielsweise in Modus 1 seitenweise blättern und in Modus 2 mit F1 und F2 zwischen Stücken wechseln. Dazu die Funktionstasten in MobileSheets den gewünschten Aktionen zuweisen.
3. Mit **Steuerung starten** speichern. Tauschen und Zurücksetzen gelten nur für den jeweiligen Abschnitt. Ringauswahl und Mindestabstand gelten für beide Modi.

Der Schalter ändert die Belegung in der App. Den Ring selbst schaltest du wie bisher um. Nach dem Wechsel zuerst am Rad drehen oder eine Wisch- bzw. Zoomtaste benutzen. Diese Aktion wird bereits mit der passenden Belegung ausgeführt. Lautstärke- und Mediensignale sind mehrdeutig und verwenden den zuletzt erkannten Modus, anfangs Modus 1.

Schaltest du die getrennte Belegung aus, gilt wieder Modus 1 für beide. Die zweite Belegung bleibt für später gespeichert. In weiteren erkannten MobileSheets-Ansichten sperrt Radblatt die Eingaben des Rings, solange es ihn exklusiv hält.

## Rad und Tasten belegen

Vor dem Update die Steuerung pausieren. Die signierte APK über die bisherige Version installieren und Radblatt öffnen.

Unter **Rad und Tasten** für Rad hoch und Rad runter sowie für Links, Mitte und Rechts je eine Taste auswählen. **Steuerung starten** speichert alle fünf Einstellungen. Zum Anlernen in MobileSheets zum Beispiel F1, F2 und F3 wählen. Im Dialog für die gewünschte Pedalaktion die entsprechende Ringtaste drücken. Auch die Pedalansicht wird erkannt. **Radbelegungen tauschen** vertauscht beide Richtungen. **Auf Standard zurücksetzen** stellt Bild hoch und Bild runter für das Rad sowie Bild hoch, Aus und Bild runter für die drei Tasten ein. Ring und Tempo bleiben erhalten. Zum Speichern die Steuerung starten.

Die Seitentasten reagieren auf Zoom- und Mediensignale. Die Mitte reagiert auf Lauter, Leiser oder Wiedergabe/Pause. Welche Signale die Firmware bei einem einfachen oder doppelten Klick liefert, hängt vom Ringmodus ab. Radblatt erzeugt pro erkanntem Tastendruck einen Befehl. Die Drehrichtung und der Mindestabstand gelten nur fürs Rad.

## Blättertempo

Steuerung pausieren, Abstand wählen und wieder starten. 150 oder 220 ms zum Durchblättern, 320 ms als Standard, 450 oder 600 ms bei Doppelblättern. Der erste Schritt und Richtungswechsel wirken sofort.

## Auf einem weiteren Tablet

1. Android 10 oder höher. In Android den JX-11 koppeln. Den Ring im normalen Startmodus lassen. MobileSheets (com.zubersoft.mobilesheetspro) öffnen und Bild hoch / Bild runter den Aktionen vorherige / nächste Seite zuordnen. Mit einem mehrseitigen Stück in der Mitte testen.
2. Shizuku aus dem offiziellen Projekt installieren und starten. Anleitung mit PC oder ab Android 11 per WLAN-Debugging unter https://shizuku.rikka.app/guide/setup/ . Nach einem vollständigen Neustart Shizuku erneut starten. Für Radblatt ist kein Root nötig. Der Hersteller kann trotzdem den Zugriff auf Eingabegeräte oder die Einspeisung von Tasten sperren.
3. Die signierte APK installieren. Radblatt öffnen, „Zugriff erlauben“ und in Shizuku bestätigen. Das gibt Radblatt weitreichende Shell-Rechte. Nur einer vertrauenswürdigen APK gewähren. Die App hat keine Internetberechtigung. Der Dienst liest per dumpsys den Fensterfokus und die Eingabegeräteliste und verarbeitet Ereignisse des gewählten Rings lokal.
4. Eine eventuell laufende ADB-Brücke beenden.
5. „Verbundene Ringe aktualisieren“ wählen. Für einen Ring genügt „Erster verbundener JX-11“. Für mehrere Ringe auf demselben Tablet eine angezeigte Adresse auswählen. Die Auswahl ist auf einen aktiven Ring je Tablet begrenzt. Ohne sichtbare Adresse ist nur die automatische Auswahl möglich.
6. „Steuerung starten“, dann „MobileSheets öffnen“. Etwa drei Sekunden warten. Im normalen Modus dreht man für vorwärts nach unten. Bei doppelten Wechseln die Pause vergrößern. Zum Ändern „Steuerung pausieren“ wählen, danach erneut starten.
7. Nach einem Neustart Shizuku und Radblatt öffnen und die Steuerung starten. Wenn Android, Shizuku oder das System den Dienst beendet, ebenfalls neu starten. Nach dem Aufwachen des Rings kurz auf die Wiederverbindung warten. Beim Wechsel der App ist eine kurze Verzögerung möglich.

## Verhalten und Grenzen

Die Hauptansicht und die Pedalbelegung werden erkannt. Das kann auch die Bibliothek oder Dialoge derselben Aktivität umfassen. Dort erhält Radblatt den Ring exklusiv. Der eingebaute Touchscreen bleibt separat. Andere Ringaktionen außer den unterstützten Rad-, Medien- und Zoomereignissen werden in dieser Zeit unterdrückt. Die Zuordnung der Tasten ist unabhängig von der Drehrichtung. Große Koordinatensprünge werden ignoriert. Der erste Schritt nach einer Positionsrücksetzung kann verloren gehen. Der Dienst fragt den Fensterfokus regelmäßig ab, was Akku kostet. Beim Verlassen von MobileSheets wird der Zugriff freigegeben. Zum Beenden in Radblatt pausieren. Bei Problemen Shizuku stoppen oder Tablet neu starten. Die Firmware bleibt unverändert.

## Kompatibilität

| Tablet | Android | Praxistest mit JX-11 |
| --- | --- | --- |
| Galaxy Tab S5e (SM-T725) | 11 | Beide Drehrichtungen getestet. Der Mauszeiger bleibt stehen. |
| Honor Pad (HEY3-W00) | 16 | Beide Ringmodi funktionieren. Rad und Seitentasten wurden mit der Beta von 0.3.1 getestet. |

Auf dem Honor Pad meldet Android den JX-11 als drei Eingabegeräte. Ab Version 0.3.1 fasst Radblatt die zugehörigen Kanäle automatisch zusammen. Den Ring nur einmal koppeln. Wenn die Steuerung nach einem Neustart ausbleibt, zuerst prüfen, ob Shizuku läuft.

Andere Varianten können abweichen. Vor einem Auftritt beide Richtungen mit dem eigenen Tablet testen.

## Quellcode

Das Verzeichnis mit settings.gradle in Android Studio öffnen. JDK 17, Gradle 8.9, Android Gradle Plugin 8.7.3, SDK 35, NDK 27.3.13750724 und CMake verwenden. Gradle lokal bereitstellen (kein Wrapper im Archiv). Build mit gradle :app:assembleDebug. Für einen eigenen Release einen eigenen Schlüssel verwenden. Der private Signierschlüssel der ausgelieferten Version liegt nicht im Archiv. Eigene Builds mit einem anderen Schlüssel erfordern das Entfernen der vorherigen App. Vorher die Steuerung pausieren.

Die Tests lassen sich aus dem Projektordner ohne Android ausführen.

    javac -encoding UTF-8 -d checks app/src/main/java/de/radblatt/ring/Decoder.java tests/DecoderTest.java
    java -cp checks de.radblatt.ring.DecoderTest

Die gelieferte APK wurde direkt mit Android Build-Tools 35.0.1, JDK 17 und NDK r27d gebaut. GitHub Actions baut eine eigene Debug-Version. Shizuku API 13.1.5 von RikkaW, Lizenz in app/src/main/assets/Shizuku-API-LICENSE.txt. Die Shizuku-Manager-App ist separat erhältlich.
