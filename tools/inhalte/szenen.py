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


MONTHS = ["enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"]

scene("s11-ninez", "Wie war es früher?", "Von der Kindheit erzählen", "🧒", 26,
      "Nach dem Essen sitzt du mit Rosa im Patio. Sie will alles über deine Kindheit wissen.",
      {RO: "f"}, {
    "start": n(RO, "Cuéntame, mijo, ¿dónde vivías cuando eras niño?", "Erzähl mal, mein Lieber, wo hast du als Kind gewohnt?",
               "Sag, wo du als Kind gewohnt hast.", [
        o("Ort nennen", ["vivia", "viviamos", "de nino", "cuando era"], "De niño vivía en un pueblo cerca de Linz.", "Als Kind wohnte ich in einem Dorf bei Linz.", "lugar"),
    ]),
    "lugar": n(RO, "¿Y era en el campo o en la ciudad?", "Und war das auf dem Land oder in der Stadt?", "Sag: auf dem Land oder in der Stadt.", [
        o("Auf dem Land", ["campo", "pueblo"], "Era en el campo, con muchos animales.", "Auf dem Land, mit vielen Tieren.", "campo"),
        o("In der Stadt", ["ciudad"], "Era en la ciudad, en un apartamento.", "In der Stadt, in einer Wohnung.", "ciudad"),
    ]),
    "campo": n(RO, "¡Qué bonito! ¿Y qué hacías todo el día?", "Wie schön! Und was hast du den ganzen Tag gemacht?", "Erzähl, was du gespielt oder gemacht hast.", [
        o("Erzählen", ["jugaba", "iba", "nadaba", "me gustaba", "ayudaba"], "Jugaba fútbol con mis amigos todos los días.", "Ich spielte jeden Tag Fußball mit meinen Freunden.", "caracter"),
    ]),
    "ciudad": n(RO, "¿Y qué hacías después de la escuela?", "Und was hast du nach der Schule gemacht?", "Erzähl, was du gespielt oder gemacht hast.", [
        o("Erzählen", ["jugaba", "iba", "nadaba", "me gustaba", "veia"], "Iba al parque y jugaba fútbol.", "Ich ging in den Park und spielte Fußball.", "caracter"),
    ]),
    "caracter": n(RO, "¿Y cómo eras? ¿Tímido o travieso?", "Und wie warst du? Schüchtern oder frech?", "Sag, wie du als Kind warst.", [
        o("Schüchtern", ["timido"], "Era muy tímido.", "Ich war sehr schüchtern.", "timido"),
        o("Frech", ["travieso"], "¡Era muy travieso!", "Ich war sehr frech!", "travieso"),
    ]),
    "timido": n(RO, "¡No te creo! Ahora hablas con todo el mundo.", "Das glaub ich dir nicht! Jetzt redest du mit allen.",
                "Sag, dass du früher schüchtern warst, aber jetzt nicht mehr.", [
        o("Früher und heute", ["antes", "ahora", "ya no", "pero"], "Antes era tímido, pero ahora no.", "Früher war ich schüchtern, aber jetzt nicht mehr.", "ahora"),
    ]),
    "travieso": n(RO, "¡Igualito que Andrés! Él rompía todo.", "Genau wie Andrés! Der hat alles kaputt gemacht.", "Frag, wie Andrés als Kind war.", [
        o("Nach Andrés fragen", ["como era", "andres"], "¿Y cómo era Andrés de niño?", "Und wie war Andrés als Kind?", "andres"),
    ]),
    "andres": n(RO, "Muy travieso, pero muy cariñoso. Siempre me ayudaba en la cocina.", "Sehr frech, aber sehr lieb. Er half mir immer in der Küche.",
                "Frag, was er gern gegessen hat – oder sag etwas Nettes.", [
        o("Was aß er gern?", ["que le gustaba", "comer", "comia"], "¿Y qué le gustaba comer?", "Und was hat er gern gegessen?", "comida"),
        o("Etwas Nettes", ["que lindo", "que bonito", "que bueno", "carinoso"], "¡Qué lindo!", "Wie süß!", "ahora"),
    ]),
    "comida": n(RO, "¡Arepas, claro! Todos los días.", "Arepas, natürlich! Jeden Tag.", "Sag, was du als Kind gern gegessen hast.", [
        o("Lieblingsessen", ["me gustaba", "comia", "de nino"], "A mí me gustaba mucho el chocolate.", "Ich mochte Schokolade sehr.", "ahora"),
    ]),
    "ahora": n(RO, "Y ahora, ¿qué es diferente en tu vida?", "Und was ist heute anders in deinem Leben?", "Sag, was heute anders ist als früher.", [
        o("Früher und heute", ["ahora", "antes", "ya no", "diferente"], "Antes vivía en Linz, ahora vivo en Viena con mi esposa.", "Früher wohnte ich in Linz, jetzt in Wien mit meiner Frau.", "fin"),
    ]),
    "fin": n(RO, "¡Qué bonito, mijo! La vida cambia, pero la familia queda.", "Wie schön, mein Lieber! Das Leben ändert sich, aber die Familie bleibt."),
})

scene("s12-paseo", "Einen Ausflug planen", "Meinung sagen, zustimmen, widersprechen", "🗺️", 28,
      "Andrés will am Wochenende einen Ausflug machen. Er hat Ideen, du hast eine Meinung.",
      {AN: "m"}, {
    "start": n(AN, "Oye, este fin de semana vamos de paseo. ¿Qué te parece Mérida?", "Sag mal, am Wochenende machen wir einen Ausflug. Was hältst du von Mérida?",
               "Sag deine Meinung zu Mérida.", [
        o("Gute Idee", ["buena idea", "me parece bien", "me encanta", "chevere", "perfecto"], "¡Me parece una buena idea!", "Finde ich eine gute Idee!", "transporte"),
        o("Lieber Strand", ["playa", "prefiero", "mejor"], "Mmm, creo que es mejor ir a la playa.", "Hm, ich glaube, Strand ist besser.", "playa"),
    ]),
    "playa": n(AN, "¿La playa? ¡Pero hace mucho calor! En Mérida hace fresco.", "Strand? Aber da ist es so heiß! In Mérida ist es frisch.",
               "Widersprich – oder gib nach.", [
        o("Widersprechen", ["no estoy de acuerdo", "pero", "me gusta el calor", "el mar"], "No estoy de acuerdo. Me gusta el calor y el mar.", "Da bin ich anderer Meinung. Ich mag die Hitze und das Meer.", "compromiso"),
        o("Nachgeben", ["tienes razon", "esta bien", "de acuerdo", "dale"], "Tienes razón, vamos a Mérida.", "Du hast recht, fahren wir nach Mérida.", "transporte"),
    ]),
    "compromiso": n(AN, "Bueno… ¿y si vamos a la playa el sábado y a Mérida el domingo?", "Na gut … und wenn wir am Samstag an den Strand fahren und am Sonntag nach Mérida?",
                    "Stimm dem Kompromiss zu.", [
        o("Zustimmen", ["buena idea", "perfecto", "de acuerdo", "me parece bien", "dale"], "¡Perfecto, me parece muy bien!", "Perfekt, finde ich sehr gut!", "transporte"),
    ]),
    "transporte": n(AN, "¿Y cómo vamos? ¿En bus o en carro?", "Und wie fahren wir? Mit dem Bus oder mit dem Auto?", "Sag, was du besser findest, und warum.", [
        o("Bus", ["bus", "autobus"], "Creo que el bus es mejor, porque es más barato.", "Ich finde den Bus besser, weil er billiger ist.", "bus"),
        o("Auto", ["carro", "auto", "coche"], "Mejor en carro, porque es más rápido.", "Lieber mit dem Auto, weil es schneller ist.", "carro"),
    ]),
    "bus": n(AN, "Mmm, pero el bus tarda mucho. Son ocho horas.", "Hm, aber der Bus braucht lang. Das sind acht Stunden.",
             "Sag, dass es dir nichts ausmacht – oder nimm doch das Auto.", [
        o("Macht nichts", ["no importa", "no hay problema", "esta bien", "de acuerdo"], "No importa, me gusta viajar en bus.", "Macht nichts, ich fahre gern Bus.", "hora"),
        o("Doch Auto", ["carro", "auto"], "Entonces mejor en carro.", "Dann lieber mit dem Auto.", "carro"),
    ]),
    "carro": n(AN, "¡Dale! Yo manejo. ¿A qué hora salimos?", "Abgemacht! Ich fahre. Um wie viel Uhr fahren wir los?", "Schlag eine Uhrzeit vor.", [
        o("Uhrzeit", ["a las", "temprano", "manana"], "A las seis de la mañana, temprano.", "Um sechs Uhr früh, zeitig.", "plan"),
    ]),
    "hora": n(AN, "Bueno, el bus sale a las siete. ¿Te parece bien?", "Gut, der Bus fährt um sieben. Passt dir das?", "Stimm zu.", [
        o("Passt", ["si", "me parece bien", "perfecto", "dale", "de acuerdo"], "Sí, me parece bien.", "Ja, passt mir.", "plan"),
    ]),
    "plan": n(AN, "¿Y qué quieres hacer en Mérida? ¿Subir en el teleférico o ir al mercado?", "Und was willst du in Mérida machen? Mit der Seilbahn hoch oder auf den Markt?",
              "Sag, was du lieber machen willst, und warum.", [
        o("Seilbahn", ["teleferico", "subir", "montana"], "Me parece mejor el teleférico, porque la vista es increíble.", "Ich finde die Seilbahn besser, weil die Aussicht unglaublich ist.", "fin"),
        o("Markt", ["mercado", "comprar", "comida"], "Prefiero el mercado, porque me encanta la comida.", "Lieber den Markt, weil ich das Essen liebe.", "fin"),
    ]),
    "fin": n(AN, "¡Chévere! Va a ser un fin de semana buenísimo.", "Super! Das wird ein tolles Wochenende."),
})

scene("s13-que-paso", "Was ist passiert?", "Eine Geschichte erzählen", "⏰", 29,
      "Du kommst eine Stunde zu spät ins Café. Valentina wartet schon.",
      {VA: "f"}, {
    "start": n(VA, "¡Por fin! ¿Qué te pasó? ¡Te estoy esperando desde las cuatro!", "Endlich! Was ist passiert? Ich warte seit vier Uhr auf dich!",
               "Entschuldige dich.", [
        o("Entschuldigen", ["perdon", "disculpa", "lo siento"], "¡Perdón, perdón! Fue un día muy loco.", "Entschuldige! Das war ein verrückter Tag.", "que_paso"),
    ]),
    "que_paso": n(VA, "Cuéntame, ¿qué pasó?", "Erzähl, was ist passiert?", "Erzähl, wo du warst: die Bühne der Geschichte.", [
        o("Bühne", ["estaba", "iba", "caminaba", "esperaba"], "Estaba en el centro, iba al banco…", "Ich war im Zentrum, auf dem Weg zur Bank …", "entonces"),
    ]),
    "entonces": n(VA, "¿Y entonces?", "Und dann?", "Erzähl, was plötzlich passiert ist.", [
        o("Regen", ["llover", "lluvia", "llovio"], "De repente empezó a llover muchísimo.", "Plötzlich fing es heftig an zu regnen.", "lluvia"),
        o("Handy gestohlen", ["celular", "robaron", "perdi"], "Y de repente me robaron el celular.", "Und plötzlich wurde mir das Handy gestohlen.", "celular"),
        o("Bus kam nicht", ["bus", "no paso", "no llego"], "El bus no llegó y tuve que caminar.", "Der Bus kam nicht, und ich musste laufen.", "bus"),
    ]),
    "lluvia": n(VA, "¡Ay, sí! ¡Qué vaina con la lluvia! ¿Y qué hiciste?", "Oh ja! So ein Mist mit dem Regen! Und was hast du gemacht?",
                "Erzähl, was du dann gemacht hast.", [
        o("Dann …", ["me quede", "espere", "tome", "entre", "fui"], "Me quedé en una tienda y esperé.", "Ich bin in einem Laden geblieben und habe gewartet.", "fin_bien"),
    ]),
    "celular": n(VA, "¡No puede ser! ¿Estás bien? ¿Fuiste a la policía?", "Das gibt's nicht! Geht's dir gut? Warst du bei der Polizei?",
                 "Sag, ob du bei der Polizei warst.", [
        o("Ja", ["si", "fui"], "Sí, fui a la policía, por eso llegué tarde.", "Ja, ich war bei der Polizei, deshalb komme ich zu spät.", "fin_policia"),
        o("Noch nicht", ["no", "todavia"], "No, todavía no. Primero vine aquí.", "Nein, noch nicht. Ich bin zuerst hergekommen.", "fin_despues"),
    ]),
    "bus": n(VA, "¡Siempre lo mismo con el bus! ¿Caminaste mucho?", "Immer dasselbe mit dem Bus! Bist du weit gelaufen?", "Sag, wie lange du gelaufen bist.", [
        o("Dauer", ["minutos", "hora", "mucho", "camine"], "Sí, caminé cuarenta minutos.", "Ja, ich bin vierzig Minuten gelaufen.", "fin_bien"),
    ]),
    "fin_bien": n(VA, "¡Pobrecito! Bueno, lo importante es que estás aquí. ¿Un cafecito?", "Du Armer! Na ja, Hauptsache, du bist da. Einen Kaffee?"),
    "fin_policia": n(VA, "¡Qué susto! Ven, siéntate. Te invito un café.", "Was für ein Schreck! Komm, setz dich. Ich lad dich auf einen Kaffee ein."),
    "fin_despues": n(VA, "Tranquilo, después vamos juntos a la policía.", "Keine Sorge, nachher gehen wir zusammen zur Polizei."),
})

scene("s14-consejo", "Ein Rat für Andrés", "Zuhören und Ratschläge geben", "🧘", 31,
      "Andrés ruft dich an. Er klingt müde.",
      {AN: "m"}, {
    "start": n(AN, "Pana, estoy agotado. Trabajo todo el día y no duermo bien.", "Mann, ich bin völlig erschöpft. Ich arbeite den ganzen Tag und schlafe schlecht.",
               "Frag, was los ist – oder gib gleich einen Rat.", [
        o("Nachfragen", ["que te pasa", "por que", "que pasa"], "¿Qué te pasa? ¿Por qué trabajas tanto?", "Was ist los? Warum arbeitest du so viel?", "trabajo"),
        o("Rat geben", ["deberias", "te recomiendo", "por que no", "es mejor", "descans*"], "Deberías descansar un poco.", "Du solltest dich ein bisschen ausruhen.", "descansar"),
    ]),
    "trabajo": n(AN, "Mi jefe quiere todo para ayer. Y además mi mamá está enferma.", "Mein Chef will alles bis gestern. Und dazu ist meine Mama krank.",
                 "Gib ihm einen Rat.", [
        o("Rat", ["deberias", "te recomiendo", "por que no", "es mejor", "hay que"], "Deberías hablar con tu jefe.", "Du solltest mit deinem Chef reden.", "dormir"),
    ]),
    "descansar": n(AN, "Sí, pero no puedo. Tengo mucho trabajo.", "Ja, aber ich kann nicht. Ich habe so viel Arbeit.", "Gib einen konkreten Rat.", [
        o("Konkreter Rat", ["deberias", "te recomiendo", "por que no", "es mejor", "hay que"], "¿Por qué no tomas unos días libres?", "Warum nimmst du dir nicht ein paar Tage frei?", "dormir"),
    ]),
    "dormir": n(AN, "Mmm, tienes razón. ¿Y qué hago para dormir mejor?", "Hm, du hast recht. Und was mache ich, um besser zu schlafen?", "Gib einen Rat zum Schlafen.", [
        o("Schlaf-Tipp", ["deberias", "no deberias", "te recomiendo", "es mejor", "hay que", "por que no"], "No deberías tomar café en la noche.", "Du solltest abends keinen Kaffee trinken.", "relajarse"),
    ]),
    "relajarse": n(AN, "¡Es verdad! Tomo como cinco cafés al día. ¿Y tú qué haces para relajarte?", "Stimmt! Ich trinke so fünf Kaffee am Tag. Und was machst du, um dich zu entspannen?",
                   "Erzähl, was du zur Entspannung machst.", [
        o("Entspannung", ["corro", "camino", "leo", "escucho", "bailo", "voy", "juego", "me gusta"], "Yo corro y escucho música. Me ayuda mucho.", "Ich laufe und höre Musik. Das hilft mir sehr.", "fin"),
    ]),
    "fin": n(AN, "¡Échale pichón! Mañana salgo a correr contigo. ¡Gracias, pana!", "Na dann, los! Morgen gehe ich mit dir laufen. Danke, Kumpel!"),
})

scene("s15-cumpleanos", "Carmens Geburtstag", "Gratulieren, schenken, wünschen", "🎂", 33,
      "Carmen feiert Geburtstag und hat dich eingeladen. Du hast ein Geschenk dabei.",
      {C: "f"}, {
    "start": n(C, "¡Hola! ¡Qué bueno que viniste!", "Hallo! Wie schön, dass du gekommen bist!", "Gratulier ihr zum Geburtstag.", [
        o("Gratulieren", ["feliz cumpleanos", "felicidades"], "¡Feliz cumpleaños, Carmen!", "Alles Gute zum Geburtstag, Carmen!", "regalo"),
    ]),
    "regalo": n(C, "¡Gracias! ¡Ay, qué bonito paquete!", "Danke! Oh, was für ein hübsches Päckchen!", "Gib ihr das Geschenk und sag, dass es für sie ist.", [
        o("Schenken", ["para ti", "regalo", "es para"], "Esto es para ti. Espero que te guste.", "Das ist für dich. Ich hoffe, es gefällt dir.", "abrir"),
    ]),
    "abrir": n(C, "¡Un libro de cocina austriaca! ¡Me encanta! ¿Cuántos años crees que cumplo?", "Ein österreichisches Kochbuch! Ich liebe es! Was glaubst du, wie alt ich werde?",
               "Rate ihr Alter – charmant!", [
        o("Raten", ["veint*", "treint*", "cumples", "anos", "no se"], "¿Veinticinco?", "Fünfundzwanzig?", "edad"),
    ]),
    "edad": n(C, "¡Jaja, qué amable! Cumplo treinta y dos.", "Haha, wie lieb! Ich werde zweiunddreißig.", "Wünsch ihr etwas: ¡Que …!", [
        o("Wünschen", ["que", "ojala", "espero que"], "¡Que cumplas muchos más!", "Auf viele weitere Jahre!", "torta"),
    ]),
    "torta": n(C, "¡Gracias! Ahora vamos a picar la torta. ¿En Austria cómo se celebra el cumpleaños?", "Danke! Jetzt schneiden wir die Torte an. Wie feiert man in Österreich Geburtstag?",
               "Erzähl, wie man in Österreich Geburtstag feiert.", [
        o("Erzählen", ["se celebra", "se come", "se canta", "fiesta", "torta", "tarta", "con la familia"], "En Austria se celebra con torta, café y la familia.", "In Österreich feiert man mit Torte, Kaffee und der Familie.", "cantar"),
    ]),
    "cantar": n(C, "¡Igualito que aquí! Bueno… ¡a cantar! ¿Cantas con nosotros?", "Genau wie hier! Also … jetzt wird gesungen! Singst du mit?",
                "Sag zu – oder sag, dass du das Lied nicht kennst.", [
        o("Mitsingen", ["si", "claro", "dale", "vamos"], "¡Claro que sí!", "Na klar!", "fin"),
        o("Lied unbekannt", ["no conozco", "no me se", "cancion"], "No conozco la canción, pero aplaudo.", "Ich kenne das Lied nicht, aber ich klatsche.", "fin_aplauso"),
    ]),
    "fin": n(C, "¡Ay, qué noche tan linda! ¡Gracias por venir!", "Ach, was für ein schöner Abend! Danke, dass du gekommen bist!"),
    "fin_aplauso": n(C, "¡Jaja, perfecto! Aplaudir también cuenta.", "Haha, perfekt! Klatschen zählt auch."),
})

scene("s16-futuro", "Pläne fürs nächste Jahr", "Über Zukunft und Träume reden", "🔭", 34,
      "Du sitzt mit Valentina am Abend auf der Terrasse. Ihr redet über die Zukunft.",
      {VA: "f"}, {
    "start": n(VA, "Oye, ¿qué vas a hacer el próximo año?", "Sag mal, was machst du nächstes Jahr?", "Erzähl einen Plan, im Futur.", [
        o("Plan", ["viajare", "volvere", "estudiare", "hablare", "ire", "hare", "voy a", "quiero"], "El próximo año volveré a Venezuela.", "Nächstes Jahr komme ich wieder nach Venezuela.", "donde"),
    ]),
    "donde": n(VA, "¡Qué bien! ¿Y adónde irás?", "Wie schön! Und wohin wirst du fahren?", "Sag, wohin du reisen wirst.", [
        o("Ziel", ["ire", "viajare", "merida", "playa", "los roques", "caracas", "acarigua"], "Iré a Mérida y a Los Roques.", "Ich fahre nach Mérida und auf die Los Roques.", "cuando"),
    ]),
    "cuando": n(VA, "¿Y cuándo será?", "Und wann wird das sein?", "Sag den Monat.", [
        o("Monat", MONTHS, "Será en diciembre, para la Navidad.", "Im Dezember, zu Weihnachten.", "sueno"),
    ]),
    "sueno": n(VA, "¡Qué chévere! ¿Y cuál es tu gran sueño?", "Super! Und was ist dein großer Traum?", "Erzähl deinen Traum.", [
        o("Traum", ["mi sueno", "quiero", "algun dia", "sere", "tendre", "vivire", "me gustaria"], "Mi sueño es hablar español perfectamente.", "Mein Traum ist es, perfekt Spanisch zu sprechen.", "europa_q"),
    ]),
    "europa_q": n(VA, "¡Lo vas a lograr! Yo algún día viviré en Europa.", "Das schaffst du! Ich werde eines Tages in Europa leben.",
                  "Frag, wo in Europa – oder lade sie ein.", [
        o("Nachfragen", ["donde", "que pais", "en que"], "¿Dónde vivirás?", "Wo wirst du wohnen?", "europa"),
        o("Einladen", ["ojala", "visitarnos", "viena", "ven"], "¡Ojalá! Puedes visitarnos en Viena.", "Hoffentlich! Du kannst uns in Wien besuchen.", "fin"),
    ]),
    "europa": n(VA, "Quizás en España… o en Viena, ¡ya veremos!", "Vielleicht in Spanien … oder in Wien, mal sehen!", "Lade sie nach Wien ein.", [
        o("Einladen", ["viena", "visitar", "ven", "bienvenida", "casa", "esperamos"], "¡Ven a Viena! Te esperamos en casa.", "Komm nach Wien! Wir warten auf dich.", "fin"),
    ]),
    "fin": n(VA, "¡Dale! Si Dios quiere, nos vemos allá.", "Abgemacht! So Gott will, sehen wir uns dort."),
})

scene("s17-consolar", "Valentina ist traurig", "Mitgefühl zeigen und trösten", "🫂", 36,
      "Du triffst Valentina im Park. Sie sitzt allein auf einer Bank und schaut traurig.",
      {VA: "f"}, {
    "start": n(VA, "Hola…", "Hallo … (leise)", "Frag, was los ist.", [
        o("Nachfragen", ["que te pasa", "que pasa", "estas bien", "como te sientes"], "¿Qué te pasa? ¿Estás bien?", "Was ist los? Geht's dir gut?", "problema"),
    ]),
    "problema": n(VA, "No mucho… Es que mi hermano se va a vivir a Chile.", "Nicht so … Mein Bruder zieht nach Chile.", "Zeig Mitgefühl.", [
        o("Mitgefühl", ["lo siento", "que triste", "ay", "entiendo"], "¡Ay, lo siento mucho!", "Oh, das tut mir sehr leid!", "extranar"),
    ]),
    "extranar": n(VA, "Lo voy a extrañar muchísimo.", "Ich werde ihn so sehr vermissen.", "Tröste sie.", [
        o("Trösten", ["no te preocupes", "animo", "tranquila", "pueden hablar", "videollamada", "pronto", "visitar"], "¡Ánimo! Pueden hablar todos los días por videollamada.", "Kopf hoch! Ihr könnt jeden Tag per Videoanruf reden.", "mejor"),
    ]),
    "mejor": n(VA, "Sí, es verdad… Gracias, me siento un poco mejor.", "Ja, stimmt … Danke, mir geht's schon etwas besser.", "Schlag etwas vor, das sie aufmuntert.", [
        o("Vorschlag", ["vamos", "por que no", "quieres", "te invito"], "¿Quieres ir a tomar un café? Te invito.", "Willst du einen Kaffee trinken gehen? Ich lad dich ein.", "fin"),
    ]),
    "fin": n(VA, "¡Dale! Me alegra mucho tenerte como amigo.", "Gern! Ich bin so froh, dass du mein Freund bist."),
})

scene("s18-arepas", "Arepas mit Rosa", "Zutaten, Schritte, probieren", "🫓", 37,
      "Rosa bringt dir in ihrer Küche bei, wie man Arepas macht.",
      {RO: "f"}, {
    "start": n(RO, "¡Hoy aprendes a hacer arepas! ¿Qué necesitamos?", "Heute lernst du, Arepas zu machen! Was brauchen wir?", "Zähl die Zutaten auf.", [
        o("Zutaten", ["harina", "agua", "sal", "aceite"], "Harina de maíz, agua y sal.", "Maismehl, Wasser und Salz.", "cantidad"),
    ]),
    "cantidad": n(RO, "¡Muy bien! ¿Cuánta harina?", "Sehr gut! Wie viel Mehl?", "Sag die Menge.", [
        o("Menge", ["taza*", "dos", "una", "tres"], "Dos tazas de harina.", "Zwei Tassen Mehl.", "mezclar"),
    ]),
    "mezclar": n(RO, "Perfecto. ¿Y qué hacemos con el agua y la sal?", "Perfekt. Und was machen wir mit dem Wasser und dem Salz?", "Sag den nächsten Schritt.", [
        o("Schritt", ["mezcl*", "agreg*", "pon*", "ech*"], "Mezclamos todo con la harina.", "Wir mischen alles mit dem Mehl.", "masa"),
    ]),
    "masa": n(RO, "¡Eso! Amasa, amasa… ¿Así está bien la masa?", "Genau! Kneten, kneten … Passt der Teig so?", "Sag, ob er gut ist oder zu trocken.", [
        o("Passt", ["bien", "perfect*", "lista"], "Sí, está perfecta.", "Ja, er ist perfekt.", "formar"),
        o("Zu trocken", ["seca", "dura", "mas agua", "un poco de agua"], "Está un poco seca. ¿Agrego más agua?", "Er ist etwas trocken. Soll ich mehr Wasser dazugeben?", "agua"),
    ]),
    "agua": n(RO, "Sí, un poquito más. ¡Ahora sí!", "Ja, noch ein bisschen. Jetzt passt's!", "Frag, was als Nächstes kommt.", [
        o("Nächster Schritt", ["y ahora", "que hago", "despues", "luego"], "¿Y ahora qué hago?", "Und was mache ich jetzt?", "formar"),
    ]),
    "formar": n(RO, "Ahora haces bolitas y las aplastas así. Luego, al budare.", "Jetzt formst du Kugeln und drückst sie so flach. Dann auf die Platte.",
                "Frag, wie lange sie backen.", [
        o("Wie lange?", ["cuanto tiempo", "minutos", "cuando", "esta lista"], "¿Cuánto tiempo en el budare?", "Wie lange auf der Platte?", "tiempo"),
    ]),
    "tiempo": n(RO, "Unos diez minutos de cada lado. Está lista cuando suena hueca.", "Etwa zehn Minuten pro Seite. Sie ist fertig, wenn sie hohl klingt.",
                "Probier und sag, wie sie schmeckt.", [
        o("Loben", ["rico", "rica", "riquisim*", "delicios*", "full bueno", "buenisim*", "me encanta"], "¡Mmm, está riquísima!", "Mmm, die ist superlecker!", "fin"),
    ]),
    "fin": n(RO, "¡Ya eres medio venezolano, mijo!", "Jetzt bist du schon ein halber Venezolaner, mein Lieber!"),
})

scene("s19-despedida", "Abschied am Flughafen", "Danken, zurückblicken, wiederkommen", "✈️", 40,
      "Der Urlaub ist vorbei. Andrés und Rosa bringen dich zum Flughafen.",
      {AN: "m", RO: "f"}, {
    "start": n(AN, "Bueno, pana… llegó el día.", "Tja, Kumpel … jetzt ist es so weit.", "Sag, wie du dich fühlst.", [
        o("Gefühl", ["triste", "feliz", "me siento", "estoy", "contento"], "Estoy un poco triste, pero muy feliz.", "Ich bin ein bisschen traurig, aber sehr glücklich.", "gracias"),
    ]),
    "gracias": n(RO, "¡Ay, mijo, te vamos a extrañar!", "Ach, mein Lieber, wir werden dich vermissen!", "Bedank dich für alles.", [
        o("Danken", ["gracias"], "¡Gracias por todo! Me sentí como en casa.", "Danke für alles! Ich habe mich wie zu Hause gefühlt.", "mejor"),
    ]),
    "mejor": n(AN, "¿Y qué fue lo mejor del viaje?", "Und was war das Schönste an der Reise?", "Erzähl, was am schönsten war.", [
        o("Das Schönste", ["lo mejor", "me gusto", "me encanto", "fue", "la playa", "merida", "las arepas", "la familia"], "Lo mejor fue la familia, y las arepas de tu mamá.", "Das Schönste war die Familie und die Arepas deiner Mama.", "espanol"),
    ]),
    "espanol": n(RO, "¡Y hablas español muy bien! ¿Cómo aprendiste?", "Und du sprichst so gut Spanisch! Wie hast du das gelernt?", "Erzähl, wie du gelernt hast.", [
        o("Erzählen", ["estudie", "aprendi", "todos los dias", "escuchaba", "practicaba", "corria", "desde hace"], "Estudié todos los días, ¡también cuando corría!", "Ich habe jeden Tag gelernt, auch beim Laufen!", "volver"),
    ]),
    "volver": n(AN, "¿Y cuándo vuelves?", "Und wann kommst du wieder?", "Sag, wann du wiederkommst – im Futur oder mit ojalá.", [
        o("Wiederkommen", ["volvere", "vuelvo", "el proximo", "ojala", "si dios quiere", "navidad", "pronto"], "Volveré en Navidad, si Dios quiere.", "Ich komme zu Weihnachten wieder, so Gott will.", "invitar"),
    ]),
    "invitar": n(AN, "¡Eso! Y la próxima vez yo voy a Viena.", "Genau! Und nächstes Mal komme ich nach Wien.", "Freu dich und lade ihn ein.", [
        o("Einladen", ["ven", "bienvenido", "te espero", "te esperamos", "casa", "claro"], "¡Claro! Te esperamos en casa.", "Klar! Wir warten bei uns auf dich.", "fin"),
    ]),
    "fin": n(RO, "¡Dios te bendiga, mijo! ¡Buen viaje!", "Gott segne dich, mein Lieber! Gute Reise!"),
})


FE = "Ferretero"
scene("s20-ferreteria", "In der Eisenwarenhandlung", "Ein fehlendes Wort umschreiben", "🔧", 41,
      "Bei Rosa tropft der Wasserhahn. Du sollst in der Ferretería etwas kaufen, aber du kennst kein einziges Wort dafür.",
      {FE: "m"}, {
    "start": n(FE, "¡Buenas! ¿En qué le puedo ayudar?", "Hallo! Wie kann ich Ihnen helfen?", "Gewinn Zeit und sag, dass dir das Wort fehlt.", [
        o("Zeit gewinnen", ["este", "a ver", "como se dice", "no se como", "no me acuerdo"], "Este… no sé cómo se dice en español.", "Ähm … ich weiß nicht, wie man das auf Spanisch sagt.", "describir"),
    ]),
    "describir": n(FE, "Tranquilo. Explíqueme para qué sirve.", "Keine Sorge. Erklären Sie mir, wofür es ist.", "Beschreib es: Es ist ein Ding, mit dem man …", [
        o("Werkzeug", ["sirve para", "una cosa que", "es como", "se usa para"], "Es una cosa que sirve para cerrar bien el agua.", "Ein Ding, mit dem man das Wasser richtig zudreht.", "pregunta"),
    ]),
    "pregunta": n(FE, "¿Una llave de paso? ¿O un empaque para el grifo?", "Einen Absperrhahn? Oder eine Dichtung für den Wasserhahn?", "Frag nach, was das zweite Wort bedeutet.", [
        o("Nachfragen", ["que significa", "que es", "como asi", "empaque"], "¿Qué significa empaque?", "Was bedeutet empaque?", "explica"),
    ]),
    "explica": n(FE, "Es una cosita de goma que va dentro del grifo. Cuando se daña, el grifo gotea.", "Ein kleines Gummiteil im Wasserhahn. Wenn es kaputt ist, tropft der Hahn.", "Sag, dass du genau das brauchst, und frag nach dem Preis.", [
        o("Genau das", ["lo que necesito", "eso es", "exacto", "justo", "cuanto", "cuesta"], "¡Eso es justo lo que necesito! ¿Cuánto cuesta?", "Genau das brauche ich! Was kostet das?", "precio"),
        o("Lieber beides", ["los dos", "ambos", "tambien", "y la llave"], "Mejor me llevo los dos, por si acaso.", "Ich nehme lieber beides, sicherheitshalber.", "precio"),
    ]),
    "precio": n(FE, "Son dos dólares. ¿Necesita algo más?", "Das macht zwei Dollar. Brauchen Sie noch etwas?", "Bedank dich und verabschiede dich.", [
        o("Abschied", ["nada mas", "no gracias", "gracias", "eso es todo"], "No, gracias, eso es todo. ¡Muy amable!", "Nein danke, das ist alles. Sehr freundlich!", "fin"),
    ]),
    "fin": n(FE, "¡A la orden! Y ya sabe: empaque.", "Gern geschehen! Und jetzt wissen Sie's: empaque."),
})

AN2 = "Andrés"
scene("s21-mala-suerte", "Ein Tag mit Pech", "Von Missgeschicken erzählen", "🙈", 47,
      "Du kommst eine Stunde zu spät zum Treffen mit Andrés. Er wartet schon an der Plaza Bolívar.",
      {AN2: "m"}, {
    "start": n(AN2, "¡Chamo, por fin! ¿Qué te pasó?", "Mann, endlich! Was ist dir passiert?", "Entschuldige dich und erzähl das erste Missgeschick.", [
        o("Vergessen", ["se me olvido", "se me olvidaron", "se me quedo", "se me quedaron"], "¡Perdón! Se me olvidaron las llaves y tuve que volver.", "Entschuldige! Ich habe die Schlüssel vergessen und musste zurück.", "otro"),
        o("Runtergefallen", ["se me cayo", "se me rompio"], "¡Perdón! Se me cayó el teléfono y se rompió la pantalla.", "Entschuldige! Mir ist das Handy runtergefallen und der Bildschirm ist kaputt.", "otro"),
    ]),
    "otro": n(AN2, "¡No me digas! ¿Y por qué no me escribiste?", "Was du nicht sagst! Und warum hast du mir nicht geschrieben?", "Erklär es: Der Akku war leer oder der Strom war weg.", [
        o("Akku oder Strom", ["se me descargo", "se fue la luz", "no tenia bateria", "se me acabo"], "Se me descargó el teléfono, y en la casa se fue la luz.", "Mein Akku war leer, und zu Hause war der Strom weg.", "risa"),
    ]),
    "risa": n(AN2, "Jajaja, ¡qué vaina! ¿Y ahora qué hacemos?", "Haha, so ein Mist! Und was machen wir jetzt?", "Schlag etwas vor, höflich mit der Möglichkeitsform.", [
        o("Vorschlag", ["podriamos", "me gustaria", "que tal si", "vamos", "te invito"], "Podríamos ir a comer algo. Te invito, por la espera.", "Wir könnten etwas essen gehen. Ich lade dich ein, fürs Warten.", "cartera"),
    ]),
    "cartera": n(AN2, "¡Eso sí! Pero… ¿trajiste la cartera, o también se te quedó?", "Das passt! Aber … hast du die Geldbörse dabei, oder hast du die auch liegen lassen?", "Sag, dass du sie dabei hast, oder gesteh, dass du sie vergessen hast.", [
        o("Dabei", ["la traje", "aqui esta", "aqui la tengo", "si"], "¡Sí, aquí la tengo! Por lo menos eso no se me olvidó.", "Ja, hier ist sie! Wenigstens die habe ich nicht vergessen.", "fin"),
        o("Vergessen", ["se me olvido", "se me quedo", "no la traje"], "Ay… creo que se me quedó en la casa.", "Oh … ich glaube, die liegt noch zu Hause.", "fin2"),
    ]),
    "fin": n(AN2, "¡Menos mal! Vamos, que tengo un hambre…", "Gott sei Dank! Komm, ich habe solchen Hunger …"),
    "fin2": n(AN2, "¡No puede ser! Tranquilo, hoy invito yo. Pero la próxima, pagas tú.", "Das gibt's doch nicht! Keine Sorge, heute lade ich ein. Aber nächstes Mal zahlst du."),
})

AN3 = "Andrés"; TR2 = "Tío Ramón"
scene("s22-sobremesa", "Sobremesa mit der Familie", "Weitererzählen, nachhaken, taktvoll bleiben", "🗣️", 48,
      "Nach dem Mittagessen bei Rosa bleiben alle sitzen. Onkel Ramón will wissen, was es Neues gibt.",
      {TR2: "m", AN3: "m"}, {
    "start": n(TR2, "Lukas, ¿qué te dijo Valentina por teléfono?", "Lukas, was hat dir Valentina am Telefon gesagt?", "Erzähl weiter, was Valentina gesagt hat.", [
        o("Weitererzählen", ["me dijo que", "dice que", "me conto que"], "Me dijo que venía en diciembre y que les manda saludos.", "Sie hat gesagt, dass sie im Dezember kommt, und lässt euch grüßen.", "pregunta"),
    ]),
    "pregunta": n(AN3, "¿Y no te preguntó nada de mí?", "Und hat sie nichts über mich gefragt?", "Erzähl, was sie gefragt hat.", [
        o("Gefragt", ["me pregunto si", "pregunto si", "me pregunto"], "Sí, me preguntó si seguías con la novia de Maracaibo.", "Doch, sie hat gefragt, ob du noch mit der Freundin aus Maracaibo zusammen bist.", "politica"),
    ]),
    "politica": n(TR2, "Jajaja. Bueno, ¿y tú qué piensas de la situación del país, Lukas?", "Haha. Na, und was hältst du von der Lage im Land, Lukas?", "Bleib taktvoll: Gib keine Meinung ab, frag lieber nach.", [
        o("Nachfragen", ["como lo vive", "como lo vives", "que piensa usted", "no se mucho"], "La verdad, no sé mucho del tema. ¿Cómo lo vive usted?", "Ehrlich gesagt weiß ich nicht viel darüber. Wie erleben Sie das?", "historia"),
        o("Ausweichen", ["prefiero no", "cambiamos de tema", "mejor hablemos"], "Prefiero no hablar de política. ¿Cambiamos de tema?", "Ich rede lieber nicht über Politik. Wechseln wir das Thema?", "tema"),
    ]),
    "historia": n(TR2, "Ha sido duro. Mi hijo se fue a Chile, y lo extraño mucho.", "Es war hart. Mein Sohn ist nach Chile gegangen, und ich vermisse ihn sehr.", "Zeig Mitgefühl und frag nach dem Sohn.", [
        o("Mitgefühl", ["debe ser", "lo siento", "te entiendo", "lo entiendo", "como esta"], "Debe ser muy difícil. ¿Y cómo está él allá?", "Das muss sehr schwer sein. Und wie geht es ihm dort?", "fin"),
    ]),
    "tema": n(TR2, "¡Tienes razón, mijo! Mejor cuéntame de Austria. ¿Es verdad que allá nieva?", "Du hast recht, mein Junge! Erzähl mir lieber von Österreich. Stimmt es, dass es dort schneit?", "Antworte und erzähl etwas über den Winter.", [
        o("Winter", ["nieva", "nieve", "frio", "invierno", "si"], "¡Sí! En invierno nieva mucho y hace mucho frío.", "Ja! Im Winter schneit es viel und es ist sehr kalt.", "fin"),
    ]),
    "fin": n(TR2, "Me cae bien este muchacho. ¡Rosa, tráele otro cafecito!", "Der Junge gefällt mir. Rosa, bring ihm noch ein Käffchen!"),
})


PB = "Pablo"
scene("s23-pablo", "Pablo aus Madrid", "Spanier verstehen, lateinamerikanisch antworten", "🇪🇸", 26,
      "Valentinas Freund Pablo aus Madrid ist in Acarigua. Er spricht dich und Ana mit vosotros an. Du verstehst ihn und antwortest ganz normal.",
      {PB: "m"}, {
    "start": n(PB, "¡Hola! Vosotros sois Lukas y Ana, ¿verdad?", "Hallo! Ihr seid Lukas und Ana, oder?", "Bestätige und stell euch vor.", [
        o("Vorstellen", ["somos", "soy", "mucho gusto", "encantado", "encantada"], "Sí, somos Lukas y Ana. ¡Mucho gusto!", "Ja, wir sind Lukas und Ana. Freut mich!", "donde"),
    ]),
    "donde": n(PB, "¡Encantado! ¿Y de dónde sois?", "Freut mich! Und woher seid ihr?", "Sag, woher ihr kommt.", [
        o("Herkunft", ["somos de", "soy de", "austria", "viena", "venezuela"], "Yo soy de Austria y Ana es de Venezuela.", "Ich bin aus Österreich, und Ana ist aus Venezuela.", "cuanto"),
    ]),
    "cuanto": n(PB, "¡Qué guay! ¿Y cuánto tiempo os quedáis en Acarigua?", "Wie cool! Und wie lange bleibt ihr in Acarigua?", "Sag, wie lange ihr bleibt.", [
        o("Dauer", ["semana", "semanas", "dias", "mes", "hasta"], "Nos quedamos dos semanas.", "Wir bleiben zwei Wochen.", "cena"),
    ]),
    "cena": n(PB, "¿Os apetece cenar con nosotros esta noche?", "Habt ihr Lust, heute Abend mit uns zu essen?", "Nimm an oder sag höflich ab.", [
        o("Zusagen", ["claro", "con mucho gusto", "me encantaria", "nos encantaria", "si", "dale"], "¡Claro, con mucho gusto! ¿A qué hora?", "Klar, sehr gern! Um wie viel Uhr?", "hora"),
        o("Absagen", ["no podemos", "lo siento", "otro dia", "manana"], "Lo siento, hoy no podemos. ¿Mañana?", "Tut mir leid, heute können wir nicht. Morgen?", "manana"),
    ]),
    "hora": n(PB, "A las nueve. Venid a la plaza, ¿vale?", "Um neun. Kommt zur Plaza, okay?", "Sag zu, und frag, ob ihr etwas mitbringen sollt.", [
        o("Mitbringen", ["llevamos", "llevo", "traemos", "algo", "dale", "perfecto"], "¡Dale! ¿Llevamos algo?", "Abgemacht! Sollen wir etwas mitbringen?", "fin"),
    ]),
    "manana": n(PB, "Vale, mañana entonces. ¡Llamadme cuando podáis!", "Okay, dann morgen. Ruft mich an, wenn ihr könnt!", "Versprich, dass ihr anruft.", [
        o("Anrufen", ["te llamo", "te llamamos", "te escribo", "te escribimos", "claro"], "¡Claro, te llamamos mañana!", "Klar, wir rufen dich morgen an!", "fin"),
    ]),
    "fin": n(PB, "¡Genial! ¡Hasta luego, chicos!", "Super! Bis später, ihr beiden!"),
})
SCENES[-1]["regions"] = {PB: "ES"}

if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for s in SCENES:
        (OUT / f"{s['id']}.json").write_text(json.dumps(s, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
        print("geschrieben:", s["id"])
