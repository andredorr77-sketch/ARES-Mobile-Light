# ARES Mobile Light (Android)

Lokaler Android-Prototyp für das ARES-Projekt. Version 0.1.0.

## Enthalten
- Jetpack-Compose-Dashboard
- lokaler Fortschrittswert (Startwert 12 %, ausdrücklich nur Platzhalter)
- lokale Aufgabenliste und Aktivitätsprotokoll
- manuelle lokale Prüfung
- periodischer Hintergrund-Worker mit Android WorkManager (15 Minuten Mindestintervall)
- keine Netzwerkberechtigungen und keine externe Datenübertragung

## Bauen
1. Android Studio (aktuelle stabile Version) installieren.
2. Dieses Projektverzeichnis öffnen.
3. Gradle-Synchronisierung durchführen.
4. Ein Android-Gerät oder Emulator mit Android 8.0+ auswählen.
5. `app` ausführen oder über **Build > Build APK(s)** eine APK erstellen.

## Grenzen
- Die App ist lokal und hat noch keine Verbindung zu ChatGPT, Memory, Projektdateien oder ChatGPT-Automations.
- Android WorkManager garantiert keine minutengenaue Ausführung; periodische Arbeit hat mindestens 15 Minuten Abstand und kann durch Energiesparfunktionen verzögert werden.
- Der Fortschrittswert ist momentan ein lokaler Platzhalter und wird nicht automatisch aus dem ChatGPT-Dashboard synchronisiert.
- Noch kein APK-Binary enthalten; das Projekt ist der Android-Studio-Quellcode.

## Nächste sinnvolle Ausbaustufen
1. Export/Import der ARES-Projektdatei (JSON).
2. Optionaler, vom Nutzer aktivierter API-Modus mit sicherer Backend-Vermittlung (kein API-Schlüssel direkt in der APK).
3. Benachrichtigungen und feinere Statusmeldungen.
