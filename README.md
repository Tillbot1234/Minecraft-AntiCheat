# Minecraft-AntiCheat

Ein serverseitiges Anti-Cheat-Projekt mit KI-Chat und optionaler Citizens-NPC-Integration für Minecraft Java **26.3**.

## KI-NPCs (Citizens)
- Das Plugin kann fünf persistente Spieler-NPCs über die Citizens-API anlegen: RechnerBot-01 bis RechnerBot-05.
- Beim ersten Start werden die NPCs rund um den Welt-Spawn erzeugt; ihre Citizens-IDs werden in der Plugin-Konfiguration gespeichert, damit bei Neustarts keine Duplikate entstehen.
- Rechtsklick auf einen NPC startet einen Chat-Kontext und zeigt an, wie man ihn anspricht.
- Danach kann der NPC per Chatname oder `@RechnerBot-01 Hallo` angesprochen werden; die vorhandene Sprachmodell-Anbindung beantwortet die Nachricht.
- Die NPCs sind keine echten Client-Verbindungen. Sie laufen nicht eigenständig herum, spielen keine Minigames und führen keine Weltaktionen aus.
- Citizens ist eine optionale Laufzeit-Abhängigkeit (`softdepend`). Ohne Citizens bleiben die fünf Profile chat-only.
- Optional kann `npc-skin-player-name` in der Plugin-Konfiguration auf einen Minecraft-Spielernamen gesetzt werden. Citizens lädt dann für alle fünf NPCs dieselbe Spielerskin. Die zuvor erstellte PNG-Datei ist noch nicht direkt als Skin-Textur eingebunden.

## Sprachmodell und Chat
- Ist `OPENAI_API_KEY` auf dem Server gesetzt, nutzt der Chat-Listener asynchron die OpenAI Responses API.
- Standardmodell ist `gpt-6.2-astra`; `OPENAI_MODEL` kann optional ein anderes für dein API-Projekt verfügbares Modell festlegen.
- JSON-Anfragen und API-Antworten werden mit Gson verarbeitet; Gson wird in das Plugin-JAR eingebettet.
- Die Anfrage setzt `store:false`. Chatnachrichten werden trotzdem an OpenAI übermittelt und unterliegen den geltenden API-Datenschutzbedingungen.
- Ohne API-Schlüssel oder bei API-Fehlern wird auf Offline-Antworten zurückgegriffen.
- Der Gesprächsverlauf umfasst maximal acht Nachrichten pro Spieler und wird nicht dauerhaft auf der Festplatte gespeichert.

## Konfiguration und Datenschutz
- `OPENAI_API_KEY` muss als geheime Umgebungsvariable auf dem Server gesetzt werden. Niemals den Schlüssel in GitHub, Chatnachrichten oder Java-Quellcode schreiben.
- API-Aufrufe können Kosten verursachen. Einrichtung und Kostenkontrolle sollte ein erwachsener Serververantwortlicher übernehmen.
- `npc-skin-player-name` ist optional und verwendet einen öffentlichen Minecraft-Spielernamen als Skin-Quelle.

## Build
- Citizens wird nur zum Kompilieren benötigt und nicht in das Plugin-JAR gepackt. Auf dem Zielserver muss eine zur Paper-Version passende Citizens-Version installiert sein.
- JUnit-Tests prüfen Gesprächsspeicherung, Absichtserkennung und das Auslesen der Responses-API-Antworten.
- GitHub Actions führt `gradle clean test build` mit Java 25 aus und lädt bei Erfolg das Plugin-JAR hoch.

## Noch nicht implementiert
- Die fünf NPCs sind sichtbare Citizens-Spieler-NPCs, aber keine echten Minecraft-Client-Spieler.
- Automatische Bewegung, eigenes Erkunden, Bauen, Kämpfen und selbstständige Spielentscheidungen sind noch nicht implementiert.
- Die zuvor generierte Roboter-PNG ist noch nicht als Citizens-Skin-Textur eingebunden; dafür werden signierte Skin-Texturdaten oder ein geeigneter Skin-Name benötigt.
- Vanish- und Ban-Funktionen existieren nicht; die entsprechenden Berechtigungen sind nur vorbereitet.
- Anti-Cheat-Detektoren sind noch nicht mit Live-Spielerereignissen verbunden.
- Der Build und ein Ingame-Test müssen noch erfolgreich durchlaufen werden.

## Aternos-Hinweis
Aternos erlaubt nur Plugins aus seiner eigenen Content-Bibliothek. Ein selbst gebautes Plugin-JAR kann dort nicht einfach hochgeladen werden. Auch Citizens muss dort als kompatible Version verfügbar sein. Prüfe die installierbaren Plugins auf der Content-Seite des Servers.

Details: [KI-Verhalten](docs/KI-VERHALTEN.md) und [KI-Spieler-Architektur](docs/KI-SPIELER-ARCHITEKTUR.md).