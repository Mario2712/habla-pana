"""Werkzeugkasten: fünf Zusatzlektionen (Monate und Datum, große Zahlen, lo/la/le, por/para, Wohnen).
Schreibt app/src/main/assets/toolbox/wNN.json. Nummern 101–105, freigeschaltet nach Lektion `after`."""
import json, pathlib

OUT = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/assets/toolbox"
VE, INFO = "🇻🇪 Typisch Venezuela", "🌎 Gut zu wissen"
CHAPTER = "🧰 Werkzeugkasten"
MONTHS = ["enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"]

def S(title, text=""): return {"type": "section", "title": title, "text": text}
import re as _re
_SP = _re.compile(r"([¡¿][^!?]*[!?])")

def _split_de(t):
    """Spanische Ausrufe und Fragen (¡…! ¿…?) aus deutschem Text lösen, damit sie die spanische Stimme spricht."""
    out = []
    for part in [p.strip() for p in _SP.split(t) if p.strip()]:
        if _SP.fullmatch(part):
            out.append({"es": part})
        else:
            part = part.strip(" :,")
            if part: out.append({"de": part})
    return out

def E(*segs, badge=None):
    segments = []
    for t in segs:
        segments += [{"es": t[3:]}] if t.startswith("es:") else _split_de(t)
    d = {"type": "explain", "segments": segments}
    if badge: d["badge"] = badge
    return d
def P(de, es, alt=(), hint=None, note=None):
    d = {"type": "practice", "de": de, "es": es}
    if alt: d["alt"] = list(alt)
    if hint: d["hint"] = hint
    if note: d["note"] = note
    return d
def T(frm, task, es, de="", alt=(), hint=None):
    d = {"type": "transform", "from": frm, "task": task, "es": es}
    if de: d["de"] = de
    if alt: d["alt"] = list(alt)
    if hint: d["hint"] = hint
    return d
def L(es, options, answer=0): return {"type": "listen", "es": es, "options": options, "answer": answer}
def G(de, es, options, answer=0, expl=""): return {"type": "gap", "de": de, "es": es, "options": options, "answer": answer, "explanation": expl}
def B(de, es, extra=()): return {"type": "build", "de": de, "es": es, "extra": list(extra)}
def M(*pairs): return {"type": "match", "pairs": [{"es": a, "de": b} for a, b in pairs]}
def R(situation, speaker, prompt, accepted, female=False, tip=""):
    d = {"type": "respond", "situation": situation, "speaker": speaker, "prompt": prompt, "accepted": accepted, "tip": tip}
    if female: d["female"] = True
    return d
def DI(examples, q, options, answer=0, expl=""):
    return {"type": "discover", "examples": [{"es": a, "de": b} for a, b in examples], "question": q, "options": options, "answer": answer, "explanation": expl}
def GR(title, header, rows, note="", speak=None):
    d = {"type": "grammar", "title": title, "header": header, "rows": [list(r) for r in rows]}
    if note: d["note"] = note
    if speak is not None: d["speak"] = speak
    return d
def PA(title, formula, es, de, slots, count=5):
    return {"type": "pattern", "title": title, "formula": formula, "es": es, "de": de,
            "slots": {k: [{"es": a, "de": b} for a, b in v] for k, v in slots.items()}, "count": count}
def SP(situation, checks, example): return {"type": "speak", "situation": situation, "checks": [{"label": l, "keywords": k} for l, k in checks], "example": example}
def V(*words): return {"type": "vocab", "words": [dict(zip(("es", "de", "note"), w)) if len(w) == 3 else {"es": w[0], "de": w[1]} for w in words]}
def Q(question, options, answer=0, expl=""): return {"type": "quiz", "question": question, "options": options, "answer": answer, "explanation": expl}
def D(title, intro, voices, lines): return {"type": "dialog", "title": title, "intro": intro, "voices": voices, "lines": [{"speaker": s, "es": e, "de": d} for s, e, d in lines]}

def lesson(n, after, title, subtitle, cover, goals, homework, travel, steps, exercises=()):
    return {"id": f"w{n:02d}", "number": 100 + n, "after": after, "title": title, "subtitle": subtitle, "minutes": 20,
            "cover": cover, "chapter": CHAPTER, "goals": goals, "homework": homework,
            "travel": [{"es": a, "de": b} for a, b in travel], "steps": steps, "exercises": list(exercises)}

AL = {"Andrés": "m", "Lukas": "m"}
LESSONS = []

# ------------------------------------------------------------------ W1 Monate und Datum (nach Lektion 9)
LESSONS.append(lesson(1, 9, "Los meses", "Monate, Datum, Geburtstag", "📅",
    ["Ich kann die zwölf Monate sagen.", "Ich kann ein Datum sagen und danach fragen.", "Ich kann sagen, wann ich Geburtstag habe."],
    "Frag deine Frau auf Spanisch, wann ihre Eltern Geburtstag haben, und sag ihr deinen: Mi cumpleaños es el …",
    [("¿Qué fecha es hoy?", "Welches Datum ist heute?"), ("Llego el cinco de julio.", "Ich komme am 5. Juli an."), ("Me voy el veinte de julio.", "Ich reise am 20. Juli ab.")],
    [
    S("Kurze Wiederholung", "Uhrzeit und Wochentage aus Lektion 9."),
    P("Wie spät ist es?", "¿Qué hora es?"), P("Heute ist Montag.", "Hoy es lunes."),
    P("Um acht Uhr früh.", "A las ocho de la mañana."), P("Am Sonntag tanze ich gern.", "El domingo me gusta bailar."),
    S("Erst mal zuhören", "Worum geht's?"),
    D("¿Cuándo es tu cumpleaños?", "Andrés und Lukas reden über Geburtstage. Hör erst mal nur zu.", AL, [
        ("Andrés", "Oye, Lukas, ¿cuándo es tu cumpleaños?", "Sag mal, Lukas, wann hast du Geburtstag?"),
        ("Lukas", "Es el doce de marzo. ¿Y el tuyo?", "Am zwölften März. Und deiner?"),
        ("Andrés", "El mío es el treinta de diciembre.", "Meiner ist am dreißigsten Dezember."),
        ("Lukas", "¡En diciembre, con la Navidad!", "Im Dezember, mitten in der Weihnachtszeit!"),
        ("Andrés", "Sí, ¡doble fiesta! ¿Qué fecha es hoy?", "Ja, doppelt feiern! Welches Datum ist heute?"),
        ("Lukas", "Hoy es el quince de julio.", "Heute ist der fünfzehnte Juli."),
    ]),
    S("Die zwölf Monate", "Gute Nachricht: Sie klingen fast wie auf Deutsch."),
    E("Die ersten drei:", "es:enero, febrero, marzo.", "Jänner, Februar, März. Und: Man schreibt sie klein!"),
    P("Jänner, Februar, März", "enero, febrero, marzo"),
    E("Weiter geht's:", "es:abril, mayo, junio.", "Mayo ist der Mai, junio der Juni."),
    P("April, Mai, Juni", "abril, mayo, junio"),
    P("Juli, August", "julio, agosto"),
    E("Der Herbst:", "es:septiembre, octubre, noviembre, diciembre.", "Septiembre schreibt man in Lateinamerika fast immer mit p."),
    P("September, Oktober", "septiembre, octubre"),
    P("November, Dezember", "noviembre, diciembre"),
    E("Im Mai heißt einfach:", "es:en mayo.", "Ohne Artikel."),
    P("im Mai", "en mayo"), P("im Dezember", "en diciembre"), P("Im Juli sind Ferien.", "En julio hay vacaciones.", hint="hay = es gibt"),
    M(("enero", "Jänner"), ("mayo", "Mai"), ("junio", "Juni"), ("agosto", "August"), ("diciembre", "Dezember")),
    S("Das Datum", "Welcher Tag ist heute?"),
    DI([("el cinco de mayo", "der 5. Mai"), ("el doce de marzo", "der 12. März"), ("el veinte de julio", "der 20. Juli")],
       "Wie baut man ein Datum?", ["el + normale Zahl + de + Monat", "Ordnungszahl wie im Deutschen", "Zahl + Monat, ohne de"], 0,
       "Ganz einfach: el + Zahl + de + Monat. Keine Ordnungszahlen wie „fünfter“!"),
    E("Nach dem Datum fragt man:", "es:¿Qué fecha es hoy?", "Antwort:", "es:Hoy es el cinco de mayo."),
    P("Welches Datum ist heute?", "¿Qué fecha es hoy?"),
    P("Heute ist der 5. Mai.", "Hoy es el cinco de mayo."),
    P("Heute ist der 12. März.", "Hoy es el doce de marzo."),
    P("Heute ist der 20. Juli.", "Hoy es el veinte de julio."),
    P("Am 3. Juni.", "El tres de junio.", hint="„am“ = el, ohne extra Wort"),
    E("Nur beim Ersten sagt man in Lateinamerika meistens:", "es:el primero de enero.", "Also „der Erste“. El uno de enero versteht man aber auch."),
    P("Der 1. Jänner.", "El primero de enero.", alt=["El uno de enero."]),
    P("Am 1. Mai arbeite ich nicht.", "El primero de mayo no trabajo.", alt=["El uno de mayo no trabajo."]),
    GR("Das Datum", ["Spanisch", "Deutsch"], [("el primero de enero", "1. Jänner"), ("el dos de febrero", "2. Februar"),
        ("el quince de julio", "15. Juli"), ("el veinticuatro de diciembre", "24. Dezember")],
       "el + Zahl + de + Monat. Nur der Erste: el primero."),
    G("Heute ist der 12. März.", "Hoy es ___ doce de marzo.", ["el", "en", "de"], 0, "Vor dem Datum steht el."),
    G("Im Dezember ist Weihnachten.", "La Navidad es ___ diciembre.", ["en", "el", "de"], 0, "Im Monat: en."),
    S("Geburtstag", "¿Cuándo es tu cumpleaños?"),
    E("Wann hast du Geburtstag?", "es:¿Cuándo es tu cumpleaños?", "Antwort:", "es:Mi cumpleaños es el doce de marzo."),
    P("Wann hast du Geburtstag?", "¿Cuándo es tu cumpleaños?"),
    P("Mein Geburtstag ist am 12. März.", "Mi cumpleaños es el doce de marzo."),
    P("Mein Geburtstag ist im Mai.", "Mi cumpleaños es en mayo."),
    P("Der Geburtstag meiner Frau ist am 5. August.", "El cumpleaños de mi esposa es el cinco de agosto."),
    P("Wann hat deine Mama Geburtstag?", "¿Cuándo es el cumpleaños de tu mamá?"),
    PA("Mein Geburtstag", "Mi cumpleaños es el … de …", "Mi cumpleaños es el {dia} de {mes}.", "Mein Geburtstag ist am {dia} {mes}.",
       {"dia": [("tres", "dritten"), ("doce", "zwölften"), ("quince", "fünfzehnten"), ("veinte", "zwanzigsten"), ("treinta", "dreißigsten")],
        "mes": [(m, d) for m, d in zip(MONTHS, ["Jänner", "Februar", "März", "April", "Mai", "Juni", "Juli", "August", "September", "Oktober", "November", "Dezember"])]}),
    L("Mi cumpleaños es el veinte de octubre.", ["Mein Geburtstag ist am 20. Oktober.", "Mein Geburtstag ist am 12. August.", "Heute ist der 20. Oktober."]),
    L("Hoy es lunes, primero de junio.", ["Heute ist Montag, der 1. Juni.", "Heute ist Sonntag, der 1. Juli.", "Am Montag ist der 1. Jänner."]),
    B("Heute ist der 5. Mai.", "Hoy es el cinco de mayo", ["en", "junio"]),
    E("In Venezuela gibt es keine vier Jahreszeiten. Es ist das ganze Jahr warm.", "Man sagt aber trotzdem", "es:invierno", "für die Regenzeit, etwa Mai bis November, und",
      "es:verano", "für die Trockenzeit. Wer im Juli sagt „estamos en invierno“, meint also: Es regnet viel.", badge=VE),
    S("🔁 Von früher", "Altes und Neues in einem Satz: So bleibt beides hängen."),
    P("Am Montag, dem 3. Juni, arbeite ich um acht.", "El lunes tres de junio trabajo a las ocho.", note="🔁 Lektion 7 + 9"),
    P("Mein Bruder hat im August Geburtstag und wohnt in Wien.", "El cumpleaños de mi hermano es en agosto. Vive en Viena.", note="🔁 Lektion 4 + 7"),
    P("Meine Mama ist sechzig, ihr Geburtstag ist am 2. April.", "Mi mamá tiene sesenta años, su cumpleaños es el dos de abril.", note="🔁 Lektion 5"),
    P("Im Dezember tanzen wir viel.", "En diciembre bailamos mucho.", note="🔁 Lektion 8"),
    S("🔄 Umbauen", "Ein Satz, eine kleine Änderung."),
    T("Hoy es el cinco de mayo.", "Sag es für morgen, den sechsten", "Mañana es el seis de mayo.", "Morgen ist der 6. Mai."),
    T("Mi cumpleaños es en marzo.", "Sag das genaue Datum: am zwölften", "Mi cumpleaños es el doce de marzo.", "Mein Geburtstag ist am 12. März."),
    T("¿Qué hora es?", "Frag nach dem Datum", "¿Qué fecha es hoy?", "Welches Datum ist heute?"),
    T("Mi cumpleaños es el dos de abril.", "Sag es über deine Frau", "El cumpleaños de mi esposa es el dos de abril.", "Der Geburtstag meiner Frau ist am 2. April."),
    T("Es el uno de enero.", "Sag es, wie man es in Lateinamerika meist sagt", "Es el primero de enero.", "Es ist der 1. Jänner."),
    S("💬 Jetzt du", "Jetzt sprichst du frei."),
    R("Andrés fragt dich.", "Andrés", "¿Cuándo es tu cumpleaños?", MONTHS + ["mi cumpleanos"], tip="Zum Beispiel: Mi cumpleaños es el doce de marzo."),
    SP("Erzähl: Wann haben du und deine Familie Geburtstag?",
       [("Dein Geburtstag", ["mi cumpleanos"]), ("Ein Datum", MONTHS), ("Jemand aus der Familie", ["mi esposa", "mi mama", "mi papa", "mi hermano", "mi hermana", "mi hijo", "mi hija"])],
       "Mi cumpleaños es el doce de marzo. El cumpleaños de mi esposa es el cinco de agosto."),
    V(("enero, febrero, marzo", "Jänner, Februar, März"), ("abril, mayo, junio", "April, Mai, Juni"), ("julio, agosto", "Juli, August"),
      ("septiembre, octubre", "September, Oktober"), ("noviembre, diciembre", "November, Dezember"), ("el mes", "der Monat"),
      ("en mayo", "im Mai"), ("la fecha", "das Datum"), ("¿qué fecha es hoy?", "welches Datum ist heute?"),
      ("el cinco de mayo", "der / am 5. Mai"), ("el primero de enero", "der 1. Jänner"), ("el cumpleaños", "der Geburtstag"),
      ("¿cuándo es tu cumpleaños?", "wann hast du Geburtstag?"), ("el invierno", "der Winter; in Venezuela: die Regenzeit", "Venezuela"),
      ("el verano", "der Sommer; in Venezuela: die Trockenzeit", "Venezuela")),
    Q("Wie sagt man „am 5. Mai“?", ["el cinco de mayo", "en cinco mayo", "el quinto de mayo"], 0, "el + Zahl + de + Monat."),
    Q("Was meint ein Venezolaner im Juli mit „invierno“?", ["Die Regenzeit", "Den kalten Winter", "Den Herbst"], 0, "Kalt wird es in Venezuela nur in den Bergen."),
    ], [G("Am 1. Jänner.", "El ___ de enero.", ["primero", "primer", "uno primero"], 0), G("Im August.", "___ agosto.", ["En", "El", "De"], 0),
        R("Valentina plant eine Feier.", "Valentina", "¿Qué fecha es hoy?", ["hoy es", "es el"] + MONTHS, female=True, tip="Zum Beispiel: Hoy es el quince de julio.")]))

# ------------------------------------------------------------------ W2 Große Zahlen (nach Lektion 13)
LESSONS.append(lesson(2, 13, "Números grandes", "Hunderter, Tausender, Preise, Jahreszahlen", "💰",
    ["Ich kann Zahlen bis eine Million sagen.", "Ich kann Preise verstehen und nennen.", "Ich kann Jahreszahlen sagen."],
    "Sag deiner Frau beim Einkaufen die Preise auf Spanisch, z. B.: Cuesta ciento veinte euros.",
    [("¿Cuánto cuesta?", "Was kostet das?"), ("Son trescientos bolívares.", "Das macht 300 Bolívares."), ("¿En dólares o en bolívares?", "In Dollar oder Bolívares?")],
    [
    S("Kurze Wiederholung", "Zahlen und Preise aus Lektion 5."),
    P("Was kostet der Kaffee?", "¿Cuánto cuesta el café?"), P("Das kostet zwanzig Pesos.", "Cuesta veinte pesos."),
    P("Meine Mama ist fünfzig.", "Mi mamá tiene cincuenta años."), P("Wie teuer!", "¡Qué caro!"),
    S("Erst mal zuhören", "Worum geht's?"),
    D("En el mercado", "Lukas kauft auf dem Markt ein. Hör erst mal nur zu.", {"Lukas": "m", "Vendedora": "f"}, [
        ("Lukas", "¿Cuánto cuesta el queso?", "Was kostet der Käse?"),
        ("Vendedora", "El kilo, ciento cincuenta bolívares.", "Das Kilo hundertfünfzig Bolívares."),
        ("Lukas", "¿Y en dólares?", "Und in Dollar?"),
        ("Vendedora", "Cuatro dólares, mi amor.", "Vier Dollar, Schatz."),
        ("Lukas", "Dos kilos, por favor. Aquí tiene trescientos.", "Zwei Kilo, bitte. Hier sind dreihundert."),
        ("Vendedora", "¡Perfecto! ¡A la orden!", "Perfekt! Gern geschehen!"),
    ]),
    S("Sechzig bis hundert", "Die fehlenden Zehner."),
    E("Sechzig kennst du schon:", "es:sesenta.", "Dann:", "es:setenta, ochenta, noventa.", "Und hundert:", "es:cien."),
    P("sechzig, siebzig", "sesenta, setenta"), P("achtzig, neunzig, hundert", "ochenta, noventa, cien"),
    P("Mein Papa ist siebzig.", "Mi papá tiene setenta años."), P("Fünfundachtzig", "ochenta y cinco"),
    S("Die Hunderter", "Ab hundert wird es spannend."),
    E("Genau hundert ist", "es:cien.", "Sobald etwas dazukommt, wird es", "es:ciento:", "es:ciento veinte", "ist hundertzwanzig."),
    P("hundert", "cien"), P("hundertzwanzig", "ciento veinte"), P("hundertfünfzig", "ciento cincuenta"),
    DI([("doscientos", "200"), ("trescientos", "300"), ("quinientos", "500"), ("setecientos", "700"), ("novecientos", "900")],
       "Welche Hunderter tanzen aus der Reihe?", ["500, 700 und 900", "200 und 300", "Alle sind regelmäßig"], 0,
       "Regelmäßig ist Zahl + cientos. Aber 500 = quinientos, 700 = setecientos, 900 = novecientos."),
    P("zweihundert", "doscientos"), P("dreihundert", "trescientos"), P("vierhundert", "cuatrocientos"),
    P("fünfhundert", "quinientos", hint="nicht cincocientos!"), P("sechshundert", "seiscientos"),
    P("siebenhundert", "setecientos"), P("achthundert", "ochocientos"), P("neunhundert", "novecientos"),
    S("Tausend und mehr", "Mil, ohne „un“."),
    E("Tausend heißt einfach", "es:mil.", "Nicht un mil! Zweitausend:", "es:dos mil.", "Eine Million:", "es:un millón."),
    P("tausend", "mil"), P("zweitausend", "dos mil"), P("zehntausend", "diez mil"), P("eine Million", "un millón"),
    GR("Große Zahlen", ["Zahl", "Spanisch"], [("100", "cien"), ("120", "ciento veinte"), ("200", "doscientos"), ("500", "quinientos"),
        ("700", "setecientos"), ("900", "novecientos"), ("1000", "mil"), ("2000", "dos mil"), ("1 000 000", "un millón")],
       "Genau 100 = cien, darüber ciento. Tausend ohne un: mil.", speak=[1]),
    S("Preise", "Auf dem Markt und im Laden."),
    P("Das kostet hundertfünfzig Bolívares.", "Cuesta ciento cincuenta bolívares."),
    P("Das macht dreihundert Dollar.", "Son trescientos dólares."),
    P("Was kosten zwei Kilo?", "¿Cuánto cuestan dos kilos?"),
    P("In Dollar oder in Bolívares?", "¿En dólares o en bolívares?"),
    PA("Preise", "Cuesta … dólares / bolívares", "Cuesta {num} {moneda}.", "Das kostet {num} {moneda}.",
       {"num": [("ciento veinte", "120"), ("doscientos", "200"), ("quinientos", "500"), ("mil", "1000"), ("dos mil", "2000")],
        "moneda": [("dólares", "Dollar"), ("bolívares", "Bolívares"), ("pesos", "Pesos"), ("euros", "Euro")]}),
    E("In Venezuela zahlt man mit Dollar und mit Bolívares, oft nebeneinander. Preise stehen manchmal in beiden.",
      "Umgangssprachlich heißen tausend Bolívares", "es:una luca,", "und Dollar nennt man auch", "es:verdes.", badge=VE),
    S("Jahreszahlen", "Wie im Englischen: alles ausgesprochen."),
    E("Das Jahr 2020 sagt man", "es:dos mil veinte.", "1990:", "es:mil novecientos noventa.", "Und: „Ich bin 1990 geboren“ heißt", "es:Nací en mil novecientos noventa."),
    P("zweitausendzwanzig", "dos mil veinte"), P("neunzehnhundertneunzig", "mil novecientos noventa"),
    P("Ich bin 1985 geboren.", "Nací en mil novecientos ochenta y cinco."),
    P("2020 war ich in Caracas.", "En dos mil veinte fui a Caracas."),
    PA("Wann war das?", "En … fui a …", "En {ano} fui a {lugar}.", "{ano} war ich in {lugar}.",
       {"ano": [("dos mil veinte", "2020"), ("dos mil quince", "2015"), ("mil novecientos noventa", "1990"), ("dos mil", "2000")],
        "lugar": [("Caracas", "Caracas"), ("México", "Mexiko"), ("Mérida", "Mérida"), ("Lima", "Lima")]}),
    L("El queso cuesta ciento cincuenta bolívares el kilo.", ["Der Käse kostet 150 Bolívares das Kilo.", "Der Käse kostet 115 Bolívares.", "Der Käse kostet 500 Bolívares."]),
    L("Nací en mil novecientos noventa y dos.", ["Ich bin 1992 geboren.", "Ich bin 1982 geboren.", "Ich bin 92 Jahre alt."]),
    G("Das kostet 500 Dollar.", "Cuesta ___ dólares.", ["quinientos", "cincocientos", "cinco cien"], 0, "500 ist unregelmäßig: quinientos."),
    G("Genau hundert Pesos.", "___ pesos.", ["Cien", "Ciento", "Un cien"], 0, "Genau 100: cien."),
    G("Tausend Bolívares.", "___ bolívares.", ["Mil", "Un mil", "Miles"], 0, "Ohne un: mil."),
    B("Das macht dreihundert Dollar.", "Son trescientos dólares", ["cuesta", "mil"]),
    M(("cien", "100"), ("quinientos", "500"), ("setecientos", "700"), ("mil", "1000"), ("un millón", "1 000 000")),
    S("🔁 Von früher", "Altes und Neues in einem Satz."),
    P("Ich habe zwei Brüder, und mein Papa ist siebzig.", "Tengo dos hermanos y mi papá tiene setenta años.", note="🔁 Lektion 4 + 5"),
    P("Gestern habe ich dreihundert Dollar bezahlt.", "Ayer pagué trescientos dólares.", note="🔁 Lektion 13: pagar → pagué, mit u"),
    P("Wie viel kosten die Empanadas? Zweihundert Bolívares.", "¿Cuánto cuestan las empanadas? Doscientos bolívares.", note="🔁 Lektion 3 + 5"),
    P("2015 war ich in Wien.", "En dos mil quince fui a Viena.", note="🔁 Lektion 13"),
    S("🔄 Umbauen", "Ein Satz, eine kleine Änderung."),
    T("Cuesta cien dólares.", "Sag es für 150", "Cuesta ciento cincuenta dólares.", "Das kostet 150 Dollar."),
    T("Son quinientos.", "Sag es für 700", "Son setecientos.", "Das macht 700."),
    T("Cuesta mil bolívares.", "Sag es für 2000", "Cuesta dos mil bolívares.", "Das kostet 2000 Bolívares."),
    T("Fui a Caracas.", "Sag dazu: im Jahr 2020", "En dos mil veinte fui a Caracas.", "2020 war ich in Caracas."),
    T("Cuesta veinte dólares.", "Frag nach dem Preis", "¿Cuánto cuesta?", "Was kostet das?"),
    S("💬 Jetzt du", "Jetzt sprichst du frei."),
    R("Der Taxifahrer nennt den Preis.", "Taxista", "Son doscientos bolívares.", ["caro", "ciento", "cien", "menos", "esta bien", "dale"], tip="Zum Beispiel: ¡Qué caro! ¿Ciento cincuenta?"),
    SP("Erzähl: Wann bist du geboren, und was kostet ein Kaffee in Wien?",
       [("Ein Jahr", ["mil", "dos mil"]), ("Ein Preis", ["cuesta", "cuestan", "euros", "dolares"])],
       "Nací en mil novecientos noventa. En Viena un café cuesta cuatro euros."),
    V(("sesenta, setenta", "sechzig, siebzig"), ("ochenta, noventa", "achtzig, neunzig"), ("cien", "hundert (genau)"),
      ("ciento veinte", "hundertzwanzig"), ("doscientos, trescientos", "zweihundert, dreihundert"), ("quinientos", "fünfhundert"),
      ("setecientos", "siebenhundert"), ("novecientos", "neunhundert"), ("mil", "tausend"), ("dos mil", "zweitausend"),
      ("un millón", "eine Million"), ("el kilo", "das Kilo"), ("el bolívar", "der Bolívar (Währung)"), ("el euro", "der Euro"),
      ("nací en …", "ich bin … geboren"), ("una luca", "tausend (Bolívares)", "Venezuela"), ("los verdes", "die Dollar (Scheine)", "Venezuela")),
    Q("Was ist richtig für 500?", ["quinientos", "cincocientos", "cinco cientos"], 0),
    Q("Wie sagt man 2020?", ["dos mil veinte", "veinte veinte", "dos mil y veinte"], 0, "Ohne y zwischen Tausendern und Zehnern."),
    ], [G("Hundertzwanzig.", "___ veinte.", ["Ciento", "Cien", "Cientos"], 0), L("Son setecientos dólares.", ["Das macht 700 Dollar.", "Das macht 70 Dollar.", "Das macht 600 Dollar."])]))

# ------------------------------------------------------------------ W3 lo, la, le (nach Lektion 19)
LESSONS.append(lesson(3, 19, "Lo, la, le", "Kurze Wörter für Dinge und Personen", "🧩",
    ["Ich kann sagen „ich habe es / ich nehme sie“: lo tengo, la compro.", "Ich kann „ihm / ihr“ sagen: le escribo.", "Ich verstehe me lo llevo und se lo doy."],
    "Frag deine Frau nach Dingen und antworte mit lo / la: ¿Tienes la llave? – Sí, la tengo.",
    [("¿Me lo puedo probar?", "Kann ich es anprobieren?"), ("Me lo llevo.", "Ich nehme es."), ("No lo encuentro.", "Ich finde es nicht.")],
    [
    S("Kurze Wiederholung", "Einkaufen aus Lektion 19."),
    P("Ich suche ein Hemd.", "Busco una camisa."), P("Es passt mir gut.", "Me queda bien."),
    P("Kann ich es anprobieren?", "¿Me lo puedo probar?"), P("Ich nehme es.", "Me lo llevo."),
    S("Erst mal zuhören", "Worum geht's?"),
    D("¿Dónde está?", "Lukas und Andrés packen für einen Ausflug. Hör erst mal nur zu.", AL, [
        ("Andrés", "¿Tienes el pasaporte?", "Hast du den Pass?"),
        ("Lukas", "Sí, lo tengo aquí.", "Ja, ich habe ihn hier."),
        ("Andrés", "¿Y la llave de la posada?", "Und den Schlüssel der Posada?"),
        ("Lukas", "Mmm… no la encuentro.", "Hmm … ich finde ihn nicht."),
        ("Andrés", "¡Ja! La tengo yo. ¿Le escribo a Valentina?", "Ha! Ich hab ihn. Soll ich Valentina schreiben?"),
        ("Lukas", "Sí, escríbele que vamos a las diez.", "Ja, schreib ihr, dass wir um zehn kommen."),
    ]),
    S("Ich habe ihn: lo, la", "Statt das Ding nochmal zu sagen."),
    DI([("¿El pasaporte? Lo tengo.", "Der Pass? Ich habe ihn."), ("¿La camisa? La compro.", "Das Hemd? Ich kaufe es."),
        ("¿Los boletos? Los tengo.", "Die Tickets? Ich habe sie."), ("¿Las fotos? Las tengo.", "Die Fotos? Ich habe sie.")],
       "Wann sagt man lo, la, los, las?", ["Wie der Artikel: el → lo, la → la, los → los, las → las", "Immer lo", "Je nach Person"], 0,
       "lo, la, los, las ersetzen das Ding und richten sich nach seinem Artikel."),
    E("Und das Wörtchen steht vor dem Verb:", "es:Lo tengo.", "Verneint:", "es:No lo tengo."),
    P("Der Pass? Ich habe ihn.", "¿El pasaporte? Lo tengo."), P("Ich habe ihn nicht.", "No lo tengo."),
    P("Die Rechnung? Ich zahle sie.", "¿La cuenta? La pago."), P("Den Schlüssel finde ich nicht.", "No encuentro la llave.", hint="encontrar → encuentro"),
    P("Ich finde ihn nicht.", "No la encuentro.", hint="la llave → la"),
    P("Die Schuhe? Ich nehme sie.", "¿Los zapatos? Me los llevo."), P("Die Fotos? Ich habe sie hier.", "¿Las fotos? Las tengo aquí."),
    GR("lo, la, los, las", ["Ding", "ersetzt durch", "Beispiel"], [("el pasaporte", "lo", "Lo tengo."), ("la llave", "la", "La tengo."),
        ("los boletos", "los", "Los tengo."), ("las fotos", "las", "Las tengo.")], "Vor dem Verb. Mit Infinitiv auch hinten dran: quiero comprarla.", speak=[2]),
    S("Me lo llevo", "Das kennst du schon!"),
    E("In", "es:Me lo llevo", "steckt lo: Ich nehme es mir mit. Bei einem Hemd, la camisa:", "es:Me la llevo."),
    P("Das Hemd? Ich nehme es.", "¿La camisa? Me la llevo."), P("Kann ich sie anprobieren? (die Hose)", "¿Me lo puedo probar?", hint="el pantalón → lo"),
    E("Mit Infinitiv darf das Wörtchen auch hinten dran:", "es:Quiero comprarla.", "Beides ist richtig:", "es:La quiero comprar."),
    P("Ich will es kaufen. (das Hemd)", "Quiero comprarla.", alt=["La quiero comprar."]), P("Ich kann es nicht bezahlen. (das Hemd)", "No la puedo pagar.", alt=["No puedo pagarla."]),
    PA("Hast du es?", "¿Tienes …? Sí, lo / la tengo.", "¿Tienes {cosa}?", "Hast du {cosa}?",
       {"cosa": [("el pasaporte", "den Pass"), ("la llave", "den Schlüssel"), ("los boletos", "die Tickets"), ("las fotos", "die Fotos"), ("la tarjeta", "die Karte")]}, count=4),
    S("Ihm, ihr: le", "Für Personen."),
    DI([("Le escribo a Andrés.", "Ich schreibe Andrés."), ("Le escribo a Valentina.", "Ich schreibe Valentina."), ("Les escribo a mis padres.", "Ich schreibe meinen Eltern.")],
       "Was fällt dir an le auf?", ["le gilt für ihm und ihr gleich, les für mehrere", "le nur für Männer", "le nur für Dinge"], 0,
       "le = ihm oder ihr, les = ihnen. Die Person sagt man oft zusätzlich: a Andrés."),
    P("Ich schreibe Andrés.", "Le escribo a Andrés."), P("Ich schreibe meiner Mama.", "Le escribo a mi mamá."),
    P("Ich gebe ihm das Geld.", "Le doy el dinero.", hint="dar → doy"), P("Was ist mit ihr los?", "¿Qué le pasa?"),
    P("Ich schreibe meinen Eltern.", "Les escribo a mis padres."),
    E("Treffen le und lo aufeinander, wird aus le ein se:", "es:Se lo doy.", "Ich gebe es ihm. Das musst du nicht selbst bauen, nur verstehen."),
    PA("Wem schreibst du?", "Le escribo a … por …", "Le escribo a {persona} por {medio}.", "Ich schreibe {persona} per {medio}.",
       {"persona": [("Andrés", "Andrés"), ("mi mamá", "meiner Mama"), ("Valentina", "Valentina"), ("mi hermano", "meinem Bruder")],
        "medio": [("WhatsApp", "WhatsApp"), ("correo", "E-Mail"), ("mensaje", "SMS")]}),
    L("¿La llave? No la tengo, la tiene Andrés.", ["Der Schlüssel? Ich habe ihn nicht, Andrés hat ihn.", "Der Schlüssel? Ich habe ihn hier.", "Andrés sucht den Schlüssel."]),
    L("Le escribo a mi mamá todos los días.", ["Ich schreibe meiner Mama jeden Tag.", "Meine Mama schreibt mir jeden Tag.", "Ich rufe meine Mama jeden Tag an."]),
    G("Das Handy? Ich finde es nicht.", "¿El celular? No ___ encuentro.", ["lo", "la", "le"], 0, "el celular → lo."),
    G("Die Fotos? Ich habe sie hier.", "¿Las fotos? ___ tengo aquí.", ["Las", "Los", "Les"], 0, "las fotos → las."),
    G("Ich schreibe meiner Mama.", "___ escribo a mi mamá.", ["Le", "La", "Lo"], 0, "Für Personen (ihm / ihr): le."),
    B("Ja, ich habe ihn hier.", "Sí, lo tengo aquí", ["la", "le"]),
    S("🔁 Von früher", "Altes und Neues in einem Satz."),
    P("Hast du die Rechnung? Nein, ich habe sie nicht.", "¿Tienes la cuenta? No, no la tengo.", note="🔁 Lektion 3 + 4"),
    P("Den Kaffee? Ich trinke ihn ohne Zucker.", "¿El café? Lo tomo sin azúcar.", note="🔁 Lektion 3 + 12"),
    P("Das blaue Hemd? Ich nehme es.", "¿La camisa azul? Me la llevo.", note="🔁 Lektion 19"),
    P("Am Sonntag schreibe ich meiner Mama.", "El domingo le escribo a mi mamá.", note="🔁 Lektion 9"),
    S("🔄 Umbauen", "Ersetze das Ding oder die Person durch das kurze Wort."),
    T("Tengo el pasaporte.", "Ersetze „el pasaporte“", "Lo tengo.", "Ich habe ihn."),
    T("Compro la camisa.", "Ersetze „la camisa“", "La compro.", "Ich kaufe es."),
    T("No tengo las llaves.", "Ersetze „las llaves“", "No las tengo.", "Ich habe sie nicht."),
    T("Escribo a Andrés.", "Sag es mit le", "Le escribo a Andrés.", "Ich schreibe Andrés."),
    T("Quiero probar la camisa.", "Ersetze „la camisa“, hinten angehängt", "Quiero probarla.", "Ich will es anprobieren.", alt=["La quiero probar."]),
    S("💬 Jetzt du", "Jetzt sprichst du frei."),
    R("An der Rezeption.", "Recepcionista", "¿Tiene su pasaporte?", ["lo tengo", "aqui esta", "aqui lo tiene", "si"], female=True, tip="Zum Beispiel: Sí, aquí lo tiene."),
    R("Im Schuhgeschäft.", "Vendedora", "¿Se lleva los zapatos?", ["me los llevo", "los llevo", "si", "no gracias"], female=True, tip="Zum Beispiel: Sí, me los llevo."),
    SP("Erzähl: Was nimmst du auf eine Reise mit, und wo hast du es?",
       [("lo / la", ["lo tengo", "la tengo", "los tengo", "las tengo", "lo llevo", "la llevo", "los llevo", "las llevo"]),
        ("Etwas für die Reise", ["pasaporte", "llave", "celular", "maleta", "tarjeta", "boleto"])],
       "¿El pasaporte? Lo tengo en la maleta. ¿La tarjeta? La llevo siempre conmigo."),
    V(("lo / la", "ihn, es / sie (Ding)"), ("los / las", "sie (mehrere Dinge)"), ("lo tengo", "ich habe ihn / es"),
      ("no lo encuentro", "ich finde es nicht"), ("encontrar", "finden"), ("me lo llevo", "ich nehme es"),
      ("quiero comprarla", "ich will es kaufen"), ("le", "ihm, ihr"), ("les", "ihnen"), ("le escribo a …", "ich schreibe …"),
      ("doy (dar)", "ich gebe (geben)"), ("se lo doy", "ich gebe es ihm / ihr", "nur verstehen"), ("el boleto", "das Ticket"), ("las fotos", "die Fotos")),
    Q("„¿La maleta? ___ tengo.“ Was passt?", ["La", "Lo", "Le"], 0, "la maleta → la."),
    Q("Was heißt „Se lo doy“?", ["Ich gebe es ihm / ihr.", "Ich nehme es mir.", "Er gibt es mir."], 0),
    ], [G("Ich gebe ihm das Geld.", "___ doy el dinero.", ["Le", "Lo", "La"], 0), G("Die Tickets? Ich habe sie.", "¿Los boletos? ___ tengo.", ["Los", "Las", "Les"], 0)]))

# ------------------------------------------------------------------ W4 por und para (nach Lektion 24)
LESSONS.append(lesson(4, 24, "Por y para", "Wofür, wodurch, warum", "🔀",
    ["Ich weiß, wann para steht: Ziel, Empfänger, Zweck.", "Ich weiß, wann por steht: Weg, Mittel, Grund, Tageszeit.", "Ich kann sagen, wofür ich Spanisch lerne."],
    "Sag deiner Frau heute zwei Sätze mit para und zwei mit por, z. B.: Esto es para ti. Te llamo por la tarde.",
    [("Un boleto para Mérida.", "Ein Ticket nach Mérida."), ("Gracias por todo.", "Danke für alles."), ("¿Hay un cajero por aquí?", "Gibt es hier in der Nähe einen Geldautomaten?")],
    [
    S("Kurze Wiederholung", "Telefon und Nachrichten aus Lektion 24."),
    P("Ruf mich an!", "¡Llámame!"), P("Schreib mir per WhatsApp.", "Escríbeme por WhatsApp."),
    P("Für mich das Huhn.", "Para mí, el pollo."), P("Ein Ticket nach Mérida, bitte.", "Un boleto para Mérida, por favor."),
    S("Erst mal zuhören", "Worum geht's?"),
    D("Un regalo", "Lukas hat ein Geschenk für Valentina. Hör erst mal nur zu.", {"Lukas": "m", "Valentina": "f"}, [
        ("Lukas", "Valentina, esto es para ti.", "Valentina, das ist für dich."),
        ("Valentina", "¡Ay, gracias! ¿Por qué?", "Oh, danke! Wofür?"),
        ("Lukas", "Por tu ayuda con el español.", "Für deine Hilfe mit dem Spanisch."),
        ("Valentina", "¡Qué lindo! Oye, ¿para qué estudias tanto?", "Wie lieb! Sag mal, wozu lernst du so viel?"),
        ("Lukas", "Para hablar con la familia de mi esposa.", "Um mit der Familie meiner Frau zu reden."),
        ("Valentina", "¡Chévere! Te escribo por la noche, ¿sí?", "Super! Ich schreib dir am Abend, okay?"),
    ]),
    S("Para: das Ziel", "Wohin, für wen, wozu."),
    DI([("Un boleto para Mérida.", "Ein Ticket nach Mérida."), ("Esto es para ti.", "Das ist für dich."), ("Estudio para hablar con mi familia.", "Ich lerne, um mit meiner Familie zu reden.")],
       "Was haben die para-Sätze gemeinsam?", ["Sie zeigen ein Ziel: wohin, für wen, wozu", "Sie zeigen einen Grund", "Sie zeigen eine Uhrzeit"], 0,
       "para schaut nach vorn, auf ein Ziel."),
    P("Das ist für dich.", "Esto es para ti."), P("Das ist für meine Mama.", "Esto es para mi mamá."),
    P("Der Bus nach Mérida fährt um acht.", "El bus para Mérida sale a las ocho."),
    P("Ich lerne Spanisch, um nach Venezuela zu reisen.", "Estudio español para viajar a Venezuela."),
    P("Wozu lernst du Spanisch?", "¿Para qué estudias español?"),
    E("Auch eine Frist:", "es:para el lunes", "heißt „bis Montag“. Und", "es:para mí", "heißt „für mich, meiner Meinung nach“."),
    P("Ich brauche es bis Montag.", "Lo necesito para el lunes."), P("Für mich ist das Huhn besser.", "Para mí, el pollo es mejor."),
    PA("Wozu?", "Estudio español para …", "Estudio español para {fin}.", "Ich lerne Spanisch, um {fin}.",
       {"fin": [("hablar con mi familia", "mit meiner Familie zu reden"), ("viajar a Venezuela", "nach Venezuela zu reisen"),
                ("entender a mi esposa", "meine Frau zu verstehen"), ("conocer gente", "Leute kennenzulernen")]}, count=4),
    S("Por: Weg, Mittel, Grund", "Wodurch, womit, warum."),
    DI([("Te escribo por WhatsApp.", "Ich schreibe dir per WhatsApp."), ("Caminamos por el centro.", "Wir spazieren durchs Zentrum."),
        ("Gracias por tu ayuda.", "Danke für deine Hilfe."), ("Te llamo por la tarde.", "Ich ruf dich am Nachmittag an.")],
       "Was zeigt por?", ["Weg, Mittel, Grund oder Tageszeit", "Immer ein Ziel", "Nur Orte"], 0,
       "por schaut auf das Wie und Warum: durch, per, wegen, für (danken), tagsüber."),
    P("Ich schreibe dir per WhatsApp.", "Te escribo por WhatsApp."), P("Ich ruf dich am Nachmittag an.", "Te llamo por la tarde."),
    P("Danke für deine Hilfe.", "Gracias por tu ayuda."), P("Wir spazieren durchs Zentrum.", "Caminamos por el centro."),
    P("Gibt es hier in der Nähe eine Apotheke?", "¿Hay una farmacia por aquí?"),
    E("Und zwei ganz häufige:", "es:por eso", "heißt „deshalb“, und", "es:¿por qué?", "heißt „warum?“. Die Antwort:", "es:porque, zusammengeschrieben."),
    P("Es regnet, deshalb nehme ich ein Taxi.", "Está lloviendo, por eso tomo un taxi."),
    P("Warum lernst du Spanisch? Weil meine Frau Venezolanerin ist.", "¿Por qué estudias español? Porque mi esposa es venezolana."),
    P("Ich habe es für zehn Dollar gekauft.", "Lo compré por diez dólares.", note="Preis, Tausch: por"),
    GR("para oder por?", ["para", "por"], [("Ziel: para Mérida", "Weg: por el centro"), ("für wen: para ti", "danke für: gracias por"),
        ("wozu: para aprender", "warum: por eso, ¿por qué?"), ("bis: para el lunes", "Tageszeit: por la mañana"),
        ("Meinung: para mí", "Mittel: por WhatsApp, Preis: por diez dólares")], "para schaut auf das Ziel, por auf Weg und Grund.", speak=[]),
    PA("Wann rufst du an?", "Te llamo por …", "Te llamo {dia} por {tiempo}.", "Ich ruf dich {dia} {tiempo} an.",
       {"dia": [("mañana", "morgen"), ("el lunes", "am Montag"), ("el sábado", "am Samstag")],
        "tiempo": [("la mañana", "am Vormittag"), ("la tarde", "am Nachmittag"), ("la noche", "am Abend")]}),
    L("Gracias por todo. Este regalo es para ti.", ["Danke für alles. Dieses Geschenk ist für dich.", "Danke, das Geschenk ist für mich.", "Warum ist das Geschenk für dich?"]),
    L("El bus para Caracas pasa por Valencia.", ["Der Bus nach Caracas fährt über Valencia.", "Der Bus nach Valencia fährt über Caracas.", "Der Bus fährt nicht nach Caracas."]),
    G("Danke für alles.", "Gracias ___ todo.", ["por", "para"], 0, "Danke für: gracias por."),
    G("Dieses Geschenk ist für dich.", "Este regalo es ___ ti.", ["para", "por"], 0, "Empfänger: para."),
    G("Ich ruf dich am Nachmittag an.", "Te llamo ___ la tarde.", ["por", "para"], 0, "Tageszeit: por."),
    G("Der Bus nach Mérida fährt um acht.", "El bus ___ Mérida sale a las ocho.", ["para", "por"], 0, "Ziel: para."),
    G("Ich lerne, um mit meiner Familie zu reden.", "Estudio ___ hablar con mi familia.", ["para", "por"], 0, "Zweck (um zu): para."),
    B("Ich schreibe dir per WhatsApp.", "Te escribo por WhatsApp", ["para"]),
    S("🔁 Von früher", "Altes und Neues in einem Satz."),
    P("Ruf mich am Abend an!", "¡Llámame por la noche!", note="🔁 Lektion 24"),
    P("Danke für den Kaffee!", "¡Gracias por el café!", note="🔁 Lektion 3"),
    P("Es ist sehr heiß, deshalb gehe ich an den Strand.", "Hace mucho calor, por eso voy a la playa.", note="🔁 Lektion 10 + 21"),
    P("Haben Sie etwas gegen Husten? Es ist für meine Frau.", "¿Tiene algo para la tos? Es para mi esposa.", note="🔁 Lektion 22"),
    S("🔄 Umbauen", "Ein Satz, eine kleine Änderung."),
    T("Es un regalo.", "Sag, dass es für dich (ti) ist", "Es un regalo para ti.", "Das ist ein Geschenk für dich."),
    T("Te llamo mañana.", "Sag dazu: am Vormittag", "Te llamo mañana por la mañana.", "Ich ruf dich morgen Vormittag an."),
    T("Te escribo.", "Sag dazu: per WhatsApp", "Te escribo por WhatsApp.", "Ich schreib dir per WhatsApp."),
    T("Gracias.", "Bedank dich für die Hilfe", "Gracias por la ayuda.", "Danke für die Hilfe."),
    T("Estudio español.", "Sag wozu: um mit meiner Familie zu reden", "Estudio español para hablar con mi familia.", "Ich lerne Spanisch, um mit meiner Familie zu reden."),
    S("💬 Jetzt du", "Jetzt sprichst du frei."),
    R("Valentina will es wissen.", "Valentina", "¿Para qué estudias español?", ["para"], female=True, tip="Zum Beispiel: Para hablar con la familia de mi esposa."),
    R("Andrés wartet schon.", "Andrés", "¿Por qué llegaste tarde?", ["porque", "por el", "por la", "por eso"], tip="Zum Beispiel: Porque había mucho tráfico."),
    SP("Erzähl: Wofür lernst du Spanisch, und wann übst du?",
       [("para …", ["para"]), ("por … (Tageszeit, Mittel)", ["por la manana", "por la tarde", "por la noche", "por whatsapp", "por eso", "por telefono"])],
       "Estudio español para hablar con mi familia. Practico por la mañana, cuando corro. Por eso hablo cada vez mejor."),
    V(("para", "für, nach, um … zu (Ziel)"), ("por", "durch, per, wegen, für (Grund)"), ("para ti", "für dich"),
      ("¿para qué?", "wozu?"), ("¿por qué? – porque", "warum? – weil"), ("por eso", "deshalb"), ("gracias por …", "danke für …"),
      ("por la mañana / tarde / noche", "am Vormittag / Nachmittag / Abend"), ("por aquí", "hier in der Nähe"),
      ("para el lunes", "bis Montag"), ("pasar por", "vorbeikommen an, fahren über"), ("la ayuda", "die Hilfe"), ("el regalo", "das Geschenk")),
    Q("„Ein Ticket ___ Mérida.“ Was passt?", ["para", "por"], 0, "Ziel: para."),
    Q("„Te llamo ___ la noche.“ Was passt?", ["por", "para"], 0, "Tageszeit: por."),
    ], [G("Danke für die Einladung.", "Gracias ___ la invitación.", ["por", "para"], 0), G("Wozu?", "¿___ qué?", ["Para", "Por"], 0)]))

# ------------------------------------------------------------------ W5 Wohnen (nach Lektion 25)
LESSONS.append(lesson(5, 25, "En casa", "Wohnung, Zimmer, mithelfen", "🏠",
    ["Ich kann meine Wohnung beschreiben.", "Ich kann nach Zimmern und Dingen fragen.", "Ich kann meine Hilfe anbieten und um etwas bitten."],
    "Führ deine Frau auf Spanisch durch eure Wohnung: Esta es la sala, aquí está la cocina …",
    [("¿Dónde está el baño?", "Wo ist das Bad?"), ("¿Me prestas una toalla?", "Leihst du mir ein Handtuch?"), ("¿Te ayudo?", "Soll ich dir helfen?")],
    [
    S("Kurze Wiederholung", "Zu Gast bei der Familie, Lektion 25."),
    P("Danke für die Einladung.", "Gracias por la invitación."), P("Was für ein schönes Haus!", "¡Qué casa tan bonita!"),
    P("Ich würde gern wiederkommen.", "Me gustaría volver."), P("Nein danke, ich bin satt.", "No, gracias, estoy lleno."),
    S("Erst mal zuhören", "Worum geht's?"),
    D("Pasa adelante", "Rosa zeigt Lukas das Haus. Hör erst mal nur zu.", {"Rosa": "f", "Lukas": "m"}, [
        ("Rosa", "¡Pasa adelante, mijo! Esta es la sala.", "Komm rein, mein Lieber! Das ist das Wohnzimmer."),
        ("Lukas", "¡Qué bonita! ¿Y dónde está el baño?", "Wie schön! Und wo ist das Bad?"),
        ("Rosa", "Al lado de la cocina. Tu cuarto está arriba.", "Neben der Küche. Dein Zimmer ist oben."),
        ("Lukas", "Gracias. ¿Me prestas una toalla?", "Danke. Leihst du mir ein Handtuch?"),
        ("Rosa", "Claro, en el cuarto hay toallas.", "Klar, im Zimmer gibt es Handtücher."),
        ("Lukas", "¿Te ayudo en la cocina?", "Soll ich dir in der Küche helfen?"),
        ("Rosa", "¡No, tranquilo! Tú eres el invitado.", "Nein, lass nur! Du bist der Gast."),
    ]),
    S("Die Zimmer", "Ein Rundgang."),
    E("Das Wohnzimmer:", "es:la sala.", "Die Küche:", "es:la cocina.", "Das Schlafzimmer, einfach", "es:el cuarto.", "Und das Bad kennst du:", "es:el baño."),
    P("das Wohnzimmer", "la sala"), P("die Küche", "la cocina"), P("das Zimmer", "el cuarto"), P("das Bad", "el baño"),
    E("Viele Häuser in Venezuela haben", "es:un patio", "einen Innenhof, oft mit Pflanzen und einer Hängematte. Und das Esszimmer heißt", "es:el comedor."),
    P("der Innenhof", "el patio"), P("das Esszimmer", "el comedor"),
    P("Ich wohne in einer Wohnung.", "Vivo en un apartamento."), P("Meine Wohnung hat zwei Zimmer.", "Mi apartamento tiene dos cuartos."),
    P("Das Haus hat einen großen Innenhof.", "La casa tiene un patio grande."),
    M(("la sala", "das Wohnzimmer"), ("la cocina", "die Küche"), ("el cuarto", "das Zimmer"), ("el comedor", "das Esszimmer"), ("el patio", "der Innenhof")),
    S("Wo ist was?", "Oben, unten, daneben."),
    E("Neben:", "es:al lado de.", "Oben:", "es:arriba.", "Unten:", "es:abajo."),
    P("Das Bad ist neben der Küche.", "El baño está al lado de la cocina."), P("Mein Zimmer ist oben.", "Mi cuarto está arriba."),
    P("Die Küche ist unten.", "La cocina está abajo."), P("Wo ist das Bad?", "¿Dónde está el baño?"),
    PA("Wo ist …?", "¿Dónde está …?", "¿Dónde está {raum}?", "Wo ist {raum}?",
       {"raum": [("el baño", "das Bad"), ("la cocina", "die Küche"), ("mi cuarto", "mein Zimmer"), ("la sala", "das Wohnzimmer")]}, count=4),
    E("Und die Dinge:", "es:la cama, la mesa, la silla.", "Bett, Tisch, Stuhl. Der Kühlschrank heißt in Venezuela", "es:la nevera."),
    P("das Bett, der Tisch, der Stuhl", "la cama, la mesa, la silla"), P("Der Saft ist im Kühlschrank.", "El jugo está en la nevera."),
    S("Mithelfen und bitten", "Als guter Gast."),
    E("Hilfe anbieten:", "es:¿Te ayudo?", "Soll ich dir helfen? Genauer:", "es:¿Te ayudo a lavar los platos?"),
    P("Soll ich dir helfen?", "¿Te ayudo?"), P("Soll ich dir beim Abwaschen helfen?", "¿Te ayudo a lavar los platos?"),
    P("Soll ich den Tisch decken?", "¿Pongo la mesa?", hint="poner la mesa = den Tisch decken"),
    E("Um etwas bitten:", "es:¿Me prestas una toalla?", "Leihst du mir ein Handtuch? Prestar heißt leihen."),
    P("Leihst du mir ein Handtuch?", "¿Me prestas una toalla?"), P("Leihst du mir ein Ladegerät?", "¿Me prestas un cargador?"),
    P("Kann ich die Waschmaschine benutzen?", "¿Puedo usar la lavadora?"),
    PA("Leihst du mir …?", "¿Me prestas …?", "¿Me prestas {cosa}?", "Leihst du mir {cosa}?",
       {"cosa": [("una toalla", "ein Handtuch"), ("un cargador", "ein Ladegerät"), ("una almohada", "ein Kissen"), ("un paraguas", "einen Regenschirm")]}, count=4),
    E("In Venezuela hört man oft", "es:¿Me regalas un vaso de agua?", "wörtlich „Schenkst du mir ein Glas Wasser?“. Gemeint ist einfach eine höfliche Bitte, nichts Geschenktes.", badge=VE),
    L("La casa tiene tres cuartos y un patio muy grande.", ["Das Haus hat drei Zimmer und einen sehr großen Innenhof.", "Das Haus hat zwei Bäder und eine Küche.", "Die Wohnung hat drei Zimmer und keinen Innenhof."]),
    L("Tu cuarto está arriba, al lado del baño.", ["Dein Zimmer ist oben, neben dem Bad.", "Dein Zimmer ist unten, neben der Küche.", "Das Bad ist oben, dein Zimmer unten."]),
    G("Soll ich dir beim Abwaschen helfen?", "¿Te ___ a lavar los platos?", ["ayudo", "ayudas", "ayuda"], 0, "Ich helfe dir: te ayudo."),
    G("Ich wohne in einer Wohnung.", "Vivo ___ un apartamento.", ["en", "a", "de"], 0),
    G("Das Bad ist neben der Küche.", "El baño está al lado ___ la cocina.", ["de", "a", "en"], 0),
    B("Leihst du mir ein Handtuch?", "¿Me prestas una toalla?", ["cama"]),
    S("🔁 Von früher", "Altes und Neues in einem Satz."),
    P("Ich würde gern die Küche sehen.", "Me gustaría ver la cocina.", note="🔁 Lektion 25"),
    P("Gestern war ich den ganzen Tag zu Hause.", "Ayer estuve todo el día en casa.", note="🔁 Lektion 25"),
    P("Das Bad ist oben, links.", "El baño está arriba, a la izquierda.", note="🔁 Lektion 6"),
    P("Es ist sehr heiß, ich schlafe in der Hängematte.", "Hace mucho calor, duermo en el chinchorro.", note="🔁 Lektion 19 + 21"),
    S("🔄 Umbauen", "Ein Satz, eine kleine Änderung."),
    T("Tengo un cuarto.", "Sag: drei Zimmer", "Tengo tres cuartos.", "Ich habe drei Zimmer."),
    T("La cocina está aquí.", "Frag, wo die Küche ist", "¿Dónde está la cocina?", "Wo ist die Küche?"),
    T("Lavo los platos.", "Biete es an: Soll ich dir helfen …?", "¿Te ayudo a lavar los platos?", "Soll ich dir beim Abwaschen helfen?"),
    T("¿Me das una toalla?", "Frag höflich mit prestar", "¿Me prestas una toalla?", "Leihst du mir ein Handtuch?"),
    T("Vivo en una casa.", "Sag: in einer Wohnung", "Vivo en un apartamento.", "Ich wohne in einer Wohnung."),
    S("💬 Jetzt du", "Jetzt sprichst du frei."),
    R("Rosa fragt, ob du etwas brauchst.", "Rosa", "¿Necesitas algo, mijo?", ["me prestas", "necesito", "me regalas", "toalla", "no gracias", "estoy bien"], female=True, tip="Zum Beispiel: Sí, ¿me prestas una toalla?"),
    R("Andrés ist neugierig.", "Andrés", "¿Y cómo es tu casa en Viena?", ["vivo en", "tiene", "apartamento", "casa", "cuarto"], tip="Zum Beispiel: Vivo en un apartamento. Tiene dos cuartos y un balcón."),
    SP("Beschreib deine Wohnung in Wien.",
       [("Wohnung oder Haus", ["apartamento", "casa"]), ("Zimmer", ["cuarto", "cocina", "sala", "bano", "balcon", "comedor"]),
        ("Wo oder wie", ["arriba", "abajo", "al lado", "grande", "pequen*", "bonit*"])],
       "Vivo en un apartamento en Viena. Tiene dos cuartos, una cocina pequeña y un balcón. El baño está al lado de la cocina."),
    V(("la sala", "das Wohnzimmer"), ("la cocina", "die Küche"), ("el cuarto", "das Zimmer, Schlafzimmer"), ("el comedor", "das Esszimmer"),
      ("el patio", "der Innenhof"), ("el balcón", "der Balkon"), ("el apartamento", "die Wohnung"), ("arriba / abajo", "oben / unten"),
      ("al lado de", "neben"), ("la cama, la mesa, la silla", "Bett, Tisch, Stuhl"), ("la nevera", "der Kühlschrank", "Venezuela"),
      ("¿te ayudo?", "soll ich dir helfen?"), ("lavar los platos", "abwaschen"), ("poner la mesa", "den Tisch decken"),
      ("¿me prestas …?", "leihst du mir …?"), ("la toalla", "das Handtuch"), ("el cargador", "das Ladegerät"), ("la lavadora", "die Waschmaschine"),
      ("¿me regalas …?", "gibst du mir bitte …?", "Venezuela")),
    Q("Was heißt „¿Me regalas un vaso de agua?“ in Venezuela?", ["Gibst du mir bitte ein Glas Wasser?", "Schenkst du mir ein Glas?", "Kaufst du mir Wasser?"], 0, "Eine höfliche Bitte, kein Geschenk."),
    Q("Wie heißt der Kühlschrank in Venezuela?", ["la nevera", "la lavadora", "la cocina"], 0),
    ], [G("Kann ich die Waschmaschine benutzen?", "¿Puedo ___ la lavadora?", ["usar", "uso", "usa"], 0), G("Mein Zimmer ist oben.", "Mi cuarto está ___.", ["arriba", "abajo", "al lado"], 0)]))


# ================================================================== Aussprache (W6–W10)
def aussprache(n, after, title, subtitle, cover, goals, homework, steps):
    L_ = lesson(n, after, title, subtitle, cover, goals, homework, [], steps)
    LESSONS.append(L_)

aussprache(6, 2, "Así suena", "Aussprache: C, Z, J, H, Ñ", "👄",
    ["Ich spreche c und z wie in Lateinamerika: wie ein s.", "Ich kenne das j und das stumme h.", "Ich spreche das ñ richtig."],
    "Lies deiner Frau fünf Wörter mit c, z, j und ñ vor und frag sie, ob es lateinamerikanisch klingt.",
    [
    S("Das C und das Z", "In Lateinamerika klingen sie wie ein scharfes S."),
    E("In Spanien lispelt man beim c vor e oder i und beim z. In Lateinamerika nicht: Es klingt wie ein scharfes s.", "es:gracias, cerveza, zapato."),
    P("danke", "gracias"), P("das Bier", "la cerveza"), P("der Schuh", "el zapato"), P("zehn", "diez"), P("die Stadt", "la ciudad"),
    Q("Klingen „casa“ (Haus) und „caza“ (Jagd) in Lateinamerika verschieden?", ["Nein, beide wie „kasa“", "Ja, caza wird gelispelt", "Ja, casa hat ein langes a"], 0,
      "Den Unterschied hört man nur in Spanien. In Lateinamerika entscheidet der Zusammenhang."),
    S("Das J", "Ein Hauchlaut"),
    E("Das j, und das g vor e oder i, klingen wie ein kräftiges h. In Venezuela eher weich, fast wie ein deutsches h.", "es:jugo, gente, joropo.",
      "Auch das x in México klingt so."),
    P("der Saft", "el jugo"), P("die Leute", "la gente"), P("jung", "joven"), P("Mexiko", "México"), P("Ich arbeite viel.", "Trabajo mucho."),
    S("H und Ñ", "Eins hört man nie, das andere immer."),
    E("Das h ist immer stumm:", "es:hola, hermano, hoy."),
    P("hallo", "hola"), P("heute", "hoy"), P("der Bruder", "el hermano"),
    E("Das ñ klingt wie nj in Champagner:", "es:mañana, año, señora."),
    P("morgen", "mañana"), P("das Jahr", "el año"), P("die Dame", "la señora"), P("Ich bin dreißig.", "Tengo treinta años."),
    Q("Warum ist das ñ in „Tengo treinta años“ so wichtig?", ["Ohne ñ wird daraus ein ganz anderes, peinliches Wort", "Es ist egal, man versteht es", "Damit es venezolanisch klingt"], 0,
      "Ohne Tilde heißt „ano“ After. Also lieber deutlich: a-ño."),
    S("QU und GU", "Das u bleibt stumm."),
    E("Bei que, qui, gue und gui hört man das u nicht:", "es:queso, quiero, guitarra."),
    P("der Käse", "el queso"), P("ich will", "quiero"), P("Wer?", "¿Quién?"), P("die Gitarre", "la guitarra"),
    L("Gracias, señora. Hasta mañana.", ["Danke, meine Dame. Bis morgen.", "Grüße, Herr. Bis morgen.", "Danke, Schwester. Bis heute."]),
    L("Quiero un jugo, por favor.", ["Ich möchte einen Saft, bitte.", "Ich möchte Käse, bitte.", "Wer möchte einen Saft?"]),
    ])

aussprache(7, 7, "B, V, LL, Y", "Aussprache: gleich klingende Buchstaben", "🔤",
    ["Ich weiß, dass b und v gleich klingen.", "Ich spreche ll und y wie in Lateinamerika.", "Ich kenne das weiche b zwischen Vokalen."],
    "Sag deiner Frau: „Me llamo …, vivo en Viena y voy a la playa.“ Achte auf das weiche b und das ll.",
    [
    S("B und V", "Kein Unterschied."),
    E("In Lateinamerika klingen b und v gleich, wie ein b. Ein deutsches w gibt es nicht.", "es:vivo, bien, vamos, Venezuela."),
    P("ich wohne", "vivo"), P("gut", "bien"), P("wir gehen", "vamos"), P("Venezuela", "Venezuela"), P("Ich wohne in Viena.", "Vivo en Viena."),
    E("Zwischen zwei Vokalen wird es ganz weich, die Lippen berühren sich kaum:", "es:la bebida, el sábado, la uva."),
    P("das Getränk", "la bebida"), P("der Samstag", "el sábado"), P("Am Samstag gehen wir.", "El sábado vamos."),
    Q("Wie hört man, ob ein Wort mit b oder v geschrieben wird?", ["Gar nicht, man lernt die Schreibung mit", "v klingt wie ein deutsches w", "b wird stärker betont"], 0),
    S("LL und Y", "Auch gleich."),
    E("ll und y klingen in Lateinamerika meist gleich, wie das j in „ja“, in Venezuela manchmal etwas stärker, fast wie dsch.", "es:me llamo, yo, la llave, la playa."),
    P("ich heiße", "me llamo"), P("ich", "yo"), P("der Schlüssel", "la llave"), P("der Strand", "la playa"), P("Es regnet.", "Llueve."), P("Wie heißt du?", "¿Cómo te llamas?"),
    E("Allein stehendes y (und) klingt aber wie i:", "es:café y leche."),
    P("Kaffee und Milch", "café y leche"), P("du und ich", "tú y yo"),
    L("Vamos a la playa el sábado.", ["Wir fahren am Samstag an den Strand.", "Wir waren am Samstag am Strand.", "Am Samstag regnet es am Strand."]),
    L("Me llamo Valentina y vivo en Valencia.", ["Ich heiße Valentina und wohne in Valencia.", "Ich rufe Valentina in Valencia an.", "Valentina wohnt nicht in Valencia."]),
    ])

aussprache(8, 8, "La erre", "Aussprache: r und rr", "🌀",
    ["Ich höre den Unterschied zwischen pero und perro.", "Ich kann ein kurzes r und ein gerolltes rr sprechen.", "Ich kenne einen Trick zum Rollen."],
    "Sag deiner Frau dreimal schnell: „El perro de Rosa es rico, pero caro.“ Und frag, wie es klang.",
    [
    S("Kurz oder gerollt?", "Zwei verschiedene Laute."),
    E("Ein einzelnes r zwischen Vokalen ist ein ganz kurzer Zungenschlag, fast wie ein schnelles d:", "es:pero, caro, para."),
    P("aber", "pero"), P("teuer", "caro"), P("für", "para"), P("Ich möchte eine Arepa.", "Quiero una arepa."),
    E("Das rr und ein r am Wortanfang werden gerollt:", "es:perro, carro, Rosa, rico."),
    P("der Hund", "el perro"), P("das Auto", "el carro"), P("Rosa", "Rosa"), P("lecker", "rico"),
    L("pero", ["pero (aber)", "perro (Hund)"]), L("perro", ["perro (Hund)", "pero (aber)"]),
    L("caro", ["caro (teuer)", "carro (Auto)"]), L("carro", ["carro (Auto)", "caro (teuer)"]),
    E("Trick zum Rollen: Sag schnell „Teddy, Teddy, Teddy“ und lass die Zunge locker flattern. Oder starte mit tr:", "es:tres, tren, otro."),
    P("drei", "tres"), P("noch einer", "otro"), P("Ich mag Hunde, aber keine Katzen.", "Me gustan los perros, pero no los gatos."),
    P("Das Auto ist teuer.", "El carro es caro."), P("Die Arepa ist sehr lecker.", "La arepa está muy rica."),
    Q("Was sagst du, wenn du „Mein Hund ist teuer“ meinst?", ["Mi perro es caro.", "Mi pero es carro.", "Mi perro es carro."], 0),
    ])

aussprache(9, 13, "La d suave", "Aussprache: weiches D, Vokale, Betonung", "🎵",
    ["Ich spreche die Vokale kurz und klar.", "Ich spreche das d zwischen Vokalen weich.", "Ich weiß, welche Silbe betont wird."],
    "Lies deiner Frau „¿Verdad? Todo está cansado en la ciudad.“ vor und achte auf das weiche d.",
    [
    S("Kurze, klare Vokale", "a, e, i, o, u"),
    E("Spanische Vokale sind immer kurz und klar, nie gezogen wie in Bahn oder Boot. Und ein e am Ende wird deutlich gesprochen:", "es:noche, leche, tarde."),
    P("die Nacht", "la noche"), P("die Milch", "la leche"), P("spät", "tarde"),
    S("Das weiche D", "Zwischen Vokalen und am Ende"),
    E("Zwischen Vokalen und am Wortende ist das d ganz weich, fast wie das englische th in „this“:", "es:nada, todo, cansado, usted, ciudad."),
    P("nichts", "nada"), P("alles", "todo"), P("müde", "cansado"), P("Sie", "usted"), P("die Stadt", "la ciudad"), P("Stimmt's?", "¿Verdad?"),
    E("In der Umgangssprache fällt es oft fast ganz weg: cansado klingt wie „cansao“. Das musst du nicht nachmachen, aber erkennen."),
    S("Die Betonung", "Wo liegt der Ton?"),
    E("Wörter auf Vokal, n oder s werden auf der vorletzten Silbe betont:", "es:casa, hablan.", "Alle anderen auf der letzten:", "es:hablar, ciudad.",
      "Ein Akzent zeigt Ausnahmen:", "es:café, música."),
    P("das Haus", "la casa"), P("sprechen", "hablar"), P("der Kaffee", "el café"), P("die Musik", "la música"),
    L("hablo", ["hablo (ich spreche)", "habló (er sprach)"]), L("habló", ["habló (er sprach)", "hablo (ich spreche)"]),
    L("papá", ["papá (Papa)", "papa (Kartoffel)"]), L("papa", ["papa (Kartoffel)", "papá (Papa)"]),
    Q("Wo liegt die Betonung bei „trabajan“?", ["tra-BA-jan", "TRA-ba-jan", "tra-ba-JAN"], 0, "Endet auf n: vorletzte Silbe."),
    P("Ich spreche mit Ihnen.", "Hablo con usted."), P("Gestern hat er mit mir gesprochen.", "Ayer habló conmigo."),
    ])

aussprache(10, 20, "Escuchar Venezuela", "Hören: wie man in Venezuela wirklich spricht", "🇻🇪",
    ["Ich erkenne das gehauchte s.", "Ich verstehe verschluckte Silben wie pa' und 'tá bien.", "Ich kann höflich um langsameres Sprechen bitten."],
    "Hör deiner Frau zu, wenn sie mit ihrer Familie telefoniert. Zähl, wie oft du pa', 'tá oder ¿qué más? hörst.",
    [
    S("Das gehauchte S", "Typisch Karibik"),
    E("In Venezuela wird das s am Silbenende oft nur gehaucht oder verschluckt. „¿Cómo estás?“ klingt wie „¿cómo ehtá?“, „los dos“ wie „loh doh“.",
      "Die Sprachausgabe dieser App spricht Standard-Lateinamerikanisch und kann das nicht vormachen. Hör bei deiner Frau und ihrer Familie genau hin.", badge=VE),
    Q("Du hörst „¿cómo ehtá?“. Was ist gemeint?", ["¿Cómo estás? mit gehauchtem s", "Ein ganz anderes Wort", "Ein Fehler"], 0),
    Q("Du hörst „loh doh“. Was ist gemeint?", ["los dos (die beiden)", "lo do", "los ojos"], 0),
    S("Verschluckte Silben", "Schnell gesprochen"),
    E("Silben fallen weg:", "es:para, pa'.", "es:nada, na'.", "es:está bien, 'tá bien.", "es:¡Vamos pa' la playa!", "es:¡Na' guará!", badge=VE),
    P("Lass uns an den Strand fahren!", "¡Vamos pa' la playa!", alt=["¡Vamos para la playa!", "Vamos a la playa."]),
    P("Ist gut.", "Está bien.", alt=["Tá bien."]), P("Wow!", "¡Na' guará!", alt=["¡Nada guará!"]),
    S("Typische Wörter", "Was du ständig hören wirst"),
    E("Diese Wörter hörst du in Venezuela ständig:", "es:¿Qué más? ¡Chévere! Pana, chamo, ahorita.", "Ahorita heißt übrigens nicht sofort, sondern gleich, irgendwann bald."),
    P("Was gibt's?", "¿Qué más?"), P("Super!", "¡Chévere!"), P("Kumpel", "pana"), P("gleich", "ahorita"), P("Was für ein Mist!", "¡Qué vaina!"),
    Q("Was heißt „ahorita“ in Venezuela?", ["gleich, irgendwann bald", "sofort, genau jetzt", "nie"], 0),
    S("Nachfragen", "Wenn es zu schnell geht"),
    E("Man spricht schnell. Nachfragen ist völlig normal und freundlich:", "es:¿Puedes hablar más despacio?", "es:¿Me lo puedes repetir?"),
    P("Kannst du langsamer sprechen?", "¿Puedes hablar más despacio?"), P("Wie bitte?", "¿Cómo?"), P("Kannst du das wiederholen?", "¿Me lo puedes repetir?"),
    P("Ich verstehe nicht gut.", "No entiendo bien."), P("Was heißt „vaina“?", "¿Qué significa vaina?"),
    L("Chamo, ¿qué más? ¿Vamos pa' la playa ahorita?", ["Hey, was geht? Fahren wir gleich an den Strand?", "Kumpel, wir fahren nie an den Strand.", "Was kostet der Strand?"]),
    ])

if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for L_ in LESSONS:
        (OUT / f"{L_['id']}.json").write_text(json.dumps(L_, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
        print("geschrieben:", L_["id"], L_["title"], len(L_["steps"]), "Schritte")
