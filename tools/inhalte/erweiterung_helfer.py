"""Hilfen für die Übungs-Erweiterung: „Von früher“, „Umbauen“ und zusätzliche Übungen."""
import json, pathlib

LESSONS = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/assets/lessons"
MARK = "🔁 Von früher"


def P(de, es, alt=(), note=None):
    d = {"type": "practice", "de": de, "es": es}
    if alt: d["alt"] = list(alt)
    if note: d["note"] = note
    return d


def T(frm, task, es, de="", alt=(), hint=None):
    d = {"type": "transform", "from": frm, "task": task, "es": es}
    if de: d["de"] = de
    if alt: d["alt"] = list(alt)
    if hint: d["hint"] = hint
    return d


def S(title, text=""):
    return {"type": "section", "title": title, "text": text}


def L(es, options, answer):
    return {"type": "listen", "es": es, "options": options, "answer": answer}


def G(de, es, options, answer, explanation=""):
    return {"type": "gap", "de": de, "es": es, "options": options, "answer": answer, "explanation": explanation}


def R(situation, speaker, prompt, accepted, female=False, tip=""):
    d = {"type": "respond", "situation": situation, "speaker": speaker, "prompt": prompt, "accepted": accepted}
    if female: d["female"] = True
    if tip: d["tip"] = tip
    return d


def B(de, es, extra=()):
    return {"type": "build", "de": de, "es": es, "extra": list(extra)}


def erweitern(n, frueher=(), umbau=(), extra=()):
    """Fügt vor dem freien Sprechen am Ende der Lektion neue Blöcke ein (nur einmal)."""
    f = LESSONS / f"l{n:02d}.json"
    d = json.loads(f.read_text(encoding="utf-8"))
    steps = d["steps"]
    if any(s["type"] == "section" and s["title"] == MARK for s in steps):
        return False
    at = next(i for i, s in enumerate(steps) if s["type"] == "speak")
    while at > 0 and steps[at - 1]["type"] == "respond":
        at -= 1
    block = []
    if extra:
        block += [S("🎯 Noch mehr Übung", "Hören, ergänzen, reagieren: der Stoff dieser Lektion in neuen Situationen.")] + list(extra)
    if frueher:
        block += [S(MARK, "Altes und Neues in einem Satz: So bleibt beides hängen.")] + list(frueher)
    if umbau:
        block += [S("🔄 Umbauen", "Ein Satz, eine kleine Änderung. Achte auf das Muster!")] + list(umbau)
    block += [S("💬 Jetzt du", "Jetzt sprichst du frei.")]
    d["steps"] = steps[:at] + block + steps[at:]
    f.write_text(json.dumps(d, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
    return True
