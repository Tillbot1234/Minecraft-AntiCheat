# Minecraft-AntiCheat

Ein serverseitiges Anti-Cheat-Projekt für Minecraft Java **26.3**.

## Zielplattform
- Minecraft Java Edition: **26.3**
- Server-API: **Paper 26.3**
- Java: **25**
- Build-System: **Gradle**

## Aktueller Stand
Das Repository enthält eine Bewertungslogik, erste Bewegungs- und Reach-Heuristiken, ein Paper-Plugin-Grundgerüst sowie eine Gradle-Konfiguration für Paper 26.3 und Java 25.

**Wichtig:** Das Plugin-Grundgerüst ist noch nicht mit Minecraft-Spielerereignissen verbunden. Die Detektoren erhalten daher noch keine Live-Daten vom Server. Es gibt keine automatischen Kicks oder Banns; automatische Banns bleiben deaktiviert.

## Bauen
Zum Bauen werden JDK 25 und Gradle benötigt. Im Projektordner den Befehl `gradle build` ausführen. Das Plugin-JAR liegt nach erfolgreichem Build unter `build/libs/`.

## Nächste Schritte
1. Paper-26.3-API-Build und Java-25-Build kompilieren.
2. Bewegungs- und Kampfereignisse serverseitig anbinden.
3. Grenzwerte mit Testfällen kalibrieren und Fehlalarme prüfen.
4. Admin-Logs und Befehle ergänzen.
5. Erst nach Tests über Maßnahmen wie Kicks oder Banns entscheiden.

Details: [KI-Verhalten Version 1](docs/KI-VERHALTEN.md)