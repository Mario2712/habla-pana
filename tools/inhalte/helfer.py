# Hilfsfunktionen
def S(title, text=""): return {"type":"section","title":title,**({"text":text} if text else {})}
def E(*parts):
    segs=[]
    for p in parts:
        if isinstance(p, tuple): segs.append({"es":p[0]})
        else: segs.append({"de":p})
    return {"type":"explain","segments":segs}
def P(de, es, alt=None, hint=None, note=None):
    d={"type":"practice","de":de,"es":es}
    if alt: d["alt"]=alt
    if hint: d["hint"]=hint
    if note: d["note"]=note
    return d
def V(*words):
    out=[]
    for w in words:
        d={"es":w[0],"de":w[1]}
        if len(w)>2: d["note"]=w[2]
        out.append(d)
    return {"type":"vocab","words":out}
def D(title, intro, voices, *lines):
    return {"type":"dialog","title":title,"intro":intro,"voices":voices,"lines":[{"speaker":a,"es":b,"de":c} for a,b,c in lines]}
def Q(q, opts, ans, expl=""): return {"type":"quiz","question":q,"options":opts,"answer":ans,"explanation":expl}
es=lambda t:(t,)
def B(de, es, extra=None):
    d={"type":"build","de":de,"es":es}
    if extra: d["extra"]=extra
    return d
def M(*pairs): return {"type":"match","pairs":[{"es":a,"de":b} for a,b in pairs]}
def LI(es, options, answer): return {"type":"listen","es":es,"options":options,"answer":answer}
def G(de, es, options, answer, expl=""):
    d={"type":"gap","de":de,"es":es,"options":options,"answer":answer}
    if expl: d["explanation"]=expl
    return d
def R(situation, speaker, prompt, accepted, female=False, tip=""):
    d={"type":"respond","situation":situation,"speaker":speaker,"prompt":prompt,"accepted":accepted}
    if female: d["female"]=True
    if tip: d["tip"]=tip
    return d
VE_BADGE="🇻🇪 Typisch Venezuela"
def VE(*parts):
    d=E(*parts); d["badge"]=VE_BADGE; return d
CU_BADGE="🌎 Gut zu wissen"
def CU(*parts):
    d=E(*parts); d["badge"]=CU_BADGE; return d
