"""Trägt die geschätzte Dauer (Feld „minutes“) in alle Lektionen ein, nach derselben Formel wie die App
(Lesson.estimatedSeconds). Nach jedem Erzeugen von Lektionen ausführen."""
import json, pathlib

ROOT = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/assets"
FIX = {"section": 4, "practice": 22, "transform": 26, "build": 30, "gap": 18, "listen": 20, "match": 35, "quiz": 18,
       "discover": 40, "grammar": 30, "speak": 90, "respond": 35, "goals": 20}

def seconds(lesson):
    t = 0
    for s in lesson["steps"]:
        ty = s["type"]
        t += FIX.get(ty, 0)
        if ty == "explain": t += 6 + sum(len(g.get("de", g.get("es", ""))) for g in s["segments"]) // 12
        if ty == "vocab": t += 8 + 7 * len(s["words"])
        if ty == "pattern": t += 15 + 22 * s.get("count", 5)
        if ty == "dialog": t += 15 + sum(3 + len(l["es"]) // 12 for l in s["lines"])
    return t

for f in sorted(ROOT.glob("lessons/*.json")) + sorted(ROOT.glob("toolbox/*.json")):
    d = json.loads(f.read_text(encoding="utf-8"))
    d["minutes"] = max(1, (seconds(d) + 30) // 60)
    f.write_text(json.dumps(d, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
print("Dauer eingetragen")
