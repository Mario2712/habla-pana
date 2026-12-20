# Checkliste: neue Sprachlern-App auf Basis von Habla Pana

Diese Liste führt Schritt für Schritt von einer Kopie dieses Repositorys zu einer App für eine neue
Sprache. Das Konzept dahinter steht in [KONZEPT.md](KONZEPT.md). Beispiele beziehen sich auf eine
gedachte App für brasilianisches Portugiesisch („Fala Amigo“); Namen frei wählen.

Faustregel: **Code und Werkzeuge bleiben, Inhalte und das Sprachpaket sind neu.**

## 1 · Klären, bevor etwas gebaut wird

- [ ] Anforderungen festhalten wie in `docs/ANFORDERUNGEN.md`: Ziel (Reise, Familie, Beruf), Sprachvariante,
      Erklärsprache, tägliche Lernzeit, Gerät, Lauf-Modus ja/nein
- [ ] Welt erfinden: Lernerfigur, Freund im Land (Mentor, erklärt im ganzen Kurs), Familie, Ort, Handlung über alle Teile
- [ ] Kursplan: Teile, Kapitel, Lektionstitel, Grammatik-Reihenfolge, Rückblicke (Gerippe: Tabelle „Kursaufbau“ in KONZEPT.md)
- [ ] Muttersprachler zum Gegenlesen gewinnen

## 2 · Repository kopieren und umbenennen

- [ ] Neues Repository aus einer Kopie dieses Repositorys anlegen
- [ ] `settings.gradle.kts`: `rootProject.name`
- [ ] `app/build.gradle.kts`: `applicationId` (z. B. `app.falaamigo`; nötig, damit beide Apps nebeneinander laufen),
      `app_name` für Release und Debug, Dateiname und `keyAlias` des Release-Schlüssels
- [ ] Kotlin-Paket `app.hablapana` darf bleiben. Wer umbenennen will: Ordner, `package`-Zeilen, `namespace` in
      `app/build.gradle.kts`, `app/proguard-rules.pro`, `ACT=` in `tools/ci/smoke.sh`, Paketnamen in `smoke.sh`
- [ ] `app/src/main/res/values/themes.xml`: Name des Themes (optional)
- [ ] Logo: `app/src/main/res/mipmap-*` und `mipmap-anydpi` neu erzeugen (Entwürfe von Habla Pana in `docs/logo/`)
- [ ] Farben: `app/src/main/kotlin/app/hablapana/ui/theme/Theme.kt`, auch die Farben pro Figur (Zeile mit den Figurennamen)
- [ ] `.github/workflows/build.yml`: APK-Namen `habla-pana-*`, Release-Titel „Habla Pana …“, Pfad des Schlüssels
- [ ] Neuen Release-Schlüssel erzeugen und als Secrets `SIGNING_KEYSTORE` und `SIGNING_PASSWORD` im neuen
      Repository hinterlegen (nie ins Repository). Den Schlüssel sicher aufbewahren: ohne ihn keine Updates.

## 3 · Sprachpaket schreiben

Alles Sprachspezifische im Code steht in zwei Dateien unter `core/src/main/kotlin/app/hablapana/core/`:

- `LanguagePack.kt`: die Schnittstelle (was eine Sprache liefern muss) und `Language.current`
- `Spanish.kt`: die spanische Umsetzung, dazu Zahlwörter (`SpanishNumbers`) und Zahlen-Training (`NumberDrills`)

Schritte:

- [ ] `Spanish.kt` kopieren, z. B. nach `Portuguese.kt`, und alle Felder füllen:
    - [ ] `name`, `voiceTitle`, `voiceMissing`, `flag`, `mentor`, `sampleTarget`, `sampleGerman`
    - [ ] `phrases`: Ausrufe für Lob, Begrüßung, „los geht's“ (erscheinen in der Oberfläche und im Lauf-Modus)
    - [ ] `voiceLocales`, `voiceLanguage`, `voiceCountries`, `recognizerLocale` (BCP-47-Codes, z. B. `pt-BR`)
    - [ ] `subjectPronouns`, `fillers`, `ignoredPhrases` (klein, ohne Akzente)
    - [ ] `number(n)` für 0 bis 999 999, `clock(h, m)` so, wie man die Uhrzeit sagt
    - [ ] `looksLikeTarget(text)`: woran man Überschriften in der Zielsprache erkennt (Spanisch: ¿ und ¡;
          für Sprachen ohne solche Zeichen z. B. eine Liste der Lektionsüberschriften oder ein Präfix in den Inhalten)
    - [ ] Zahlen-Training: Preise mit Landeswährung, Uhrzeiten, Datum, Telefonnummern im Landesformat
- [ ] In `LanguagePack.kt`: `Language.current = Portuguese`
- [ ] `Spanish.kt` löschen; im Test `LanguagePackTest.kt` den Dateinamen in `allowed` anpassen und das Suchmuster
      auf die neue Sprache umstellen (Sprachname, typische Zeichen)
- [ ] Tests mit spanischen Beispielen auf die neue Sprache umschreiben:
      `AnswerMatcherTest.kt`, `TrainingTest.kt` (Zahlwörter, Uhrzeiten), `LanguagePackTest.kt`
- [ ] Sprechprobe-Themen in `core/src/main/kotlin/app/hablapana/core/Practice.kt` (`SpeakingTests.prompts`):
      ein Thema pro Kapitelende, mit Satzanfängen in der Zielsprache
- [ ] Konjugation: `tools/inhalte/verben.py` (Personen, Zeiten mit Einführungslektion, Endungen, unregelmäßige Verben).
      Im Trainer (`Grammar.kt`, `ConjugationTrainer.TRAINABLE`) die Zeit-Kennungen anpassen
- [ ] Generator-Hilfe `_split_de` in `tools/inhalte/werkzeug.py` und `lessons10.py`: trennt Zielsprache aus deutschem
      Erklärtext; Erkennungszeichen anpassen (wie `looksLikeTarget`)

## 4 · Alte Inhalte entfernen

- [ ] `app/src/main/assets/lessons/`, `toolbox/`, `scenes/`, `stories/`, `grammar/`, `training/` leeren
- [ ] `docs/lesefassung/` leeren, `docs/FAKTENPRUEFUNG.md` und `docs/AKUTLISTE.md` neu beginnen
- [ ] `docs/ANFORDERUNGEN.md` durch die neuen Anforderungen ersetzen
- [ ] Die Generatoren in `tools/inhalte/` als Vorlagen behalten (Hilfsfunktionen `S`, `E`, `P`, `T`, `L`, `G`, `B`,
      `M`, `R`, `DI`, `GR`, `PA`, `SP`, `V`, `Q`, `D` und `lesson()`), die spanischen Inhalte darin ersetzen
- [ ] `LAST_LESSON` in `core/src/main/kotlin/app/hablapana/core/Lesson.kt` auf die letzte Lektionsnummer setzen
- [ ] Tests mit festen Anzahlen anpassen: `ChapterTestTest` (Kapitel), `StoryTest` (Geschichten),
      `GrammarTest` (Themen, Verben, Stichproben-Formen), `PracticeTest` (Kapitelenden der Sprechprobe)

## 5 · Inhalte schreiben, Teil für Teil

Pro Teil (etwa 8–15 Lektionen):

- [ ] Lektionen mit dem festen Ablauf (KONZEPT.md, „Kursaufbau“): Kurze Wiederholung, Erst mal zuhören,
      Themenabschnitte, Übungen, Kultur, Von früher, Umbauen, Jetzt du, Vokabeln, Dialog, Quiz
- [ ] `python3 tools/inhalte/dauer.py` (Dauer eintragen) und `python3 tools/lesefassung.py` (Lesefassung)
- [ ] Tests laufen lassen (siehe CLAUDE.md), bis alle grün sind
- [ ] Audit-Runde (KONZEPT.md, „Qualitätssicherung“, Tabelle der Inhalts-Audits): Antwortposition, Länge der Ablenker,
      Zielsprache in deutschen Abschnitten, unerklärte Wörter, Doppelungen, zu großzügige Stichwörter,
      Mehrdeutigkeiten, Zahlen, Stimmen
- [ ] Fakten in Kulturnotizen mit Quelle in `docs/FAKTENPRUEFUNG.md` belegen

Danach die Module:

- [ ] Werkzeugkasten: Aussprache-Reihe, Datum, große Zahlen, typische Stolpersteine der Sprache
- [ ] Szenen (eine bis drei pro Kapitel), Geschichten (eine pro Kapitel)
- [ ] Grammatikthemen (`tools/inhalte/grammatik.py`), jeder Abschnitt mit Freischalt-Lektion
- [ ] Training (`tools/inhalte/training.py`): Fragen stellen, Andere Personen, Fehlerjagd, falsche Freunde

## 6 · Testen und veröffentlichen

- [ ] Push auf den Arbeitszweig: CI baut, testet und startet beide APKs im Emulator (Android 14 und 16)
- [ ] Debug-APK aus dem Release „debug“ am Handy installieren und eine Woche nutzen
- [ ] Release über GitHub: neuer Tag `v1.0.0` auf dem Arbeitszweig, CI hängt die signierte APK an
- [ ] Vor jedem weiteren Release das Signatur-Zertifikat mit dem der Vorversion vergleichen

## 7 · Laufend

- [ ] Gegenlesen durch Muttersprachler (Lesefassungen, ⚑-Meldungen in der App)
- [ ] Meldungen und Problemstellen aus der App (Einstellungen → Teilen) einarbeiten
