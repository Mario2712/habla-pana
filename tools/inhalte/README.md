# Erzeugung der Lektionen

Die Lektionen in `app/src/main/assets/lessons/` wurden mit diesen Skripten erzeugt.
**Maßgeblich sind die JSON-Dateien.** Kleine Korrekturen (z. B. nach dem Gegenlesen) direkt
dort eintragen. Die Skripte dienen als Vorlage für neue Lektionen und um größere Umbauten
nachvollziehbar zu machen; ein erneuter Lauf überschreibt die JSON-Dateien.

Reihenfolge:

```sh
L=app/src/main/assets/lessons
python3 tools/inhalte/lessons2.py $L    # Lektion 1–3
python3 tools/inhalte/lessons3.py $L    # Lektion 4–8
python3 tools/inhalte/didactics.py $L   # Lektion 1–8: Entdecken, Grammatik, Satzbaukasten, Erzähl mal, Vorschau-Dialog
python3 tools/inhalte/lessons4.py $L    # Lektion 9–13
python3 tools/inhalte/kapitel.py $L     # Titelbilder und Kapitel
python3 tools/inhalte/ziele.py $L       # Ziele, Alltagsaufgabe, Spickzettel (Lektion 1–13)
python3 tools/inhalte/lessons5.py $L    # Lektion 14 (Rückblick) bis 19
python3 tools/inhalte/lessons6.py $L    # Lektion 20 (Rückblick) bis 25
python3 tools/inhalte/lessons7.py $L    # Lektion 26 bis 30 (Rückblick)
python3 tools/inhalte/lessons8.py $L    # Lektion 31 bis 35 (Rückblick)
python3 tools/inhalte/lessons9.py $L    # Lektion 36 bis 40 (großer Abschluss)
python3 tools/inhalte/erweiterung1.py   # Lektion 1–13: „Von früher“ und „Umbauen“
python3 tools/inhalte/erweiterung2.py   # Lektion 14–25: dazu „Noch mehr Übung“
python3 tools/inhalte/erweiterung3.py   # Lektion 26–40: dazu „Noch mehr Übung“
python3 tools/inhalte/lessons10.py      # Teil 4: Lektion 41 bis 48 (Gespräche meistern)
python3 tools/inhalte/werkzeug.py     # Werkzeugkasten (assets/toolbox), Nummern 101–105
python3 tools/inhalte/werkzeug11.py    # Werkzeugkasten W11: Spanier verstehen (nach werkzeug.py)
python3 tools/inhalte/geschichten.py  # Hörgeschichten (assets/stories)
python3 tools/inhalte/verben.py       # Verbtabellen (assets/grammar/verbs.json)
python3 tools/inhalte/grammatik.py    # Grammatikthemen (assets/grammar/topics.json)
python3 tools/inhalte/training.py     # Training: Fragen, Personen, Fehlerjagd (assets/training)
python3 tools/inhalte/szenen.py       # Szenen (assets/scenes)
python3 tools/inhalte/ablenker.py     # Ablenker bei Hören und Fragen (gleich lang, plausibel)
python3 tools/inhalte/wiederholung.py # Kurze Wiederholung abwandeln (Diktat, Hören)
python3 tools/inhalte/vosotros.py      # vosotros zum Verstehen in Lektion 16, 24, 25, 26, 32, 34, 44 (nach allen Lektions-Generatoren)
python3 tools/inhalte/dauer.py        # geschätzte Dauer in alle Lektionen eintragen
python3 tools/lesefassung.py            # Lesefassung zum Gegenlesen
```
