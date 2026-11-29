# Minecraft-AntiCheat

Ein serverseitiges Anti-Cheat-Projekt mit vorbereitetem KI-Spieler-Grundmodell für Minecraft Java **26.3**.

## Zielplattform
- Minecraft Java Edition: **26.3**
- Server-API: **Paper 26.3**
- Java: **25**
- Build-System: **Gradle**

## Aktueller Stand
Das Repository enthält eine Bewertungslogik, erste Bewegungs- und Reach-Heuristiken, ein Paper-Plugin-Grundgerüst und ein erstes KI-Grundmodell.

### Ingame-Chat (neu angebunden)
- Ein Paper-Chat-Listener nimmt öffentliche Chatnachrichten entgegen.
- Ein Bot antwortet nur, wenn er direkt mit seinem Namen angesprochen wird, zum Beispiel `RechnerBot-01 Hallo`.
- Die fünf Profile haben unterschiedliche Namen und Persönlichkeitsbeschreibungen.
- Es gibt einen kurzen Antwort-Cooldown pro Absender, damit Chat-Antworten nicht spammen.
- Die Offline-Erkennung sortiert einfache Absichten (Begrüßung, Frage, Hilfe, Cheat-Meldung, Verabschiedung) und gibt passende vorbereitete Antworten aus.

### KI-Grundmodell
- `ChatMessage`, `ChatIntent` und `ChatInterpreter` bilden die Schnittstelle für Chatverständnis.
- `BasicChatInterpreter` ist eine einfache Schlüsselwort-Heuristik, kein großes Sprachmodell.
- `BasicChatResponder` liefert einfache regelbasierte Antworten.
- `AiCore` verbindet Chatverständnis und die evidenzbasierte Spielerbewertung.
- Die fünf Bot-Profile sind noch keine sichtbaren oder verbundenen Minecraft-Spieler.

## Wichtige Grenzen
- Noch kein externes Sprachmodell: keine freie, tiefe oder zuverlässige kontextuelle Unterhaltung und kein dauerhaftes Gesprächsgedächtnis.
- Chat-Antworten erfolgen nur nach direkter Ansprache eines Bot-Namens.
- Die fünf Profile sind noch keine echten Client-Verbindungen oder NPC-Entitäten; sie senden Antworten über den Serverchat.
- Skin, Bewegungssteuerung und Spielerinteraktionen sind noch nicht eingebunden.
- Die Berechtigungen für Bot-Moderation sind nur in `plugin.yml` vorbereitet; Vanish- und Ban-Funktionen existieren noch nicht.
- Anti-Cheat-Detektoren sind noch nicht mit Live-Spielerereignissen verbunden. Keine automatischen Kicks oder Banns.
- Der Build wurde durch diese Änderung nicht ausgeführt oder bestätigt; die Paper-API-Abhängigkeit muss noch mit einem echten Gradle-Build geprüft werden.

## Bauen
Zum Bauen werden JDK 25 und Gradle benötigt. Im Projektordner `gradle build` ausführen. Das Plugin-JAR liegt nach erfolgreichem Build unter `build/libs/`.

## Nächste Schritte
1. Paper-26.3-API-Abhängigkeit verifizieren und einen erfolgreichen Build bestätigen.
2. Externen Sprachmodell-Provider für offene, kontextuelle Antworten ergänzen (mit Datenschutz, Rate-Limits und sicherer Fehlerbehandlung).
3. Entscheidung und Umsetzung für echte Client-Bots oder serverseitige NPCs treffen.
4. Anti-Cheat-Event-Adapter und Tests ergänzen.
5. Moderationsaktionen mit eng begrenzten Berechtigungen und Audit-Log implementieren.

Details: [KI-Verhalten Version 1](docs/KI-VERHALTEN.md) und [KI-Spieler-Architektur](docs/KI-SPIELER-ARCHITEKTUR.md).