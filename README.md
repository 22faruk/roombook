# RoomBook

RoomBook ist ein Buchungssystem für Besprechungsräume eines Energieversorgers mit mehreren Standorten. Mitarbeitende buchen Räume, Facility-Manager pflegen Standorte und Räume. Ein separater Dienst, `roombook-energy`, schätzt aus den Buchungen den Energieverbrauch und CO₂-Ausstoß und zeigt, wo Energie für ungenutzte Räume anfällt.

Das Projekt ist ein Lernprojekt für Backend-Entwicklung mit Java und Spring Boot. Der Fachbereich ist erfunden und bewusst klein gehalten.

> **Status:** in Entwicklung. Der Fahrplan steht in [LERNPLAN.md](LERNPLAN.md).

## Funktionen

- Standorte und Räume verwalten (Kapazität, Ausstattung, Stockwerk, Leistungsprofil)
- Räume für einen Zeitraum buchen und eigene Buchungen stornieren
- Rollen: Mitarbeitende und Facility-Manager
- Energieauswertung pro Standort und Kalenderwoche (geschätzter Verbrauch, geschätztes CO₂, Raumauslastung)

## Aufbau

| Teil | Aufgabe |
|---|---|
| `roombook` (Ordner `backend/`) | REST-API für Standorte, Räume und Buchungen |
| `roombook-energy` | Reagiert auf Buchungsereignisse und berechnet Verbrauch und CO₂ |

Das Hauptsystem veröffentlicht die Ereignisse `BookingCreated` und `BookingCancelled`. Energiewerte gibt es nur in `roombook-energy`, nicht in der API von `roombook`.

## Fachliche Regeln

**Standorte** haben Name, Adresse, Region und Öffnungszeiten (Standard: Mo–Fr, 07:00–19:00).

**Räume** gehören zu genau einem Standort und haben Name, Stockwerk, Kapazität, Ausstattung und ein Leistungsprofil in kW.

**Buchungen** bestehen aus Raum, Person, Start, Ende, Teilnehmerzahl und Status (`BESTAETIGT` oder `STORNIERT`). Dafür gilt:

1. Zeiten liegen im 15-Minuten-Raster, die Dauer beträgt mindestens 15 Minuten und höchstens 8 Stunden.
2. Eine Buchung liegt vollständig innerhalb der Öffnungszeiten und an einem Kalendertag.
3. Der Start liegt nicht in der Vergangenheit.
4. Bestätigte Buchungen eines Raums überschneiden sich nicht. Aneinanderstoßen ist erlaubt. Eine Überschneidung wird abgelehnt.
5. Die Teilnehmerzahl ist mindestens 1 und höchstens die Raumkapazität.
6. Mitarbeitende stornieren nur eigene Buchungen und nur bis zum Beginn. Facility-Manager dürfen jede Buchung stornieren.
7. Stornierte Buchungen bleiben als Datensatz erhalten, eine Stornierung ist endgültig.
8. Buchungen werden nicht geändert. Zum Verschieben storniert man und bucht neu.

**Rollen**

| Rolle | Darf |
|---|---|
| Mitarbeitende | Standorte und Räume lesen, buchen, eigene Buchungen lesen und stornieren |
| Facility-Manager | alles davon, außerdem Standorte und Räume pflegen und alle Buchungen lesen |

## Energieschätzung

`roombook-energy` rechnet pro bestätigter Buchung:

- Verbrauch in kWh = Leistungsprofil des Raums (kW) × Dauer (h)
- CO₂ = Verbrauch × Faktor der Region (feste Tabelle)

Stornierte Buchungen zählen nicht mehr mit. Dasselbe Ereignis mehrfach zu verarbeiten ändert nichts am Ergebnis. Alle Werte sind Schätzungen und keine Messdaten.

## Nicht enthalten

Gebäudesteuerung, IoT, echte Strompreise, Serienbuchungen, Genehmigungsworkflows, Wartelisten, Kalender-Anbindung und Benachrichtigungen.

## Lokal starten

```bash
docker compose up -d   # PostgreSQL auf Port 5433
cd backend
./mvnw spring-boot:run
```

Danach liefert `http://localhost:8081/actuator/health` den Status der Anwendung.
