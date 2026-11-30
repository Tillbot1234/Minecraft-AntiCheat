# Minecraft-AntiCheat

Paper-Plugin mit fünf Offline-Chatprofilen, optionalen Citizens-NPCs, einer vorsichtigen serverseitigen Verdachtserkennung und einem separaten Runner für echte Minecraft-Client-Bots.

## 1. Fünf Offline-Chatprofile
- RechnerBot-01 bis RechnerBot-05 haben unterschiedliche Antwortstile.
- Der Plugin-Chat verwendet einen lokalen regelbasierten Responder: keine externe KI-API, kein API-Schlüssel und keine API-Kosten.
- Der Gesprächsverlauf ist auf acht Nachrichten begrenzt, bleibt im Arbeitsspeicher und wird beim Verlassen des Servers gelöscht.
- Direkt adressierte Antworten gehen nur an den fragenden Spieler.
- Das ist keine frei formulierende LLM-KI; komplexe Fragen werden noch nicht wie von ChatGPT verstanden.

## 2. Citizens-NPCs
- Bei installierter und kompatibler Citizens-Version werden fünf Spieler-NPCs erzeugt, gespeichert, um den Spawn bewegt und können Spieler begrüßen.
- Rechtsklick startet einen Gesprächskontext.
- NPCs sind keine echten Client-Verbindungen und belegen keine normalen Spielerslots.
- In `plugins/MinecraftAntiCheat/config.yml` kann `npc-skin-player-name` auf einen Minecraft-Spielernamen gesetzt werden, dessen Skin Citizens übernehmen soll.
- Die eigene Roboter-PNG ist noch nicht direkt als signierte Citizens-Textur eingebunden.

## 3. Echte Minecraft-Client-Bots (separater Prozess)
Der Ordner `bots/` enthält einen Mineflayer-Runner für fünf unabhängige Java-Client-Verbindungen:
- fünf verschiedene Microsoft-/Minecraft-Konten,
- gestaffelter Verbindungsstart und automatische Wiederverbindung,
- kurze Offline-Antworten auf direkte Ansprache mit Profilnamen,
- begrenzter Chat-Kontext im Arbeitsspeicher,
- keine externe KI-API.

Setup und Grenzen: [bots/README.md](bots/README.md). Der Runner läuft auf einem separaten PC/VPS, nicht im Paper-Plugin und nicht innerhalb von Aternos. Jedes Konto benötigt eine gültige Minecraft-Java-Lizenz. Die Clients belegen fünf normale Slots; bei 20 Slots bleiben damit höchstens 15 für andere Spieler. Die Konten müssen vom Betreiber selbst angemeldet werden; Zugangsdaten gehören nicht ins Repository.

Die echten Clients können aktuell chatten und sich wiederverbinden. Autonomes Bauen, Kämpfen, Minigames und komplexe Weltplanung sind noch nicht implementiert.

## 4. Anti-Cheat
- Bewegungsverdacht wird aus serverseitigen Bewegungsereignissen abgeleitet.
- Reach-Prüfung ist an echte Spieler-gegen-Spieler-Schadensereignisse angeschlossen und misst serverseitig die Entfernung zum nächstgelegenen Punkt der Ziel-Hitbox.
- Wiederholte Ausreißer werden gesammelt; niedrige Server-TPS setzen die Reach-Sequenz zurück.
- Die Verdachtspunkte werden aus Schweregrad und Konfidenz berechnet; die Werte sind auf 100 begrenzt.
- Admins mit `anticheat.bot.admin` erhalten Hinweise. Es gibt keine automatischen Strafen. Eine Auffälligkeit ist kein Beweis und muss manuell geprüft werden.
- Verdachtsmeldungen werden für `OskarTillmann` sofort privat zugestellt oder bei Offline-Zeit dauerhaft in `plugins/MinecraftAntiCheat/pending-alerts.txt` gespeichert und beim nächsten Beitritt zugestellt.
- Movement- und Reach-Schwellenwerte sind erste Heuristiken und müssen auf dem konkreten Server getestet und kalibriert werden.

## 5. Admin-Befehle
Mit den passenden Berechtigungen:
- `/mca status` – Plugin-Status und Moderationsmodus
- `/mca alerts` – nach Verdachtsscore sortierte Übersicht der aktiven Hinweise (Spieler, Score, Beleganzahl und Signalarten)
- `/mca vanish` – eigenen Spieler für normale Spieler verbergen; andere Admins sehen ihn weiterhin
- `/mca ban <Spieler> <Grund>` – manueller Bann
- `/mca unban <Spieler>` – manueller Entbann

`anticheat.bot.admin` ist standardmäßig OP zugewiesen und erlaubt Status/Alerts. `anticheat.bot.vanish` ist separat als Unterberechtigung definiert. Manuelles Bannen/Entbannen erfordert zusätzlich die explizite Berechtigung `anticheat.bot.ban` (standardmäßig nicht erteilt).

Die Bot-Profile haben keine OP-Rechte und können diese Befehle nicht selbst ausführen. Die fünf RechnerBot-Namen sowie konfigurierte vertrauenswürdige Namen/UUIDs werden von der Verdachtserkennung ausgenommen; manuelle Admin-Banns bleiben möglich.

## 6. Build und Installation
- GitHub Actions prüft Java-Code und Tests mit Java 25 und baut das Plugin-JAR.
- Die Pipeline prüft außerdem die Syntax des externen Bot-Runners.
- Citizens ist eine optionale Compile-Abhängigkeit und wird nicht ins Plugin-JAR eingebettet.
- Aternos erlaubt nur Plugins aus seiner Content-Bibliothek; ein selbst gebautes JAR kann dort nicht einfach hochgeladen werden.
- Der externe Bot-Runner muss separat auf einem Rechner/VPS laufen, der den Minecraft-Server erreichen kann.
- Vor einem produktiven Einsatz sind Paper-/Citizens-Kompatibilität und das Verhalten auf einem Testserver zu prüfen.
