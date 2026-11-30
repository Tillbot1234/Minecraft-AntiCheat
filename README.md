# Minecraft-AntiCheat

Paper-Plugin mit fünf serverseitigen Citizens-NPCs, eigenen Offline-Chatprofilen und einer vorsichtigen serverseitigen Verdachtserkennung.

## 1. Fünf NPC-Bots ohne zusätzliche Minecraft-Konten

- RechnerBot-01 bis RechnerBot-05 werden als Citizens-Spieler-NPCs erstellt.
- Jeder NPC hat ein eigenes Chatprofil und einen eigenen Antwortstil.
- Die NPCs bewegen sich selbstständig im Bereich um den Welt-Spawn. Sie wählen regelmäßig sichere, erreichbare Ziele und laufen mit der Citizens-Navigation dorthin.
- In der Nähe befindliche Spieler können von den NPCs begrüßt werden. Ein Rechtsklick auf einen NPC startet einen Gesprächskontext.
- NPCs sind keine echten Client-Verbindungen. Sie benötigen keine zusätzlichen Minecraft-Konten, belegen keine normalen Spielerslots und verursachen keine KI-API-Kosten.
- Der Chat-Responder ist lokal und regelbasiert, keine frei formulierende LLM-KI. Komplexe Fragen werden noch nicht wie von ChatGPT verstanden.
- Der Gesprächsverlauf ist auf acht Nachrichten begrenzt, bleibt im Arbeitsspeicher und wird beim Verlassen des Servers gelöscht.
- Die Bewegung ist derzeit auf das Gebiet um den Welt-Spawn ausgelegt; Spieler folgen oder eigenständig bauen können die NPCs noch nicht.

## 2. Voraussetzungen für die NPCs

- Paper-Server und eine dazu kompatible Citizens-Version.
- Citizens ist eine optionale Server-Abhängigkeit. Ist Citizens nicht installiert, bleiben die fünf Chatprofile verfügbar, aber es werden keine sichtbaren NPCs erzeugt.
- In `plugins/MinecraftAntiCheat/config.yml` kann `npc-skin-player-name` auf einen Minecraft-Spielernamen gesetzt werden, dessen Skin Citizens übernehmen soll.
- Die eigene Roboter-PNG ist noch nicht direkt als signierte Citizens-Textur eingebunden.
- Die NPCs haben keine OP-Rechte und können keine Admin-Befehle ausführen.

## 3. Anti-Cheat

- Bewegungsverdacht wird aus serverseitigen Bewegungsereignissen abgeleitet.
- Reach-Prüfung ist an echte Spieler-gegen-Spieler-Schadensereignisse angeschlossen und misst serverseitig die Entfernung zum nächstgelegenen Punkt der Ziel-Hitbox.
- Wiederholte Ausreißer werden gesammelt; niedrige Server-TPS setzen die Reach-Sequenz zurück.
- Die Verdachtspunkte werden aus Schweregrad und Konfidenz berechnet; die Werte sind auf 100 begrenzt.
- Admins mit `anticheat.bot.admin` erhalten Hinweise. Es gibt keine automatischen Strafen. Eine Auffälligkeit ist kein Beweis und muss manuell geprüft werden.
- Verdachtsmeldungen werden für `OskarTillmann` sofort privat zugestellt oder bei Offline-Zeit dauerhaft in `plugins/MinecraftAntiCheat/pending-alerts.txt` gespeichert und beim nächsten Beitritt zugestellt.
- Movement- und Reach-Schwellenwerte sind erste Heuristiken und müssen auf dem konkreten Server getestet und kalibriert werden.

## 4. Admin-Befehle

Mit den passenden Berechtigungen:
- `/mca status` – Plugin-Status und Moderationsmodus
- `/mca alerts` – nach Verdachtsscore sortierte Übersicht der aktiven Hinweise (Spieler, Score, Beleganzahl und Signalarten)
- `/mca vanish` – eigenen Spieler für normale Spieler verbergen; andere Admins sehen ihn weiterhin
- `/mca ban <Spieler> <Grund>` – manueller Bann
- `/mca unban <Spieler>` – manueller Entbann

`anticheat.bot.admin` ist standardmäßig OP zugewiesen und erlaubt Status/Alerts. `anticheat.bot.vanish` ist separat als Unterberechtigung definiert. Manuelles Bannen/Entbannen erfordert zusätzlich die explizite Berechtigung `anticheat.bot.ban` (standardmäßig nicht erteilt).

Die fünf RechnerBot-Namen sowie konfigurierte vertrauenswürdige Namen/UUIDs werden von der Verdachtserkennung ausgenommen; manuelle Admin-Banns bleiben möglich.

## 5. Build und Installation

- GitHub Actions prüft Java-Code und Tests mit Java 25 und baut das Plugin-JAR.
- Citizens ist eine optionale Compile-Abhängigkeit und wird nicht ins Plugin-JAR eingebettet.
- Aternos erlaubt nur Plugins aus seiner Content-Bibliothek; ein selbst gebautes JAR kann dort nicht einfach hochgeladen werden. Auch die Aufnahme dieses Plugins in die Bibliothek ist nicht garantiert.
- Vor einem produktiven Einsatz sind Paper-/Citizens-Kompatibilität und das Verhalten auf einem Testserver zu prüfen.
