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
- Die API-Anfrage setzt `store:false`; trotzdem werden die übermittelten Chatnachrichten an OpenAI gesendet und unterliegen den geltenden API-Datenschutzbedingungen.
- Ohne API-Schlüssel oder bei API-Fehlern wird automatisch auf die Offline-Antworten zurückgegriffen.
- `OPENAI_MODEL` kann optional das Modell festlegen; Standard ist `gpt-6.2-astra`.
- Ein Cooldown begrenzt die Antwortfrequenz. Antworten sind auf 400 Zeichen gekürzt.

### API-Konfiguration und Datenschutz
- `OPENAI_API_KEY` muss als geheime Umgebungsvariable auf dem Server gesetzt werden. `OPENAI_MODEL` ist optional.
- Niemals einen API-Schlüssel in GitHub, Chatnachrichten, Screenshots oder den Java-Quellcode schreiben.
- API-Aufrufe können Kosten verursachen. Die Einrichtung und Kostenkontrolle sollte ein erziehungsberechtigter Serververantwortlicher übernehmen.
- Chatdaten werden nur für die Antwort übermittelt; im Plugin wird der Gesprächsverlauf nicht dauerhaft gespeichert.

### Tests und Build
- JUnit-Tests prüfen die Gesprächsspeicherung, einfache Absichtserkennung und das Auslesen von API-Antworten.
- GitHub Actions führt bei Pushes auf `main` und `feature/ki-verhalten-v1` sowie bei Pull Requests nach `main` `gradle clean test build` mit Java 25 aus.
- Bei erfolgreichem Build wird das Plugin-JAR als Workflow-Artefakt hochgeladen.

## Weiterhin nicht implementiert
- Die fünf Profile sind noch keine echten Client-Verbindungen oder NPC-Entitäten; sie senden Antworten über den Serverchat.
- Skin, Bewegungssteuerung und Spielerinteraktionen sind noch nicht eingebunden.
- Die Berechtigungen für Bot-Moderation sind nur in `plugin.yml` vorbereitet; Vanish- und Ban-Funktionen existieren noch nicht.
- Anti-Cheat-Detektoren sind noch nicht mit Live-Spielerereignissen verbunden. Keine automatischen Kicks oder Banns.
- Der Workflow wurde eingerichtet, aber sein erster Lauf und ein echter Ingame-Test müssen noch abgewartet werden.

## Build lokal
JDK 25 und Gradle 9.2.1 installieren und im Projektordner `gradle clean test build` ausführen. Das Plugin-JAR liegt nach erfolgreichem Build unter `build/libs/`.

Details: [KI-Verhalten Version 1](docs/KI-VERHALTEN.md) und [KI-Spieler-Architektur](docs/KI-SPIELER-ARCHITEKTUR.md).