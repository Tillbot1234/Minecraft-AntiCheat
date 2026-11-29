# Minecraft-AntiCheat

Ein serverseitiges Anti-Cheat-Projekt mit vorbereitetem KI-Spieler-Grundmodell für Minecraft Java **26.3**.

## Zielplattform
- Minecraft Java Edition: **26.3**
- Server-API: **Paper 26.3**
- Java: **25**
- Build-System: **Gradle**

## Aktueller Stand
Das Repository enthält eine Bewertungslogik, erste Bewegungs- und Reach-Heuristiken, ein Paper-Plugin-Grundgerüst und ein erstes KI-Grundmodell.

### Ingame-Chat
- Ein Paper-Chat-Listener nimmt öffentliche Chatnachrichten entgegen.
- Ein Bot kann mit `RechnerBot-01 Hallo` oder `@RechnerBot-01 Hallo` direkt angesprochen werden.
- Nach der direkten Ansprache kann derselbe Bot bis zu 45 Sekunden lang auf Folge-Nachrichten desselben Spielers reagieren, ohne dass sein Name erneut genannt werden muss.
- Pro Spieler wird ein begrenzter Gesprächsverlauf mit maximal acht Nachrichten im Arbeitsspeicher gehalten. Dieser Verlauf wird nicht auf Festplatte gespeichert.
- Die Erkennung umfasst Begrüßungen, Fragen, Hilfe, Cheat-Meldungen, Verabschiedungen, Dank, Serverprobleme und typische Minecraft-Themen.
- Antworten fragen bei unklaren Anliegen nach und greifen begrenzt auf den vorherigen Gesprächsverlauf zurück.
- Ein Cooldown begrenzt die Antwortfrequenz.
- Die fünf Profile haben unterschiedliche Namen und Persönlichkeitsbeschreibungen.

### KI-Grundmodell
- `ChatMessage`, `ChatIntent` und `ChatInterpreter` bilden die Schnittstelle für Chatverständnis.
- `BasicChatInterpreter` ist eine Schlüsselwort-Heuristik, kein großes Sprachmodell.
- `BasicChatResponder` liefert regelbasierte, teilweise kontextbezogene Antworten; es kann keine beliebigen Fragen zuverlässig beantworten.
- `ConversationMemory` hält einen kleinen, flüchtigen Gesprächskontext pro Spieler.
- `AiCore` verbindet Chatverständnis und die evidenzbasierte Spielerbewertung.
- Die fünf Bot-Profile sind noch keine sichtbaren oder verbundenen Minecraft-Spieler.

## Wichtige Grenzen
- Noch kein externes Sprachmodell: keine freie, tiefe oder zuverlässige Unterhaltung und kein echtes Lernen.
- Gesprächskontext ist flüchtig und wird beim Neustart des Servers gelöscht.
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