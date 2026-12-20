# Habla Pana

Eine Android-App zum Spanischlernen für Gespräche im Alltag: lateinamerikanisches Spanisch,
gewürzt mit venezolanischen Ausdrücken. Andrés aus Acarigua begleitet durch die Lektionen. Die Methode: deutscher Satz → selbst laut auf
Spanisch sagen → Lösung hören. Kleine Schritte, viel Übung, keine laufenden Kosten.

## Installieren

1. Auf dem Handy die Seite **Releases** dieses Repositorys öffnen.
2. Die neueste Datei `habla-pana-….apk` herunterladen und öffnen.
3. Beim ersten Mal erlauben, dass der Browser Apps installieren darf.

Neue Versionen lassen sich einfach über die alte installieren; der Lernfortschritt bleibt erhalten.

Für die Spracherkennung fragt die App beim ersten Sprechen nach dem Mikrofon. Die Sprachausgabe
nutzt die Android-Stimmen (Einstellungen → System → Sprachen → Sprachausgabe).

## Aufbau

| Ordner | Inhalt |
|---|---|
| `app/` | Android-App (Kotlin, Jetpack Compose) |
| `app/src/main/assets/lessons/` | Lektionen als JSON-Dateien |
| `core/` | Lernlogik ohne Android: Inhaltsformat, Antwortprüfung, Wiederholungsplan, Fortschritt; mit Tests |
| `docs/ANFORDERUNGEN.md` | Anforderungen und Arbeitspakete |
| `docs/lesefassung/` | Lektionen als lesbare Tabellen zum Gegenlesen |
| `docs/logo/` | Logo-Entwürfe |
| `tools/lesefassung.py` | Erzeugt die Lesefassung neu: `python3 tools/lesefassung.py` |

## Bauen

GitHub Actions baut bei jedem Push die APK und führt die Tests aus (auch eine Prüfung aller
Lektionsdateien). Ein Tag `v0.1.0` erzeugt ein Release mit der APK.

Lokal: `./gradlew :core:test :app:assembleRelease` (benötigt das Android SDK).

Damit jede Version über die vorige installiert werden kann, wird immer mit demselben Schlüssel
signiert. Er liegt nicht im Repository, sondern in den GitHub-Secrets `SIGNING_KEYSTORE`
(Schlüsseldatei als Base64) und `SIGNING_PASSWORD` (Settings → Secrets and variables → Actions).
Bewahre eine Kopie davon sicher auf: Ohne ihn lassen sich keine Updates mehr installieren.

## Konzept und neue Sprachen

Wie die App aufgebaut ist und warum sie funktioniert, steht in [docs/KONZEPT.md](docs/KONZEPT.md).
Wer auf dieser Basis eine App für eine andere Sprache bauen will, folgt [docs/NEUE-SPRACHE.md](docs/NEUE-SPRACHE.md).
