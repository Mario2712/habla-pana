"""Kurze Wiederholung abwandeln: Von den Sätzen am Lektionsanfang wird der zweite ein Diktat
(hören und zusammensetzen) und der vierte eine Höraufgabe. Gleicher Inhalt, andere Übungsart.
Läuft nur einmal je Lektion (erkennt schon abgewandelte Blöcke)."""
import json, pathlib, random, re

ROOT = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/assets/lessons"
random.seed(3)

def tiles(es):
    words = [re.sub(r"^[¡¿\"“„(]+|[.,;:!?\"“”)]+$", "", w) for w in es.split()]
    return [w for w in words if w]

changed = 0
for f in sorted(ROOT.glob("l*.json")):
    d = json.loads(f.read_text(encoding="utf-8"))
    st = d["steps"]
    if not st or st[0]["type"] != "section" or st[0]["title"] != "Kurze Wiederholung":
        continue
    block = []
    i = 1
    while i < len(st) and st[i]["type"] != "section":
        block.append(i); i += 1
    if any(st[j]["type"] != "practice" for j in block) or len(block) < 4:
        continue
    pool_de = [s["de"] for s in st if s["type"] == "practice"]
    pool_words = sorted({w.lower() for s in st if s["type"] == "practice" for w in tiles(s["es"])})
    # 2. Satz → Diktat
    p2 = st[block[1]]
    t = tiles(p2["es"])
    if 3 <= len(t) <= 9:
        own = {w.lower() for w in t}
        extra = random.sample([w for w in pool_words if w not in own], 2)
        st[block[1]] = {"type": "build", "de": p2["de"], "es": p2["es"], "extra": extra, "listen": True}
    # 4. Satz → Hören und verstehen
    p4 = st[block[3]]
    wrong = random.sample([de for de in pool_de if de != p4["de"]], 2)
    options = [p4["de"]] + wrong
    random.shuffle(options)
    st[block[3]] = {"type": "listen", "es": p4["es"], "options": options, "answer": options.index(p4["de"])}
    st[0]["text"] = "Aus der letzten Lektion: sprechen, hören, zusammensetzen."
    f.write_text(json.dumps(d, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
    changed += 1
print("abgewandelt:", changed, "Lektionen")
