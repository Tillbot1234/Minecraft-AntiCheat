# Verhalten der Anti-Cheat-KI – Version 1

## Zielplattform
Das Projekt ist auf Minecraft Java Edition **26.3**, die **Paper-26.3-API** und **Java 25** ausgerichtet. Die Gradle-Konfiguration verwendet die Paper-Maven-Repository-Adresse und die API-Abhängigkeit `io.papermc.paper:paper-api:26.3.build.+`. Die Plugin-Metadaten deklarieren `api-version: '26.3'`.

## Ziel
Die Anti-Cheat-Komponente soll verdächtiges Spielverhalten erkennen, nachvollziehbar bewerten und Admins bei Entscheidungen unterstützen. Fehlalarme sollen vermieden werden.

## Grundregeln
1. Ein einzelner auffälliger Moment führt niemals direkt zu einem Bann.
2. Beobachtungen werden als Signale mit Typ, Schweregrad und Erkennungssicherheit übergeben.
3. Mehrere Belege und möglichst unterschiedliche Signalarten sind nötig, bevor ein Fall zur Prüfung eskaliert.
4. Verdacht nimmt mit der Zeit ab.
5. Die erste Version empfiehlt Maßnahmen, führt aber keine Banns aus.
6. Automatische Banns bleiben standardmäßig ausgeschaltet.

## Erkennungsbereiche
- FLY: ungewöhnliche Flug-/Schwebe-Bewegungen unter Berücksichtigung legitimer Spielzustände.
- SPEED: ungewöhnlich hohe Bewegungsgeschwindigkeit unter Berücksichtigung von Effekten und Server-Lag.
- KILLAURA: auffällige Angriffsmuster; niemals allein anhand eines einzelnen Treffers entscheiden.
- REACH: auffällige Angriffsdistanzen; Latenz und Serverpositionen berücksichtigen.
- TIMER: auffällige Häufigkeit von Aktionen; Tick-Abweichungen und Lag berücksichtigen.

## Technischer Stand
- MovementSample enthält Bewegungs-Messwerte und markiert legitime Ausnahmen wie Teleport, Fahrzeug, Gleiten, Schwimmen, Levitation, Rückstoß, erlaubtes Fliegen und Server-Lag.
- MovementDetector meldet wiederholte auffällige horizontale Geschwindigkeit oder Aufwärtsbewegung. Die Grenzwerte sind vorläufige Startwerte und müssen getestet werden.
- ReachDetector meldet wiederholte Reichweiten-Abweichungen. Ein Paper-Adapter muss die Distanz serverseitig messen und Latenz berücksichtigen.
- MinecraftAntiCheatPlugin ist die Paper-Plugin-Einstiegsklasse. Es initialisiert die Kernkomponenten, registriert aber noch keine Spieler-Event-Listener.
- Die Detektoren sind heuristisch und nicht selbstlernend. Ohne Live-Event-Anbindung erkennen sie noch keine Spieler auf dem Server.
- Es werden keine Spieler gekickt oder gebannt.

## Bewertungsstufen
- Ab 20 Punkten: Admin-Hinweis, weiter beobachten.
- Ab 45 Punkten und mindestens 3 Belegen: Admin-Prüfung.
- Ab 85 Punkten, mindestens 5 Belegen und mindestens 2 unterschiedlichen Signalarten: hoher Verdacht. Automatische Banns sind in dieser Version deaktiviert.

Die Punkte sind technische Startwerte und keine mathematische Wahrscheinlichkeit für einen Cheat.

## Datenschutz und Fairness
Nur spielbezogene Anti-Cheat-Beobachtungen speichern. Keine Passwörter, privaten Nachrichten oder unnötigen persönlichen Daten sammeln. Logs sollen eine begrenzte Aufbewahrungsdauer erhalten. Admins müssen Fehlalarme korrigieren und Spieler entbannen können.

## Noch nicht enthalten
- Paper-Event-Listener für echte Bewegungs- und Kampfereignisse
- versionsgenaue Messung und Latenzkorrektur
- Konfigurationsdatei und Admin-Befehle
- persistente Logs, Ban-Verwaltung und Entbannung
- automatisierte Tests und bestätigter CI-Build

Diese Teile müssen vor einem produktiven Einsatz ergänzt und getestet werden.