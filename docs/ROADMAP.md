# Projekt-To-do bis 2. Dezember 2026

Diese Liste unterscheidet zwischen implementiert, teilweise implementiert und noch offen. Ein grüner CI-Build ersetzt keinen Live-Test auf dem Zielserver.

## Bereits implementiert

- [x] Server-seitige Hinweise für Speed und Fly
- [x] Reach-Hinweise anhand serverseitiger Hitbox-Messung
- [x] Autoclicker-, KillAura-Muster- und Scaffold-Heuristiken
- [x] FastPlace- und FastBreak-Ereignisraten-Hinweise
- [x] Verdachtsscore mit Zeitverfall, Belegfenster und Cooldown
- [x] Besitzerwarnungen mit Offline-Warteschlange
- [x] Admin-Befehle für Status, Vanish, manuelles Bannen und Entbannen
- [x] `/mca alerts`: nach Verdachtsscore sortierte Ingame-Übersicht
- [x] Vertrauensliste für den Serverbesitzer
- [x] CI-Build mit Java-/Gradle-Tests und Syntaxprüfung des externen Bot-Runners

## Priorität 1 – vor dem Release

- [ ] CI-Lauf für `/mca alerts` vollständig erfolgreich abschließen
- [ ] Berechtigungen und Tab-Completion der Admin-Befehle prüfen
- [ ] Offline-Warteschlange gegen fehlerhafte Einträge und Neustart-Szenarien härten
- [ ] Mehr Unit-Tests für Verdachtsscore, Ablauf und Grenzwerte
- [ ] FastBreak kontextabhängiger machen (Werkzeug, Effekte, Blockhärte und Spielmodus)
- [ ] Konfiguration und Dokumentation mit dem tatsächlich getesteten Paper-Build abgleichen
- [ ] Release-Artefakt bauen und Prüfsumme dokumentieren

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

## Grenzen und Release-Kriterien

- Es gibt keine Garantie, jeden Cheat zu erkennen.
- Bukkit-/Paper-Events allein liefern keine vollständige Paket- oder Client-Sicht.
- Automatische Banns bleiben standardmäßig deaktiviert; Verdachtsmeldungen sind Admin-Hinweise.
- Die fünf echten Mineflayer-Bots laufen nicht im Plugin und nicht direkt auf Aternos. Sie benötigen einen externen Prozess und fünf separate Minecraft-Java-Konten.
- Ein Release gilt erst als technisch gebaut, wenn CI grün ist. Als servergetestet gilt es erst nach einem tatsächlichen Start und Funktionstest auf der vorgesehenen Paper-Version.
