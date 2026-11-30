# Architektur: fünf NPC-Bots

## Festgelegte Umsetzung

Die fünf RechnerBots werden als serverseitige Citizens-Spieler-NPCs umgesetzt. Es werden keine echten Minecraft-Client-Verbindungen gestartet. Dadurch sind keine zusätzlichen Minecraft-Konten, kein externer Bot-Rechner und keine zusätzlichen Spielerslots erforderlich.

## Profile

- KI-01: RechnerBot-01
- KI-02: RechnerBot-02
- KI-03: RechnerBot-03
- KI-04: RechnerBot-04
- KI-05: RechnerBot-05

Jeder NPC verwendet ein eigenes Chatprofil und einen eigenen Antwortstil. Ein gemeinsamer Skin kann über Citizens konfiguriert werden, indem in der Plugin-Konfiguration ein Spielername als Skin-Quelle gesetzt wird.

## Bewegung und Interaktion

- Citizens erstellt und speichert die fünf Spieler-NPCs.
- Die NPCs wählen regelmäßig sichere Ziele im Umkreis des Welt-Spawns.
- Citizens Navigator übernimmt die Wegfindung und Bewegung zu diesen Zielen.
- In der Nähe befindliche Spieler können begrüßt werden; Rechtsklick startet einen Gesprächskontext.
- Die aktuelle Bewegung ist einfaches Umherlaufen. Folgen, autonomes Bauen, Kämpfen und komplexe Weltplanung sind nicht implementiert.

## Chat

Die fünf Chatprofile antworten lokal und regelbasiert. Es wird keine externe KI-API benötigt. Der begrenzte Gesprächsverlauf liegt nur im Arbeitsspeicher und wird beim Verlassen des Spielers gelöscht. Die Profile sind keine vollwertigen Sprachmodelle.

## Voraussetzungen und Grenzen

- Auf dem Server muss eine zur Paper-Version kompatible Citizens-Version installiert sein.
- Citizens ist eine optionale Abhängigkeit: Ohne Citizens bleibt der Plugin-Chat verfügbar, aber es werden keine sichtbaren NPCs erzeugt.
- NPCs sind keine echten Spieler-Clients und belegen keine normalen Spielerslots.
- Die NPCs erhalten keine OP-Rechte und dürfen keine Moderationsaktionen ausführen.
- Aternos unterstützt keine beliebigen selbst hochgeladenen Plugin-JARs. Das eigene Plugin muss in die Aternos-Bibliothek aufgenommen werden, bevor es dort installiert werden kann; eine Aufnahme ist nicht garantiert.
