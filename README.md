# Minecraft-AntiCheat

Ein serverseitiges Anti-Cheat-Projekt mit fünf optionalen Citizens-Spieler-NPCs für Minecraft Java / Paper.

## Kostenlose NPC-Chatvariante
- Die fünf Profile RechnerBot-01 bis RechnerBot-05 verwenden ausschließlich den eingebauten Offline-Responder.
- Es wird kein OpenAI-API-Schlüssel benötigt und der Chat-Listener sendet keine Nachrichten an einen externen KI-Dienst.
- Die Antworten basieren auf Schlüsselwörtern, erkannten Absichten und kurzen Gesprächsverläufen. Das ist kostenlos, aber kein frei formulierendes ChatGPT-Sprachmodell.
- Der Gesprächsverlauf umfasst maximal acht Nachrichten pro Spieler, wird nur im Arbeitsspeicher gehalten und beim Verlassen des Servers gelöscht.
- Antworten auf direkt adressierte Bots werden nur an den fragenden Spieler gesendet und nicht mehr global in den Chat gebroadcastet.
- Die NPCs haben unterschiedliche Persönlichkeiten und können angesprochen werden, zum Beispiel mit `@RechnerBot-01 Hallo`.

## Citizens-NPCs
- Mit kompatiblem Citizens kann das Plugin fünf Spieler-NPCs erzeugen und ihre IDs für Neustarts speichern.
- Die NPCs können innerhalb eines begrenzten Bereichs um den Spawn umherlaufen und Spieler in der Nähe gelegentlich begrüßen.
- Rechtsklick auf einen NPC startet einen Gesprächskontext.
- Es sind Citizens-NPCs und keine echten Minecraft-Client-Verbindungen. Sie können nicht selbstständig bauen, kämpfen oder Minigames spielen.
- Citizens muss auf dem Server installiert und mit der Paper-Version kompatibel sein.

## Schutz der fünf RechnerBots
- Die fünf Namen `RechnerBot-01` bis `RechnerBot-05` werden anhand ihrer Spielernamen von der Bewegungs-Verdachtserkennung ausgenommen.
- Dadurch sollen die eigenen Bots nicht versehentlich als Speed-/Movement-Cheater gemeldet werden.
- Das ist kein Bannschutz: Ein Admin kann die Bots weiterhin ganz normal mit `/ban Spielername` bannen und mit `/pardon Spielername` entbannen.
- Zusätzlich können vertrauenswürdige Namen und UUIDs in `plugins/MinecraftAntiCheat/config.yml` über `trusted-player-names` und `trusted-player-uuids` gepflegt werden.
- Die Ausnahme gilt nur für die Verdachtserkennung, nicht für manuelle Admin-Aktionen.

## Verdachtserkennung
- Der Bewegungsdetektor ist jetzt mit serverseitigen `PlayerMoveEvent`-Beobachtungen verbunden.
- Wiederholte auffällige Bewegungsmuster können einen Verdachtsscore erhöhen und Admins mit der Berechtigung `anticheat.bot.admin` benachrichtigen.
- Teleports, Flugrechte, Elytra, Schwimmen, Fahrzeuge, Levitation, Geschwindigkeitseffekte und erkannte Velocity-Einflüsse werden berücksichtigt oder ausgenommen.
- Ein Verdacht ist kein Beweis. Das Plugin führt keine automatischen Kicks oder Banns aus; ein Admin muss die Beobachtungen prüfen.
- Reach-/Kampfdetektion ist noch nicht mit Live-Kampfereignissen verbunden und wird daher noch nicht live ausgewertet.

## Build und Installation
- GitHub Actions führt `gradle clean test build` mit Java 25 aus und lädt bei erfolgreichem Build das Plugin-JAR als Artefakt hoch.
- Citizens wird nur als optionale Compile-Abhängigkeit verwendet und nicht in das Plugin-JAR eingebettet.
- Aternos erlaubt nur Plugins aus seiner eigenen Content-Bibliothek; ein selbst gebautes JAR kann dort nicht einfach hochgeladen werden.
- Vor einem Einsatz müssen Build, Paper-/Citizens-Kompatibilität und Verhalten auf einem Testserver erfolgreich geprüft werden.

## Noch nicht implementiert
- Vanish und Bann-Funktionen für NPCs sind nicht implementiert; entsprechende Berechtigungen allein verleihen keine Fähigkeiten.
- Die generierte Roboter-PNG ist noch nicht als Citizens-Skin-Textur eingebunden.
- Die Verdachtserkennung ist eine vorsichtige erste Version und kann Fehlalarme erzeugen; Schwellenwerte müssen auf einem Testserver geprüft werden.