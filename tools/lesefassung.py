"""Erzeugt aus den Lektionsdateien eine gut lesbare Fassung zum Gegenlesen (docs/lesefassung)."""
import json, pathlib

root = pathlib.Path(__file__).resolve().parent.parent
src = root / "app/src/main/assets/lessons"
out = root / "docs/lesefassung"
out.mkdir(parents=True, exist_ok=True)

def cell(s):
    return (s or "").replace("|", "\\|")

def special(st):
    t = st["type"]
    if t == "build":
        x = f" (Ablenkwörter: {', '.join(st['extra'])})" if st.get("extra") else ""
        return [f"🧩 **Satzbau:** {st['de']} → **{st['es']}**{x}", ""]
    if t == "match":
        return ["🔗 **Paare finden:** " + " · ".join(f"**{p['es']}** = {p['de']}" for p in st["pairs"]), ""]
    if t == "listen":
        return [f"👂 **Hören:** **{st['es']}** → {st['options'][st['answer']]}  (Auswahl: {' / '.join(st['options'])})", ""]
    if t == "gap":
        return [f"✏️ **Lücke:** {st['de']} → **{st['es']}**  (Auswahl: {' / '.join(st['options'])}; richtig: {st['options'][st['answer']]})", ""]
    if t == "discover":
        ex = " · ".join(f"**{e['es']}** ({e['de']})" for e in st["examples"])
        return [f"🔍 **Entdecke das Muster:** {ex}  ", f"Frage: {st['question']} → {st['options'][st['answer']]}. {st.get('explanation','')}", ""]
    if t == "pattern":
        slots = "; ".join(f"{{{k}}}: " + " / ".join(f"**{o['es']}** = {o['de']}" for o in v) for k, v in st["slots"].items())
        return [f"🧱 **Satzbaukasten „{st['title']}“:** {st['formula']}  ", f"Muster: **{st['es']}** = {st['de']}  ", f"Bausteine: {slots}", ""]
    if t == "grammar":
        lines = [f"📐 **Grammatik kompakt: {st['title']}**", ""]
        if st.get("header"):
            lines += ["| " + " | ".join(st["header"]) + " |", "|" + "---|" * len(st["header"])]
        else:
            lines += ["| " + " | ".join([""] * len(st["rows"][0])) + " |", "|" + "---|" * len(st["rows"][0])]
        lines += ["| " + " | ".join(cell(c) for c in r) + " |" for r in st["rows"]]
        return lines + ([f"", f"💡 {st['note']}"] if st.get("note") else []) + [""]
    if t == "transform":
        x = f" (= {st['de']})" if st.get("de") else ""
        alt = f"  (auch richtig: {' / '.join(st['alt'])})" if st.get("alt") else ""
        return [f"🔄 **Umbauen:** {st['task']}: *{st['from']}* → **{st['es']}**{x}{alt}", ""]
    if t == "goals":
        return [f"🎯 **{st['title']}**", ""] + [f"- {g}" for g in st["items"]] + [""]
    if t == "speak":
        checks = "; ".join(f"{c['label']} ({', '.join(c['keywords'])})" for c in st["checks"])
        return [f"🗣️ **Erzähl mal:** {st['situation']}  ", f"Checkliste: {checks}  ", f"Beispiel: **{st['example']}**", ""]
    if t == "respond":
        return [f"💬 **Antworten:** {st['situation']} {st['speaker']}: **{st['prompt']}**  ",
                f"Gilt als richtig, wenn die Antwort enthält: {' / '.join(st['accepted'])}. {st.get('tip','')}", ""]
    return None

for f in sorted(src.glob("*.json")) + sorted((root / "app/src/main/assets/toolbox").glob("*.json")):
    L = json.loads(f.read_text(encoding="utf-8"))
    name = f"Werkzeugkasten {L['number'] - 100}" if L["number"] > 100 else f"Lektion {L['number']}"
    md = [f"# {name}: {L['title']}", "", f"*{L.get('subtitle','')}*", "",
          "Bitte prüfen: Ist das Spanisch natürlich, so wie man es in Venezuela sagt? "
          "Korrekturen einfach direkt in die Spalte schreiben oder als Kommentar notieren.", ""]
    if L.get("goals"):
        md += ["**🎯 Ziele:** " + " · ".join(L["goals"]), ""]
    if L.get("homework"):
        md += [f"**💬 Aufgabe für den Alltag:** {L['homework']}", ""]
    if L.get("travel"):
        md += ["**🧳 Spickzettel:** " + " · ".join(f"**{p['es']}** ({p['de']})" for p in L["travel"]), ""]
    table = []
    def flush():
        if table:
            md.extend(["| Nr. | Deutsch | Spanisch | Auch richtig | Anmerkung |", "|---|---|---|---|---|", *table, ""])
            table.clear()
    n = 0
    for st in L["steps"]:
        t = st["type"]
        if t == "practice":
            n += 1
            table.append(f"| {n} | {cell(st['de'])} | **{cell(st['es'])}** | {cell(' / '.join(st.get('alt', [])))} | {cell(st.get('note') or st.get('hint'))} |")
            continue
        flush()
        sp = special(st)
        if sp:
            md += sp
            continue
        if t == "section":
            md += [f"## {st['title']}", ""]
        elif t == "explain":
            md += ["> " + (f"**{st['badge']}** " if st.get("badge") else "") + " ".join(f"**{s['es']}**" if "es" in s else s["de"] for s in st["segments"]), ""]
        elif t == "vocab":
            md += ["### Vokabeln", "", "| Spanisch | Deutsch | Hinweis |", "|---|---|---|"]
            md += [f"| **{cell(w['es'])}** | {cell(w['de'])} | {cell(w.get('note'))} |" for w in st["words"]] + [""]
        elif t == "dialog":
            md += [f"### Dialog: {st['title']}", "", f"*{st.get('intro','')}*", "", "| Wer | Spanisch | Deutsch |", "|---|---|---|"]
            md += [f"| {l['speaker']} | **{cell(l['es'])}** | {cell(l['de'])} |" for l in st["lines"]] + [""]
        elif t == "quiz":
            opts = " · ".join(("✔ " if i == st["answer"] else "") + o for i, o in enumerate(st["options"]))
            md += [f"**Frage:** {st['question']}  ", f"{opts}", ""]
    flush()
    if L.get("exercises"):
        md += ["## Zusatzaufgaben für den Übungsmix", ""]
        for st in L["exercises"]:
            md += special(st) or []
    fname = f"werkzeugkasten-{L['number'] - 100}.md" if L["number"] > 100 else f"lektion-{L['number']:02d}.md"
    (out / fname).write_text("\n".join(md), encoding="utf-8")
    print("geschrieben:", out / fname)

# Szenen
scenes = sorted((root / "app/src/main/assets/scenes").glob("*.json"))
if scenes:
    md = ["# Szenen", "", "Ganze Gespräche zum Durchspielen. Bitte prüfen: Würde man das in Venezuela so sagen? "
          "Bei „Stichwörter“ steht, woran die App eine Antwort erkennt.", ""]
    for f in scenes:
        S = json.loads(f.read_text(encoding="utf-8"))
        md += [f"## {S['cover']} {S['title']} (ab Lektion {S['after']})", "", f"*{S['setting']}*", ""]
        for nid, nd in S["nodes"].items():
            md += [f"**[{nid}] {nd['speaker']}:** **{nd['es']}**  ", f"{nd['de']}", ""]
            if nd.get("task"):
                md += [f"👉 {nd['task']}", ""]
                md += ["| Antwort | Beispiel | Stichwörter | weiter zu |", "|---|---|---|---|"]
                md += [f"| {cell(o['label'])} | **{cell(o['example'])}** ({cell(o.get('exampleDe',''))}) | {cell(', '.join(o['keywords']))} | {o['next']} |" for o in nd["options"]]
                md += [""]
    (out / "szenen.md").write_text("\n".join(md), encoding="utf-8")
    print("geschrieben:", out / "szenen.md")

# Geschichten
stories = sorted((root / "app/src/main/assets/stories").glob("*.json"))
if stories:
    md = ["# Geschichten", "", "Hörgeschichten in normalem Tempo. Bitte prüfen: Klingt das natürlich?", ""]
    for f in stories:
        S = json.loads(f.read_text(encoding="utf-8"))
        md += [f"## {S['cover']} {S['title']} (ab Lektion {S['after']})", "", f"*{S['intro']}*", "",
               "| Wer | Spanisch | Deutsch |", "|---|---|---|"]
        md += [f"| {l['speaker']} | **{cell(l['es'])}** | {cell(l['de'])} |" for l in S["lines"]]
        md += ["", "**Fragen:**", ""]
        md += [f"- {q['question']} → **{q['options'][q['answer']]}** (sonst: {', '.join(o for i, o in enumerate(q['options']) if i != q['answer'])})" for q in S["questions"]]
        if S.get("words"):
            md += ["", "**Worthilfen:** " + " · ".join(f"**{w['es']}** = {w['de']}" for w in S["words"])]
        md += [""]
    (out / "geschichten.md").write_text("\n".join(md), encoding="utf-8")
    print("geschrieben:", out / "geschichten.md")

# Grammatikecke
gfile = root / "app/src/main/assets/grammar/topics.json"
if gfile.exists():
    md = ["# Grammatikecke", "", "Themen zum Nachschlagen. Bitte prüfen: Stimmen Regeln und Beispiele für Lateinamerika?", ""]
    for t in json.loads(gfile.read_text(encoding="utf-8")):
        md += [f"## {t['cover']} {t['title']} (ab Lektion {t['after']})", "", f"*{t['intro']}*", ""]
        for b in t["blocks"]:
            if b["type"] == "text":
                md += [b["de"], ""]
            elif b["type"] == "examples":
                md += [f"- **{e['es']}** – {e['de']}" for e in b["items"]] + [""]
            elif b["type"] == "table":
                md += ["| " + " | ".join(b["header"]) + " |", "|" + "---|" * len(b["header"])]
                md += ["| " + " | ".join(cell(c) for c in r) + " |" for r in b["rows"]] + [""]
        md += ["**Kurztest:**", ""] + [f"- {q['question']} → **{q['options'][q['answer']]}**" for q in t["quiz"]] + [""]
    (out / "grammatik.md").write_text("\n".join(md), encoding="utf-8")
    print("geschrieben:", out / "grammatik.md")

# Training
tfile = root / "app/src/main/assets/training/drills.json"
if tfile.exists():
    drills = json.loads(tfile.read_text(encoding="utf-8"))
    names = {"fragen": "Fragen stellen", "personen": "Andere Personen", "fehler": "Fehlerjagd"}
    md = ["# Training", "", "Zusatzaufgaben. Bitte prüfen: Stimmen Fragen, Formen und Korrekturen?", ""]
    for cat, title in names.items():
        md += [f"## {title}", ""]
        for d in [d for d in drills if d["category"] == cat]:
            st = d["step"]
            if st["type"] == "transform":
                alt = f" (auch: {' / '.join(st['alt'])})" if st.get("alt") else ""
                md += [f"- ab L{d['after']}: *{st['from']}* → {st['task']} → **{st['es']}**{alt} = {st.get('de','')}"]
            else:
                md += [f"- ab L{d['after']}: {st['question']} → **{st['options'][st['answer']]}** ({st.get('explanation','')})"]
        md += [""]
    (out / "training.md").write_text("\n".join(md), encoding="utf-8")
    print("geschrieben:", out / "training.md")
