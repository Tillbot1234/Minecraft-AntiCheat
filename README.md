# Minecraft-AntiCheat

Ein serverseitiges Anti-Cheat-Projekt für Minecraft Java.

## Aktueller Stand
Die erste, unabhängige Verhaltens- und Bewertungslogik liegt in `src/main/java/de/tillbot/anticheat/core`.
Sie sammelt gewichtete Verdachtssignale, lässt Verdacht mit der Zeit abklingen und gibt Admin-Empfehlungen aus.

**Wichtig:** Diese Version ist noch kein installierbares Paper-Plugin. Sie enthält noch keine Paper-Listener und führt keine Kicks oder Banns aus. Automatische Banns sind standardmäßig deaktiviert.

Details: [KI-Verhalten Version 1](docs/KI-VERHALTEN.md)

## Nächste Schritte
1. Minecraft-/Paper-Version und Java-Version festlegen.
2. Paper-Plugin-Grundgerüst ergänzen.
3. Bewegungs- und Kampfbeobachtungen mit Lag-/Legit-Checks implementieren.
4. Admin-Logs und Befehle ergänzen.
5. Tests gegen Fehlalarme durchführen.
