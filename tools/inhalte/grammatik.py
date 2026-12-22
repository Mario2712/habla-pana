"""Grammatikecke: Themen zum Nachschlagen mit Regeln, Tabellen, Beispielen und Kurztest.
Schreibt app/src/main/assets/grammar/topics.json."""
import json, pathlib

OUT = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/assets/grammar/topics.json"

def _a(d, after): 
    if after: d["after"] = after
    return d
def TX(de, after=0): return _a({"type": "text", "de": de}, after)
def TB(header, rows, speak=(0,), after=0): return _a({"type": "table", "header": header, "rows": [list(r) for r in rows], "speak": list(speak)}, after)
def EX(*pairs, after=0): return _a({"type": "examples", "items": [{"es": a, "de": b} for a, b in pairs]}, after)
def Q(question, options, answer=0, expl=""): return {"question": question, "options": options, "answer": answer, "explanation": expl}

TOPICS = []
def topic(id, title, cover, after, intro, blocks, lessons, quiz):
    assert len(quiz) == 5, id
    TOPICS.append({"id": id, "title": title, "cover": cover, "after": after, "intro": intro, "blocks": blocks, "lessons": lessons, "quiz": quiz})

topic("artikel", "Artikel und Geschlecht", "📘", 3,
      "Jedes Nomen ist männlich oder weiblich. Der Artikel zeigt es an.", [
    TB(["", "männlich", "weiblich"], [("der / die / das", "el", "la"), ("ein / eine", "un", "una"), ("die (Mehrzahl)", "los", "las"), ("einige", "unos", "unas")], speak=(1, 2)),
    TX("Faustregel: Wörter auf -o sind meist männlich, auf -a meist weiblich. Auf -ción, -dad und -tad immer weiblich."),
    EX(("el café, el pollo", "der Kaffee, das Huhn"), ("la casa, la leche", "das Haus, die Milch"), ("la habitación, la ciudad", "das Zimmer, die Stadt")),
    TX("Ausnahmen, die man sich merken muss: el día, el problema, el mapa (männlich trotz -a), la mano, la foto, la radio (weiblich trotz -o)."),
    TX("Mehrzahl: Nach Vokal -s, nach Konsonant -es: el café → los cafés, la ciudad → las ciudades."),
    TX("Zusammenziehen: a + el = al, de + el = del: Voy al mercado. Vengo del banco.", after=10),
], [3, 19], [
    Q("Welcher Artikel passt? ___ problema", ["el", "la"], 0, "Ausnahme: el problema."),
    Q("Welcher Artikel passt? ___ ciudad", ["la", "el"], 0, "Auf -dad immer weiblich."),
    Q("Mehrzahl von „la habitación“?", ["las habitaciones", "las habitacións", "los habitaciones"], 0),
    Q("„Ich gehe auf den Markt“", ["Voy al mercado.", "Voy a el mercado.", "Voy en mercado."], 0, "a + el = al"),
    Q("Welcher Artikel passt? ___ mano", ["la", "el"], 0, "Ausnahme: la mano."),
])

topic("adjektive", "Adjektive", "🎨", 19,
      "Adjektive stehen meist nach dem Nomen und passen sich an: männlich oder weiblich, Einzahl oder Mehrzahl.", [
    TB(["", "Einzahl", "Mehrzahl"], [("männlich", "un vestido blanco", "unos vestidos blancos"), ("weiblich", "una camisa blanca", "unas camisas blancas")], speak=(1, 2)),
    TX("Adjektive auf -e oder Konsonant haben für beide Geschlechter dieselbe Form: un chico amable, una chica amable; un pantalón azul, una camisa azul."),
    TX("Mehrzahl wie beim Nomen: -s nach Vokal, -es nach Konsonant: azul → azules."),
    EX(("Los zapatos son negros.", "Die Schuhe sind schwarz."), ("Mi casa es muy bonita.", "Mein Haus ist sehr schön."), ("Tengo dos camisas azules.", "Ich habe zwei blaue Hemden.")),
    TX("Ein paar stehen gern vor dem Nomen: buen (gut) und mal (schlecht) verkürzt: un buen día, un mal día."),
], [19, 27], [
    Q("„Eine rote Bluse“: una blusa ___", ["roja", "rojo", "rojas"], 0),
    Q("„Zwei grüne Hemden“: dos camisas ___", ["verdes", "verde", "verdas"], 0),
    Q("„Ein netter Mann, eine nette Frau“", ["amable – amable", "amablo – amabla", "amable – amabla"], 0, "Auf -e: gleiche Form."),
    Q("Wo steht das Adjektiv meistens?", ["Nach dem Nomen", "Vor dem Nomen", "Am Satzende"], 0),
    Q("„Ein guter Tag“", ["un buen día", "un bueno día", "un día buen"], 0),
])

topic("ser-estar", "ser oder estar?", "⚖️", 6,
      "Beide heißen „sein“. ser beschreibt, wer oder was etwas ist. estar sagt, wo etwas ist oder wie es gerade ist.", [
    TB(["", "ser", "estar"], [("yo", "soy", "estoy"), ("tú", "eres", "estás"), ("él / ella / usted", "es", "está"), ("nosotros", "somos", "estamos"), ("ellos / ustedes", "son", "están")], speak=(1, 2)),
    TX("ser: Herkunft, Beruf, Charakter, Aussehen, Uhrzeit. Eher dauerhaft."),
    EX(("Soy de Austria.", "Ich bin aus Österreich."), ("Es médica.", "Sie ist Ärztin."), ("Andrés es simpático.", "Andrés ist nett."), ("Son las tres.", "Es ist drei Uhr.")),
    TX("estar: Ort und Zustand, auch Gefühle. Eher vorübergehend."),
    EX(("El banco está a la derecha.", "Die Bank ist rechts."), ("Estoy bien.", "Mir geht es gut."), ("Andrés está aquí.", "Andrés ist hier.")),
    EX(("Estoy cansado.", "Ich bin müde."), ("Hoy está triste.", "Heute ist er traurig."), after=27),
    TX("Achtung, Bedeutungswechsel: Es aburrido = er ist langweilig, está aburrido = ihm ist langweilig. Es listo = er ist klug, está listo = er ist fertig.", after=27),
], [2, 6, 27, 36], [
    Q("„Mir geht es gut.“", ["Estoy bien.", "Soy bien."], 0, "Zustand: estar."),
    Q("„Wir sind aus Wien.“", ["Somos de Viena.", "Estamos de Viena."], 0, "Herkunft: ser."),
    Q("„Wo ist das Bad?“", ["¿Dónde está el baño?", "¿Dónde es el baño?"], 0, "Ort: estar."),
    Q("„Er ist Mechaniker.“", ["Es mecánico.", "Está mecánico."], 0, "Beruf: ser."),
    Q("„Die Bank ist rechts.“", ["El banco está a la derecha.", "El banco es a la derecha."], 0, "Ort: estar."),
])

topic("praesens", "Gegenwart (presente)", "▶️", 7,
      "Die Endung zeigt die Person. Deshalb lässt man yo, tú usw. meistens weg: Hablo español.", [
    TB(["", "-ar: hablar", "-er: comer", "-ir: vivir"], [("yo", "hablo", "como", "vivo"), ("tú", "hablas", "comes", "vives"), ("él / ella / usted", "habla", "come", "vive"),
        ("nosotros", "hablamos", "comemos", "vivimos"), ("ellos / ustedes", "hablan", "comen", "viven")], speak=(1, 2, 3)),
    TX("Stammwechsel: Bei manchen Verben ändert sich der Stamm, außer bei nosotros. o → ue (poder: puedo, puedes … podemos), e → ie (querer: quiero … queremos), e → i (pedir: pido … pedimos).", after=12),
    EX(("¿Puedes mañana?", "Kannst du morgen?"), ("Queremos ir a la playa.", "Wir wollen an den Strand."), after=12),
    TX("Ich-Form auf -go: tener → tengo, hacer → hago, salir → salgo, poner → pongo, decir → digo, venir → vengo.", after=12),
    TX("Ganz unregelmäßig: ser (soy), estar (estoy), ir (voy), dar (doy), saber (sé), ver (veo). Alle Formen: siehe Verbtabellen.", after=12),
    TX("In Lateinamerika sagt man für „ihr“ immer ustedes, mit der Form von ellos: ¿Ustedes vienen? Die Form vosotros brauchst du nicht."),
], [7, 11, 12], [
    Q("„Wir wohnen in Wien.“", ["Vivimos en Viena.", "Vivemos en Viena.", "Vivamos en Viena."], 0),
    Q("„Ich kann nicht.“", ["No puedo.", "No podo.", "No pueda."], 0, "o → ue"),
    Q("„Ich mache Arepas.“", ["Hago arepas.", "Haco arepas.", "Hace arepas."], 0, "Ich-Form auf -go."),
    Q("„Ihr kommt mit?“ (Lateinamerika)", ["¿Ustedes vienen?", "¿Vosotros venís?", "¿Ustedes venimos?"], 0),
    Q("„Wir wollen tanzen.“", ["Queremos bailar.", "Quieremos bailar.", "Quiero bailar."], 0, "Bei nosotros kein Stammwechsel."),
])

topic("indefinido", "Vergangenheit (indefinido)", "⏮️", 13,
      "Für abgeschlossene Ereignisse: gestern, letzte Woche, 2020. In Lateinamerika die übliche Vergangenheit, auch für „heute habe ich …“.", [
    TB(["", "-ar: hablar"], [("yo", "hablé"), ("tú", "hablaste"), ("él / ella / usted", "habló"), ("nosotros", "hablamos"), ("ellos / ustedes", "hablaron")], speak=(1,)),
    TX("Dazu die beiden wichtigsten Ausnahmen: ir und ser: fui, fuiste, fue, fuimos, fueron."),
    TB(["", "-ar: hablar", "-er: comer", "-ir: vivir"], [("yo", "hablé", "comí", "viví"), ("tú", "hablaste", "comiste", "viviste"), ("él / ella / usted", "habló", "comió", "vivió"),
        ("nosotros", "hablamos", "comimos", "vivimos"), ("ellos / ustedes", "hablaron", "comieron", "vivieron")], speak=(1, 2, 3), after=23),
    TX("Der Akzent zählt: hablo (ich spreche) ↔ habló (er sprach)."),
    TX("Schreibung: -car → -qué, -gar → -gué, -zar → -cé in der Ich-Form: busqué, llegué, pagué, empecé."),
    TB(["", "ser / ir", "estar", "tener", "hacer"], [("yo", "fui", "estuve", "tuve", "hice"), ("tú", "fuiste", "estuviste", "tuviste", "hiciste"), ("él / ella / usted", "fue", "estuvo", "tuvo", "hizo"),
        ("nosotros", "fuimos", "estuvimos", "tuvimos", "hicimos"), ("ellos / ustedes", "fueron", "estuvieron", "tuvieron", "hicieron")], speak=(1, 2, 3, 4), after=25),
    TX("ser und ir haben dieselben Formen. Was gemeint ist, zeigt der Satz: Fui a la playa (ich ging) – Fue un placer (es war).", after=25),
    EX(("Ayer trabajé mucho.", "Gestern habe ich viel gearbeitet."), ("Fui a la playa.", "Ich war am Strand."), ("Bailamos mucho.", "Wir haben viel getanzt.")),
    EX(("¿Qué hiciste el sábado?", "Was hast du am Samstag gemacht?"), ("Comimos pabellón.", "Wir haben Pabellón gegessen."), after=25),
], [13, 23, 25], [
    Q("„Gestern habe ich gegessen.“", ["Ayer comí.", "Ayer comé.", "Ayer como."], 0),
    Q("„Ich bin um acht angekommen.“", ["Llegué a las ocho.", "Llegé a las ocho.", "Llegó a las ocho."], 0, "-gar → -gué"),
    Q("„Er hat gesprochen.“", ["habló", "hablo", "hablé"], 0),
    Q("„Wir waren am Strand.“", ["Estuvimos en la playa.", "Estamos en la playa.", "Estábamos playa."], 0),
    Q("„Was hast du gemacht?“", ["¿Qué hiciste?", "¿Qué haciste?", "¿Qué hizo tú?"], 0),
])

topic("imperfecto", "Imperfekt und Indefinido", "🎞️", 26,
      "Beim Erzählen arbeiten zwei Vergangenheiten zusammen: das Imperfekt für die Bühne, das Indefinido für die Handlung.", [
    TB(["", "-ar: hablar", "-er/-ir: comer"], [("yo", "hablaba", "comía"), ("tú", "hablabas", "comías"), ("él / ella / usted", "hablaba", "comía"),
        ("nosotros", "hablábamos", "comíamos"), ("ellos / ustedes", "hablaban", "comían")], speak=(1, 2)),
    TX("Nur drei Ausnahmen: ser (era), ir (iba), ver (veía)."),
    TX("Imperfekt: wie es war, was man immer tat, was gerade lief. Signalwörter: antes, siempre, todos los días, de niño."),
    EX(("De niño vivía en el campo.", "Als Kind wohnte ich auf dem Land."), ("Antes era tímido.", "Früher war ich schüchtern.")),
    TX("Indefinido: was passierte, einmalig, abgeschlossen. Signalwörter: ayer, de repente, una vez, en 2020.", after=29),
    EX(("Estaba en la playa cuando empezó a llover.", "Ich war am Strand, als es zu regnen begann."),
       ("Hacía sol y había mucha gente.", "Die Sonne schien, und es waren viele Leute da."), after=29),
], [26, 29, 30], [
    Q("„Als Kind spielte ich Fußball.“", ["De niño jugaba fútbol.", "De niño jugué fútbol."], 0, "Gewohnheit: Imperfekt."),
    Q("„Plötzlich kam Andrés.“", ["De repente llegó Andrés.", "De repente llegaba Andrés."], 0, "Ereignis: Indefinido."),
    Q("Imperfekt von „ir“, yo:", ["iba", "fui", "iría"], 0),
    Q("„Es war heiß.“ (Hintergrund)", ["Hacía calor.", "Hizo calor ayer una vez."], 0),
    Q("„Ich schlief, als das Telefon klingelte.“", ["Dormía cuando sonó el teléfono.", "Dormí cuando sonaba el teléfono."], 0),
])

topic("zukunft", "Zukunft", "⏭️", 10,
      "Zwei Wege in die Zukunft: ir a + Infinitiv für Pläne (im Alltag am häufigsten) und das Futur für Vorhersagen und feste Vorsätze.", [
    TX("ir a + Infinitiv: voy a comer, vas a ver, vamos a bailar."),
    EX(("Mañana voy a trabajar.", "Morgen werde ich arbeiten."), ("¿Qué vas a hacer?", "Was hast du vor?")),
    TB(["", "regelmäßig: hablar", "tener", "hacer", "poder"], [("yo", "hablaré", "tendré", "haré", "podré"), ("tú", "hablarás", "tendrás", "harás", "podrás"),
        ("él / ella / usted", "hablará", "tendrá", "hará", "podrá"), ("nosotros", "hablaremos", "tendremos", "haremos", "podremos"), ("ellos / ustedes", "hablarán", "tendrán", "harán", "podrán")], speak=(1, 2, 3, 4), after=34),
    TX("Das Futur hängt die Endung an den ganzen Infinitiv: hablar + é. Unregelmäßige Stämme: tendr-, har-, podr-, querr-, vendr-, dir-, sabr-, pondr-, saldr-.", after=34),
    EX(("El próximo año viajaré a Venezuela.", "Nächstes Jahr werde ich nach Venezuela reisen."), ("Mañana lloverá.", "Morgen wird es regnen."), after=34),
], [10, 34], [
    Q("„Morgen werde ich arbeiten.“ (Plan)", ["Mañana voy a trabajar.", "Mañana voy trabajar.", "Mañana trabajaba."], 0),
    Q("Futur von „tener“, yo:", ["tendré", "teneré", "tuve"], 0),
    Q("„Wir werden reisen.“", ["Viajaremos.", "Viajamos ayer.", "Viajaramos."], 0),
    Q("Futur von „hacer“, él:", ["hará", "hacerá", "hizo"], 0),
    Q("Was ist im Alltag häufiger für Pläne?", ["ir a + Infinitiv", "Futur", "Imperfekt"], 0),
])

topic("befehl", "Befehlsform", "👉", 17,
      "Aufforderungen an tú (Freunde) und usted (höflich).", [
    TX("usted: -ar-Verben bekommen -e, -er/-ir-Verben -a, vom Stamm der Ich-Form: hablo → hable, tengo → tenga, salgo → salga."),
    EX(("Pare aquí, por favor.", "Halten Sie hier, bitte."), ("Siga derecho.", "Fahren Sie geradeaus."), ("Espere un momento.", "Warten Sie einen Moment.")),
    TX("tú: wie die er-Form der Gegenwart: habla, come, escribe. Unregelmäßig: ten, ven, ve, haz, pon, sal, di, sé.", after=24),
    TB(["Verb", "tú", "usted"], [("hablar", "habla", "hable"), ("esperar", "espera", "espere"), ("comer", "come", "coma"), ("tener", "ten", "tenga"), ("venir", "ven", "venga"),
        ("hacer", "haz", "haga"), ("ir", "ve", "vaya"), ("decir", "di", "diga")], speak=(1, 2), after=24),
    TX("Pronomen hängen sich hinten an, oft mit Akzent: llámame, escríbeme, espérame.", after=24),
    EX(("¡Llámame mañana!", "Ruf mich morgen an!"), ("¡Escríbeme!", "Schreib mir!"), after=24),
], [17, 24, 37], [
    Q("„Komm!“ (tú)", ["¡Ven!", "¡Viene!", "¡Venga tú!"], 0),
    Q("„Warten Sie!“ (usted)", ["¡Espere!", "¡Espera!", "¡Esperar!"], 0),
    Q("„Ruf mich an!“", ["¡Llámame!", "¡Me llama!", "¡Llama me!"], 0),
    Q("„Mach es!“ (tú)", ["¡Hazlo!", "¡Hácelo!", "¡Hago!"], 0),
    Q("„Sagen Sie mir …“ (usted)", ["Dígame …", "Dime …", "Decir me …"], 0),
])

topic("wunsch", "Wunschform (subjuntivo)", "🌠", 32,
      "Nach Wünschen und Hoffnungen steht eine eigene Verbform. Für den Anfang reichen drei Auslöser: ojalá, espero que und ¡que …!", [
    TX("Bildung: Ich-Form der Gegenwart, -o weg, dann die „falsche“ Endung: -ar → -e, -er/-ir → -a."),
    TB(["", "hablar", "tener", "ser", "ir"], [("yo", "hable", "tenga", "sea", "vaya"), ("tú", "hables", "tengas", "seas", "vayas"), ("él / ella / usted", "hable", "tenga", "sea", "vaya"),
        ("nosotros", "hablemos", "tengamos", "seamos", "vayamos"), ("ellos / ustedes", "hablen", "tengan", "sean", "vayan")], speak=(1, 2, 3, 4)),
    EX(("¡Ojalá haga sol!", "Hoffentlich scheint die Sonne!"), ("Espero que estés bien.", "Ich hoffe, es geht dir gut."), ("¡Que te mejores!", "Gute Besserung!"), ("¡Que tengas un buen día!", "Hab einen schönen Tag!")),
    TX("Viele Wünsche sind feste Wendungen. Lern sie als Ganzes: ¡Que te vaya bien!, ¡Que disfrutes!, ¡Que descanses!"),
    TX("Nach cuando, en cuanto und hasta que steht die Wunschform, wenn es um etwas Künftiges geht. Bei Gewohnheiten und in der Vergangenheit nicht.", after=43),
    TB(["Gewohnheit", "Zukunft", "Vergangenheit"], [("Cuando llego, …", "Cuando llegue, …", "Cuando llegué, …"), ("Cuando tengo tiempo, …", "Cuando tenga tiempo, …", "Cuando tuve tiempo, …")],
       speak=(0, 1, 2), after=43),
    EX(("¡Avísame cuando llegues!", "Sag Bescheid, wenn du ankommst!"), ("En cuanto pueda, te llamo.", "Sobald ich kann, rufe ich dich an."), ("Te espero hasta que vuelvas.", "Ich warte, bis du zurückkommst."), after=43),
    TX("Auch eine Bitte weitererzählen geht mit der Wunschform: Rosa dice que la llames. (Rosa sagt, du sollst sie anrufen.)", after=48),
], [32, 35, 43, 48], [
    Q("„Hoffentlich regnet es nicht!“", ["¡Ojalá no llueva!", "¡Ojalá no llueve!"], 0),
    Q("„Ich hoffe, es gefällt dir.“", ["Espero que te guste.", "Espero que te gusta."], 0),
    Q("Wunschform von „tener“, tú:", ["tengas", "tienes", "tenes"], 0),
    Q("„Gute Besserung!“", ["¡Que te mejores!", "¡Que te mejoras!"], 0),
    Q("Wunschform von „ir“, nosotros:", ["vayamos", "vamos", "íbamos"], 0),
])

topic("pronomen", "Pronomen: me, te, lo, le, se", "🧩", 8,
      "Kurze Wörter für „mich, dich, ihn, ihm“. Sie stehen vor dem Verb, beim Infinitiv und bei Befehlen hinten dran.", [
    TB(["", "Akkusativ (wen?)", "Dativ (wem?)"], [("mich / mir", "me", "me"), ("dich / dir", "te", "te"), ("ihn, sie, es / ihm, ihr", "lo, la", "le"),
        ("uns", "nos", "nos"), ("sie / ihnen", "los, las", "les")], speak=(1, 2), after=19),
    EX(("¿El pasaporte? Lo tengo.", "Der Pass? Ich habe ihn."), ("Le escribo a mi mamá.", "Ich schreibe meiner Mama."), ("Quiero comprarla.", "Ich will es kaufen."), after=19),
    TX("Zwei auf einmal: Dativ zuerst. Aus le + lo wird se lo: Se lo doy (ich gebe es ihm).", after=19),
    TX("gustar funktioniert umgekehrt: Das Ding gefällt mir. Me gusta el café, me gustan las arepas, ¿te gusta?, a Andrés le gusta. Genauso: me encanta."),
    TX("Auch me queda (es passt mir) und me duele (es tut mir weh) funktionieren so: Me duelen los pies.", after=22),
], [8, 19, 22], [
    Q("„Die Tickets? Ich habe sie.“", ["¿Los boletos? Los tengo.", "¿Los boletos? Les tengo.", "¿Los boletos? Lo tengo."], 0),
    Q("„Ich schreibe ihm.“", ["Le escribo.", "Lo escribo.", "Me escribo."], 0, "Wem? → le"),
    Q("„Ich mag Arepas.“", ["Me gustan las arepas.", "Me gusta las arepas.", "Yo gusto las arepas."], 0),
    Q("„Ich gebe es ihm.“", ["Se lo doy.", "Le lo doy.", "Lo le doy."], 0),
    Q("„Andrés mag Baseball.“", ["A Andrés le gusta el béisbol.", "Andrés gusta el béisbol.", "A Andrés lo gusta el béisbol."], 0),
])

topic("praepositionen", "Präpositionen: a, en, de, por, para", "🔀", 10,
      "Kleine Wörter, große Wirkung. Die fünf wichtigsten im Überblick.", [
    TB(["", "wofür", "Beispiel"], [("a", "Richtung, Uhrzeit", "Voy a Caracas. A las ocho."),
        ("en", "Ort, Monat", "Estoy en casa. Vivo en Viena."), ("de", "Herkunft, Besitz, Material", "Soy de Viena. La casa de Rosa. De queso.")], speak=(2,)),
    EX(("Voy a la playa.", "Ich fahre an den Strand."), ("Una arepa de queso.", "Eine Käse-Arepa.")),
    TX("Das „persönliche a“: Wenn eine Person das Objekt ist, steht a davor: Visito a mi familia. Conozco a Andrés. Bei Dingen nicht: Visito Mérida.", after=15),
    TX("Mit Verkehrsmitteln en, ohne Artikel: en bus, en taxi, en carro. Aber zu Fuß: a pie.", after=17),
    TB(["", "wofür", "Beispiel"], [("para", "Ziel, Empfänger, Zweck, Frist", "Para Mérida. Para ti. Para aprender."),
        ("por", "Weg, Mittel, Grund, Tageszeit, Preis", "Por el centro. Por WhatsApp. Gracias por todo. Por la tarde.")], speak=(2,), after=24),
    EX(("Un boleto para Mérida.", "Ein Ticket nach Mérida."), ("Te llamo por la noche.", "Ich ruf dich am Abend an."), after=24),
], [6, 10, 17], [
    Q("„Ich besuche meine Familie.“", ["Visito a mi familia.", "Visito mi familia.", "Visito en mi familia."], 0, "Persönliches a."),
    Q("„Mit dem Bus.“", ["En bus.", "Con el bus.", "Por bus."], 0),
    Q("„Danke für alles.“", ["Gracias por todo.", "Gracias para todo."], 0),
    Q("„Ein Geschenk für dich.“", ["Un regalo para ti.", "Un regalo por ti."], 0),
    Q("„Im Mai.“", ["En mayo.", "A mayo.", "De mayo."], 0),
])

topic("fragen", "Fragewörter", "❓", 7,
      "Fragewörter haben immer einen Akzent. Fragen beginnen mit ¿ und enden mit ?.", [
    TB(["Spanisch", "Deutsch", "Beispiel"], [("¿qué?", "was?", "¿Qué haces?"), ("¿quién?", "wer?", "¿Quién habla?"), ("¿dónde?", "wo?", "¿Dónde vives?"), ("¿adónde?", "wohin?", "¿Adónde vas?"),
        ("¿de dónde?", "woher?", "¿De dónde eres?"), ("¿cuándo?", "wann?", "¿Cuándo es tu cumpleaños?"), ("¿cómo?", "wie?", "¿Cómo estás?"), ("¿cuánto?", "wie viel?", "¿Cuánto cuesta?"),
        ("¿por qué?", "warum?", "¿Por qué estudias español?"), ("¿cuál?", "welcher?", "¿Cuál es tu número?")], speak=(2,)),
    TX("Antwort auf ¿por qué? ist porque (weil), zusammengeschrieben und ohne Akzent."),
    TX("Ja-Nein-Fragen haben oft die Wortstellung eines Aussagesatzes. Die Frage hört man nur an der Satzmelodie: ¿Tienes hermanos?"),
], [2, 7, 12], [
    Q("„Woher bist du?“", ["¿De dónde eres?", "¿Dónde eres?", "¿Adónde eres?"], 0),
    Q("„Wohin gehst du?“", ["¿Adónde vas?", "¿Dónde vas?", "¿Cuándo vas?"], 0),
    Q("„Warum?“ – „Weil …“", ["¿Por qué? – Porque …", "¿Porque? – Por qué …"], 0),
    Q("„Wie viel kostet das?“", ["¿Cuánto cuesta?", "¿Cuándo cuesta?", "¿Cómo cuesta?"], 0),
    Q("„Welche ist deine Nummer?“", ["¿Cuál es tu número?", "¿Qué es tu número?"], 0, "Bei Auswahl aus mehreren: cuál."),
])

topic("vergleich", "Vergleichen und Steigern", "📏", 27,
      "Mehr, weniger, genauso, am meisten.", [
    TB(["", "Spanisch", "Beispiel"], [("größer als", "más … que", "Caracas es más grande que Acarigua."), ("kleiner als", "menos … que", "Es menos caro que el taxi."),
        ("so … wie", "tan … como", "No es tan difícil como el ruso.")], speak=(2,)),
    TX("Unregelmäßig: bueno → mejor (besser), malo → peor (schlechter), el mejor (der beste)."),
    TB(["", "Spanisch", "Beispiel"], [("der/die … -ste", "el/la más …", "Es la cascada más alta del mundo."), ("sehr, super", "-ísimo", "La playa es bonitísima.")], speak=(2,), after=38),
    TX("Bei -ísimo fällt der Endvokal weg: alto → altísimo, rico → riquísimo (c → qu), largo → larguísimo (g → gu).", after=38),
], [27, 38], [
    Q("„Mérida ist schöner als Caracas.“", ["Mérida es más bonita que Caracas.", "Mérida es más bonita como Caracas."], 0),
    Q("„Der Kaffee hier ist besser.“", ["El café aquí es mejor.", "El café aquí es más bueno que."], 0),
    Q("„So groß wie ich.“", ["tan alto como yo", "tan alto que yo", "más alto como yo"], 0),
    Q("„Superlecker“", ["riquísimo", "ricoísimo", "ricísimo"], 0),
    Q("„Der höchste Wasserfall der Welt“", ["la cascada más alta del mundo", "la cascada más alta en el mundo de", "la más cascada alta"], 0),
])

topic("gerundium", "Gerade jetzt: estar + -ando", "⏳", 21,
      "Was gerade in diesem Moment passiert.", [
    TB(["Verb", "Gerundium", "Beispiel"], [("hablar", "hablando", "Estoy hablando por teléfono."), ("comer", "comiendo", "Estamos comiendo."), ("vivir", "viviendo", "Ahora estoy viviendo en Viena."),
        ("leer", "leyendo", "Está leyendo un libro."), ("dormir", "durmiendo", "Andrés está durmiendo."), ("decir", "diciendo", "¿Qué estás diciendo?")], speak=(2,)),
    TX("Bildung: -ar → -ando, -er/-ir → -iendo. Ein paar ändern den Stamm wie im Indefinido: dormir → durmiendo, pedir → pidiendo, decir → diciendo."),
    TX("Nur für das, was gerade läuft. Für Gewohnheiten die normale Gegenwart: Trabajo en un banco (immer), Estoy trabajando (gerade jetzt)."),
], [21], [
    Q("„Ich esse gerade.“", ["Estoy comiendo.", "Estoy comando.", "Soy comiendo."], 0),
    Q("Gerundium von „dormir“:", ["durmiendo", "dormiendo", "duermiendo"], 0),
    Q("„Was machst du gerade?“", ["¿Qué estás haciendo?", "¿Qué eres haciendo?", "¿Qué haces haciendo?"], 0),
    Q("Gerundium von „leer“:", ["leyendo", "leiendo", "leendo"], 0),
    Q("„Ich arbeite (immer) in einer Bank.“", ["Trabajo en un banco.", "Estoy trabajando en un banco siempre."], 0),
])

topic("konditional", "Möglichkeitsform (würde)", "🎩", 44,
      "Mit der Möglichkeitsform bittest du höflich, gibst Ratschläge und träumst: Ich würde …, könnten Sie …?", [
    TX("Bildung: an den ganzen Infinitiv kommen die Endungen -ía, -ías, -ía, -íamos, -ían. Gleich für alle Verben."),
    TB(["", "hablar", "comer", "vivir"], [("yo", "hablaría", "comería", "viviría"), ("tú", "hablarías", "comerías", "vivirías"), ("él / ella / usted", "hablaría", "comería", "viviría"),
        ("nosotros", "hablaríamos", "comeríamos", "viviríamos"), ("ellos / ustedes", "hablarían", "comerían", "vivirían")], speak=(1, 2, 3)),
    TX("Unregelmäßig sind genau die Stämme aus dem Futur: poder → podría, tener → tendría, hacer → haría, decir → diría, querer → querría, salir → saldría, venir → vendría, saber → sabría, poner → pondría."),
    EX(("¿Podría ayudarme, por favor?", "Könnten Sie mir bitte helfen?"), ("Me gustaría reservar una habitación.", "Ich würde gern ein Zimmer reservieren."),
       ("¿Sería posible llegar más tarde?", "Wäre es möglich, später anzukommen?"), ("Yo que tú, iría al médico.", "Ich an deiner Stelle würde zum Arzt gehen.")),
    TX("Venezolanische Höflichkeit ohne Konditional: ¿Será que me puedes ayudar? Klingt genauso freundlich."),
], [44], [
    Q("„Könnten Sie mir helfen?“", ["¿Podría ayudarme?", "¿Podería ayudarme?", "¿Pudiera ayudarme?"], 0, "poder → podr- + ía"),
    Q("„Ich hätte mehr Zeit.“", ["Tendría más tiempo.", "Tenería más tiempo.", "Tenía más tiempo."], 0, "tener → tendr-"),
    Q("„Was würdest du tun?“", ["¿Qué harías?", "¿Qué hacerías?", "¿Qué hacías?"], 0, "hacer → har-"),
    Q("„Wir würden gern kommen.“", ["Nos gustaría venir.", "Nos gustaríamos venir.", "Gustaríamos venir."], 0, "gustar richtet sich nach dem, was gefällt."),
    Q("„Ich an deiner Stelle würde nicht fahren.“", ["Yo que tú, no iría.", "Yo que tú, no iré.", "Yo que tú, no voy a ir nunca."], 0),
])

topic("relativ", "Relativsätze: que, donde, lo que", "🔗", 45,
      "Mit einem Relativsatz beschreibst du Personen, Dinge und Orte genauer: die Frau, die …, das Dorf, wo …", [
    TB(["Wort", "Wofür", "Beispiel"], [("que", "Personen und Dinge", "la señora que vende arepas"), ("donde", "Orte", "el pueblo donde nació"), ("lo que", "das, was", "lo que más me gusta")], speak=(2,)),
    TX("Anders als im Deutschen ändert sich que nicht: der, die, das, den, dem heißen alle que. Und das Verb steht nicht am Ende."),
    EX(("El chamo que está a la derecha es mi primo.", "Der Typ, der rechts steht, ist mein Cousin."), ("El libro que me regalaste es muy bueno.", "Das Buch, das du mir geschenkt hast, ist sehr gut."),
       ("Esta es la casa donde vivo.", "Das ist das Haus, wo ich wohne."), ("No entiendo lo que dices.", "Ich verstehe nicht, was du sagst.")),
    TX("Mit Artikel betont man, wer gemeint ist: el que, la que (der/die, welcher/welche): Es el tío Ramón, el que hace el mejor queso."),
    TX("Zum Umschreiben eines fehlenden Wortes: Es una cosa que sirve para … / Es un lugar donde … / Es una persona que …", after=41),
], [41, 45], [
    Q("„Die Frau, die Arepas verkauft“", ["la señora que vende arepas", "la señora quien vende arepas", "la señora donde vende arepas"], 0),
    Q("„Das Dorf, wo sie geboren wurde“", ["el pueblo donde nació", "el pueblo que nació", "el pueblo lo que nació"], 0),
    Q("„Was mir am besten gefällt …“", ["Lo que más me gusta …", "Que más me gusta …", "Lo cual más me gusta …"], 0),
    Q("„Das Buch, das du mir geschenkt hast“", ["el libro que me regalaste", "el libro que me regalaste lo", "el libro lo que me regalaste"], 0),
    Q("„Alles, was du brauchst“", ["todo lo que necesitas", "todo que necesitas", "todo lo necesitas"], 0),
])

topic("verbgruppen", "Verbgruppen: acabar de, volver a, seguir …", "🔄", 46,
      "Viele deutsche Wörter wie gerade, wieder, immer noch oder aufhören drückt das Spanische mit einem Hilfsverb aus.", [
    TB(["Spanisch", "Bedeutung", "Beispiel"], [("acabar de + Infinitiv", "gerade eben", "Acabo de llegar."), ("volver a + Infinitiv", "wieder", "Volví a llamar."),
        ("seguir + -ando/-iendo", "immer noch", "Sigo esperando."), ("dejar de + Infinitiv", "aufhören", "Dejé de fumar."), ("empezar a + Infinitiv", "anfangen", "Empecé a correr."),
        ("estar a punto de + Infinitiv", "kurz davor sein", "Estoy a punto de salir.")], speak=(2,)),
    TX("Das erste Verb wird ganz normal gebeugt, in jeder Zeit: Acabamos de comer. Volvió a llover. Seguía lloviendo."),
    TX("Die kleinen Wörter sind fest: acabar de, volver a, dejar de, empezar a. Nur seguir steht ohne Präposition, dafür mit der -ando-Form."),
    EX(("Rosa sigue viviendo en Acarigua.", "Rosa wohnt immer noch in Acarigua."), ("Quiero volver a ir a Venezuela.", "Ich will wieder nach Venezuela fahren."),
       ("Dejó de llover.", "Es hat aufgehört zu regnen.")),
], [46], [
    Q("„Ich bin gerade angekommen.“", ["Acabo de llegar.", "Acabo a llegar.", "Acabo llegando."], 0),
    Q("„Es regnet immer noch.“", ["Sigue lloviendo.", "Sigue a llover.", "Sigue de llover."], 0),
    Q("„Ich habe nochmal angerufen.“", ["Volví a llamar.", "Volví de llamar.", "Volví llamando."], 0),
    Q("„Sie hat aufgehört zu rauchen.“", ["Dejó de fumar.", "Dejó a fumar.", "Dejó fumando."], 0),
    Q("„Der Film fängt gleich an.“", ["La película está a punto de empezar.", "La película acaba de empezar.", "La película sigue empezando."], 0),
])

topic("zufall", "Missgeschicke: se me olvidó", "🙈", 47,
      "Wenn einem etwas passiert, ohne dass man es wollte, sagt man: Es hat sich mir … Das Ding ist das Subjekt.", [
    TB(["Wem?", "Ein Ding", "Mehrere Dinge"], [("mir", "se me cayó", "se me cayeron"), ("dir", "se te cayó", "se te cayeron"), ("ihm, ihr, Ihnen", "se le cayó", "se le cayeron"),
        ("uns", "se nos cayó", "se nos cayeron"), ("ihnen, euch", "se les cayó", "se les cayeron")], speak=(1, 2)),
    TX("Reihenfolge: se + me/te/le/nos/les + Verb. Das Verb richtet sich nach dem Ding, nicht nach der Person: Se me cayó el vaso. Se me cayeron las llaves."),
    EX(("Se me olvidó.", "Ich habe es vergessen."), ("Se me perdió la cartera.", "Ich habe die Geldbörse verloren."), ("Se nos acabó el dinero.", "Uns ist das Geld ausgegangen."),
       ("Se me quedó el paraguas en el autobús.", "Ich habe den Schirm im Bus liegen lassen.")),
    TX("Ohne Person: Se fue la luz (Stromausfall), Se dañó la nevera (der Kühlschrank ist kaputt, Venezuela)."),
], [47], [
    Q("„Mir sind die Schlüssel runtergefallen.“", ["Se me cayeron las llaves.", "Se me cayó las llaves.", "Me se cayeron las llaves."], 0, "Mehrere Schlüssel: cayeron. Und immer se vor me."),
    Q("„Hast du es vergessen?“", ["¿Se te olvidó?", "¿Te se olvidó?", "¿Se olvidaste?"], 0),
    Q("„Ihm ist das Handy kaputtgegangen.“", ["Se le rompió el teléfono.", "Se lo rompió el teléfono.", "Se me rompió el teléfono a él."], 0),
    Q("„Der Strom ist weg!“", ["¡Se fue la luz!", "¡Se cayó la luz!", "¡Se me rompió la luz!"], 0),
    Q("„Uns ist das Geld ausgegangen.“", ["Se nos acabó el dinero.", "Se nos acabamos el dinero.", "Nos se acabó el dinero."], 0),
])

topic("rede", "Weitererzählen: me dijo que …", "🗣️", 48,
      "Was jemand gesagt oder gefragt hat, gibst du mit dice que, dijo que oder preguntó si weiter.", [
    TB(["Gesagt", "Er sagt, dass …", "Er hat gesagt, dass …"], [("Estoy cansado.", "dice que está cansado", "dijo que estaba cansado"), ("Tengo hambre.", "dice que tiene hambre", "dijo que tenía hambre"),
        ("Voy a llamar.", "dice que va a llamar", "dijo que iba a llamar"), ("¿Quieres café?", "pregunta si quiero café", "preguntó si quería café")], speak=(1, 2)),
    TX("Nach dice que bleibt die Zeit gleich. Nach dijo que rückt die Gegenwart ins Imperfekt: está → estaba, va a → iba a."),
    TX("Ja-Nein-Fragen mit si (ob, ohne Akzent): Me preguntó si quería café. Andere Fragen behalten ihr Fragewort: Me preguntó dónde vivía."),
    EX(("Andrés me dijo que venía el sábado.", "Andrés hat mir gesagt, dass er am Samstag kommt."), ("Valentina dice que te manda saludos.", "Valentina lässt dich grüßen."),
       ("Me contó que vivía en España.", "Er hat mir erzählt, dass er in Spanien gewohnt hat.")),
    TX("Im Alltag bleibt nach dijo que oft die Gegenwart, wenn es noch stimmt: Me dijo que viene mañana. Auch das ist richtig."),
], [48], [
    Q("„Er hat gesagt, dass er müde ist.“", ["Dijo que estaba cansado.", "Dijo que esté cansado.", "Dijo si estaba cansado."], 0),
    Q("„Sie hat mich gefragt, ob ich Kaffee will.“", ["Me preguntó si quería café.", "Me preguntó que quería café.", "Me preguntó sí quería café."], 0, "si = ob, ohne Akzent"),
    Q("„Er hat gesagt, dass es regnen wird.“", ["Dijo que iba a llover.", "Dijo que fue a llover.", "Dijo que vaya a llover."], 0),
    Q("„Rosa sagt, dass sie Hunger hat.“", ["Rosa dice que tiene hambre.", "Rosa dice que tenía hambre.", "Rosa dijo si tiene hambre."], 0),
    Q("„Er hat mich gefragt, wo ich wohne.“", ["Me preguntó dónde vivía.", "Me preguntó si dónde vivía.", "Me preguntó que vivía."], 0),
])

topic("vosotros", "vosotros verstehen (Spanien)", "🇪🇸", 16,
      "In Spanien sagt man zu mehreren Freunden vosotros, in Lateinamerika immer ustedes. Du sprichst weiter ustedes und lernst vosotros nur zu erkennen.", [
    TX("Erkennungszeichen: Endungen auf -áis, -éis, -ís und das kleine Wort os (euch). Gemeint ist immer „ihr“ oder „euch“."),
    TB(["", "Spanien (vosotros)", "Lateinamerika (ustedes)"], [("hablar", "habláis", "hablan"), ("comer", "coméis", "comen"), ("vivir", "vivís", "viven"),
        ("ser", "sois", "son"), ("ir", "vais", "van"), ("euch", "os", "les, los, las")], speak=(1, 2)),
    EX(("¿De dónde sois?", "Woher seid ihr?"), ("¿Vais a la playa?", "Fahrt ihr an den Strand?"), ("Os espero aquí.", "Ich warte hier auf euch.")),
    TX("Befehl an mehrere: Aus dem r des Infinitivs wird ein d: ¡Venid! ¡Mirad! ¡Comed! In Lateinamerika: ¡Vengan! ¡Miren! ¡Coman!", after=24),
    TX("Vergangenheit: -asteis und -isteis: ¿Llegasteis bien? ¿Qué hicisteis? In Lateinamerika: ¿Llegaron bien? ¿Qué hicieron?", after=25),
    TX("Imperfekt: -abais und -íais: ¿Dónde vivíais antes? In Lateinamerika: ¿Dónde vivían antes?", after=26),
    TX("Wunschform: -éis und -áis: ¡Que tengáis buen viaje! In Lateinamerika: ¡Que tengan buen viaje!", after=32),
    TX("Futur: -éis: ¿Vendréis en verano? In Lateinamerika: ¿Vendrán en verano?", after=34),
    TX("Möglichkeitsform: -íais: ¿Podríais ayudarme? In Lateinamerika: ¿Podrían ayudarme?", after=44),
    TX("In den Verbtabellen steht vosotros als graue Zeile. Der Konjugationstrainer fragt es nie ab."),
], [16, 24, 25, 26, 32, 34, 44], [
    Q("Pablo fragt: „¿Tenéis hambre?“ Wen meint er?", ["Euch, mehrere Leute", "Dich allein", "Sich selbst"], 0, "-éis = ihr."),
    Q("Wie sagst du das in Lateinamerika: „¿Sois de Austria?“", ["¿Son de Austria?", "¿Eres de Austria?", "¿Somos de Austria?"], 0, "sois → son (ustedes)."),
    Q("„¡Venid a cenar!“ heißt …", ["Kommt zum Abendessen!", "Komm zum Abendessen!", "Wir kommen zum Abendessen!"], 0, "Befehl an mehrere: -d."),
    Q("Was bedeutet „os“ in „Os espero“?", ["euch", "uns", "dich"], 0),
    Q("„¿Llegasteis bien?“ auf lateinamerikanisch:", ["¿Llegaron bien?", "¿Llegaste bien?", "¿Llegamos bien?"], 0, "-asteis → -aron."),
])

OUT.parent.mkdir(parents=True, exist_ok=True)
OUT.write_text(json.dumps(TOPICS, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
print("geschrieben:", OUT, len(TOPICS), "Themen")
