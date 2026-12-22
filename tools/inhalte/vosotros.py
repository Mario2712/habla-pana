"""vosotros zum Verstehen: Notiz „🇪🇸 In Spanien“, zwei Höraufgaben mit Stimme aus Spanien und ein Umbau
von vosotros nach ustedes, in den Lektionen, die eine neue Verbform einführen.
Nie als Sprechaufgabe in vosotros. Lässt sich mehrfach ausführen (ersetzt die eigenen Blöcke).
Nach den Lektions-Generatoren (auch nach lessons10.py) ausführen."""
import json, pathlib

LESSONS = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/assets/lessons"
BADGE = "🇪🇸 In Spanien"
TASK = "So sagt man es in Spanien. Sag es auf lateinamerikanisch (ustedes)."

def note(*parts):
    """parts: ("de", text) | ("es", text) | ("esp", text) = spanisch mit Stimme aus Spanien"""
    segs = []
    for kind, t in parts:
        if kind == "de": segs.append({"de": t})
        elif kind == "es": segs.append({"es": t})
        else: segs.append({"es": t, "region": "ES"})
    return {"type": "explain", "segments": segs, "badge": BADGE}

def listen(es, options): return {"type": "listen", "es": es, "options": options, "answer": 0, "region": "ES"}
def umbau(frm, es, de, alt=()):
    d = {"type": "transform", "from": frm, "task": TASK, "es": es, "de": de}
    if alt: d["alt"] = list(alt)
    return d

BLOCKS = {
 16: [note(("de", "Valentinas Freund Pablo kommt aus Madrid. In Spanien gibt es für „ihr“ eine eigene Form:"), ("es", "vosotros."),
           ("de", "Du sagst weiter ustedes, aber Pablo würde dich und deine Frau so fragen:"), ("esp", "¿Cuántas noches os quedáis? ¿Tenéis la reserva?"),
           ("de", "Das Erkennungszeichen: Endungen auf -áis, -éis und -ís, und os statt se oder les. In Lateinamerika heißt das:"),
           ("es", "¿Cuántas noches se quedan? ¿Tienen la reserva?")),
      listen("¿Tenéis pasaporte?", ["Habt ihr einen Pass?", "Haben wir einen Pass?", "Hat er einen Pass?"]),
      listen("¿Vais a la playa mañana?", ["Fahrt ihr morgen an den Strand?", "Fahren wir morgen an den Strand?", "Fährt sie morgen an den Strand?"]),
      umbau("¿Tenéis la reserva?", "¿Tienen la reserva?", "Habt ihr die Reservierung?", ["¿Ustedes tienen la reserva?"])],
 24: [note(("de", "Befehle an mehrere Leute klingen in Spanien so:"), ("esp", "¡Venid a casa! ¡Mirad esto! ¡Llamadme mañana!"),
           ("de", "Ganz einfach: Aus dem r des Infinitivs wird ein d. In Lateinamerika nimmt man die Befehlsform mit ustedes:"),
           ("es", "¡Vengan a casa! ¡Miren esto! ¡Llámenme mañana!")),
      listen("¡Llamadme esta noche!", ["Ruft mich heute Abend an!", "Ruf mich heute Abend an!", "Wir rufen heute Abend an!"]),
      listen("¡Mirad, ahí está el autobús!", ["Schaut, da ist der Bus!", "Schau, da ist der Bus!", "Schauen wir, wo der Bus ist!"]),
      umbau("¡Llamadme mañana!", "¡Llámenme mañana!", "Ruft mich morgen an!")],
 25: [note(("de", "Wenn Pablo euch nach der Reise fragt, hörst du die Vergangenheit für „ihr“:"), ("esp", "¿Llegasteis bien? ¿Comisteis algo?"),
           ("de", "Die Endungen: -asteis und -isteis. In Lateinamerika:"), ("es", "¿Llegaron bien? ¿Comieron algo?")),
      listen("¿Visteis el partido ayer?", ["Habt ihr gestern das Spiel gesehen?", "Hast du gestern das Spiel gesehen?", "Haben wir gestern das Spiel gesehen?"]),
      listen("¿Dónde estuvisteis el fin de semana?", ["Wo wart ihr am Wochenende?", "Wo warst du am Wochenende?", "Wo waren wir am Wochenende?"]),
      umbau("¿Llegasteis bien?", "¿Llegaron bien?", "Seid ihr gut angekommen?", ["¿Ustedes llegaron bien?"])],
 26: [note(("de", "Das Imperfekt für „ihr“ endet in Spanien auf -abais und -íais:"), ("esp", "¿Dónde vivíais antes? ¿Jugabais en la calle?"),
           ("de", "In Lateinamerika:"), ("es", "¿Dónde vivían antes? ¿Jugaban en la calle?")),
      listen("De niños, ¿ibais a la playa?", ["Seid ihr als Kinder an den Strand gefahren?", "Bist du als Kind an den Strand gefahren?", "Sind wir als Kinder an den Strand gefahren?"]),
      listen("Erais muy buenos amigos, ¿no?", ["Ihr wart sehr gute Freunde, oder?", "Wir waren sehr gute Freunde, oder?", "Du warst ein sehr guter Freund, oder?"]),
      umbau("¿Dónde vivíais antes?", "¿Dónde vivían antes?", "Wo habt ihr früher gewohnt?", ["¿Dónde vivían ustedes antes?"])],
 32: [note(("de", "Wünsche an mehrere Leute klingen in Spanien so:"), ("esp", "¡Que tengáis buen viaje! ¡Ojalá os guste Madrid!"),
           ("de", "Wunschform für „ihr“: -éis und -áis, dazu os statt les. In Lateinamerika:"), ("es", "¡Que tengan buen viaje! ¡Ojalá les guste Madrid!")),
      listen("¡Que lo paséis muy bien!", ["Viel Spaß euch!", "Viel Spaß dir!", "Wir hatten viel Spaß!"]),
      listen("Espero que vengáis pronto.", ["Ich hoffe, ihr kommt bald.", "Ich hoffe, du kommst bald.", "Ich hoffe, sie kommt bald."]),
      umbau("¡Que tengáis buen viaje!", "¡Que tengan buen viaje!", "Gute Reise euch!")],
 34: [note(("de", "Das Futur für „ihr“ endet in Spanien auf -éis:"), ("esp", "¿Vendréis en verano? ¡Os encantará Madrid!"),
           ("de", "In Lateinamerika:"), ("es", "¿Vendrán en verano? ¡Les encantará Madrid!")),
      listen("El año que viene viajaréis a España.", ["Nächstes Jahr reist ihr nach Spanien.", "Nächstes Jahr reisen wir nach Spanien.", "Nächstes Jahr reist du nach Spanien."]),
      listen("¿Tendréis tiempo el sábado?", ["Werdet ihr am Samstag Zeit haben?", "Wirst du am Samstag Zeit haben?", "Werden wir am Samstag Zeit haben?"]),
      umbau("¿Vendréis en verano?", "¿Vendrán en verano?", "Werdet ihr im Sommer kommen?", ["¿Ustedes vendrán en verano?"])],
 44: [note(("de", "Die Möglichkeitsform für „ihr“ endet in Spanien auf -íais:"), ("esp", "¿Podríais ayudarme? ¿Os gustaría venir?"),
           ("de", "In Lateinamerika:"), ("es", "¿Podrían ayudarme? ¿Les gustaría venir?")),
      listen("¿Qué haríais vosotros?", ["Was würdet ihr machen?", "Was würdest du machen?", "Was würden wir machen?"]),
      listen("Deberíais probar el cocido.", ["Ihr solltet den Eintopf probieren.", "Du solltest den Eintopf probieren.", "Wir sollten den Eintopf probieren."]),
      umbau("¿Podríais ayudarme?", "¿Podrían ayudarme?", "Könntet ihr mir helfen?", ["¿Ustedes podrían ayudarme?"])],
}

def ours(s):
    return (s["type"] == "explain" and s.get("badge") == BADGE) or (s["type"] == "listen" and s.get("region") == "ES") \
        or (s["type"] == "transform" and s.get("task") == TASK)

if __name__ == "__main__":
    for n, block in BLOCKS.items():
        f = LESSONS / f"l{n:02d}.json"
        d = json.loads(f.read_text(encoding="utf-8"))
        SECTION = {"type": "section", "title": "🇪🇸 Spanier verstehen", "text": "Nur zum Verstehen: So klingt es in Spanien."}
        steps = [s for s in d["steps"] if not ours(s) and s != SECTION]
        at = next(i for i, s in enumerate(steps) if s["type"] == "section" and s["title"].startswith("🔁"))
        steps[at:at] = [SECTION] + block
        d["steps"] = steps
        if n == 16:
            for s in d["steps"]:
                if s.get("note") == "In Lateinamerika sagt man zu mehreren immer ustedes, auch zu Freunden. Vosotros brauchst du hier nicht.":
                    s["note"] = "In Lateinamerika sagt man zu mehreren immer ustedes, auch zu Freunden. Was Spanier stattdessen sagen (vosotros), lernst du weiter unten zu verstehen."
        f.write_text(json.dumps(d, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
        print("ergänzt:", f.name)
