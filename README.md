# Crystal Auto Boom
Client-Mod fuer Fabric, Minecraft 26.3. Platzierte End-Kristalle werden automatisch angeschlagen.

## Jar bauen mit GitHub
1. Neues Repo auf github.com erstellen und alle Dateien hochladen (Ordner `.github` nicht vergessen).
2. Reiter "Actions" -> Workflow "build" laeuft automatisch (oder "Run workflow").
3. Fertigen Lauf anklicken -> unten bei "Artifacts" `crystal-auto-boom` herunterladen -> entpacken.
4. Die Datei `crystal-auto-boom-1.0.0.jar` (NICHT die `-sources.jar`) in `mods/` legen.

## Einstellungen
`config/crystal-auto-boom.json`: `attackDelayTicks` (Standard 3), `maxQueue` (Standard 3), `enabled`.
