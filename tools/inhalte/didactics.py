"""Ergänzt die Lektionen um Kontext-Lernen und Mustererkennung (nach lessons2/lessons3 ausführen)."""
import json, sys, copy, pathlib
d = pathlib.Path(sys.argv[1])

def DI(examples, q, options, answer, expl=""):
    return {"type":"discover","examples":[{"es":a,"de":b} for a,b in examples],"question":q,"options":options,"answer":answer,"explanation":expl}
def PA(title, formula, es, de, slots, count=5):
    return {"type":"pattern","title":title,"formula":formula,"es":es,"de":de,
            "slots":{k:[{"es":a,"de":b} for a,b in v] for k,v in slots.items()},"count":count}
def SP(situation, checks, example):
    return {"type":"speak","situation":situation,"checks":[{"label":l,"keywords":k} for l,k in checks],"example":example}

def GR(title, header, rows, note="", speak=None):
    d={"type":"grammar","title":title,"header":header,"rows":[list(r) for r in rows]}
    if note: d["note"]=note
    if speak is not None: d["speak"]=speak
    return d

GRAMMAR = {
 "l02": [("practice","¿De dónde es?",GR("Das Verb ser (sein)",["Spanisch","Deutsch"],
    [("soy","ich bin"),("eres","du bist"),("es","er, sie ist"),("somos","wir sind"),("son","sie sind")],
    "Mit ser sagst du, wer du bist und woher du kommst: Soy de Austria. Soy austriaco."))],
 "l03": [("practice","Quiero un jugo y una empanada de queso.",GR("Ein und der",["männlich","weiblich"],
    [("un café","una empanada"),("el café","la empanada"),("un jugo","una arepa"),("el jugo","la arepa")],
    "Wörter auf -a sind meist weiblich (una, la), die meisten anderen männlich (un, el).",[0,1]))],
 "l04": [("practice","No, no tengo hijos.",GR("Das Verb tener (haben)",["Spanisch","Deutsch"],
    [("tengo","ich habe"),("tienes","du hast"),("tiene","er, sie hat"),("tenemos","wir haben"),("tienen","sie haben")],
    "Nach no tengo fällt un oder una meist weg: No tengo hermanos.")),
    ("practice","Mis padres son de Acarigua.",GR("Mein und dein",["eins","mehrere","Deutsch"],
    [("mi hermano","mis hermanos","mein Bruder, meine Geschwister"),("tu hermana","tus hermanas","deine Schwester, deine Schwestern")],
    "Bei mehreren kommt einfach ein s dazu: mi wird zu mis, tu zu tus.",[0,1]))],
 "l06": [("practice","No, está cerca.",GR("ser oder estar?",["Beispiel","Warum?"],
    [("Soy de Austria.","ser: Herkunft"),("Soy ingeniero.","ser: Beruf"),("Es venezolana.","ser: Nationalität"),
     ("Estoy en Viena.","estar: wo ich gerade bin"),("Estoy bien.","estar: wie es mir geht"),("El baño está aquí.","estar: wo etwas ist")],
    "Faustregel: ser sagt, wer oder was jemand ist. estar sagt, wo und wie es gerade ist."))],
 "l07": [("practice","¿Vives aquí?",GR("Verben auf -ar und -ir",["","trabajar","vivir"],
    [("yo","trabajo","vivo"),("tú","trabajas","vives"),("él, ella","trabaja","vive"),("nosotros","trabajamos","vivimos"),("ellos","trabajan","viven")],
    "Das Muster gilt für fast alle Verben: hablar wie trabajar, escribir wie vivir.",[1,2]))],
 "l08": [("practice","¡Me encantan las arepas!",GR("Das Verb gustar",["Spanisch","Deutsch"],
    [("me gusta","ich mag"),("te gusta","du magst"),("le gusta","er, sie mag"),("nos gusta","wir mögen"),("les gusta","sie mögen")],
    "gusta bei einem Ding oder einem Verb (me gusta bailar), gustan bei mehreren Dingen (me gustan las arepas)."))],
}

def text(st):
    if st["type"]=="explain": return " ".join(x.get("de") or x.get("es") for x in st["segments"])
    return st.get("es","")
def idx(steps, typ, contains):
    for i,st in enumerate(steps):
        if st["type"]==typ and contains in text(st): return i
    raise SystemExit(f"Anker nicht gefunden: {typ} '{contains}'")
def first(steps, typ):
    return next(i for i,st in enumerate(steps) if st["type"]==typ)

PLACES=[("México","Mexiko"),("Colombia","Kolumbien"),("Austria","Österreich"),("Venezuela","Venezuela"),("Alemania","Deutschland"),("Lima","Lima")]

spec = {
"l01": dict(
  before=[("explain","Und wie fragst du nach dem Namen?",
    DI([("¿Cómo estás?","Wie geht's dir?"),("¿Cómo te llamas?","Wie heißt du?")],
       "Welches Wort steckt in beiden Fragen? Und was heißt es wohl?",["cómo: wie","qué: was","tú: du"],0,
       "Mit ¿Cómo …? fragst du nach dem Wie. Das brauchst du ständig."))],
  after=[],
  patterns_before_respond=[PA("Begrüßen und fragen","¡Gruß, Name! + Frage",
    "¡{greet}, {name}! {q}","{greet}, {name}! {q}",
    {"greet":[("Hola","Hallo"),("Buenos días","Guten Morgen"),("Buenas tardes","Guten Tag"),("Buenas noches","Guten Abend")],
     "name":[("Carmen","Carmen"),("Andrés","Andrés"),("Ana","Ana"),("Lukas","Lukas")],
     "q":[("¿Cómo estás?","Wie geht's dir?"),("¿Qué tal?","Wie läuft's?"),("¿Cómo te llamas?","Wie heißt du?")]})],
  speak=SP("Carmen ist neu in der Nachbarschaft. Begrüße sie, stell dich vor und frag nach ihr. Sprich ruhig mehrere Sätze nacheinander.",
    [("Begrüßen",["hola","buenos dias","buenas tardes","buenas noches","buenas"]),("Deinen Namen sagen",["me llamo","soy"]),
     ("Nach ihr fragen",["como estas","que tal","como te llamas","y tu"]),("Freut mich",["mucho gusto","igualmente"])],
    "¡Hola! Me llamo Lukas. Mucho gusto. ¿Cómo te llamas? ¿Qué tal?")),
"l02": dict(
  before=[("explain","Er ist? Sie ist? Ganz einfach",
    DI([("Soy de Austria.","Ich bin aus Österreich."),("Eres de México.","Du bist aus Mexiko."),("Es de Lima.","Er ist aus Lima.")],
       "Was ändert sich von Satz zu Satz?",["Nur das Verb: soy, eres, es","Das Wort de","Gar nichts"],0,
       "Das Muster bleibt gleich: Verb + de + Ort. Nur das Verb passt sich an: soy (ich), eres (du), es (er, sie).")),
    ("explain","Andrés sagt auch:",
    DI([("Andrés: Soy venezolano.","Andrés: Ich bin Venezolaner."),("Daniela: Soy venezolana.","Daniela: Ich bin Venezolanerin."),
        ("Lukas: Soy austriaco.","Lukas: Ich bin Österreicher."),("Ana: Soy austriaca.","Ana: Ich bin Österreicherin.")],
       "Was fällt dir auf?",["Männer enden auf -o, Frauen auf -a","Frauen enden auf -o","Das hängt vom Land ab"],0))],
  after=[("practice","¿De dónde es?",PA("Wer kommt woher?","soy / eres / es + de + Ort",
    "{subj} de {place}.","{subj} aus {place}.",
    {"subj":[("Soy","Ich bin"),("Eres","Du bist"),("Andrés es","Andrés ist"),("Carmen es","Carmen ist")],"place":PLACES},6)),
    ("practice","¿Eres de México? No, soy de Venezuela.",PA("Nein sagen","no + Verb + de + Ort",
    "{subj} de {place}.","{subj} aus {place}.",
    {"subj":[("No soy","Ich bin nicht"),("No eres","Du bist nicht"),("Andrés no es","Andrés ist nicht"),("Valentina no es","Valentina ist nicht")],"place":PLACES}))],
  speak=SP("Du sitzt im Bus neben Valentina. Stell dich vor, sag woher du kommst und frag sie dasselbe.",
    [("Name",["me llamo","soy"]),("Herkunft",["soy de"]),("Nationalität",["austriaco","austriaca","aleman","alemana","venezolano","venezolana"]),
     ("Zurückfragen",["de donde eres","y tu","eres de"])],
    "Hola, me llamo Lukas. Soy de Austria, soy austriaco. ¿Y tú? ¿De dónde eres?")),
"l03": dict(
  before=[("explain","Café ist männlich",
    DI([("un café","ein Kaffee"),("un jugo","ein Saft"),("una empanada","eine Empanada"),("una arepa","eine Arepa")],
       "Wann steht una statt un?",["Bei weiblichen Wörtern, oft auf -a","Bei allem zum Essen","Bei langen Wörtern"],0,
       "Wörter auf -a sind meist weiblich: una. Die meisten anderen sind männlich: un."))],
  after=[("practice","Quiero un jugo y una empanada de queso.",PA("Bestellen","Quiero + Getränk + con/sin … + y + Essen",
    "Quiero {drink} {mod} y {food}, por favor.","Ich möchte {drink} {mod} und {food}, bitte.",
    {"drink":[("un café","einen Kaffee"),("un té","einen Tee")],"mod":[("con leche","mit Milch"),("sin azúcar","ohne Zucker")],
     "food":[("una empanada de queso","eine Empanada mit Käse"),("una empanada de pollo","eine Empanada mit Hähnchen"),("una empanada de carne","eine Empanada mit Fleisch")]})),
    ("practice","¿Me da una empanada de queso, por favor?",PA("Höflich bestellen","¿Me da + Ding, por favor?",
    "¿Me da {item}, por favor?","Bekomme ich {item}, bitte?",
    {"item":[("un café con leche","einen Kaffee mit Milch"),("un té sin azúcar","einen Tee ohne Zucker"),("un jugo","einen Saft"),
             ("una empanada de pollo","eine Empanada mit Hähnchen"),("la cuenta","die Rechnung")]},4))],
  speak=SP("Du bist im Café. Bestell ein Getränk und etwas zu essen, frag nach dem Preis und bedank dich.",
    [("Grüßen",["buenos dias","buenas","hola"]),("Bestellen",["quiero","me da"]),("Mit oder ohne",["con","sin","de"]),
     ("Nach dem Preis fragen",["cuanto es","cuanto cuesta","la cuenta"]),("Danke sagen",["gracias"])],
    "¡Buenos días! Quiero un café con leche y una empanada de queso, por favor. ¿Cuánto es? ¡Gracias!")),
"l04": dict(
  before=[("explain","Mehrere? Dann kommt ein S dazu.",
    DI([("mi hermano","mein Bruder"),("mis hermanos","meine Geschwister"),("mi hija","meine Tochter"),("mis hijos","meine Kinder")],
       "Wann sagt man mis statt mi?",["Wenn es mehrere sind","Bei Frauen","Bei Kindern"],0))],
  after=[("practice","¿Cómo se llama tu hermano?",PA("Nach Namen fragen","¿Cómo se llama + tu …?",
    "¿Cómo se llama {fam}?","Wie heißt {fam}?",
    {"fam":[("tu hermano","dein Bruder"),("tu hermana","deine Schwester"),("tu papá","dein Vater"),("tu mamá","deine Mutter"),
            ("tu esposa","deine Frau"),("tu hijo","dein Sohn"),("tu hija","deine Tochter")]},4)),
    ("practice","No, no tengo hijos.",PA("Was hast du?","tengo / tienes + un/una + Familie",
    "{v} {obj}.","{v} {obj}.",
    {"v":[("Tengo","Ich habe"),("Tienes","Du hast")],
     "obj":[("un hermano","einen Bruder"),("una hermana","eine Schwester"),("un hijo","einen Sohn"),("una hija","eine Tochter")]})),
    ("practice","Mi esposa es de Venezuela.",PA("Familie und Herkunft","Familie + es de + Ort (aus Lektion 2)",
    "{fam} es de {place}.","{fam} ist aus {place}.",
    {"fam":[("mi esposa","meine Frau"),("mi hermano","mein Bruder"),("mi mamá","meine Mutter"),("mi papá","mein Vater")],"place":PLACES},4))],
  speak=SP("Zeig Andrés ein Foto von deiner Familie und erzähl dazu.",
    [("Geschwister",["hermano","hermana","hermanos"]),("Eltern",["papa","mama","padres"]),("Namen",["se llama"]),
     ("Partner oder Kinder",["esposa","esposo","hijo","hija","hijos","casado","casada"]),("Herkunft",["es de","son de"])],
    "Mira, esta es mi familia. Tengo una hermana, se llama Eva. Mis padres son de Viena. Estoy casado y mi esposa es de Venezuela.")),
"l05": dict(
  before=[("explain","Mehr als eins? Dann gibt's ein S",
    DI([("un café","ein Kaffee"),("dos cafés","zwei Kaffee"),("una empanada","eine Empanada"),("tres empanadas","drei Empanadas")],
       "Wie bildet man die Mehrzahl?",["Mit einem -s am Ende","Mit los davor","Gar nicht"],0))],
  after=[("practice","Cuatro empanadas, por favor.",PA("Mehrere bestellen","Zahl + Ding mit -s",
    "{num} {item}, por favor.","{num} {item}, bitte.",
    {"num":[("dos","zwei"),("tres","drei"),("cuatro","vier"),("cinco","fünf"),("seis","sechs")],
     "item":[("cafés","Kaffee"),("empanadas","Empanadas"),("jugos","Säfte"),("arepas","Arepas")]})),
    ("practice","Mi hermano tiene veintiocho años.",PA("Wie alt?","Person + tiene + Zahl + años (Familie aus Lektion 4)",
    "{person} tiene {age} años.","{person} ist {age} Jahre alt.",
    {"person":[("mi mamá","meine Mutter"),("mi papá","mein Vater"),("mi hermano","mein Bruder"),("mi hermana","meine Schwester"),("Andrés","Andrés")],
     "age":[("treinta y dos","zweiunddreißig"),("cuarenta y cinco","fünfundvierzig"),("cincuenta","fünfzig"),("veintiocho","achtundzwanzig"),("sesenta y tres","dreiundsechzig")]})),
    ("practice","Cuestan quince pesos.",PA("Preise","Ding + cuesta + Zahl + pesos",
    "{item} cuesta {price} pesos.","{item} kostet {price} Pesos.",
    {"item":[("el café","der Kaffee"),("la empanada","die Empanada"),("el jugo","der Saft"),("la arepa","die Arepa")],
     "price":[("diez","zehn"),("quince","fünfzehn"),("veinte","zwanzig"),("treinta","dreißig"),("cincuenta","fünfzig")]},4))],
  speak=SP("Am Markt plauderst du mit der Verkäuferin. Sag, wie alt du bist und wie viele Geschwister du hast. Dann frag nach Preisen.",
    [("Dein Alter",["anos"]),("Deine Familie",["tengo","hermanos","hijos"]),("Nach dem Preis fragen",["cuanto cuesta","cuanto cuestan","cuanto es"]),
     ("Auf den Preis reagieren",["que caro","que barato"])],
    "Tengo cuarenta años y tengo dos hermanos. ¿Cuánto cuestan los mangos? ¡Qué caro!")),
"l06": dict(
  before=[("explain","Heute bist du in der Stadt unterwegs!",
    DI([("Andrés es de Venezuela.","Andrés ist aus Venezuela."),("Andrés está en Viena.","Andrés ist (gerade) in Wien."),
        ("Soy de Austria.","Ich bin aus Österreich."),("El baño está a la derecha.","Die Toilette ist rechts.")],
       "Wann sagt man está statt es?",["Wenn es darum geht, wo etwas gerade ist","Wenn es um die Herkunft geht","Bei Namen"],0,
       "Herkunft und wer man ist: ser (soy, es). Wo man gerade ist: estar (está)."))],
  after=[("practice","No, está cerca.",PA("Wo ist was?","Ort + está + Richtung",
    "{place} está {dir}.","{place} ist {dir}.",
    {"place":[("el baño","die Toilette"),("la farmacia","die Apotheke"),("el banco","die Bank"),("el supermercado","der Supermarkt")],
     "dir":[("a la derecha","rechts"),("a la izquierda","links"),("cerca","in der Nähe"),("allá","dort"),("a dos cuadras","zwei Blocks entfernt")]})),
    ("practice","No, aquí no hay banco.",PA("Gibt es …?","Disculpe, ¿hay + un/una … + por aquí?",
    "Disculpe, ¿hay {place} por aquí?","Entschuldigen Sie, gibt es hier in der Nähe {place}?",
    {"place":[("una farmacia","eine Apotheke"),("un banco","eine Bank"),("un supermercado","einen Supermarkt"),("un baño","eine Toilette"),("un café","ein Café")]},4))],
  speak=SP("Ein Tourist fragt dich nach der Apotheke. Erklär ihm den Weg in mehreren Sätzen.",
    [("Sagen, wo sie ist",["esta","hay"]),("Richtung",["derecha","izquierda","derecho"]),("Entfernung",["cuadras","cerca","lejos"]),
     ("Freundlich sein",["de nada","con gusto","a la orden","disculpe","perdon"])],
    "La farmacia está cerca. Derecho dos cuadras y después a la izquierda. ¡De nada!")),
"l07": dict(
  before=[("explain","Sprechen geht genauso:",
    DI([("trabajo","ich arbeite"),("trabajas","du arbeitest"),("trabaja","er/sie arbeitet"),("hablo","ich spreche")],
       "Wie sagt man dann wohl: du sprichst?",["hablas","habla","hablo"],0,"Gleiches Muster: -o für ich, -as für du, -a für er und sie.")),
    ("explain","Wohnen heißt",
    DI([("vivo","ich wohne"),("vives","du wohnst"),("vive","er/sie wohnt"),("trabajas","du arbeitest")],
       "Was ist bei vivir anders als bei trabajar?",["Bei du und er steht e statt a","Gar nichts","Bei ich steht -a"],0,
       "Verben auf -ir (und -er): vivo, vives, vive. Auf -ar: trabajo, trabajas, trabaja."))],
  after=[("practice","¿Vives aquí?",PA("Wer wohnt und arbeitet wo?","Person + Verb + en + Ort (Familie aus Lektion 4)",
    "{sv} en {place}.","{sv} in {place}.",
    {"sv":[("Vivo","Ich wohne"),("Trabajo","Ich arbeite"),("Mi hermana vive","Meine Schwester wohnt"),("Andrés trabaja","Andrés arbeitet"),("Estudio","Ich studiere")],
     "place":[("Viena","Wien"),("Caracas","Caracas"),("Bogotá","Bogotá"),("Austria","Österreich"),("Acarigua","Acarigua")]},6)),
    ("practice","Daniela estudia en Caracas.",PA("Sprachen","Person + hablo/estudio … + Sprache",
    "{sv} {lang}.","{sv} {lang}.",
    {"sv":[("Hablo","Ich spreche"),("Hablas","Du sprichst"),("Mi esposa habla","Meine Frau spricht"),("Estudio","Ich lerne"),("Andrés estudia","Andrés lernt")],
     "lang":[("español","Spanisch"),("alemán","Deutsch"),("inglés","Englisch"),("un poco de español","ein bisschen Spanisch")]}))],
  speak=SP("Valentina will mehr über dich wissen. Erzähl von deiner Arbeit, wo du wohnst und welche Sprachen du sprichst.",
    [("Beruf",["soy","trabajo"]),("Wohnort",["vivo"]),("Sprachen",["hablo"]),("Spanisch lernen",["estudio"])],
    "Soy ingeniero y trabajo en Viena. Vivo en Viena con mi esposa. Hablo alemán e inglés, y estudio español.")),
"l08": dict(
  before=[("explain","Mehrere Dinge? Dann heißt es:",
    DI([("Me gusta el café.","Ich mag Kaffee."),("Me gusta la música.","Ich mag Musik."),("Me gustan las arepas.","Ich mag Arepas."),("Me gustan los perros.","Ich mag Hunde.")],
       "Wann sagt man gustan?",["Wenn das, was man mag, Mehrzahl ist","Wenn man etwas sehr mag","Bei Essen"],0))],
  after=[("practice","A mi hermano le gusta el fútbol.",PA("Wer mag was?","me / le + gusta(n) + Ding",
    "{who} {thing}.","{who} {thing}.",
    {"who":[("Me","Ich mag"),("A Andrés le","Andrés mag"),("A mi hermano le","Mein Bruder mag"),("A mi esposa le","Meine Frau mag")],
     "thing":[("gusta el café","Kaffee"),("gusta la música","Musik"),("gustan las arepas","Arepas"),("gustan los perros","Hunde"),("gusta el béisbol","Baseball")]},6)),
    ("practice","¡Me encantan las arepas!",PA("Gern mit der Familie","Me gusta + Tätigkeit + con + Familie (Lektion 4 und 7)",
    "Me gusta {act} con {fam}.","Ich {act} gern mit {fam}.",
    {"act":[("bailar","tanze"),("hablar español","spreche Spanisch"),("estudiar","lerne"),("jugar fútbol","spiele Fußball")],
     "fam":[("mi hermano","meinem Bruder"),("mi esposa","meiner Frau"),("mis amigos","meinen Freunden"),("mi hija","meiner Tochter"),("mis padres","meinen Eltern")]}))],
  speak=SP("Großes Finale! Andrés stellt dich seiner Familie vor. Erzähl ausführlich von dir, mit allem aus Lektion 1 bis 8.",
    [("Begrüßen",["hola","buenos dias","buenas"]),("Name",["me llamo"]),("Herkunft",["soy de"]),("Wohnort",["vivo en"]),
     ("Familie",["tengo","mi esposa","mi esposo","hermano","hermana","hijo","hija","casado","casada"]),("Arbeit",["trabajo","soy"]),
     ("Vorlieben",["me gusta","me encanta","me gustan"])],
    "¡Hola! Me llamo Lukas. Soy de Austria y vivo en Viena. Estoy casado y tengo una hija. Soy ingeniero. Me gusta el fútbol y me encanta la salsa.")),
}

for f in sorted(d.glob("l*.json")):
    L=json.loads(f.read_text(encoding="utf-8"))
    if L["id"] not in spec: continue
    sp=spec[L["id"]]; st=L["steps"]
    sp["after"]=sp["after"]+GRAMMAR.get(L["id"],[])
    for typ,anchor,item in sp["before"]:
        st.insert(idx(st,typ,anchor), item)
    for typ,anchor,item in sp["after"]:
        st.insert(idx(st,typ,anchor)+1, item)
    for item in sp.get("patterns_before_respond",[]):
        st.insert(first(st,"respond"), item)
    st.insert(first(st,"vocab"), sp["speak"])
    # Erst hören, dann verstehen: Dialog vorne als Vorschau, hinten nochmal
    di=first(st,"dialog"); dialog=st[di]
    preview=copy.deepcopy(dialog)
    preview["title"]="Vorschau: "+dialog["title"]
    preview["intro"]="Hör erst mal nur zu. Was verstehst du schon? Achte auf Wörter, die du kennst. Keine Sorge: Am Ende der Lektion verstehst du alles!"
    dialog["intro"]="Jetzt nochmal, mit allem, was du gelernt hast. "+dialog["intro"]
    secs=[i for i,s in enumerate(st) if s["type"]=="section"]
    st.insert(secs[1], preview)
    st.insert(secs[1], {"type":"section","title":"Erst mal zuhören","text":"Worum geht's in dieser Lektion?"})
    f.write_text(json.dumps(L,ensure_ascii=False,indent=1)+"\n",encoding="utf-8")
    c={t:sum(1 for s in st if s["type"]==t) for t in ("discover","grammar","pattern","speak","dialog")}
    print(L["id"],len(st),"Schritte",c)
