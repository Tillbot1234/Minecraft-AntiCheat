# Minecraft-AntiCheat

Ein serverseitiges Anti-Cheat-Projekt mit vorbereitetem KI-Spieler-Grundmodell für Minecraft Java **26.3**.

## Zielplattform
- Minecraft Java Edition: **26.3**
- Server-API: **Paper 26.3**
- Java: **25**
- Build-System: **Gradle 9.2.1**

## Aktueller Stand
Das Repository enthält eine Bewertungslogik, erste Bewegungs- und Reach-Heuristiken, ein Paper-Plugin-Grundgerüst und ein KI-Chat-System.

### Ingame-Chat und Sprachmodell
- Ein Paper-Chat-Listener nimmt öffentliche Chatnachrichten entgegen.
- Ein Bot kann mit `RechnerBot-01 Hallo` oder `@RechnerBot-01 Hallo` direkt angesprochen werden.
- Nach der direkten Ansprache kann derselbe Bot bis zu 45 Sekunden lang auf Folge-Nachrichten desselben Spielers reagieren.
- Pro Spieler werden maximal acht Nachrichten flüchtig im Arbeitsspeicher gehalten; es gibt keine lokale Chat-Verlaufsdatei.
- Ist `OPENAI_API_KEY` auf dem Server gesetzt, nutzt der Chat-Listener asynchron die OpenAI Responses API. Der Server-Thread wartet nicht auf die Antwort.
- Standardmodell ist `gpt-6.2-astra`; `OPENAI_MODEL` kann optional ein anderes für dein API-Projekt verfügbares Modell festlegen.
- JSON-Anfragen und API-Antworten werden mit Gson verarbeitet; Gson wird in das Plugin-JAR eingebettet und umbenannt, damit keine Serverbibliothek vorausgesetzt wird.
- Die Anfrage setzt `store:false`. Chatnachrichten werden trotzdem an OpenAI übermittelt und unterliegen den geltenden API-Datenschutzbedingungen.
- Ohne API-Schlüssel oder bei API-Fehlern wird automatisch auf die Offline-Antworten zurückgegriffen.
- Ein Cooldown begrenzt die Antwortfrequenz. Antworten sind auf 400 Zeichen gekürzt.

### API-Konfiguration und Datenschutz
- `OPENAI_API_KEY` muss als geheime Umgebungsvariable auf dem Server gesetzt werden. `OPENAI_MODEL` ist optional.
- Niemals einen API-Schlüssel in GitHub, Chatnachrichten, Screenshots oder den Java-Quellcode schreiben.
- API-Aufrufe können Kosten verursachen. Die Einrichtung und Kostenkontrolle sollte ein erziehungsberechtigter Serververantwortlicher übernehmen.
- Chatdaten werden im Plugin nicht dauerhaft gespeichert. Die letzten acht Nachrichten pro Spieler liegen nur flüchtig im Arbeitsspeicher.

### Tests und Build
- JUnit-Tests prüfen Gesprächsspeicherung, Absichtserkennung und das robuste Auslesen der Responses-API-Antworten.
- GitHub Actions führt `gradle clean test build` mit Java 25 aus.
- Das gebaute Plugin-JAR enthält Gson und wird als Workflow-Artefakt hochgeladen, sobald der Build erfolgreich ist.

## Weiterhin nicht implementiert
- Die fünf Profile sind noch keine echten Client-Verbindungen oder NPC-Entitäten; sie senden Antworten über den Serverchat.
- Skin, Bewegungssteuerung und Spielerinteraktionen sind noch nicht eingebunden.
- Die Berechtigungen für Bot-Moderation sind nur in `plugin.yml` vorbereitet; Vanish- und Ban-Funktionen existieren noch nicht.
- Anti-Cheat-Detektoren sind noch nicht mit Live-Spielerereignissen verbunden. Keine automatischen Kicks oder Banns.
- Der Build muss in GitHub Actions erfolgreich durchlaufen und anschließend auf einem Testserver geprüft werden.

## Build lokal
JDK 25 und Gradle 9.2.1 installieren und im Projektordner `gradle clean test build` ausführen. Das Plugin-JAR liegt nach erfolgreichem Build unter `build/libs/`.

Details: [KI-Verhalten Version 1](docs/KI-VERHALTEN.md) und [KI-Spieler-Architektur](docs/KI-SPIELER-ARCHITEKTUR.md).