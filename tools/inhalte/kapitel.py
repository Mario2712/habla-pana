"""Setzt Titelbild und Kapitel jeder Lektion (nach den anderen Skripten ausführen)."""
import json, sys, pathlib
d = pathlib.Path(sys.argv[1])
K1, K2, K3 = "Kapitel 1 · Ankommen", "Kapitel 2 · Alltag in Acarigua", "Kapitel 3 · Pläne und Geschichten"
INFO = {
    1: ("👋", K1), 2: ("🌎", K1), 3: ("☕", K1), 4: ("👨‍👩‍👧", K1),
    5: ("🛒", K2), 6: ("🗺️", K2), 7: ("🔧", K2), 8: ("💃", K2), 9: ("⏰", K2),
    10: ("🏖️", K3), 11: ("🌅", K3), 12: ("🎬", K3), 13: ("📖", K3),
}
for f in sorted(d.glob("l*.json")):
    L = json.loads(f.read_text(encoding="utf-8"))
    cover, chapter = INFO.get(L["number"], ("📘", ""))
    out = {}
    for k, v in L.items():
        out[k] = v
        if k == "minutes":
            out["cover"], out["chapter"] = cover, chapter
    f.write_text(json.dumps(out, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
    print(L["id"], cover, chapter)
