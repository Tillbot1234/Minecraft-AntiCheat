# Anti-Cheat – Erkennung und Konfiguration

Das Plugin kombiniert serverseitige Bewegungs-, Kampf- und Verhaltenssignale. Es ist ein **Hinweis- und Prüfsystem**: Es bricht keine Angriffe ab und bestraft Spieler nicht automatisch. Ein einzelnes Signal ist niemals ein Beweis für Cheats.

## Derzeitige Erkennungen

| Kategorie | Methode | Aussagekraft / Einschränkung |
|---|---|---|
| Speed | Wiederholte auffällige horizontale Bewegung | Heuristik; Effekte, Knockback und Serverlast beeinflussen Werte |
| Fly | Wiederholte ungewöhnliche Aufwärtsbewegung pro normalisiertem Tick | Heuristik; nicht alle Flugarten werden zuverlässig erfasst |
| Reach | Servermessung von Augenposition zur nächsten Stelle der Ziel-Hitbox; mehrere Ausreißer innerhalb von 10 Sekunden | Noch ohne individuellen Ping-/Rollback-Ausgleich; nur Hinweis |
| Autoclicker | Sehr hohe Anzahl von Armschwüngen im Zwei-Sekunden-Fenster | Kann schnelle legitime Eingaben nicht sicher von Makros unterscheiden |
| KillAura-Muster | Sehr schneller Wechsel zwischen mehreren PvP-Zielen | Nur ein auffälliges Zielwechselmuster, keine sichere KillAura-Erkennung |
| Scaffold-Muster | Mehrere Blöcke direkt unter dem Spieler in kurzer Folge | Kann legitimes Hochbauen auslösen; deshalb nur Admin-Hinweis |
| FastPlace-Hinweis | Mindestens 14 Platzierungen in einer Sekunde im Survival-/Adventure-Modus | Sehr hohe Schwelle; Effekte/Spielablauf können beeinflussen, nur Hinweis |
| FastBreak-Hinweis | Mindestens 12 Abbauereignisse in einer Sekunde im Survival-/Adventure-Modus | Werkzeug, Effekte und spezielle Spielmodi können Fehlalarme verursachen; nur Hinweis |

## Noch nicht zuverlässig abgedeckt

Die folgenden Kategorien benötigen weitere Sensorik, tiefere Paketdaten oder spezielle Testlogik und werden durch das aktuelle Plugin nicht zuverlässig erkannt:

- **Timer / Packet-Rate-Manipulation:** Bukkit-Bewegungsereignisse reichen für eine belastbare Paketfrequenzanalyse nicht aus.
- **NoFall, Spider, Jesus, Speed-Varianten:** Teilweise indirekt über Bewegungsmuster sichtbar, aber noch keine eigenen robusten Detektoren.
- **FastBreak / Nuker:** Es gibt jetzt einen groben Ereignisraten-Hinweis (12 Abbauereignisse/Sekunde in Survival/Adventure). Material-, Werkzeug-, Effekt- und tatsächliche Abbauzeit-Auswertung fehlt weiterhin.
- **FastPlace:** Es gibt jetzt einen groben Ereignisraten-Hinweis (14 Platzierungen/Sekunde in Survival/Adventure). Eine tiefere Kontextbewertung fehlt weiterhin.
- **Inventory-/Duplication-Exploits:** Müssen anhand konkreter Inventar- und Transaktionszustände geprüft werden; Client-Hacks allein sind nicht immer serverseitig sichtbar.
- **AimAssist / präzise KillAura-Erkennung:** Benötigt Bewegungs-/Rotationsverläufe und ausreichend viele Kampfbeobachtungen.
- **ESP / X-Ray:** Aus Serverereignissen allein nicht zuverlässig beweisbar. Möglich sind nur statistische Hinweise, etwa ungewöhnliche Erzabbau-Muster.
- **Blink / Packet-Fly / Desync:** Benötigt Paket- und Positionskorrelation.


## Admin-Übersicht

Mit `/mca alerts` können berechtigte Admins die aktuell im Arbeitsspeicher vorhandenen Verdachtsbewertungen ansehen. Die Liste ist nach Score absteigend sortiert und zeigt Spielername (oder UUID), Score, Beleganzahl und Signalarten. Die Übersicht ist eine Momentaufnahme seit dem letzten Serverstart; sie ist kein dauerhaftes Beweisarchiv. Es werden weiterhin keine automatischen Strafen ausgelöst.

## Standardwerte

Die Werte werden beim ersten Start in `plugins/MinecraftAntiCheat/config.yml` geschrieben:

| Einstellung | Standard | Bedeutung |
|---|---:|---|
| `anti-cheat.movement.max-horizontal-speed` | `0.36` | Grenzwert für horizontale Bewegung pro normalisiertem Tick |
| `anti-cheat.movement.max-vertical-rise` | `0.65` | Grenzwert für einen Aufwärtsimpuls pro normalisiertem Tick |
| `anti-cheat.movement.required-samples` | `3` | Aufeinanderfolgende auffällige Messungen |
| `anti-cheat.reach.allowed-distance` | `3.25` | Erlaubte Distanz in Blöcken zur Ziel-Hitbox |
| `anti-cheat.reach.required-outliers` | `3` | Auffällige Treffer vor einem Reach-Signal |
| `anti-cheat.minimum-tps` | `17.0` | Unterhalb davon werden Bewegungs-/Reach-Messungen verworfen |

## Schutz vor Fehlalarmen

- Teleports setzen die Bewegungsfolge zurück.
- Bewegungsdistanzen werden zwischen aufeinanderfolgenden Samples gemessen und auf verstrichene Ticks normalisiert; dadurch hängen Grenzwerte weniger von der Event-Häufigkeit ab.
- Reach-Ausreißer müssen innerhalb von zehn Sekunden auftreten; normale Treffer, niedrige TPS und Spieleraustritte setzen die Folge zurück.
- Fahrzeuge, Fliegen, Elytra, Schwimmen, Levitation, starke externe Velocity und niedrige TPS werden bei der Bewegungsbewertung ausgenommen.
- Bei niedrigen TPS werden Reach-Ausreißer zurückgesetzt statt gewertet.
- Gleichartige Signale werden kurz zusammengefasst; der Score fällt mit der Zeit und Belege laufen aus.
- Der Serverbesitzer kann über `trusted-player-names` und `trusted-player-uuids` von der Verdachtsbewertung ausgenommen werden.
- Admins prüfen Meldungen manuell. Automatische Banns bleiben deaktiviert.
- Meldungen aus Bewegung, Reach und Verhaltensmustern gehen privat an `OskarTillmann`. Ist der Besitzer offline, werden sie Base64-kodiert in `plugins/MinecraftAntiCheat/pending-alerts.txt` angehängt und beim nächsten Join zugestellt. Die Datei bleibt auch über Serverneustarts erhalten.
- Die Warteschlange enthält nur Meldungen, die bereits die Admin-Alarm- oder Review-Schwelle erreicht haben; rohe Einzelereignisse werden nicht gespeichert.

## Nächste technische Ausbaustufe

Für breitere Abdeckung sollte eine optionale, kompatible Paket-Sensorik (z. B. PacketEvents/ProtocolLib, sofern auf der konkreten Serverplattform verfügbar) ergänzt werden. Damit lassen sich Bewegungs-, Rotations- und Paketfrequenzdaten besser korrelieren. Zusätzlich sind serverseitige Zeitmodelle für Blockabbau, Platzierung und Inventartransaktionen erforderlich.

Vor einem öffentlichen Einsatz müssen Grenzwerte auf genau der Paper-Version und mit den tatsächlich installierten Gameplay-Plugins getestet werden. Kein Anti-Cheat erkennt jeden Cheat zuverlässig; Ziel ist eine gute Erkennungsquote bei möglichst wenigen Fehlalarmen.
