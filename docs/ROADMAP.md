# Projekt-To-do bis 2. Dezember 2026

Diese Liste unterscheidet zwischen implementiert, teilweise implementiert und noch offen. Ein grüner CI-Build ersetzt keinen Live-Test auf dem Zielserver.

## Bereits implementiert

- [x] Server-seitige Hinweise für Speed und Fly (Bewegungsdistanzen pro verstrichenem Tick normalisiert)
- [x] Unit-Tests für wiederholte vertikale Bewegungsanomalien ergänzt
- [x] Reach-Hinweise anhand serverseitiger Hitbox-Messung mit 10-Sekunden-Belegfenster und Unit-Test
- [x] Autoclicker-, KillAura-Muster- und Scaffold-Heuristiken
- [x] FastPlace- und FastBreak-Ereignisraten-Hinweise
- [x] Verdachtsscore mit Zeitverfall, Belegfenster und Cooldown
- [x] Besitzerwarnungen mit Offline-Warteschlange
- [x] Admin-Befehle für Status, Vanish, manuelles Bannen und Entbannen
- [x] `/mca alerts`: nach Verdachtsscore sortierte Ingame-Übersicht
- [x] Vertrauensliste für den Serverbesitzer
- [x] CI-Build mit Java-/Gradle-Tests und Syntaxprüfung des externen Bot-Runners

## Priorität 1 – vor dem Release

- [x] CI-Lauf für `/mca alerts` erfolgreich (GitHub Actions Run 92)
- [x] Admin-Berechtigungen geprüft; Tab-Completion zeigt nur erlaubte Befehle und passende Online-Spieler
- [x] Offline-Warteschlange nutzt vollständige temporäre Datei und atomaren Austausch beim Speichern und Leeren
- [x] Unit-Tests für Score-Grenzen, Cooldown, Belegablauf, Sortierung und wiederholtes Lesen ohne doppelte Score-Abwertung ergänzt
- [ ] FastBreak kontextabhängiger machen (Werkzeug, Effekte, Blockhärte und Spielmodus)
- [ ] Konfiguration und Dokumentation mit dem tatsächlich getesteten Paper-Build abgleichen
- [ ] Sprungverstärkung und weitere legitime Bewegungsmodifikatoren bei Fly-Grenzwerten berücksichtigen
- [x] Letzter Gesamtbuild erfolgreich: GitHub Actions Run 110 (Java-Kompilierung, Tests, Plugin-Build und Artefakt-Upload)
- [x] Workflow-Artefakt `minecraft-anticheat-plugin` erstellt; SHA-256 des ZIP-Artefakts: `c04ba0691e1b02b9d9bb04d2c66a86a333fa86f9005e864c21cece6b9e02e928`
- [ ] JAR aus dem ZIP herunterladen und separate SHA-256-Prüfsumme der JAR dokumentieren

## Priorität 2 – Erkennungsabdeckung

- [ ] NoFall als konservative serverseitige Heuristik untersuchen
- [ ] Spider-/Jesus-Bewegungsmuster untersuchen
- [ ] AimAssist-/KillAura-Rotationsanalyse
- [ ] Timer-/Packet-Fly nur mit kompatibler Paket-Sensorik angehen
- [ ] X-Ray nur als statistischen Hinweis behandeln, niemals als Einzelbeweis
- [ ] Inventory- und Transaktionsanomalien untersuchen

## Priorität 3 – KI-Bots und Betrieb

- [ ] Chat-Kontext und Verhalten der fünf Profile testen
- [ ] Externe Mineflayer-Clients separat testen (eigene Java-Konten und externer Host erforderlich)
- [ ] Aternos-Kompatibilität anhand der tatsächlich angebotenen Server-/Plugin-Version prüfen
- [ ] Performance und Fehlalarmquote auf einem echten Paper-Testserver beobachten
- [ ] JAR auf dem Zielserver starten und Befehle, Warnungen sowie Neustartverhalten live prüfen

## Grenzen und Release-Kriterien

- Es gibt keine Garantie, jeden Cheat zu erkennen.
- Bukkit-/Paper-Events allein liefern keine vollständige Paket- oder Client-Sicht.
- Automatische Banns bleiben standardmäßig deaktiviert; Verdachtsmeldungen sind Admin-Hinweise.
- Die fünf echten Mineflayer-Bots laufen nicht im Plugin und nicht direkt auf Aternos. Sie benötigen einen externen Prozess und fünf separate Minecraft-Java-Konten.
- Ein Release gilt erst als technisch gebaut, wenn CI grün ist. Als servergetestet gilt es erst nach einem tatsächlichen Start und Funktionstest auf der vorgesehenen Paper-Version.
