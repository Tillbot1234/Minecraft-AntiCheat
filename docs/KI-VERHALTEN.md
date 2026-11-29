# Verhalten der Anti-Cheat-KI – Version 1

## Ziel
Die Anti-Cheat-Komponente soll verdächtiges Spielverhalten erkennen, nachvollziehbar bewerten und Admins bei Entscheidungen unterstützen. Schutz vor Cheats hat Vorrang; Fehlalarme sollen vermieden werden.

## Grundregeln
1. Ein einzelner auffälliger Moment führt niemals direkt zu einem Bann.
2. Beobachtungen werden als Signale mit Typ, Schweregrad und Erkennungssicherheit übergeben.
3. Mehrere Belege und möglichst unterschiedliche Signalarten sind nötig, bevor ein Fall zur Prüfung eskaliert.
4. Verdacht nimmt mit der Zeit ab.
5. Die erste Version protokolliert und empfiehlt Maßnahmen. Sie führt keine tatsächlichen Banns aus.
6. Automatische Banns bleiben standardmäßig ausgeschaltet und müssen später ausdrücklich von einem Server-Admin aktiviert werden.
7. Admins müssen den Grund und die gesammelten Belege nachvollziehen können.

## Erkennungsbereiche
- FLY: ungewöhnliche Flug-/Schwebe-Bewegungen, unter Berücksichtigung legitimer Spielzustände.
- SPEED: ungewöhnlich hohe Bewegungsgeschwindigkeit, unter Berücksichtigung von Effekten, Fahrzeugen und Server-Lag.
- KILLAURA: auffällige Angriffsmuster; niemals allein anhand eines einzelnen Treffers entscheiden.
- REACH: auffällige Angriffsdistanzen; Latenz und Serverpositionen berücksichtigen.
- TIMER: auffällige Häufigkeit von Aktionen; Tick-Abweichungen und Lag berücksichtigen.

Die Erkennung selbst wird später durch Paper-Event-Adapter ergänzt. Diese müssen legitime Ursachen wie Effekte, Elytra, Wasser, Fahrzeuge, Rückstoß, Teleportationen und Lags berücksichtigen.

## Bewertungsstufen
- Ab 20 Punkten: Admin-Hinweis, weiter beobachten.
- Ab 45 Punkten und mindestens 3 Belegen: Admin-Prüfung.
- Ab 85 Punkten, mindestens 5 Belegen und mindestens 2 unterschiedlichen Signalarten: hoher Verdacht. In Version 1 weiterhin nur Admin-Prüfung, da automatische Banns deaktiviert sind.

Die Punkte sind ein erster technischer Startwert und müssen anhand von Tests angepasst werden. Sie sind keine mathematische Wahrscheinlichkeit für einen Cheat.

## Datenschutz und Fairness
Nur spielbezogene Anti-Cheat-Beobachtungen speichern. Keine Passwörter, privaten Nachrichten oder unnötigen persönlichen Daten sammeln. Logs sollen eine begrenzte Aufbewahrungsdauer erhalten. Admins müssen Fehlalarme korrigieren und Spieler entbannen können.

## Noch nicht enthalten
- Paper-Plugin-Hauptklasse und Listener
- versionsgenaue Bewegungs-/Kampf-Erkennung
- Konfigurationsdatei und Admin-Befehle
- persistente Logs, Ban-Verwaltung und Entbannung
- automatisierte Tests und Build-Konfiguration

Diese Teile folgen, sobald Minecraft-/Paper-Version und Java-Version des Servers bestätigt sind.


## Technischer Stand der ersten Erkennungs-Bausteine

- `MovementSample` enthält serverseitige Bewegungs-Messwerte und markiert legitime Ausnahmen wie Teleport, Fahrzeug, Elytra/Gleiten, Schwimmen, Levitation, Rückstoß, erlaubtes Fliegen und Server-Lag.
- `MovementDetector` meldet wiederholte auffällige horizontale Geschwindigkeit oder Aufwärtsbewegung. Die Grenzwerte sind konfigurierbar und müssen für die konkrete Server-Version getestet werden.
- `ReachDetector` meldet wiederholte Reichweiten-Abweichungen. Der Paper-Adapter muss dafür die Distanz serverseitig messen und Latenz bereits berücksichtigen.
- Diese Klassen sind vorläufige Heuristiken, keine trainierte oder selbstlernende KI. Sie dürfen ohne versionsgenaue Paper-Integration und Tests nicht als zuverlässige Cheat-Erkennung eingesetzt werden.
- Die Detektoren geben nur Signale zurück. Sie bannen, kicken oder bestrafen niemanden.
