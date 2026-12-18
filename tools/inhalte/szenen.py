"""Szenen: ganze Gespräche zum Durchspielen. Schreibt app/src/main/assets/scenes/*.json."""
import json, pathlib

OUT = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/assets/scenes"


def o(label, keywords, example, example_de, next_):
    return {"label": label, "keywords": keywords, "example": example, "exampleDe": example_de, "next": next_}


def n(speaker, es, de, task="", options=()):
    d = {"speaker": speaker, "es": es, "de": de}
    if task: d["task"] = task
    if options: d["options"] = list(options)
    return d


SCENES = []

def scene(id, title, subtitle, cover, after, setting, voices, nodes, start="start"):
    SCENES.append({"id": id, "title": title, "subtitle": subtitle, "cover": cover, "after": after,
                   "setting": setting, "voices": voices, "start": start, "nodes": nodes})


M = "Mesonera"
scene("s01-cafe", "Im Café", "Bestellen, nachfragen, bezahlen", "☕", 3,
      "Du sitzt in einem kleinen Café in Acarigua. Die Kellnerin kommt an deinen Tisch.",
      {M: "f"}, {
    "start": n(M, "¡Buenos días! ¿Qué le provoca?", "Guten Morgen! Worauf haben Sie Lust?",
               "Bestell etwas zu trinken.", [
        o("Kaffee bestellen", ["cafe*", "marron", "negrito", "guayoyo"], "Un café, por favor.", "Einen Kaffee, bitte.", "cafe"),
        o("Saft bestellen", ["jugo*"], "Un jugo, por favor.", "Einen Saft, bitte.", "jugo"),
    ]),
    "cafe": n(M, "¿Con leche o sin leche?", "Mit oder ohne Milch?", "Sag, wie du den Kaffee willst.", [
        o("Mit Milch", ["con leche", "marron"], "Con leche, por favor.", "Mit Milch, bitte.", "comer"),
        o("Ohne Milch", ["sin leche", "negro", "negrito"], "Sin leche, gracias.", "Ohne Milch, danke.", "comer"),
    ]),
    "jugo": n(M, "Tenemos jugo de naranja y de parchita. ¿Cuál quiere?", "Wir haben Orangen- und Maracujasaft. Welchen möchten Sie?",
              "Wähl einen Saft – oder frag, was „parchita“ ist.", [
        o("Fragen, was parchita ist", ["que es", "parchita es"], "¿Qué es parchita?", "Was ist Parchita?", "parchita"),
        o("Orange", ["naranja"], "De naranja, por favor.", "Orange, bitte.", "comer"),
        o("Maracuja", ["parchita"], "De parchita, por favor.", "Maracuja, bitte.", "comer"),
    ]),
    "parchita": n(M, "Es maracuyá, una fruta muy rica.", "Das ist Maracuja, eine sehr leckere Frucht.", "Entscheide dich.", [
        o("Maracuja", ["parchita", "maracuya"], "Entonces uno de parchita.", "Dann einen Maracujasaft.", "comer"),
        o("Orange", ["naranja"], "Mejor de naranja.", "Lieber Orange.", "comer"),
    ]),
    "comer": n(M, "¿Y para comer? Tenemos empanadas y arepas.", "Und zum Essen? Wir haben Empanadas und Arepas.",
               "Bestell etwas zu essen – oder sag, dass du nichts willst.", [
        o("Empanada", ["empanada*"], "Una empanada, por favor.", "Eine Empanada, bitte.", "relleno"),
        o("Arepa", ["arepa*"], "Una arepa, por favor.", "Eine Arepa, bitte.", "relleno"),
        o("Nichts", ["nada", "no gracias"], "No, gracias, nada más.", "Nein danke, sonst nichts.", "cuenta"),
    ]),
    "relleno": n(M, "¿De qué la quiere? Hay de queso, de pollo y de carne.", "Womit möchten Sie sie? Es gibt Käse, Huhn und Fleisch.",
                 "Wähl die Füllung.", [
        o("Käse", ["queso"], "De queso, por favor.", "Mit Käse, bitte.", "cuenta"),
        o("Huhn", ["pollo"], "De pollo, por favor.", "Mit Huhn, bitte.", "cuenta"),
        o("Fleisch", ["carne"], "De carne, por favor.", "Mit Fleisch, bitte.", "cuenta"),
    ]),
    "cuenta": n(M, "¡A la orden! ¿Algo más?", "Gern! Noch etwas?", "Bitte um die Rechnung.", [
        o("Rechnung", ["cuenta", "cuanto es", "cuanto cuesta", "pagar"], "No, gracias. La cuenta, por favor.", "Nein danke. Die Rechnung, bitte.", "fin"),
        o("Noch etwas bestellen", ["si", "otro", "otra"], "Sí, otro café, por favor.", "Ja, noch einen Kaffee, bitte.", "cuenta"),
    ]),
    "fin": n(M, "Son cuatro dólares. ¡Gracias, que tenga buen día!", "Das macht vier Dollar. Danke, einen schönen Tag!"),
})

C = "Carmen"
scene("s02-fiesta", "Auf einer Fiesta", "Jemanden kennenlernen", "🎉", 8,
      "Du bist auf einer Geburtstagsfeier bei Andrés' Familie. Eine Frau kommt auf dich zu.",
      {C: "f"}, {
    "start": n(C, "¡Hola! Soy Carmen, la prima de Andrés. ¿Y tú, cómo te llamas?", "Hallo! Ich bin Carmen, die Cousine von Andrés. Und wie heißt du?",
               "Stell dich vor.", [
        o("Sich vorstellen", ["me llamo", "soy"], "Me llamo Lukas, mucho gusto.", "Ich heiße Lukas, freut mich.", "origen"),
    ]),
    "origen": n(C, "Mucho gusto. No eres de aquí, ¿verdad? ¿De dónde eres?", "Freut mich. Du bist nicht von hier, oder? Woher kommst du?",
                "Sag, woher du kommst.", [
        o("Herkunft", ["soy de", "vengo de", "austria", "viena", "alemania"], "No, soy de Austria, de Viena.", "Nein, ich bin aus Österreich, aus Wien.", "motivo"),
    ]),
    "motivo": n(C, "¡Qué chévere! ¿Y qué haces aquí en Venezuela?", "Wie cool! Und was machst du hier in Venezuela?",
                "Sag, warum du hier bist: Urlaub, Familie oder Arbeit.", [
        o("Urlaub", ["vacaciones"], "Estoy de vacaciones.", "Ich bin im Urlaub.", "gusta"),
        o("Familie besuchen", ["familia", "visito", "esposa"], "Visito a la familia de mi esposa.", "Ich besuche die Familie meiner Frau.", "esposa"),
        o("Arbeit", ["trabajo", "trabajar"], "Estoy aquí por trabajo.", "Ich bin beruflich hier.", "trabajo"),
    ]),
    "esposa": n(C, "¡Ah, tu esposa es venezolana! ¿De dónde es ella?", "Ah, deine Frau ist Venezolanerin! Woher kommt sie?",
                "Sag, woher deine Frau kommt.", [
        o("Stadt nennen", ["es de", "acarigua", "caracas", "maracaibo", "valencia", "merida", "barquisimeto"], "Es de Acarigua.", "Sie ist aus Acarigua.", "gusta"),
    ]),
    "trabajo": n(C, "¿En serio? ¿Y en qué trabajas?", "Echt? Und was arbeitest du?", "Sag deinen Beruf.", [
        o("Beruf nennen", ["soy", "trabajo en", "trabajo como"], "Soy ingeniero.", "Ich bin Ingenieur.", "gusta"),
    ]),
    "gusta": n(C, "¿Y te gusta Venezuela?", "Und gefällt dir Venezuela?", "Sag, was dir gefällt.", [
        o("Gefällt mir", ["me gusta", "me gustan", "me encanta", "me encantan", "si"], "¡Sí, me encanta! Me gustan mucho las arepas.", "Ja, sehr! Ich mag Arepas total.", "bailar"),
    ]),
    "bailar": n(C, "¡Chévere! Oye, ¿te gusta bailar? ¡Es salsa!", "Cool! Sag mal, tanzt du gern? Das ist Salsa!", "Sag zu – oder lehn ab.", [
        o("Ja, tanzen", ["si", "claro", "vamos", "dale", "me encanta"], "¡Claro, vamos!", "Klar, los!", "fin_si"),
        o("Lieber nicht", ["no", "no me gusta", "no puedo", "no se"], "No, gracias, no me gusta bailar.", "Nein danke, ich tanze nicht gern.", "fin_no"),
    ]),
    "fin_si": n(C, "¡Dale! ¡Vamos a bailar!", "Super! Lass uns tanzen!"),
    "fin_no": n(C, "¡Tranquilo! Entonces tomamos algo. ¡Salud!", "Kein Problem! Dann trinken wir was. Prost!"),
})

F = "Funcionario"
scene("s03-migracion", "Einreise", "Fragen am Flughafen beantworten", "🛂", 15,
      "Du landest in Caracas und stehst bei der Passkontrolle.",
      {F: "m"}, {
    "start": n(F, "Buenas tardes. Su pasaporte, por favor.", "Guten Tag. Ihren Pass, bitte.", "Grüß und gib deinen Pass.", [
        o("Pass geben", ["aqui", "pasaporte", "buenas", "tenga"], "Buenas tardes. Aquí está mi pasaporte.", "Guten Tag. Hier ist mein Pass.", "motivo"),
    ]),
    "motivo": n(F, "¿Cuál es el motivo de su viaje?", "Was ist der Grund Ihrer Reise?", "Sag: Urlaub oder Familie besuchen.", [
        o("Urlaub", ["vacaciones", "turismo"], "Estoy de vacaciones.", "Ich bin im Urlaub.", "tiempo"),
        o("Familie", ["familia", "visito", "visitar"], "Visito a mi familia.", "Ich besuche meine Familie.", "donde_fam"),
    ]),
    "donde_fam": n(F, "¿Y dónde vive su familia?", "Und wo wohnt Ihre Familie?", "Nenn die Stadt.", [
        o("Stadt", ["en", "acarigua", "caracas", "maracaibo", "valencia", "merida"], "Mi familia vive en Acarigua.", "Meine Familie wohnt in Acarigua.", "tiempo"),
    ]),
    "tiempo": n(F, "¿Cuánto tiempo se va a quedar?", "Wie lange bleiben Sie?", "Sag, wie lange.", [
        o("Dauer", ["semana*", "dia*", "mes*", "me quedo"], "Me quedo dos semanas.", "Ich bleibe zwei Wochen.", "hotel"),
    ]),
    "hotel": n(F, "¿Y dónde se va a quedar?", "Und wo werden Sie wohnen?", "Sag: in einer Posada oder bei der Familie.", [
        o("Posada", ["posada", "hotel"], "En una posada en el centro.", "In einer Posada im Zentrum.", "fin"),
        o("Bei der Familie", ["familia", "casa"], "En la casa de mi familia.", "Im Haus meiner Familie.", "fin"),
    ]),
    "fin": n(F, "Muy bien. Bienvenido a Venezuela. ¡Que disfrute!", "Sehr gut. Willkommen in Venezuela. Viel Spaß!"),
})

R = "Recepcionista"
scene("s04-posada", "Check-in mit Hindernissen", "Einchecken, fragen, ein Problem melden", "🏨", 16,
      "Du kommst abends in der Posada El Sol an. An der Rezeption wartet eine Frau.",
      {R: "f"}, {
    "start": n(R, "Buenas noches, bienvenido a la Posada El Sol. ¿Tiene reserva?", "Guten Abend, willkommen in der Posada El Sol. Haben Sie reserviert?",
               "Sag, dass du reserviert hast und auf welchen Namen – oder frag nach einem Zimmer.", [
        o("Reservierung", ["tengo una reserva", "reserva", "a nombre de"], "Sí, tengo una reserva a nombre de Lukas.", "Ja, ich habe eine Reservierung auf Lukas.", "noches"),
        o("Ohne Reservierung", ["no tengo", "no tengo reserva", "tiene una habitacion", "habitacion"], "No, ¿tiene una habitación?", "Nein, haben Sie ein Zimmer?", "sin_reserva"),
    ]),
    "sin_reserva": n(R, "Sí, tenemos una habitación doble. ¿Para cuántas noches?", "Ja, wir haben ein Doppelzimmer. Für wie viele Nächte?",
                     "Sag, wie lange du bleibst.", [
        o("Nächte", ["noche*", "dia*", "semana*"], "Para tres noches, por favor.", "Für drei Nächte, bitte.", "llave"),
    ]),
    "noches": n(R, "Aquí está: tres noches, habitación doble. ¿Correcto?", "Hier ist es: drei Nächte, Doppelzimmer. Richtig?", "Bestätige.", [
        o("Bestätigen", ["si", "correcto", "perfecto", "exacto"], "Sí, correcto.", "Ja, richtig.", "llave"),
    ]),
    "llave": n(R, "Perfecto. Aquí tiene la llave. El desayuno es de siete a diez.", "Perfekt. Hier ist der Schlüssel. Frühstück gibt es von sieben bis zehn.",
               "Frag nach dem WLAN-Passwort.", [
        o("WLAN", ["wifi", "clave", "contrasena", "internet"], "Gracias. ¿Cuál es la clave del wifi?", "Danke. Wie ist das WLAN-Passwort?", "wifi"),
    ]),
    "wifi": n(R, "La clave es «solysol», todo junto. ¿Algo más?", "Das Passwort ist „solysol“, zusammengeschrieben. Noch etwas?",
              "Sag gute Nacht – oder frag, ob es eine Apotheke in der Nähe gibt.", [
        o("Gute Nacht", ["no gracias", "nada mas", "buenas noches", "no"], "No, gracias. Buenas noches.", "Nein danke. Gute Nacht.", "manana"),
        o("Apotheke", ["farmacia"], "¿Hay una farmacia por aquí?", "Gibt es hier eine Apotheke?", "farmacia"),
    ]),
    "farmacia": n(R, "Sí, a dos cuadras, a la derecha.", "Ja, zwei Blocks weiter, rechts.", "Bedank dich und sag gute Nacht.", [
        o("Danke", ["gracias", "buenas noches"], "¡Muchas gracias! Buenas noches.", "Vielen Dank! Gute Nacht.", "manana"),
    ]),
    "manana": n(R, "(Am nächsten Morgen) Buenos días. ¿Durmió bien?", "(Am nächsten Morgen) Guten Morgen. Haben Sie gut geschlafen?",
                "Sag, dass die Dusche kein warmes Wasser hat.", [
        o("Problem melden", ["ducha", "agua caliente", "no funciona", "no hay"], "Sí, pero la ducha no funciona. No hay agua caliente.", "Ja, aber die Dusche geht nicht. Es gibt kein warmes Wasser.", "disculpa"),
    ]),
    "disculpa": n(R, "¡Ay, disculpe! Ahorita mando a alguien.", "Oh, Entschuldigung! Ich schicke gleich jemanden.", "Bedank dich.", [
        o("Danke", ["gracias", "muy amable", "perfecto"], "Gracias, muy amable.", "Danke, sehr freundlich.", "fin"),
    ]),
    "fin": n(R, "A la orden. ¡Que tenga un buen día!", "Gern geschehen. Einen schönen Tag!"),
})

T = "Taxista"
scene("s05-taxi", "Mit dem Taxi", "Ziel nennen, Preis verhandeln, plaudern", "🚕", 17,
      "Du steigst am Busbahnhof in ein Taxi. Ein Taxameter gibt es nicht: Den Preis macht man vorher aus.",
      {T: "m"}, {
    "start": n(T, "¡Buenas! ¿Para dónde lo llevo?", "Hallo! Wohin bringe ich Sie?", "Sag, wohin du willst.", [
        o("Ziel nennen", ["posada", "centro", "hotel", "me lleva", "a la", "al"], "A la Posada El Sol, en el centro, por favor.", "Zur Posada El Sol im Zentrum, bitte.", "precio"),
    ]),
    "precio": n(T, "Listo. Son veinte dólares.", "Alles klar. Das macht zwanzig Dollar.", "Sag okay – oder handle.", [
        o("Einverstanden", ["dale", "bueno", "esta bien", "ok", "vamos", "perfecto"], "Está bien, vamos.", "In Ordnung, fahren wir.", "camino"),
        o("Handeln", ["caro", "quince", "menos", "descuento"], "¡Qué caro! ¿Quince dólares?", "Wie teuer! Fünfzehn Dollar?", "regateo"),
    ]),
    "regateo": n(T, "Bueno, por ser usted, dieciocho.", "Na gut, weil Sie es sind: achtzehn.", "Nimm an.", [
        o("Annehmen", ["dale", "bueno", "esta bien", "ok", "vamos", "perfecto"], "¡Dale, vamos!", "Gut, fahren wir!", "camino"),
    ]),
    "camino": n(T, "¿Y es primera vez en Venezuela?", "Und sind Sie zum ersten Mal in Venezuela?", "Antworte.", [
        o("Ja, zum ersten Mal", ["si", "primera"], "Sí, es mi primera vez.", "Ja, zum ersten Mal.", "consejo"),
        o("Nein", ["no", "segunda"], "No, es la segunda vez.", "Nein, zum zweiten Mal.", "pabellon"),
    ]),
    "consejo": n(T, "¡Bienvenido! Tiene que probar el pabellón criollo.", "Willkommen! Sie müssen den Pabellón criollo probieren.",
                 "Bedank dich und frag, ob es noch weit ist.", [
        o("Fragen, wie weit", ["lejos", "cuanto falta", "gracias"], "¡Gracias! ¿Está lejos la posada?", "Danke! Ist die Posada weit?", "llegada"),
    ]),
    "pabellon": n(T, "¡Qué bueno! Entonces ya conoce el pabellón, ¿no?", "Wie schön! Dann kennen Sie schon den Pabellón, oder?", "Antworte.", [
        o("Ja, kenne ich", ["si", "me encanta", "claro", "rico"], "¡Sí, me encanta!", "Ja, ich liebe ihn!", "llegada"),
        o("Nein, noch nicht", ["no", "pero"], "No, pero quiero probarlo.", "Nein, aber ich will ihn probieren.", "llegada"),
    ]),
    "llegada": n(T, "Ya llegamos. ¿Lo dejo aquí en la esquina?", "Wir sind da. Soll ich Sie hier an der Ecke rauslassen?",
                 "Sag, wo er halten soll, und zahl.", [
        o("Halten und zahlen", ["aqui", "pare", "si", "esta bien"], "Sí, pare aquí, por favor. Aquí tiene.", "Ja, halten Sie hier, bitte. Bitte schön.", "fin"),
    ]),
    "fin": n(T, "Gracias a usted. ¡Que disfrute Venezuela!", "Ich danke Ihnen. Viel Spaß in Venezuela!"),
})

ME = "Mesonero"
scene("s06-restaurante", "Im Restaurant", "Tisch, Bestellung, Allergie, Rechnung", "🍽️", 18,
      "Du gehst mit deiner Frau in ein Restaurant in Acarigua.",
      {ME: "m"}, {
    "start": n(ME, "Buenas noches. ¿Mesa para cuántos?", "Guten Abend. Einen Tisch für wie viele?", "Sag: für zwei.", [
        o("Für zwei", ["dos", "uno", "tres", "cuatro"], "Para dos, por favor.", "Für zwei, bitte.", "tomar"),
    ]),
    "tomar": n(ME, "Pasen por aquí. ¿Qué les traigo para tomar?", "Hier entlang. Was darf ich Ihnen zu trinken bringen?", "Bestell Getränke.", [
        o("Getränke", ["jugo*", "limonada*", "cerveza*", "agua", "cafe*", "vino"], "Para mí, una limonada, y para mi esposa, un jugo.", "Für mich eine Limonade und für meine Frau einen Saft.", "comida"),
    ]),
    "comida": n(ME, "¿Y ya saben qué van a comer?", "Und wissen Sie schon, was Sie essen möchten?", "Bestell – oder frag nach einer Empfehlung.", [
        o("Empfehlung", ["recomienda", "recomendacion", "que es bueno"], "¿Qué nos recomienda?", "Was empfehlen Sie uns?", "recomienda"),
        o("Bestellen", ["pollo", "pescado", "carne", "pabellon", "sopa", "ensalada"], "Para mí, el pescado, por favor.", "Für mich den Fisch, bitte.", "alergia"),
    ]),
    "recomienda": n(ME, "Le recomiendo el pabellón criollo: carne mechada, caraotas, arroz y tajadas.", "Ich empfehle den Pabellón criollo: gezupftes Fleisch, schwarze Bohnen, Reis und gebratene Kochbananen.",
                    "Bestell ihn – oder etwas anderes.", [
        o("Pabellón nehmen", ["pabellon", "eso", "dale", "bueno"], "¡Bueno, un pabellón para mí!", "Gut, einen Pabellón für mich!", "alergia"),
        o("Etwas anderes", ["pollo", "pescado", "sopa", "ensalada", "mejor"], "Mejor el pollo, por favor.", "Lieber das Huhn, bitte.", "alergia"),
    ]),
    "alergia": n(ME, "Perfecto. ¿Algo más? ¿Alguna alergia?", "Perfekt. Noch etwas? Irgendeine Allergie?",
                 "Sag, dass du es nicht scharf willst oder eine Allergie hast – oder nein.", [
        o("Allergie / nicht scharf", ["alergico", "alergica", "sin picante", "no como", "vegetariano", "vegetariana"], "Sin picante, por favor. Soy alérgico al maní.", "Nicht scharf, bitte. Ich bin allergisch gegen Erdnüsse.", "despues"),
        o("Nein", ["no", "nada", "eso es todo"], "No, eso es todo, gracias.", "Nein, das ist alles, danke.", "despues"),
    ]),
    "despues": n(ME, "(Nach dem Essen) ¿Qué tal la comida?", "(Nach dem Essen) Wie war das Essen?", "Sag, wie es geschmeckt hat.", [
        o("Lob", ["rico", "delicioso", "bueno", "buenisimo", "excelente", "me gusto", "me encanto"], "¡Estuvo delicioso, gracias!", "Es war köstlich, danke!", "postre"),
    ]),
    "postre": n(ME, "¡Qué bueno! ¿Les traigo un postre o un cafecito?", "Wie schön! Darf ich Ihnen eine Nachspeise oder einen Kaffee bringen?",
                "Nimm einen Kaffee – oder bitte um die Rechnung.", [
        o("Kaffee", ["cafe*", "postre", "si"], "Sí, dos cafés, por favor.", "Ja, zwei Kaffee, bitte.", "cafes"),
        o("Rechnung", ["cuenta", "pagar", "no gracias"], "No, gracias. La cuenta, por favor.", "Nein danke. Die Rechnung, bitte.", "cuenta"),
    ]),
    "cafes": n(ME, "Aquí tienen sus cafés.", "Hier sind Ihre Kaffees.", "Bitte um die Rechnung.", [
        o("Rechnung", ["cuenta", "pagar"], "Gracias. ¿Nos trae la cuenta, por favor?", "Danke. Bringen Sie uns die Rechnung?", "cuenta"),
    ]),
    "cuenta": n(ME, "Son cuarenta y cinco dólares. ¿Efectivo o tarjeta?", "Das macht 45 Dollar. Bar oder mit Karte?", "Sag, wie du zahlst.", [
        o("Karte", ["tarjeta"], "Con tarjeta, por favor.", "Mit Karte, bitte.", "fin"),
        o("Bar", ["efectivo", "aqui tiene"], "En efectivo. Aquí tiene.", "Bar. Bitte schön.", "fin"),
    ]),
    "fin": n(ME, "Muchas gracias. ¡Vuelvan pronto!", "Vielen Dank. Kommen Sie bald wieder!"),
})

V = "Vendedora"
scene("s07-tienda", "Ein Hemd kaufen", "Farbe, Größe, anprobieren, zahlen", "👕", 19,
      "Du brauchst ein leichtes Hemd und gehst in einen Laden im Zentrum.",
      {V: "f"}, {
    "start": n(V, "¡Buenas! ¿Le puedo ayudar en algo?", "Hallo! Kann ich Ihnen helfen?", "Sag, was du suchst – oder dass du nur schaust.", [
        o("Etwas suchen", ["busco", "camisa", "pantalon", "quiero"], "Sí, busco una camisa.", "Ja, ich suche ein Hemd.", "color"),
        o("Nur schauen", ["mirando", "solo"], "No, gracias, solo estoy mirando.", "Nein danke, ich schaue nur.", "mirando"),
    ]),
    "mirando": n(V, "Tranquilo, cualquier cosa me avisa.", "Kein Problem, sagen Sie einfach Bescheid.", "Ruf sie: Du suchst doch ein Hemd.", [
        o("Doch etwas suchen", ["busco", "disculpe", "perdon", "camisa"], "Disculpe, busco una camisa.", "Entschuldigung, ich suche ein Hemd.", "color"),
    ]),
    "color": n(V, "¿De qué color la quiere?", "In welcher Farbe möchten Sie es?", "Sag eine Farbe.", [
        o("Farbe", ["azul", "blanc*", "negr*", "roj*", "verde", "amarill*"], "Azul o blanca.", "Blau oder weiß.", "talla"),
    ]),
    "talla": n(V, "Tenemos esta. ¿Qué talla usa?", "Wir haben dieses. Welche Größe tragen Sie?", "Sag deine Größe.", [
        o("Größe", ["talla", "m", "l", "s", "xl", "eme", "ele", "mediana", "grande"], "Talla M.", "Größe M.", "probar"),
    ]),
    "probar": n(V, "Aquí tiene. ¿Se la quiere probar?", "Bitte schön. Möchten Sie es anprobieren?", "Sag ja.", [
        o("Anprobieren", ["si", "claro", "probar", "me la puedo"], "Sí, ¿me la puedo probar?", "Ja, kann ich es anprobieren?", "queda"),
    ]),
    "queda": n(V, "¿Y? ¿Cómo le queda?", "Und? Wie passt es?", "Sag, wie es passt.", [
        o("Passt", ["bien", "perfect*"], "Me queda bien.", "Es passt gut.", "llevar"),
        o("Zu groß oder zu klein", ["grande", "pequen*", "no me queda", "no me queda bien"], "Me queda un poco grande.", "Es ist mir etwas zu groß.", "otra"),
    ]),
    "otra": n(V, "Le traigo otra talla… ¿Y esta?", "Ich bringe Ihnen eine andere Größe … Und dieses?", "Sag, dass es jetzt passt.", [
        o("Passt jetzt", ["bien", "perfect*", "mejor"], "¡Esta sí me queda bien!", "Das passt jetzt gut!", "llevar"),
    ]),
    "llevar": n(V, "¡Le queda muy bien! ¿Se la lleva?", "Steht Ihnen sehr gut! Nehmen Sie es?", "Sag, dass du es nimmst, und frag nach dem Preis.", [
        o("Nehmen", ["me la llevo", "si", "cuanto"], "Sí, me la llevo. ¿Cuánto cuesta?", "Ja, ich nehme es. Was kostet es?", "precio"),
    ]),
    "precio": n(V, "Son treinta dólares. ¿Cómo va a pagar?", "Das macht dreißig Dollar. Wie zahlen Sie?", "Zahl mit Karte oder bar.", [
        o("Karte", ["tarjeta"], "Con tarjeta.", "Mit Karte.", "fin"),
        o("Bar", ["efectivo", "aqui tiene"], "En efectivo, aquí tiene.", "Bar, bitte schön.", "fin"),
    ]),
    "fin": n(V, "Listo. ¡Que la disfrute!", "Fertig. Viel Freude damit!"),
})

FA = "Farmacéutica"
scene("s08-farmacia", "In der Apotheke", "Beschwerden schildern, Mittel holen", "💊", 22,
      "Dir geht es nicht gut. Du gehst in die Apotheke um die Ecke.",
      {FA: "f"}, {
    "start": n(FA, "Buenas tardes. ¿En qué le puedo ayudar?", "Guten Tag. Wie kann ich Ihnen helfen?", "Sag, was dir wehtut.", [
        o("Kopfweh", ["cabeza"], "Me duele mucho la cabeza.", "Ich habe starke Kopfschmerzen.", "desde"),
        o("Hals oder Husten", ["garganta", "tos"], "Me duele la garganta y tengo tos.", "Mir tut der Hals weh und ich habe Husten.", "desde"),
        o("Bauchweh", ["estomago", "barriga"], "Me duele el estómago.", "Mir tut der Bauch weh.", "desde"),
    ]),
    "desde": n(FA, "¿Desde cuándo?", "Seit wann?", "Sag, seit wann.", [
        o("Seit …", ["desde", "ayer", "hoy", "dia*", "anoche"], "Desde ayer.", "Seit gestern.", "fiebre"),
    ]),
    "fiebre": n(FA, "¿Tiene fiebre?", "Haben Sie Fieber?", "Antworte.", [
        o("Ja", ["si", "tengo fiebre", "un poco"], "Sí, un poco.", "Ja, ein bisschen.", "medico"),
        o("Nein", ["no", "no tengo fiebre"], "No, no tengo fiebre.", "Nein, ich habe kein Fieber.", "pastillas"),
    ]),
    "medico": n(FA, "Si tiene fiebre, es mejor ir al médico. Pero le puedo dar algo para la fiebre.", "Wenn Sie Fieber haben, gehen Sie besser zum Arzt. Aber ich kann Ihnen etwas gegen das Fieber geben.",
                "Sag ja und frag, wie oft du es nehmen sollst.", [
        o("Wie oft?", ["como", "cuantas", "cada", "si"], "Sí, por favor. ¿Cada cuántas horas?", "Ja, bitte. Alle wie viele Stunden?", "dosis"),
    ]),
    "pastillas": n(FA, "Le recomiendo estas pastillas.", "Ich empfehle Ihnen diese Tabletten.", "Frag, wie oft du sie nehmen sollst.", [
        o("Wie oft?", ["como", "cuantas", "cada"], "¿Cada cuántas horas las tomo?", "Alle wie viele Stunden nehme ich sie?", "dosis"),
    ]),
    "dosis": n(FA, "Una pastilla cada ocho horas, después de comer.", "Eine Tablette alle acht Stunden, nach dem Essen.", "Bestätige und frag nach dem Preis.", [
        o("Preis", ["cuanto", "gracias", "perfecto", "entendido"], "Perfecto. ¿Cuánto es?", "Perfekt. Was macht das?", "fin"),
    ]),
    "fin": n(FA, "Son doce dólares. ¡Que se mejore!", "Das macht zwölf Dollar. Gute Besserung!"),
})

VA = "Valentina"
scene("s09-telefono", "Verabredung am Telefon", "Anrufen, Pläne machen, Uhrzeit ausmachen", "📱", 24,
      "Du rufst Valentina an, eine Freundin von Andrés.",
      {VA: "f"}, {
    "start": n(VA, "¿Aló?", "Hallo?", "Grüß und sag, wer dran ist.", [
        o("Melden", ["habla", "soy", "hola"], "Hola, Valentina. Habla Lukas.", "Hallo, Valentina. Hier ist Lukas.", "hola"),
    ]),
    "hola": n(VA, "¡Lukas! ¿Qué más? ¿Cómo estás?", "Lukas! Was geht? Wie geht's dir?", "Antworte und frag zurück.", [
        o("Gut", ["bien", "chevere", "todo bien"], "Muy bien, gracias. ¿Y tú?", "Sehr gut, danke. Und dir?", "plan"),
    ]),
    "plan": n(VA, "¡Bien, bien! Oye, ¿qué vas a hacer el sábado?", "Gut, gut! Sag mal, was machst du am Samstag?",
              "Sag, dass du nichts vorhast – oder was du vorhast.", [
        o("Nichts", ["nada", "libre", "no tengo planes"], "Nada. ¿Por qué?", "Nichts. Warum?", "invitar"),
        o("Etwas vor", ["voy a", "tengo que"], "Voy a ir a la playa con mi esposa.", "Ich fahre mit meiner Frau an den Strand.", "otro_dia"),
    ]),
    "invitar": n(VA, "¿Quieres venir a la playa con nosotros?", "Willst du mit uns an den Strand kommen?", "Sag zu – oder sag ab.", [
        o("Zusagen", ["si", "claro", "dale", "me encanta", "vamos"], "¡Claro, me encanta! ¿A qué hora?", "Klar, sehr gern! Um wie viel Uhr?", "hora"),
        o("Absagen", ["no puedo", "lo siento"], "Lo siento, no puedo. Tengo que trabajar.", "Tut mir leid, ich kann nicht. Ich muss arbeiten.", "otro_dia"),
    ]),
    "otro_dia": n(VA, "¡Qué lástima! ¿Y el domingo?", "Wie schade! Und am Sonntag?", "Sag zu.", [
        o("Zusagen", ["si", "dale", "claro", "perfecto", "puedo"], "¡El domingo sí puedo! ¿A qué hora?", "Am Sonntag kann ich! Um wie viel Uhr?", "hora"),
    ]),
    "hora": n(VA, "Te busco a las nueve en la posada, ¿te parece?", "Ich hol dich um neun bei der Posada ab, passt das?",
              "Sag okay – oder schlag eine spätere Uhrzeit vor.", [
        o("Passt", ["dale", "perfecto", "esta bien", "me parece bien"], "¡Perfecto! Escríbeme por WhatsApp.", "Perfekt! Schreib mir auf WhatsApp.", "fin"),
        o("Später", ["temprano", "mas tarde", "diez", "once"], "¿A las nueve? Es muy temprano. ¿A las diez?", "Um neun? Das ist sehr früh. Um zehn?", "diez"),
    ]),
    "diez": n(VA, "Jaja, ¡dale, a las diez! Te mando un audio.", "Haha, okay, um zehn! Ich schick dir eine Sprachnachricht.", "Verabschiede dich.", [
        o("Tschüss", ["chao", "nos vemos", "hasta", "adios"], "¡Dale! Nos vemos. ¡Chao!", "Super! Bis dann. Tschüss!", "fin"),
    ]),
    "fin": n(VA, "¡Chévere! Nos vemos. ¡Chao!", "Super! Bis dann. Tschüss!"),
})

RO, AN = "Rosa", "Andrés"
scene("s10-familia", "Abendessen bei der Familie", "Ankommen, essen, erzählen, verabschieden", "🏡", 25,
      "Andrés hat dich zum Abendessen eingeladen. Seine Mama Rosa öffnet die Tür.",
      {RO: "f", AN: "m"}, {
    "start": n(RO, "¡Bienvenido, mijo! Pasa, pasa. ¡Esta es tu casa!", "Willkommen, mein Lieber! Komm rein, komm rein. Fühl dich wie zu Hause!",
               "Bedank dich für die Einladung und überreich dein Geschenk.", [
        o("Danke und Geschenk", ["gracias", "invitacion", "para usted", "regalo"], "¡Muchas gracias por la invitación! Esto es para usted.", "Vielen Dank für die Einladung! Das ist für Sie.", "casa"),
    ]),
    "casa": n(RO, "¡Ay, qué amable! No tenías que traer nada.", "Ach, wie lieb! Du hättest nichts mitbringen müssen.", "Mach ein Kompliment über das Haus.", [
        o("Kompliment", ["casa", "bonita", "linda"], "¡Qué casa tan bonita!", "Was für ein schönes Haus!", "tomar"),
    ]),
    "tomar": n(AN, "¿Qué quieres tomar? ¿Una cerveza, un jugo?", "Was willst du trinken? Ein Bier, einen Saft?", "Sag, was du gern trinken würdest.", [
        o("Getränk", ["cerveza", "jugo", "agua", "cafe*", "me gustaria", "quiero"], "Me gustaría un jugo, por favor.", "Ich hätte gern einen Saft, bitte.", "comer"),
    ]),
    "comer": n(RO, "¡A comer! Hice hallacas. ¿Ya probaste las hallacas?", "Essen ist fertig! Ich habe Hallacas gemacht. Hast du schon mal Hallacas probiert?", "Antworte.", [
        o("Ja", ["si", "ya", "probe"], "Sí, ya las probé. ¡Me encantan!", "Ja, schon probiert. Ich liebe sie!", "mas"),
        o("Nein, noch nie", ["no", "nunca", "primera"], "No, nunca. ¡Es la primera vez!", "Nein, noch nie. Das ist das erste Mal!", "primera"),
    ]),
    "primera": n(RO, "¡Entonces prueba! ¿Qué tal?", "Dann probier! Und?", "Sag, wie es dir schmeckt.", [
        o("Lob", ["rico", "delicioso", "full bueno", "buenisim*", "me encanta"], "¡Está full bueno!", "Total lecker!", "mas"),
    ]),
    "mas": n(RO, "¿Quieres más?", "Möchtest du noch mehr?", "Nimm noch ein bisschen – oder sag, dass du satt bist.", [
        o("Noch etwas", ["si", "un poquito", "otra", "mas"], "Sí, un poquito, por favor.", "Ja, ein bisschen, bitte.", "historia"),
        o("Satt", ["lleno", "llena", "no gracias", "no quiero"], "No, gracias, estoy lleno.", "Nein danke, ich bin satt.", "historia"),
    ]),
    "historia": n(AN, "Oye, cuéntale a mi mamá: ¿qué hiciste ayer?", "Erzähl meiner Mama doch mal: Was hast du gestern gemacht?",
                  "Erzähl, was du gestern gemacht hast.", [
        o("Erzählen", ["fui", "estuve", "comi", "visite", "hice", "bail*", "trabaj*", "conoci"], "Ayer fui a la playa y comí pescado.", "Gestern war ich am Strand und habe Fisch gegessen.", "despedida"),
    ]),
    "despedida": n(RO, "¡Qué bueno! ¿Y cuándo vuelves a Acarigua?", "Wie schön! Und wann kommst du wieder nach Acarigua?",
                   "Sag, dass du gern bald wiederkommen würdest.", [
        o("Wiederkommen", ["volver", "pronto", "proximo", "ojala", "si dios quiere", "me gustaria"], "Me gustaría volver pronto.", "Ich würde gern bald wiederkommen.", "fin"),
    ]),
    "fin": n(RO, "¡Esta es tu casa, mijo! ¡Que Dios te bendiga!", "Hier bist du immer zu Hause, mein Lieber! Gott segne dich!"),
})

if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for s in SCENES:
        (OUT / f"{s['id']}.json").write_text(json.dumps(s, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
        print("geschrieben:", s["id"])
