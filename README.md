# Minecraft-AntiCheat

Ein serverseitiges Anti-Cheat-Projekt mit vorbereitetem KI-Spieler-Grundmodell für Minecraft Java **26.3**.

## Zielplattform
- Minecraft Java Edition: **26.3**
- Server-API: **Paper 26.3**
- Java: **25**
- Build-System: **Gradle**

## Aktueller Stand
Das Repository enthält eine Bewertungslogik, erste Bewegungs- und Reach-Heuristiken, ein Paper-Plugin-Grundgerüst und ein erstes KI-Grundmodell.

### KI-Grundmodell (neu)
- Fünf Bot-Profile mit Namen und unterschiedlichen Persönlichkeitsbeschreibungen sind definiert.
- `ChatMessage`, `ChatIntent` und `ChatInterpreter` bilden die Schnittstelle für eingehende öffentliche Chatnachrichten.
- `BasicChatInterpreter` erkennt einige einfache deutsche/englische Absichten (Begrüßung, Frage, Hilfe, Cheat-Meldung, Verabschiedung). Das ist eine Offline-Heuristik, kein großes Sprachmodell und kein echtes kontextuelles Sprachverständnis.
- `AiCore` verbindet die Chat-Intent-Schnittstelle mit der bestehenden evidenzbasierten Spielerbewertung.
- `DetectionEngine` sammelt serverseitig gelieferte Signale und empfiehlt bei Auffälligkeiten eine Admin-Prüfung. Es werden keine Banns ausgeführt.

## Wichtige Grenzen
- Noch kein Paper-Chat-Listener: Live-Chat wird aktuell nicht an `AiCore` übergeben.
- Noch keine KI-Antwortgenerierung oder externe Sprachmodell-Anbindung.
- Die fünf Profile sind noch keine sichtbaren oder verbundenen Minecraft-Spieler.
- Skin, Bewegungssteuerung, Interaktionen und Bot-Verbindungen sind noch nicht eingebunden.
- Die Berechtigungen für Bot-Moderation sind nur in `plugin.yml` vorbereitet; Vanish- und Ban-Funktionen existieren noch nicht.
- Anti-Cheat-Detektoren sind noch nicht mit Live-Spielerereignissen verbunden. Keine automatischen Kicks oder Banns.

## Bauen
Zum Bauen werden JDK 25 und Gradle benötigt. Im Projektordner `gradle build` ausführen. Das Plugin-JAR liegt nach erfolgreichem Build unter `build/libs/`.

## Nächste Schritte
1. Paper-26.3-API-Abhängigkeit verifizieren und einen erfolgreichen Build bestätigen.
2. Paper-Chat-Listener an `AiCore` anbinden.
3. Einen echten Sprachmodell-Provider für kontextuelle Antworten ergänzen (mit Rate-Limits und sicherer Fehlerbehandlung).
4. Entscheidung und Umsetzung für echte Client-Bots oder serverseitige NPCs treffen.
5. Anti-Cheat-Event-Adapter und Tests ergänzen.
6. Moderationsaktionen mit eng begrenzten Berechtigungen und Audit-Log implementieren.

Details: [KI-Verhalten Version 1](docs/KI-VERHALTEN.md) und [KI-Spieler-Architektur](docs/KI-SPIELER-ARCHITEKTUR.md).