# Habla Pana: Hinweise für die Arbeit an diesem Repository

Android-App zum Spanischlernen (Lateinamerika, venezolanische Würze) für deutschsprachige Lerner.
Kommunikation mit dem Nutzer auf Deutsch.

- Konzept und Erfolgsrezept: [docs/KONZEPT.md](docs/KONZEPT.md)
- Neue App für eine andere Sprache: [docs/NEUE-SPRACHE.md](docs/NEUE-SPRACHE.md)
- Anforderungen und Arbeitspakete: [docs/ANFORDERUNGEN.md](docs/ANFORDERUNGEN.md)
- Offene und erledigte Punkte: [docs/AKUTLISTE.md](docs/AKUTLISTE.md). Vorschläge kommen erst auf die Liste,
  nach Freigabe durch den Nutzer wird umgesetzt und abgehakt.

## Aufbau

- `core/`: Lernlogik in reinem Kotlin ohne Android (Datenmodell, Bewertung, Satzbaukasten, Mix, Lauf-Plan,
  Szenen, Grammatik, Statistik). Voll mit JUnit getestet.
- `core/.../LanguagePack.kt` und `Spanish.kt`: das **Sprachpaket**, die einzige Stelle mit Spanischem im Code.
  Neue spanische Texte in Code gehören dorthin (ein Test prüft das).
- `app/`: Android-Oberfläche (Jetpack Compose), Sprachausgabe, Spracherkennung, Lauf-Modus-Dienst.
- `app/src/main/assets/`: die Inhalte als JSON (`lessons`, `toolbox`, `scenes`, `stories`, `grammar`, `training`).
  **Die JSON-Dateien sind maßgeblich.** Kleine Korrekturen direkt dort.
- `tools/inhalte/`: Python-Generatoren für die Inhalte; Reihenfolge in `tools/inhalte/README.md`.
  Ein erneuter Lauf überschreibt die JSON-Dateien: vorher prüfen, ob dort von Hand korrigiert wurde.
- `tools/lesefassung.py`: erzeugt `docs/lesefassung/*.md` zum Gegenlesen. Nach jeder Inhaltsänderung laufen lassen.
- `tools/inhalte/dauer.py`: trägt die geschätzte Dauer in die Lektionen ein. Nach jedem Generatorlauf.
- `tools/ci/smoke.sh` und `.github/workflows/build.yml`: Build, Tests, Emulator-Test (Android 14 und 16),
  rollende Debug-Version („debug“), signierte Releases bei Tags `v*`.

## Befehle

```sh
./gradlew :core:test                          # alle Kerntests, prüfen auch alle Inhaltsdateien
./gradlew :app:assembleDebug                  # braucht ein Android SDK (lokal oft nicht vorhanden: dann CI)
python3 tools/inhalte/dauer.py && python3 tools/lesefassung.py
```

Ohne Android SDK lassen sich die Kerntests mit einem eigenen Gradle-Projekt ausführen, das nur `:core` einbindet
(Versionskatalog aus `gradle/libs.versions.toml`). Gradle hält Inhaltsänderungen nicht für Eingaben des Tests:
`:core:cleanTest` vor `:core:test` erzwingt einen neuen Lauf.

## Regeln, die aus Fehlern entstanden sind

- Reguläre Ausdrücke: `}` immer als `\\}` maskieren. Android (ICU) stürzt sonst ab, die JVM nicht (Test vorhanden).
- Jeder Erklärabschnitt hat genau eine Sprache (`de` oder `es`). Spanische Wörter in deutschem Text werden sonst von
  der deutschen Stimme falsch vorgelesen.
- `Lang.ES` und das Feld `es` bedeuten „Zielsprache“.
- Keine festen Lektionszahlen im Code: `LAST_LESSON` in `Lesson.kt` oder die tatsächliche Lektionszahl.
- Mindestens doppelt so viele Übungen wie Erklärungen, höchstens 30 neue Wörter pro Lektion, Sätze bis 16 Wörter.
- „Antworten“-Stichwörter verlangen das Muster der Lektion, nie nur „sí“ oder „no“. Jedes Beispiel muss die eigene
  Bewertung bestehen (Test vorhanden).
- vosotros (Spanien) nur zum Verstehen: Notizen „🇪🇸 In Spanien“, Höraufgaben und Umbau nach ustedes, Stimme mit
  `region: "ES"`; nie als Lösung einer Sprechaufgabe (Test vorhanden). Ab Lektion 16, wo ustedes eingeführt wird.
- Grammatik und Module werden erst nach der Lektion freigeschaltet, in der der Stoff vorkommt.
- Nach jedem neuen Teil eine Audit-Runde (KONZEPT.md, „Qualitätssicherung“). Fakten mit Quelle in
  `docs/FAKTENPRUEFUNG.md`.
- Inhalte werden nicht gekürzt, nur weil eine Lektion länger dauert; die Dauer wird ehrlich angegeben.

## Bauen und Veröffentlichen

- Gearbeitet wird auf einem Arbeitszweig; der Nutzer übernimmt per Pull Request nach `main`.
- Jeder Push baut die rollende Debug-APK:
  `https://github.com/<owner>/<repo>/releases/download/debug/habla-pana-debug.apk`
- Releases legt der Nutzer über die GitHub-Oberfläche an (Tag `vX.Y.Z` auf dem Arbeitszweig). Danach den Build prüfen:
  Jobs grün, APK angehängt, Signatur-Zertifikat gleich wie bei der Vorversion.
- Der Release-Schlüssel liegt nur in den Repository-Secrets `SIGNING_KEYSTORE` und `SIGNING_PASSWORD`, nie im
  Repository. Der Debug-Schlüssel (`app/debug.keystore`, Passwort `android`) ist absichtlich eingecheckt, damit
  Debug-Versionen sich überinstallieren lassen.
- Das Repository ist öffentlich: keine persönlichen Daten (Namen, E-Mail-Adressen) in Dateien oder Commits.
