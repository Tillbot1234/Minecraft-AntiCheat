# Echte Minecraft-Bot-Clients

Dieser Ordner startet fünf **echte Minecraft-Java-Client-Verbindungen** mit Mineflayer. Jeder Client belegt einen normalen Spielerslot. Die fünf Verbindungen sind unabhängig vom Paper-Plugin und müssen auf einem separaten Rechner/VPS laufen, der den Minecraft-Server erreichen kann.

## Voraussetzungen

- Node.js 20 oder neuer
- Fünf eigene Minecraft-Java-Konten mit jeweils gültiger Lizenz und Microsoft-Anmeldung
- Serveradresse und Port, die vom Bot-Rechner erreichbar sind
- Server muss fünf zusätzliche Spieler zulassen (bei 20 Slots bleiben damit höchstens 15 Slots für Menschen)

## Start

1. Diesen Ordner auf einem eigenen Rechner öffnen.
2. `cp .env.example .env` und Host, Port sowie fünf unterschiedliche Konto-E-Mail-Adressen eintragen.
3. `npm install`
4. `npm start`
5. Bei Microsoft-Anmeldung den jeweiligen Geräte-/Browser-Login selbst abschließen.

**Niemals Passwörter, Zugriffstokens oder die Datei `.env` in GitHub hochladen.** Die Konten müssen dem Betreiber gehören. Keine Zugangsdaten an den Bot-Code oder Chat senden.

## Aktueller Funktionsumfang

- Fünf getrennte Client-Verbindungen mit gestaffeltem Start
- Microsoft-Authentifizierung über Mineflayer
- Automatische Wiederverbindung mit wachsender Wartezeit
- Begrenzter Gesprächsverlauf im Arbeitsspeicher
- Einfache Offline-Antworten ohne KI-API und ohne laufende API-Kosten
- Bots antworten, wenn sie im Chat mit ihrem Profilnamen angesprochen werden

## Grenzen

Die Antworten sind regelbasiert und keine vollwertige Sprach-KI. Eigenständiges Bauen, Kämpfen, Minispiele und komplexes Weltverständnis sind noch nicht implementiert. Die echten Minecraft-Kontonamen bleiben die vom jeweiligen Konto vorgegebenen Namen; die Profilnamen erscheinen als Chat-Präfix.

Aternos hostet diesen externen Bot-Prozess nicht. Die Clients müssen außerhalb von Aternos laufen. Prüfe vor dem Start die Serverregeln und erlaube nur Verbindungen, die du selbst betreibst.
