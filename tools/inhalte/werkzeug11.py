"""Werkzeugkasten W11 „Así se habla en España“: Spanisch aus Spanien verstehen (vosotros, Befehl, Aussprache, Wörter).
Schreibt app/src/main/assets/toolbox/w11.json. Danach dauer.py ausführen."""
import importlib.util, json, pathlib
here = pathlib.Path(__file__).resolve().parent
spec = importlib.util.spec_from_file_location("werkzeug", here / "werkzeug.py"); W = importlib.util.module_from_spec(spec); spec.loader.exec_module(W)
S, P, T, G, M, V, Q, GR, lesson = W.S, W.P, W.T, W.G, W.M, W.V, W.Q, W.GR, W.lesson
BADGE = "🇪🇸 In Spanien"
TASK = "So sagt man es in Spanien. Sag es auf lateinamerikanisch (ustedes)."

def E(*parts, badge=None):
    """parts: Text (Deutsch) | "es:…" (Zielsprache) | "esp:…" (Zielsprache, Stimme aus Spanien)"""
    segs = []
    for t in parts:
        if t.startswith("esp:"): segs.append({"es": t[4:], "region": "ES"})
        elif t.startswith("es:"): segs.append({"es": t[3:]})
        else: segs.append({"de": t})
    d = {"type": "explain", "segments": segs}
    if badge: d["badge"] = badge
    return d
def L(es, options): return {"type": "listen", "es": es, "options": options, "answer": 0, "region": "ES"}
def U(frm, es, de, alt=()): return T(frm, TASK, es, de, alt)
def WORT(spain, latam, de):
    """Pablo sagt ein spanisches Wort, du sagst das lateinamerikanische. Gemischt vorgelesen."""
    p = P(f"Pablo sagt „{spain}“ ({de}). Wie sagst du in Lateinamerika?", latam)
    p["say"] = [{"de": "Pablo sagt"}, {"es": spain, "region": "ES"}, {"de": f"{de}. Wie sagst du in Lateinamerika?"}]
    return p
def D(title, intro, voices, regions, lines):
    return {"type": "dialog", "title": title, "intro": intro, "voices": voices, "regions": regions,
            "lines": [{"speaker": s, "es": e, "de": d} for s, e, d in lines]}

PA, LU, AN = "Pablo", "Lukas", "Ana"
w11 = lesson(11, 25, "Así se habla en España", "Spanier verstehen: vosotros, Aussprache, andere Wörter", "🇪🇸",
    ["Ich erkenne vosotros-Formen und verstehe, wer gemeint ist.", "Ich erkenne die spanische Aussprache von z und c.",
     "Ich kenne die wichtigsten Wörter, die in Spanien anders heißen."],
    "Schau 10 Minuten eine Serie oder ein Video aus Spanien. Zähl, wie oft du vosotros-Formen hörst (-áis, -éis, -ís) und wie oft vale.",
    [("¿Vale?", "Okay? (Spanien)"), ("el móvil", "das Handy (Spanien) = el celular"), ("el coche", "das Auto (Spanien) = el carro")],
    [
    S("Pablo aus Madrid", "Nur zum Verstehen. Sprechen tust du weiter lateinamerikanisch."),
    D("Pablo en Acarigua", "Valentinas Freund Pablo aus Madrid besucht Acarigua und trifft Lukas und Ana.", {PA: "m", LU: "m", AN: "f"}, {PA: "ES"}, [
        (PA, "¡Hola, chicos! ¿Qué tal? ¿Sois Lukas y Ana?", "Hallo, ihr beiden! Wie geht's? Seid ihr Lukas und Ana?"),
        (LU, "¡Sí! Mucho gusto, Pablo. ¿Cómo estuvo el viaje?", "Ja! Freut mich, Pablo. Wie war die Reise?"),
        (PA, "Largo, pero vale. Oye, ¿vosotros vivís en Viena?", "Lang, aber okay. Sag mal, wohnt ihr in Wien?"),
        (AN, "Sí, desde hace cinco años.", "Ja, seit fünf Jahren."),
        (PA, "¡Qué guay! ¿Y tenéis coche allí?", "Wie cool! Und habt ihr dort ein Auto?"),
        (LU, "¿Coche? Ah, ¿un carro? No, usamos el metro.", "Coche? Ach, ein Auto? Nein, wir nehmen die U-Bahn."),
        (PA, "Vale, vale. ¡Venid esta noche a cenar con Valentina y conmigo!", "Okay, okay. Kommt heute Abend mit Valentina und mir zum Abendessen!"),
        (AN, "¡Con mucho gusto! ¿A qué hora?", "Sehr gern! Um wie viel Uhr?"),
        (PA, "A las nueve. ¡Os mando la dirección al móvil!", "Um neun. Ich schicke euch die Adresse aufs Handy!"),
    ]),
    Q("Was fragt Pablo über Wien?", ["Ob Lukas und Ana dort wohnen", "Ob es dort kalt ist", "Wie groß die Stadt ist"], 0, "„¿Vosotros vivís en Viena?“: vivís = ihr wohnt."),
    Q("Wohin schickt Pablo die Adresse?", ["Aufs Handy", "Per Post", "An Valentina"], 0, "„al móvil“: móvil ist in Spanien das Handy, in Lateinamerika celular."),
    S("vosotros erkennen", "Die Form für „ihr“ in Spanien."),
    E("In Spanien sagt man zu mehreren Freunden", "es:vosotros,", "zu mehreren Fremden", "es:ustedes.",
      "In Lateinamerika immer", "es:ustedes.", "Du musst vosotros nicht sprechen. Aber du solltest es erkennen, an diesen Endungen:"),
    GR("vosotros erkennen", ["Zeit", "Spanien (vosotros)", "Lateinamerika (ustedes)"], [
        ("Gegenwart", "habláis, coméis, vivís", "hablan, comen, viven"), ("Vergangenheit", "hablasteis, comisteis", "hablaron, comieron"),
        ("Imperfekt", "hablabais, comíais", "hablaban, comían"), ("Futur", "hablaréis", "hablarán"),
        ("Befehl", "¡hablad! ¡comed! ¡venid!", "¡hablen! ¡coman! ¡vengan!"), ("euch", "os", "les, los, las")],
      "Erkennungszeichen: -áis, -éis, -ís, -steis, ein d am Ende eines Befehls und das kleine Wort os.", speak=[2]),
    L("¿Cuándo llegasteis?", ["Wann seid ihr angekommen?", "Wann bist du angekommen?", "Wann sind wir angekommen?"]),
    L("¿Os apetece un café?", ["Habt ihr Lust auf einen Kaffee?", "Hast du Lust auf einen Kaffee?", "Haben wir Lust auf einen Kaffee?"]),
    L("¡Sentaos, por favor!", ["Setzt euch bitte!", "Setz dich bitte!", "Wir setzen uns bitte!"]),
    L("Vosotros sois de Austria, ¿verdad?", ["Ihr seid aus Österreich, oder?", "Du bist aus Österreich, oder?", "Wir sind aus Österreich, oder?"]),
    U("¿Vosotros vivís en Viena?", "¿Ustedes viven en Viena?", "Wohnt ihr in Wien?", ["¿Viven en Viena?"]),
    U("¿Tenéis coche?", "¿Tienen carro?", "Habt ihr ein Auto?", ["¿Ustedes tienen carro?", "¿Tienen coche?"]),
    U("¡Venid a cenar!", "¡Vengan a cenar!", "Kommt zum Abendessen!"),
    U("Os mando la dirección.", "Les mando la dirección.", "Ich schicke euch die Adresse."),
    S("Das gelispelte z", "Die Aussprache in Spanien"),
    E("In den meisten Teilen Spaniens klingen z und c vor e und i wie das englische th:",
      "esp:gracias, cerveza, cinco, Zaragoza.", "In Lateinamerika wie ein s:", "es:gracias, cerveza, cinco.",
      "Das ist kein Lispeln, sondern ganz normales Spanisch. Und das j klingt in Spanien oft kräftiger, fast wie ein deutsches ch in „Bach“:", "esp:jamón, ajo."),
    L("Una cerveza y un zumo, por favor.", ["Ein Bier und einen Saft, bitte.", "Zwei Bier und einen Kaffee, bitte.", "Ein Bier und eine Zitrone, bitte."]),
    L("Son las doce y cinco.", ["Es ist fünf nach zwölf.", "Es ist fünf vor zwölf.", "Es ist zwölf Uhr fünfzehn."]),
    S("Andere Wörter", "Pablo sagt es anders"),
    E("Ein paar Alltagswörter heißen in Spanien anders. Pablo sagt", "esp:el coche, el móvil, el ordenador,",
      "du sagst", "es:el carro, el celular, la computadora.", "Verstanden wird beides, aber für deinen Urlaub in Lateinamerika bleib bei deinen Wörtern."),
    GR("Spanien und Lateinamerika", ["Spanien", "Lateinamerika", "Deutsch"], [
        ("el coche", "el carro", "das Auto"), ("el móvil", "el celular", "das Handy"), ("el ordenador", "la computadora", "der Computer"),
        ("el zumo", "el jugo", "der Saft"), ("el piso", "el apartamento", "die Wohnung"), ("conducir", "manejar", "Auto fahren"),
        ("las gafas", "los lentes", "die Brille"), ("la patata", "la papa", "die Kartoffel"), ("vale", "está bien, dale", "okay"),
        ("¡Qué guay!", "¡Qué chévere!", "Wie cool!"), ("tío, tía", "pana, chamo", "Kumpel, Typ")],
      "Links hörst du in Spanien, rechts sagst du selbst.", speak=[0, 1]),
    WORT("el coche", "el carro", "das Auto"),
    WORT("el móvil", "el celular", "das Handy"),
    WORT("el ordenador", "la computadora", "der Computer"),
    WORT("el zumo", "el jugo", "der Saft"),
    WORT("conducir", "manejar", "Auto fahren"),
    WORT("las gafas", "los lentes", "die Brille"),
    WORT("¡Qué guay!", "¡Qué chévere!", "wie cool"),
    M(("el coche", "el carro"), ("el móvil", "el celular"), ("el zumo", "el jugo"), ("la patata", "la papa"), ("vale", "está bien")),
    G("Pablo: „Vale, nos vemos a las nueve.“ Was heißt vale?", "Vale heißt hier: ___.", ["okay, einverstanden", "gültig", "teuer"], 0, "vale ist das spanische „okay“."),
    S("Vorsicht: coger", "Ein Wort, zwei Welten"),
    E("In Spanien heißt", "esp:coger el autobús", "einfach: den Bus nehmen. In vielen Ländern Lateinamerikas ist", "es:coger",
      "aber ein vulgäres Wort. Sag deshalb immer", "es:tomar el autobús.", "Wenn Pablo es sagt, schmunzel einfach.", badge=BADGE),
    P("Ich nehme den Bus.", "Tomo el autobús."),
    P("Wir nehmen ein Taxi.", "Tomamos un taxi."),
    E("In Spanien hörst du für Heutiges oft eine eigene Vergangenheit:", "esp:¿Habéis comido? Hoy he trabajado mucho.",
      "In Lateinamerika sagt man meist einfach", "es:¿Ya comieron? Hoy trabajé mucho.", "Gemeint ist dasselbe.", badge="🌎 Gut zu wissen"),
    V(("vosotros", "ihr (Spanien)", "nur verstehen"), ("os", "euch (Spanien)", "Lateinamerika: les, los"), ("vale", "okay (Spanien)"),
      ("el coche", "das Auto (Spanien)", "Lateinamerika: el carro"), ("el móvil", "das Handy (Spanien)", "Lateinamerika: el celular"),
      ("el ordenador", "der Computer (Spanien)", "Lateinamerika: la computadora"), ("el zumo", "der Saft (Spanien)", "Lateinamerika: el jugo"),
      ("¡Qué guay!", "Wie cool! (Spanien)", "Venezuela: ¡Qué chévere!"), ("apetecer", "Lust haben auf (Spanien)", "Venezuela: provocar")),
    ])
w11["chapter"] = W.CHAPTER
if __name__ == "__main__":
    (W.OUT / "w11.json").write_text(json.dumps(w11, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
    print("geschrieben: w11", len(w11["steps"]), "Schritte")
