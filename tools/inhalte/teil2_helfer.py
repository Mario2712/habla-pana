"""Helfer für Teil 2 (von lessons5.py und lessons6.py genutzt)."""
def DI(examples, q, options, answer, expl=""):
    return {"type":"discover","examples":[{"es":a,"de":b} for a,b in examples],"question":q,"options":options,"answer":answer,"explanation":expl}
def PA(title, formula, es_, de, slots, count=5):
    return {"type":"pattern","title":title,"formula":formula,"es":es_,"de":de,
            "slots":{k:[{"es":a,"de":b} for a,b in v] for k,v in slots.items()},"count":count}
def SP(situation, checks, example):
    return {"type":"speak","situation":situation,"checks":[{"label":l,"keywords":k} for l,k in checks],"example":example}
def GR(title, header, rows, note="", speak=None):
    d={"type":"grammar","title":title,"header":header,"rows":[list(r) for r in rows]}
    if note: d["note"]=note
    if speak is not None: d["speak"]=speak
    return d
def GO(title, items): return {"type":"goals","title":title,"items":items}
def lesson(id_, number, title, subtitle, cover, goals, homework, travel, exercises, steps, minutes=20):
    return {"id":id_,"number":number,"title":title,"subtitle":subtitle,"minutes":minutes,"cover":cover,"chapter":K4,
            "goals":goals,"homework":homework,"travel":[{"es":a,"de":b} for a,b in travel],"exercises":exercises,"steps":steps}

def with_preview(L):
    st=L["steps"]; di=next(i for i,s in enumerate(st) if s["type"]=="dialog"); dialog=st[di]
    preview=copy.deepcopy(dialog); preview["title"]="Vorschau: "+dialog["title"]
    preview["intro"]="Hör erst mal nur zu. Was verstehst du schon? Achte auf Wörter, die du kennst. Keine Sorge: Am Ende der Lektion verstehst du alles!"
    dialog["intro"]="Jetzt nochmal, mit allem, was du gelernt hast. "+dialog["intro"]
    secs=[i for i,s in enumerate(st) if s["type"]=="section"]
    st.insert(secs[1], preview)
    st.insert(secs[1], {"type":"section","title":"Erst mal zuhören","text":"Worum geht's in dieser Lektion?"})
    return L

def earlier(number):
    return json.loads(pathlib.Path(out, f"l{number:02d}.json").read_text(encoding="utf-8"))
def pattern_from(number, title):
    return copy.deepcopy(next(s for s in earlier(number)["steps"] if s["type"]=="pattern" and s["title"]==title))

