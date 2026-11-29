# Anti-Cheat – Erkennung und Konfiguration

Das Anti-Cheat wertet ausschließlich serverseitig beobachtete Bewegungs- und Kampfereignisse aus. Es ist bewusst ein **Hinweis- und Prüfsystem**: Es bricht keine Angriffe ab und bestraft Spieler nicht automatisch.

## Erkennungen

- **Speed / Fly:** Wiederholte auffällige horizontale Bewegung bzw. Aufwärtsbewegung. Einzelne Messungen reichen nicht aus.
- **Reach:** Wiederholt zu große Distanz bei Treffern zwischen zwei Spielern. Gemessen wird serverseitig der Abstand von den Augen des Angreifers zur nächstgelegenen Stelle der Ziel-Hitbox.
- **Verdachtsscore:** Signale werden gewichtet, gleichartige Signale innerhalb von zwei Sekunden zusammengefasst und nach fünf Minuten aus dem Belegfenster entfernt. Der Score sinkt außerdem mit der Zeit.
- **Admin-Meldungen:** Ab einem festgelegten Verdachtsniveau werden Admins mit der Berechtigung `anticheat.bot.admin` benachrichtigt.

## Standardwerte

Die Werte werden beim ersten Start in die Plugin-Konfiguration `plugins/MinecraftAntiCheat/config.yml` geschrieben:

| Einstellung | Standard | Bedeutung |
|---|---:|---|
| `anti-cheat.movement.max-horizontal-speed` | `0.36` | Grenzwert für horizontale Bewegung pro normalisiertem Tick |
| `anti-cheat.movement.max-vertical-rise` | `0.65` | Grenzwert für einen Aufwärtsimpuls |
| `anti-cheat.movement.required-samples` | `3` | Aufeinanderfolgende auffällige Messungen |
| `anti-cheat.reach.allowed-distance` | `3.25` | Erlaubte Distanz in Blöcken zur Ziel-Hitbox |
| `anti-cheat.reach.required-outliers` | `3` | Auffällige Treffer vor einem Reach-Signal |
| `anti-cheat.minimum-tps` | `17.0` | Unterhalb davon werden Bewegungs-/Reach-Messungen verworfen |

Änderungen an der Konfiguration werden nach einem Serverneustart übernommen. Schwellenwerte sollten auf dem eigenen Server vorsichtig und mit normalen Spielern getestet werden. Plugins, Spielmodi, Effekte, Knockback und besondere Bewegungsmechaniken können Messwerte beeinflussen.

## Schutz vor Fehlalarmen

- Teleports setzen die Bewegungsfolge zurück.
- Fahrzeuge, Fliegen, Elytra, Schwimmen, Levitation, starke externe Velocity und niedrige TPS werden bei der Bewegungsbewertung ausgenommen.
- Bei niedrigen TPS werden Reach-Ausreißer zurückgesetzt statt gewertet.
- Der Serverbesitzer kann über `trusted-player-names` und `trusted-player-uuids` von der Verdachtsbewertung ausgenommen werden.
- Ein Admin kann einen Fall prüfen; ein Verdacht ist kein Beweis.

## Noch nicht enthalten

Das System ist keine vollständige kommerzielle Anti-Cheat-Lösung. Insbesondere gibt es noch keine eigenständige Timer-, KillAura-, Scaffold- oder Inventory-Analyse. Die Reach-Messung verwendet derzeit keinen individuellen Ping-/Rollback-Ausgleich. Vor einem öffentlichen Einsatz sind Tests auf genau der Paper-Version und mit den tatsächlich installierten Gameplay-Plugins erforderlich.
