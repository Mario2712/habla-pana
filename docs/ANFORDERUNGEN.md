# Habla Pana – Anforderungen

Stand: 14.12.2026 · Status: Entwurf, zur Abstimmung

## 1. Vision

Eine Android-App zum Spanischlernen für Gespräche im Alltag. Gelernt wird allgemeines
lateinamerikanisches Spanisch (Aussprache, Grammatik, Wortschatz); venezolanische Ausdrücke,
Gewohnheiten und Redewendungen kommen gelegentlich als markierte Ergänzung dazu. Vorbild ist die Methode von
„Russian Made Easy“: Sätze werden aus Bausteinen aufgebaut, ein Lehrer erklärt im
Kontext, es gibt eine klare Reihenfolge. Anders als bei einem Podcast spricht der
Lernende aber aktiv und bekommt Rückmeldung.

**Was wir ausdrücklich vermeiden wollen** (Erfahrung mit Language Transfer):
- zu hohes Tempo
- zu wenige Übungen zwischen den Erklärungen
- dadurch schnell verlorene Motivation

## 2. Nutzerprofil

| Merkmal | Ausprägung |
|---|---|
| Niveau | Versteht etwas Spanisch, hat es aber nie systematisch gelernt (A0/A1) |
| Ziel | Gespräche, Alltag |
| Varietät | Allgemeines lateinamerikanisches Spanisch; ab und zu Venezolanisches als Ergänzung |
| Muttersprache | Deutsch; Englisch ist ebenfalls möglich |
| Zeit | 15–30 Minuten pro Tag |
| Situation | Mit Bildschirm; später auch beim Joggen (freihändig) |
| Gerät | Google Pixel 7, Android 17 |
| Budget | Keine laufenden Kosten |

## 3. Didaktische Grundsätze

1. **Kleine Schritte:** Pro Lerneinheit kommen höchstens 1–2 neue Strukturen
   oder 5–8 neue Wörter dazu.
2. **Mehr Übung als Erklärung:** Auf eine Erklärung folgen mindestens 3 Übungen.
   Eine Lektion besteht zu rund 70 % aus Übungen.
3. **Aktiv bilden statt wiedererkennen:** Der Kern ist „Deutscher Satz → selbst
   auf Spanisch sagen → Lösung hören“. Multiple Choice gibt es nur als
   Einstiegshilfe.
4. **Ständige Wiederholung:** Jede Lektion mischt Strukturen aus früheren
   Lektionen ein.
5. **Der Lernende bestimmt das Tempo:**
   - Pausenlänge ist einstellbar
   - Sprechtempo ist einstellbar
   - Wiederholen-Taste
   - Eine Lektion lässt sich jederzeit unterbrechen und fortsetzen
6. **Eine durchgehende Figur:** Andrés, ein Pana aus Acarigua (Portuguesa, in den
   Llanos), führt durch seinen Alltag: Familie, Arepera, Markt, Busbahnhof.
7. **Lateinamerikanisches Spanisch als Basis:**
   - Aussprache: *c/z* wie *s* (seseo), *ll/y* wie deutsches *j*
   - Grammatik: *ustedes* statt *vosotros*
   - Wortschatz, der in ganz Lateinamerika verstanden wird (*jugo, carro, computadora*)
8. **Venezuela als Würze, nicht als Hauptgericht:**
   - Venezolanisches erscheint als eigener, markierter Tipp („🇻🇪 Typisch Venezuela“),
     etwa *¡epa!, pana, chévere, ¿qué más?, un marrón, ¡a la orden!*
   - Höchstens etwa ein Fünftel einer Lektion; geübt wird vor allem das allgemeine Spanisch
   - Vokabeln mit regionaler Bedeutung tragen den Hinweis „Venezuela“
10. **Kontext und Mustererkennung statt Einzelwörter:** Ziel ist, selbständig Sätze zu bilden.
   - *Erst hören, dann verstehen:* Jede Lektion beginnt mit dem Dialog als Vorschau und endet mit ihm.
   - *Entdecke das Muster:* Beispiele zeigen, Regel selbst finden lassen, dann erst erklären.
   - *Satzbaukasten:* Muster mit austauschbaren Bausteinen erzeugen immer neue, nie geübte Sätze;
     spätere Lektionen kombinieren Bausteine früherer Lektionen.
   - *Erzähl mal:* Freies Sprechen in mehreren Sätzen mit Checkliste der verwendeten Muster.
   - *Wörter im Zusammenhang:* Vokabeln werden mit einem Beispielsatz aus der Lektion wiederholt.
   - *Grammatik im Kontext:* erst entdecken (🔍), dann kurz festhalten (📐 Grammatik kompakt, eine
     kleine Tabelle), dann sofort anwenden (🧱). Alle Tabellen und Muster stehen im Musterbuch.
9. **Wissenswertes, wo es passt:** Kurze Einschübe „🌎 Gut zu wissen“ zu Gesellschaft,
   Geschichte, Politik und Gepflogenheiten Lateinamerikas, jeweils mit einer Quizfrage.
   Sachlich und neutral formuliert; sie zählen nicht als Lernstoff.

## 4. Funktionen

Die Priorität folgt der Rangfolge des Nutzers. Bezeichner a–g entsprechen der
Abstimmung.

### MVP (Version 1)

**a) Aufbauende Lektionen (Kern)**
- 25 Lektionen zum Start, je 15–20 Minuten
- Ablauf einer Lektion:
  1. Kurze Wiederholung
  2. Neue Struktur erklärt
  3. Viele Übungen dazu
  4. Mini-Dialog
  5. Zusammenfassung
- Erklärungen werden vorgelesen und sind gleichzeitig als Transkript sichtbar,
  damit man sie auch ohne Kopfhörer nachlesen kann
- Sprache der Erklärungen: Deutsch
- Lektionen werden der Reihe nach freigeschaltet; jede kann wiederholt werden

**c) Hörverstehen**
- Kurze Alltagsdialoge pro Lektion
- Mit und ohne Transkript abspielbar
- Verständnisfragen dazu
- Abspielen in langsamem und normalem Tempo

**b) Vokabeln mit intelligenter Wiederholung**
- Wörter und Sätze aus den Lektionen landen automatisch im Wiederholungsstapel
- Spaced Repetition: Was vergessen wird, kommt öfter
- Abfrage in beide Richtungen, Spanisch wird vorgelesen

**d) Sprechen mit Rückmeldung**
- Android-Spracherkennung prüft den gesprochenen Satz gegen die erwartete Antwort
- Die Prüfung ist tolerant (Akzente, Groß-/Kleinschreibung, kleine Abweichungen)
- Wenn die Erkennung unsicher ist, kann der Nutzer selbst bewerten
  („Hatte ich richtig“)

**f) Fortschritt**
- Lernserie (Tage in Folge), Lernzeit, abgeschlossene Lektionen
- Anzahl Vokabeln je Wiederholungsstatus
- Bewusst schlicht: keine Punkte, Ranglisten oder Spielmechanik

### Version 2

**e) Lauf-Modus (freihändig)**
- Läuft bei gesperrtem Bildschirm, bedient über Kopfhörertasten
- Ablauf: Deutscher Satz → Pause → Lösung auf Spanisch → nochmals nachsprechen
- Variante ohne Spracherkennung als Standard, weil Atmung, Wind und Lärm die
  Erkennung stören; Spracherkennung als Option

### Später / optional

**g) Freies Gespräch mit einer KI**
- Nur mit Gratiskontingent eines Anbieters (z. B. Gemini-API), standardmäßig aus
- Hinweis an den Nutzer: Nutzungslimits; Daten können zum Training verwendet
  werden

## 5. Nicht-funktionale Anforderungen

- **Keine laufenden Kosten:** Alle Inhalte sind in der App enthalten.
  Sprachausgabe und Spracherkennung kommen vom Android-System.
- **Internet nicht nötig für Lektionen:** Wo die Spracherkennung des Systems
  ohne Netz arbeitet, funktioniert auch das Sprechen offline.
- **Datenschutz:** Kein Konto, keine Analyse, keine Werbung. Der Fortschritt
  bleibt auf dem Gerät; Export/Import als Datei für Gerätewechsel.
- **Bedienung:** Große Tasten, Dunkelmodus, mit einer Hand bedienbar.
- **Updates:** Eine neue APK lässt sich über die alte installieren, ohne den
  Fortschritt zu verlieren. Dafür ist ein gleichbleibender Signaturschlüssel
  nötig.

## 6. Technik

| Thema | Entscheidung |
|---|---|
| Plattform | Native Android-App, Kotlin + Jetpack Compose |
| Mindestversion | Android 10 (API 29), Zielversion aktuellste API |
| Inhalte | JSON-Dateien in der App (`assets/`), getrennt vom Code |
| Speicherung | Eine JSON-Datei auf dem Gerät (Fortschritt, Wiederholungsdaten, Einstellungen); einfach zu sichern und zu exportieren |
| Sprachausgabe | Android TextToSpeech, Stimme `es-US` bzw. `es-MX`; Deutsch/Englisch für Erklärungen |
| Spracherkennung | Android SpeechRecognizer, Sprache `es-US` bzw. `es-419` |
| Wiederholungs-Algorithmus | SM-2, angepasst für Sprachen (kürzere erste Abstände); FSRS als mögliche spätere Verbesserung |
| Hintergrundbetrieb (V2) | Foreground Service mit MediaSession |
| Build | GitHub Actions baut bei jedem Push die APK und führt die Tests aus; ein Tag `v…` erzeugt ein Release |
| Installation | APK vom GitHub-Release direkt auf dem Pixel herunterladen und installieren |

## 7. Arbeitsweise

- Entwicklung durch Claude in diesem Repository, Tests durch den Nutzer auf dem
  Pixel 7
- Arbeit in Feature-Branches mit Pull Requests; Releases mit Versionsnummern
- Rückmeldungen über GitHub Issues oder direkt im Chat

## 8. Risiken und Gegenmaßnahmen

| Risiko | Gegenmaßnahme |
|---|---|
| Inhalte zu schnell oder zu dicht (wie bei Language Transfer) | Feste Regeln aus Abschnitt 3; nach Lektion 3 eine bewusste Tempo-Rückmeldung einholen |
| Fehler oder unnatürliches Spanisch in den Inhalten | Strukturierte Inhaltsdateien, die ein Muttersprachler leicht gegenlesen kann |
| Kein venezolanischer Akzent in der Sprachausgabe | Akzeptiert; Varietät kommt über Wortschatz und Kontext |
| Spracherkennung ist bei Anfängern unzuverlässig | Tolerante Prüfung und Selbstbewertung als Ausweg |
| Künstliche Stimme ist bei langen Erklärungen anstrengend | Erklärungen kurz halten; Transkript immer sichtbar |
| Umfang wächst ausufernd | Strikte Versionsplanung (MVP → V2 → später) |
| Signaturschlüssel geht verloren, Updates nicht mehr möglich | Schlüssel nur in den GitHub-Secrets, nicht im Repository; zusätzlich vom Nutzer sicher verwahrt |

## 9. Entscheidungen

| Frage | Entscheidung |
|---|---|
| Sprache der Erklärungen | Deutsch |
| Durchgehende Figur | Ja: Andrés aus Acarigua |
| Gegenlesen der Inhalte | Die Frau des Nutzers (gebürtige Venezolanerin) |
| Repository | Öffentlich; die APK gibt es ohne Anmeldung unter GitHub-Releases |

## 10. Arbeitspakete

| Nr. | Paket | Ergebnis | Version |
|---|---|---|---|
| AP1 | Anforderungen und Planung | Dieses Dokument | erledigt |
| AP2 | Projektgerüst und Build | Gradle-Projekt, GitHub Actions baut die APK, Releases, fester Signaturschlüssel; leere App installierbar | MVP |
| AP3 | Lernlogik-Kern | Inhaltsformat, Antwortprüfung, Wiederholungsplan, Fortschritt, automatische Tests (auch der Inhaltsdateien) | MVP |
| AP4 | Audio | Sprachausgabe Deutsch/Spanisch mit Tempo, Spracherkennung, Mikrofonberechtigung | MVP |
| AP5 | Lektionsspieler (a, d) | Schritte Erklärung, Übung mit Sprechen, Vokabeln, Dialog, Quiz; Fortsetzen nach Unterbrechung | MVP |
| AP6 | Inhalte Lektion 1–3 | Andrés aus Acarigua; Lesefassung zum Gegenlesen | MVP |
| AP7 | Hörverstehen und Vokabeltrainer (c, b) | Dialog-Player mit langsamem Tempo, Wiederholungsstapel | MVP |
| AP8 | Startseite, Fortschritt, Einstellungen, Logo (f) | Übersicht, Lernserie, Tempo-Einstellungen, App-Icon | MVP |
| AP9 | Test und Feedback (Version 0.1) | Test auf dem Pixel 7, Tempo-Rückmeldung nach Lektion 3 | MVP |
| AP10 | Inhalte Lektion 4–25 | In Blöcken zu je 5 Lektionen, jeweils gegengelesen. Stand: Lektion 4–13 erstellt, Gegenlesen offen | MVP |
| AP13 | Teil 2 „Unterwegs“ (Lektion 14–25) | Siehe Roadmap (Abschnitt 11); Ziele, Alltagsaufgaben, Spickzettel, Rückblicke. Stand: Lektion 14–25 erstellt, Gegenlesen offen | MVP+ |
| AP14 | Teil 3 „Erzählen“ (Lektion 26–40) | Siehe Roadmap (Abschnitt 11). Stand: Lektion 26–40 erstellt, Gegenlesen offen | MVP+ |
| AP28 | Teil 4 „Gespräche meistern“ (Lektion 41–48) | Gesprächsstrategien, cuando + Wunschform, Möglichkeitsform, Relativsätze, Verbgruppen, Zufalls-se, Weitererzählen, heikle Themen; 3 Szenen, 1 Geschichte, 5 Grammatikthemen, Sprechprobe, Kapiteltest. Stand: erstellt, Gegenlesen offen | V2 |
| AP11 | Lauf-Modus (e) | Freihändig bei gesperrtem Bildschirm. Stand: umgesetzt (Vordergrunddienst, Kopfhörertasten, Benachrichtigung; ohne Spracherkennung) | V2 |
| AP15 | Übungen erweitern | Alle Lektionen: „Von früher“ (ältere Muster mit neuem Stoff verbinden), neue Übungsart „Umbauen“; Lektion 14–40 zusätzlich „Noch mehr Übung“ (Hören, Lückentext, Antworten). Stand: umgesetzt, Gegenlesen offen | MVP+ |
| AP16 | Täglicher Mix | 15 Aufgaben aus allen abgeschlossenen Lektionen, Lernkartei mit Fächern (fällige und falsche zuerst, neue aus den letzten Lektionen). Stand: umgesetzt | MVP+ |
| AP17 | Hörlektionen im Lauf-Modus | Jede Lektion als durchgehende Podcast-Folge (Erklärungen, Dialoge, Abfragen, Umbauen, „Erzähl mal“), 12–21 Minuten. Stand: umgesetzt | MVP+ |
| AP18 | Szenen | Ganze Gespräche mit Verzweigungen durchspielen (ohne KI, Erkennung über Stichwörter). Stand: 19 Szenen umgesetzt (Café bis Abschied am Flughafen), Gegenlesen offen | V2 |
| AP19 | Werkzeugkasten-Lektionen | Monate und Datum (nach L9), große Zahlen und Preise (nach L13), lo/la/le (nach L19), por/para (nach L24), Wohnen (nach L25). Eigene Reihe, Nummern 101–105. Stand: umgesetzt, Gegenlesen offen | V2 |
| AP21 | Geschichten | Neun Hörgeschichten in normalem Tempo, eine pro Kapitel: erst hören, dann Fragen, dann mitlesen. Stand: umgesetzt | V2 |
| AP22 | Sicherung und Erinnerung | Lernstand als Datei sichern und wiederherstellen; tägliche Erinnerung. Stand: umgesetzt | V2 |
| AP23 | Nachsprechen (Shadowing) | Satz in normalem Tempo hören, sofort mitsprechen, erkannte Wörter grün, fehlende rot. Stand: umgesetzt | V2 |
| AP24 | „Stimmt nicht“-Knopf | ⚑ in Lektionen, Übungen, Szenen und Geschichten; Meldungen mit Grund und Notiz, in den Einstellungen als Liste zum Teilen. Stand: umgesetzt | V2 |
| AP25 | Diktat, Sprechprobe, Statistik | Diktat (hören und zusammensetzen, auch im täglichen Mix), Sprechprobe pro Kapitel (1 Minute aufnehmen, später anhören), Statistik (Wochenminuten, Serien, Fortschritt, Wortschatz, Mix). Stand: umgesetzt | V2 |
| AP26 | Grammatikecke | 14 Themen zum Nachschlagen mit Kurztest, Verbtabellen (25 Verben), Konjugationstrainer. Stand: umgesetzt | V2 |
| AP27 | Training | Fragen stellen, andere Personen, Zahlen hören (generiert), Fehlerjagd; Fragen und Personen auch im täglichen Mix. Stand: umgesetzt | V2 |
| AP20 | Aufnahmen | Wichtige Dialoge von einer Muttersprachlerin eingesprochen statt Sprachausgabe. Stand: geplant | später |
| AP12 | KI-Gespräch (g) | Optional, Gratiskontingent | später |

## 11. Roadmap: monatelang lernen, im Urlaub sprechen

**Ziel:** Nach einigen Monaten im Urlaub selbständig Spanisch sprechen, etwa auf Niveau A2:
einfache Gespräche über Alltag, Reisen, Erlebnisse und Wünsche. Ein konkreter Urlaub ist noch
nicht geplant; deshalb allgemeines lateinamerikanisches Spanisch mit Venezuela als Würze.

| Teil | Lektionen | Inhalt | Dauer (15–30 Min/Tag) |
|---|---|---|---|
| 1 · Grundlagen | 1–13 | Vorstellen, bestellen, Wege, Alltag, Vorlieben, Uhrzeit, Pläne, gestern | ca. 6 Wochen |
| 2 · Unterwegs | 14–25 | 14 Rückblick · 15 Ankunft · 16 Unterkunft · 17 Taxi und Bus · 18 Restaurant · 19 Einkaufen · 20 Rückblick · 21 Wetter und Kleidung · 22 Apotheke und Arzt · 23 Notfälle und Hilfe · 24 Telefonieren und Nachrichten · 25 Zu Gast bei der Familie | ca. 2–3 Monate |
| 3 · Erzählen | 26–40 | Erlebnisse ausführlich erzählen, beschreiben wie es früher war (*era, había*), Meinungen, Ratschläge, Vergleiche, Wünsche, Feste und Traditionen; Rückblicke bei 30, 35, 40 | ca. 3 Monate |
| 4 · Gespräche meistern | 41–48 | Zeit gewinnen und umschreiben, nachhaken und Missverständnisse klären, *cuando* + Wunschform, Möglichkeitsform (*podría, sería*), Relativsätze, *acabar de / volver a / seguir*, *se me olvidó*, Weitererzählen, heikle Themen | ca. 1–2 Monate |

**Grammatik in Teil 2** (immer entdecken → kompakt → anwenden): *venir*, höfliche *usted*-Formen,
höfliche Aufforderungen (*pare, siga*), *me/te/le* (mir, dir, ihm), *este/ese*, Farben mit
Endungen, unregelmäßige Vergangenheit (*tuve, hice, estuve*), *estoy* + *-ando/-iendo*, *me gustaría*.

**Funktionen, damit es über Monate trägt:**
- **Kannst du das?** Jede Lektion nennt 2–3 Ziele („Ich kann ein Taxi rufen“). Sie stehen am
  Anfang und werden am Ende abgehakt; Rückblick-Lektionen fragen alle Ziele eines Teils ab.
- **Rückblick alle 5–6 Lektionen:** mischt Sätze, Muster und Zeiten aus allen bisherigen Lektionen.
- **💬 Aufgabe für den Alltag:** nach jeder Lektion ein kleiner Auftrag für ein echtes Gespräch,
  z. B. mit der Ehefrau. Das ist der größte Hebel Richtung freies Sprechen.
- **🧳 Urlaubs-Spickzettel:** die wichtigsten Reisesätze aller Lektionen auf einer Seite, offline,
  mit Vorlesen.
- **🏃 Lauf-Modus** (AP11): Lektionen und Satzbaukasten freihändig, für zusätzliche Lernzeit.
