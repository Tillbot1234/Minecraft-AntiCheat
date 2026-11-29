# Architektur: fünf KI-Spieler

## Ziel
Das Projekt soll später fünf eigenständige, serverseitig gesteuerte Minecraft-Spieler bereitstellen. Alle fünf verwenden dieselben Fähigkeiten und dieselbe technische Implementierung; Name, Persönlichkeit und Zustand werden pro Bot konfiguriert.

## Geplante Standard-Bots
- KI-01: RechnerBot-01
- KI-02: RechnerBot-02
- KI-03: RechnerBot-03
- KI-04: RechnerBot-04
- KI-05: RechnerBot-05

Alle fünf sollen denselben Computer-/Roboter-Skin verwenden können. Der Skin ist ein gemeinsames kosmetisches Asset und keine Identität oder Berechtigung.

## Fähigkeiten
1. Ingame-Chat empfangen und im Gesprächskontext verstehen.
2. Passend antworten; pro Bot sind Name und Persönlichkeit konfigurierbar.
3. Bewegungs- und Interaktionsverhalten über eine Bot-Implementierung teilen.
4. Moderationsaktionen nur über eine geprüfte Berechtigungsprüfung ausführen.

## Moderations-Sicherheit
Die Bots erhalten nicht pauschal uneingeschränkte Bukkit/Paper-Operator-Rechte. Stattdessen wird eine eigene Permission-Gruppe `anticheat.bot.admin` vorgesehen. Sie darf nur die ausdrücklich implementierten Aktionen ausführen, zunächst `vanish`, `unvanish` und `ban`.

- Chat-Nachrichten allein erteilen niemals Berechtigungen.
- Aktionen werden serverseitig geprüft und protokolliert.
- Banns benötigen einen eindeutigen Regelverstoß und nachvollziehbare Belege; bei unsicherer Erkennung wird nur ein Admin-Hinweis erzeugt.
- Normale Spieler und nicht autorisierte Bots können keine Moderationsaktionen auslösen.

## Technische Umsetzung in Etappen
1. Bot-API und Konfiguration für genau fünf Instanzen.
2. Entscheidung zwischen echten Client-Verbindungen und serverseitigen NPCs; das ist eine grundlegende Architekturentscheidung.
3. Chat-Adapter und KI-Kontext mit Grenzen für Nachrichtenlänge, Rate-Limits und sichere Ausgabe.
4. Bewegungs-/Interaktionsadapter.
5. Eigene Moderations-Permissions, Vanish- und Ban-Adapter mit Audit-Log.
6. Integrationstests auf einem separaten Paper-Testserver.

## Aktueller Implementierungsstand
Diese Datei beschreibt das Ziel und ist noch keine fertige Bot-Implementierung. Das bestehende Plugin-Grundgerüst erzeugt derzeit keine sichtbaren KI-Spieler, verarbeitet keinen Ingame-Chat und führt keine Vanish- oder Ban-Aktionen aus.