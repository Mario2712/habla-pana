"""Geschichten in normalem Tempo, eine zum Ende jedes Kapitels. Schreibt app/src/main/assets/stories/*.json."""
import json, pathlib

OUT = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/assets/stories"
STORIES = []
N = "Erzähler"

def story(id, title, subtitle, cover, after, intro, lines, questions, words=(), voices=None):
    STORIES.append({"id": id, "title": title, "subtitle": subtitle, "cover": cover, "after": after, "intro": intro,
                    "voices": voices or {N: "m"},
                    "lines": [{"speaker": s, "es": e, "de": d} for s, e, d in lines],
                    "questions": [{"question": q, "options": o, "answer": 0, "explanation": x} for q, o, x in questions],
                    "words": [{"es": a, "de": b} for a, b in words]})

story("g1-familia", "La familia de Andrés", "Andrés stellt sich und seine Familie vor", "👨‍👩‍👧", 4,
      "Andrés erzählt von sich, seiner Familie und seinem Freund Lukas.", [
    ("Andrés", "¡Hola! Me llamo Andrés y soy de Acarigua, en Venezuela.", "Hallo! Ich heiße Andrés und bin aus Acarigua, in Venezuela."),
    ("Andrés", "Tengo una familia grande.", "Ich habe eine große Familie."),
    ("Andrés", "Mi mamá se llama Rosa y mi papá se llama Luis.", "Meine Mama heißt Rosa und mein Papa heißt Luis."),
    ("Andrés", "Tengo dos hermanas: Daniela y Mariana.", "Ich habe zwei Schwestern: Daniela und Mariana."),
    ("Andrés", "Daniela es de Acarigua, pero ahora está en Caracas.", "Daniela ist aus Acarigua, aber jetzt ist sie in Caracas."),
    ("Andrés", "Mariana no tiene hijos, pero Daniela tiene una hija.", "Mariana hat keine Kinder, aber Daniela hat eine Tochter."),
    ("Andrés", "Mi pana Lukas es de Austria.", "Mein Kumpel Lukas ist aus Österreich."),
    ("Andrés", "Su esposa se llama Ana y es venezolana.", "Seine Frau heißt Ana und ist Venezolanerin."),
    ("Andrés", "Lukas siempre quiere un café con leche.", "Lukas will immer einen Kaffee mit Milch."),
    ("Andrés", "¡Y yo siempre quiero una arepa de queso!", "Und ich will immer eine Käse-Arepa!"),
    ("Andrés", "¿Y tú? ¿Tienes hermanos?", "Und du? Hast du Geschwister?"),
], [
    ("Woher kommt Andrés?", ["Aus Acarigua", "Aus Caracas", "Aus Österreich"], ""),
    ("Wie viele Schwestern hat Andrés?", ["Zwei", "Eine", "Keine"], "Tengo dos hermanas."),
    ("Wer hat eine Tochter?", ["Daniela", "Mariana", "Rosa"], "Daniela tiene una hija."),
    ("Was trinkt Lukas immer?", ["Kaffee mit Milch", "Saft", "Tee ohne Zucker"], "Un café con leche."),
], [("grande", "groß"), ("ahora", "jetzt"), ("siempre", "immer")], voices={"Andrés": "m"})

story("g2-lunes", "Un lunes en Acarigua", "Ein ganz normaler Montag", "🕗", 9,
      "Ein Montag im Leben von Andrés: Arbeit, Pause, Abend zu Hause.", [
    (N, "Hoy es lunes. Son las siete de la mañana.", "Heute ist Montag. Es ist sieben Uhr früh."),
    (N, "Andrés es mecánico y trabaja en un taller.", "Andrés ist Mechaniker und arbeitet in einer Werkstatt."),
    (N, "Trabaja de ocho a cinco, de lunes a viernes.", "Er arbeitet von acht bis fünf, Montag bis Freitag."),
    (N, "A la una, Andrés y sus compañeros comen empanadas.", "Um eins essen Andrés und seine Kollegen Empanadas."),
    (N, "Su jefe habla mucho. ¡Qué ladilla!", "Sein Chef redet viel. Wie nervig!"),
    (N, "A las cinco y media, Andrés está en casa.", "Um halb sechs ist Andrés zu Hause."),
    (N, "Le gusta mucho el béisbol, y los lunes hay béisbol en la televisión.", "Er mag Baseball sehr, und montags gibt es Baseball im Fernsehen."),
    ("Rosa", "Mijo, ¿qué hora es?", "Mein Junge, wie spät ist es?"),
    ("Andrés", "Son las nueve, mamá. ¡Y mañana trabajo a las ocho!", "Es ist neun, Mama. Und morgen arbeite ich um acht!"),
    (N, "Pero el sábado no trabaja.", "Aber am Samstag arbeitet er nicht."),
    (N, "¡El sábado es para bailar salsa!", "Der Samstag ist zum Salsatanzen da!"),
], [
    ("Was ist Andrés von Beruf?", ["Mechaniker", "Lehrer", "Arzt"], "Andrés es mecánico."),
    ("Bis wann arbeitet er?", ["Bis fünf", "Bis acht", "Bis eins"], "De ocho a cinco."),
    ("Was gibt es montags im Fernsehen?", ["Baseball", "Fußball", "Salsa"], ""),
    ("Was macht er am Samstag?", ["Salsa tanzen", "Arbeiten", "Baseball spielen"], ""),
], [("el taller", "die Werkstatt"), ("los compañeros", "die Kollegen"), ("el jefe", "der Chef"), ("la televisión", "das Fernsehen")],
   voices={N: "m", "Rosa": "f", "Andrés": "m"})

story("g3-playa", "El sábado en la playa", "Ein Ausflug ans Meer", "🏖️", 13,
      "Andrés und Lukas fahren am Wochenende ans Meer. Hör zu, was passiert ist.", [
    (N, "El sábado pasado, Andrés y Lukas fueron a la playa.", "Letzten Samstag sind Andrés und Lukas an den Strand gefahren."),
    (N, "Primero, Andrés trabajó un poco en el taller.", "Zuerst hat Andrés ein bisschen in der Werkstatt gearbeitet."),
    (N, "A las diez, Lukas lo llamó: «¿Vamos o no?»", "Um zehn hat Lukas ihn angerufen: „Fahren wir oder nicht?“"),
    (N, "Tomaron un bus a Puerto Cabello.", "Sie haben einen Bus nach Puerto Cabello genommen."),
    (N, "En la playa, Lukas habló con un señor de Colombia.", "Am Strand hat Lukas mit einem Herrn aus Kolumbien geredet."),
    (N, "Andrés compró dos cocos y dos empanadas.", "Andrés hat zwei Kokosnüsse und zwei Empanadas gekauft."),
    (N, "Por la tarde, bailaron salsa en un restaurante.", "Am Nachmittag haben sie in einem Restaurant Salsa getanzt."),
    (N, "Lukas bailó muy mal, ¡pero bailó mucho!", "Lukas hat sehr schlecht getanzt, aber viel!"),
    (N, "Volvieron a Acarigua a las once de la noche.", "Um elf Uhr nachts sind sie nach Acarigua zurückgekommen."),
    (N, "El domingo, Ana le preguntó a Lukas: «¿Y bailaste bien?»", "Am Sonntag hat Ana Lukas gefragt: „Und, hast du gut getanzt?“"),
    (N, "Lukas pensó un momento: «Mmm… bailé mucho.»", "Lukas hat kurz nachgedacht: „Hmm … ich habe viel getanzt.“"),
], [
    ("Wohin sind sie gefahren?", ["An den Strand bei Puerto Cabello", "In die Berge", "Nach Caracas"], ""),
    ("Was hat Andrés gekauft?", ["Zwei Kokosnüsse und zwei Empanadas", "Zwei Säfte", "Arepas für alle"], ""),
    ("Wie hat Lukas getanzt?", ["Schlecht, aber viel", "Sehr gut", "Gar nicht"], "Bailó muy mal, ¡pero bailó mucho!"),
    ("Wann sind sie zurückgekommen?", ["Um elf Uhr nachts", "Um elf Uhr früh", "Am Sonntag"], ""),
], [("fueron", "sie gingen / fuhren"), ("el coco", "die Kokosnuss"), ("volvieron", "sie kamen zurück"), ("pensó", "er dachte nach")])

story("g4-llegada", "La llegada", "Lukas kommt in Venezuela an", "✈️", 20,
      "Lukas landet in Caracas. Nicht alles klappt sofort.", [
    (N, "Lukas llegó a Caracas un martes, a las tres de la tarde.", "Lukas kam an einem Dienstag um drei Uhr nachmittags in Caracas an."),
    (N, "En migración, la funcionaria le preguntó: «¿Cuánto tiempo se queda?»", "Bei der Einreise fragte ihn die Beamtin: „Wie lange bleiben Sie?“"),
    (N, "«Tres semanas», dijo Lukas. «Visito a la familia de mi esposa.»", "„Drei Wochen“, sagte Lukas. „Ich besuche die Familie meiner Frau.“"),
    (N, "Pero su maleta no llegó. ¡Qué vaina!", "Aber sein Koffer kam nicht. So ein Mist!"),
    (N, "Lukas esperó una hora y por fin llegó la maleta.", "Lukas wartete eine Stunde, und endlich kam der Koffer."),
    (N, "Después tomó un taxi. El taxista dijo: «Son cuarenta dólares.»", "Dann nahm er ein Taxi. Der Fahrer sagte: „Das macht vierzig Dollar.“"),
    (N, "«¡Qué caro! ¿Treinta?» «Bueno, treinta y cinco.»", "„Wie teuer! Dreißig?“ „Na gut, fünfunddreißig.“"),
    (N, "La posada es pequeña y muy bonita.", "Die Posada ist klein und sehr hübsch."),
    (N, "En el restaurante, Lukas pidió un pabellón criollo.", "Im Restaurant bestellte Lukas einen Pabellón criollo."),
    (N, "«¡Está buenísimo!», le dijo al mesonero.", "„Der ist super!“, sagte er zum Kellner."),
    (N, "Por la noche, llamó a Ana: «Llegué bien. ¡Mañana voy a Acarigua!»", "Am Abend rief er Ana an: „Ich bin gut angekommen. Morgen fahre ich nach Acarigua!“"),
], [
    ("Was war am Flughafen das Problem?", ["Der Koffer kam nicht sofort", "Der Pass fehlte", "Es gab kein Taxi"], ""),
    ("Wie viel hat Lukas fürs Taxi bezahlt?", ["35 Dollar", "40 Dollar", "30 Dollar"], "Bueno, treinta y cinco."),
    ("Was hat er gegessen?", ["Pabellón criollo", "Fisch", "Arepas"], ""),
    ("Wie lange bleibt Lukas?", ["Drei Wochen", "Drei Tage", "Einen Monat"], ""),
], [("llegó", "er / es kam an"), ("dijo", "er / sie sagte"), ("por fin", "endlich"), ("pidió", "er bestellte")])

story("g5-lluvia", "Un día de lluvia", "Krank in der Posada", "🌧️", 25,
      "Es regnet, und Lukas geht es nicht gut. Er ruft Valentina an.", [
    (N, "Hoy está lloviendo mucho en Acarigua.", "Heute regnet es stark in Acarigua."),
    (N, "Lukas no puede ir a la playa. Está en la posada.", "Lukas kann nicht an den Strand. Er ist in der Posada."),
    (N, "Además, le duele la garganta y tiene un poco de fiebre.", "Außerdem tut ihm der Hals weh und er hat etwas Fieber."),
    ("Lukas", "¿Aló? Valentina, estoy enfermo.", "Hallo? Valentina, ich bin krank."),
    ("Valentina", "¡Ay, pobrecito! ¿Y qué estás haciendo?", "Oh, du Armer! Und was machst du gerade?"),
    ("Lukas", "Estoy en la cama, viendo una película.", "Ich liege im Bett und schaue einen Film."),
    ("Valentina", "¿Tienes algo para la fiebre?", "Hast du etwas gegen das Fieber?"),
    ("Lukas", "No, no tengo nada.", "Nein, ich habe nichts."),
    ("Valentina", "Tranquilo. Te llevo unas pastillas y una sopa de pollo de mi mamá.", "Keine Sorge. Ich bring dir Tabletten und eine Hühnersuppe von meiner Mama."),
    (N, "Una hora después, Valentina llega con la sopa.", "Eine Stunde später kommt Valentina mit der Suppe."),
    ("Lukas", "¡Gracias! Está deliciosa. Me gustaría invitarte a cenar mañana.", "Danke! Die ist köstlich. Ich würde dich morgen gern zum Abendessen einladen."),
    ("Valentina", "¡Dale! Pero primero, ¡que te mejores!", "Gern! Aber zuerst: gute Besserung!"),
], [
    ("Warum ist Lukas in der Posada?", ["Es regnet und er ist krank", "Er muss arbeiten", "Es fährt kein Bus"], ""),
    ("Was tut ihm weh?", ["Der Hals", "Der Kopf", "Der Bauch"], "Le duele la garganta."),
    ("Was bringt Valentina?", ["Tabletten und Hühnersuppe", "Arepas", "Einen Regenschirm"], ""),
    ("Wozu lädt Lukas sie ein?", ["Zum Abendessen", "An den Strand", "Ins Kino"], "Invitarte a cenar."),
], [("además", "außerdem"), ("pobrecito", "du Armer"), ("la película", "der Film"), ("te llevo", "ich bringe dir")],
   voices={N: "m", "Lukas": "m", "Valentina": "f"})

story("g6-rosa", "Cuando Rosa era niña", "Eine Geschichte aus dem Patio", "👧", 30,
      "Rosa erzählt eine Geschichte aus ihrer Kindheit auf dem Land.", [
    (N, "Cuando Rosa era niña, vivía en el campo, cerca de Acarigua.", "Als Rosa ein Kind war, lebte sie auf dem Land, in der Nähe von Acarigua."),
    (N, "Su casa era pequeña y tenía un patio con muchas plantas.", "Ihr Haus war klein und hatte einen Innenhof mit vielen Pflanzen."),
    (N, "Todos los días, Rosa se levantaba a las cinco.", "Jeden Tag stand Rosa um fünf auf."),
    (N, "Ayudaba a su mamá en la cocina y después iba a la escuela.", "Sie half ihrer Mama in der Küche und ging dann zur Schule."),
    (N, "La escuela estaba lejos, y Rosa caminaba una hora.", "Die Schule war weit weg, und Rosa ging eine Stunde zu Fuß."),
    (N, "Una noche, Rosa estaba sola en el patio.", "Eines Nachts war Rosa allein im Innenhof."),
    (N, "De repente, escuchó un ruido muy extraño.", "Plötzlich hörte sie ein sehr seltsames Geräusch."),
    (N, "Tenía mucho miedo y corrió a la casa.", "Sie hatte große Angst und rannte ins Haus."),
    (N, "Su papá salió con una linterna… y encontró un chigüire.", "Ihr Papa ging mit einer Taschenlampe hinaus … und fand ein Wasserschwein."),
    (N, "¡El chigüire estaba comiendo las plantas del patio!", "Das Wasserschwein fraß gerade die Pflanzen im Hof!"),
    (N, "Desde ese día, Rosa no le tiene miedo a la noche.", "Seit diesem Tag hat Rosa keine Angst mehr vor der Nacht."),
    (N, "Pero los chigüires… ¡todavía no le gustan!", "Aber Wasserschweine … mag sie bis heute nicht!"),
], [
    ("Wo wohnte Rosa als Kind?", ["Auf dem Land bei Acarigua", "In Caracas", "In einer Wohnung in der Stadt"], ""),
    ("Wie kam sie zur Schule?", ["Eine Stunde zu Fuß", "Mit dem Bus", "Mit dem Auto ihres Papas"], "Caminaba una hora."),
    ("Was hörte sie eines Nachts?", ["Ein seltsames Geräusch", "Musik", "Ihren Papa rufen"], ""),
    ("Was war es?", ["Ein Wasserschwein", "Ein Hund", "Die Sayona"], "Un chigüire."),
], [("sola", "allein"), ("el ruido", "das Geräusch"), ("extraño", "seltsam"), ("la linterna", "die Taschenlampe"), ("el chigüire", "das Wasserschwein")])

story("g7-navidad", "Navidad en Acarigua", "Hallacas, Gaitas und gute Wünsche", "🎄", 35,
      "Weihnachten bei Rosa: Die ganze Familie kocht, singt und feiert, Lukas und Ana sind dabei.", [
    (N, "En Venezuela, diciembre es el mes más bonito del año.", "In Venezuela ist der Dezember der schönste Monat des Jahres."),
    (N, "En la casa de Rosa, toda la familia hace hallacas.", "In Rosas Haus macht die ganze Familie Hallacas."),
    (N, "Se necesitan muchas horas y muchas manos.", "Man braucht viele Stunden und viele Hände."),
    (N, "Mientras trabajan, escuchan gaitas y hablan de todo.", "Während sie arbeiten, hören sie Gaitas und reden über alles."),
    (N, "Este año, Lukas y Ana también están en Acarigua.", "Dieses Jahr sind auch Lukas und Ana in Acarigua."),
    ("Rosa", "Lukas, te recomiendo el pan de jamón. ¡El mío es el mejor!", "Lukas, ich empfehle dir das Schinkenbrot. Meins ist das beste!"),
    (N, "El veinticuatro de diciembre, a medianoche, todos se abrazan.", "Am 24. Dezember um Mitternacht umarmen sich alle."),
    (N, "«¡Feliz Navidad!» «¡Que Dios te bendiga!» «¡Ojalá estemos juntos el próximo año!»", "„Frohe Weihnachten!“ „Gott segne dich!“ „Hoffentlich sind wir nächstes Jahr wieder zusammen!“"),
    ("Andrés", "Oye, Lukas, ¿qué harás el próximo año?", "Sag mal, Lukas, was machst du nächstes Jahr?"),
    ("Lukas", "Estudiaré más español y volveré en verano.", "Ich werde mehr Spanisch lernen und im Sommer wiederkommen."),
    ("Andrés", "¡Será un año buenísimo! ¡Salud!", "Das wird ein super Jahr! Prost!"),
], [
    ("Was macht die Familie zusammen?", ["Hallacas", "Arepas", "Torten"], ""),
    ("Was empfiehlt Rosa?", ["Ihr Schinkenbrot (Pan de jamón)", "Früh schlafen zu gehen", "Gaitas zu singen"], ""),
    ("Was passiert am 24. um Mitternacht?", ["Alle umarmen sich", "Alle gehen schlafen", "Alle fahren an den Strand"], ""),
    ("Was plant Lukas fürs nächste Jahr?", ["Mehr Spanisch lernen und im Sommer zurückkommen", "Nach Chile ziehen", "Ein Restaurant eröffnen"], ""),
], [("mientras", "während"), ("las manos", "die Hände"), ("a medianoche", "um Mitternacht"), ("se abrazan", "sie umarmen sich"), ("juntos", "zusammen")],
   voices={N: "m", "Rosa": "f", "Andrés": "m", "Lukas": "m"})

story("g8-un-ano", "Un año después", "Was sich verändert hat", "🌅", 40,
      "Ein Jahr ist vergangen. Was hat sich für Lukas verändert?", [
    (N, "Hace un año, Lukas no hablaba español.", "Vor einem Jahr sprach Lukas kein Spanisch."),
    (N, "Entendía «hola» y «gracias», y nada más.", "Er verstand „hola“ und „gracias“, sonst nichts."),
    (N, "Ahora practica todos los días: en el tren, en casa y cuando corre.", "Jetzt übt er jeden Tag: im Zug, zu Hause und beim Laufen."),
    (N, "Ya no tiene miedo de hablar.", "Er hat keine Angst mehr zu sprechen."),
    (N, "Todavía comete errores, pero no le importa.", "Er macht noch Fehler, aber das ist ihm egal."),
    (N, "La semana pasada, llamó a Rosa por teléfono, solo, sin ayuda.", "Letzte Woche rief er Rosa an, allein, ohne Hilfe."),
    (N, "Hablaron media hora sobre la familia, el trabajo y la comida.", "Sie redeten eine halbe Stunde über die Familie, die Arbeit und das Essen."),
    ("Rosa", "¡Mijo, hablas como un venezolano!", "Mein Lieber, du sprichst wie ein Venezolaner!"),
    ("Lukas", "Bueno… como un venezolano de Viena.", "Na ja … wie ein Venezolaner aus Wien."),
    (N, "Ana dice que ahora Lukas entiende casi todo cuando ella habla con su mamá.", "Ana sagt, dass Lukas jetzt fast alles versteht, wenn sie mit ihrer Mama spricht."),
    (N, "¿Y el próximo paso? Lukas quiere leer un libro en español.", "Und der nächste Schritt? Lukas will ein Buch auf Spanisch lesen."),
    (N, "Hace un año era un sueño. Hoy es su vida.", "Vor einem Jahr war es ein Traum. Heute ist es sein Leben."),
], [
    ("Was verstand Lukas vor einem Jahr?", ["Nur hola und gracias", "Fast alles", "Gar nichts"], ""),
    ("Wann übt er?", ["Im Zug, zu Hause und beim Laufen", "Nur am Wochenende", "Nur mit Ana"], ""),
    ("Worüber sprach er mit Rosa?", ["Familie, Arbeit und Essen", "Das Wetter", "Politik"], ""),
    ("Was ist sein nächstes Ziel?", ["Ein Buch auf Spanisch lesen", "Nach Venezuela ziehen", "Eine Prüfung machen"], ""),
], [("comete errores", "er macht Fehler"), ("no le importa", "es ist ihm egal"), ("solo", "allein"), ("el próximo paso", "der nächste Schritt")],
   voices={N: "m", "Rosa": "f", "Lukas": "m"})

story("g9-sobremesa", "Lo que me contó Ramón", "Lukas erzählt von einem langen Nachmittag", "🗣️", 48,
      "Lukas schreibt am Abend in sein Notizbuch, was er heute bei Rosa erlebt hat. Diese Geschichte ist in normalem Tempo, mit allem aus Teil 4.", [
    (N, "Hoy almorzamos en casa de Rosa. Éramos como quince personas.", "Heute haben wir bei Rosa zu Mittag gegessen. Wir waren etwa fünfzehn Leute."),
    (N, "Antes de comer se fue la luz, y a Rosa casi se le quemaron las arepas.", "Vor dem Essen fiel der Strom aus, und Rosa sind fast die Arepas angebrannt."),
    (N, "Después de comer, nadie se levantó. Así es la sobremesa: café, cuentos y risas.", "Nach dem Essen ist niemand aufgestanden. So ist die Sobremesa: Kaffee, Geschichten und Lachen."),
    (N, "El tío Ramón me preguntó si en Austria la gente también conversaba tanto.", "Onkel Ramón hat mich gefragt, ob die Leute in Österreich auch so viel reden."),
    (N, "Le dije que sí, pero que hablaban más bajito.", "Ich habe ihm gesagt, ja, aber leiser."),
    (N, "Luego me contó que su hijo vive en Chile desde hace cinco años.", "Dann hat er mir erzählt, dass sein Sohn seit fünf Jahren in Chile lebt."),
    (N, "Me dijo que al principio iba por un año, pero que ahora tiene trabajo y una novia chilena.", "Er hat gesagt, dass er anfangs für ein Jahr ging, aber jetzt Arbeit und eine chilenische Freundin hat."),
    (N, "No supe qué decir. Al final solo dije: «Debe ser muy difícil». Y él sonrió.", "Ich wusste nicht, was ich sagen sollte. Am Ende sagte ich nur: „Das muss sehr schwer sein.“ Und er lächelte."),
    (N, "Lo que más me gustó fue cuando Andrés contó la historia de su primer viaje en avión.", "Am besten hat mir gefallen, als Andrés die Geschichte von seinem ersten Flug erzählte."),
    (N, "Se le perdió la maleta, y tuvo que pasar tres días con la misma camisa.", "Sein Koffer ging verloren, und er musste drei Tage im selben Hemd herumlaufen."),
    (N, "Todos se reían. Yo también, aunque no entendí todos los chistes.", "Alle haben gelacht. Ich auch, obwohl ich nicht alle Witze verstanden habe."),
    (N, "Cuando no sabía una palabra, decía «este…» y la explicaba con otras.", "Wenn ich ein Wort nicht wusste, sagte ich „este …“ und erklärte es mit anderen Wörtern."),
    (N, "Rosa me dijo que hablaba como un venezolano. ¡Qué exagerada!", "Rosa hat gesagt, dass ich wie ein Venezolaner spreche. Sie übertreibt!"),
    (N, "Cuando volvamos en diciembre, quiero conocer al hijo de Ramón. Dice que también viene.", "Wenn wir im Dezember wiederkommen, will ich Ramóns Sohn kennenlernen. Er sagt, dass er auch kommt."),
], [
    ("Was ist vor dem Essen passiert?", ["Der Strom ist ausgefallen", "Es hat stark geregnet", "Andrés ist zu spät gekommen"], "„Se fue la luz.“"),
    ("Was hat Onkel Ramón Lukas gefragt?", ["Ob man in Österreich auch so viel redet", "Ob er Arepas mag", "Wann er nach Wien zurückfliegt"], ""),
    ("Was hat Lukas geantwortet, als Ramón von seinem Sohn erzählte?", ["Das muss sehr schwer sein", "Er sollte zurückkommen", "Chile ist ein schönes Land"], ""),
    ("Was ist Andrés bei seinem ersten Flug passiert?", ["Sein Koffer ging verloren", "Er hat den Flug verpasst", "Ihm wurde schlecht"], ""),
    ("Was will Lukas im Dezember?", ["Ramóns Sohn kennenlernen", "In Chile Urlaub machen", "Eine Sobremesa in Wien machen"], ""),
], [("la sobremesa", "das Sitzenbleiben nach dem Essen"), ("bajito", "leise"), ("al principio", "anfangs"), ("sonreír", "lächeln"), ("la maleta", "der Koffer"),
    ("el chiste", "der Witz"), ("aunque", "obwohl"), ("exagerado", "übertreibend")],
   voices={N: "m"})

story("g10-pablo", "Pablo en Acarigua", "Ein Madrileño bei Rosas Familie", "🇪🇸", 27,
      "Valentinas Freund Pablo aus Madrid erzählt von seinem ersten Besuch in Acarigua. Er spricht wie in Spanien: mit vosotros. Nur zum Verstehen.", [
    ("Pablo", "¡Hola a todos! Soy Pablo y soy de Madrid.", "Hallo zusammen! Ich bin Pablo und komme aus Madrid."),
    ("Pablo", "El mes pasado fui a Venezuela con Valentina.", "Letzten Monat bin ich mit Valentina nach Venezuela gefahren."),
    ("Pablo", "En Acarigua conocí a Rosa, a Andrés y a toda su familia.", "In Acarigua habe ich Rosa, Andrés und die ganze Familie kennengelernt."),
    ("Pablo", "El primer día les dije: «¿Vosotros coméis arepas todos los días?»", "Am ersten Tag habe ich zu ihnen gesagt: „Esst ihr jeden Tag Arepas?“"),
    ("Pablo", "Todos se rieron. Andrés me dijo: «Aquí decimos ustedes, chamo».", "Alle haben gelacht. Andrés hat gesagt: „Hier sagen wir ustedes, Mann.“"),
    ("Pablo", "Y cuando pedí un zumo, la señora me trajo un jugo.", "Und als ich einen zumo bestellt habe, hat mir die Frau einen jugo gebracht."),
    ("Pablo", "Es lo mismo, claro. ¡Pero las palabras cambian!", "Das ist natürlich dasselbe. Aber die Wörter ändern sich!"),
    ("Pablo", "En Madrid digo «coche», en Acarigua todos dicen «carro».", "In Madrid sage ich coche, in Acarigua sagen alle carro."),
    ("Pablo", "Y ellos no dicen «vale», dicen «dale» o «está bien».", "Und sie sagen nicht vale, sondern dale oder está bien."),
    ("Pablo", "Rosa me preguntó: «¿Y ustedes allá qué comen?»", "Rosa hat mich gefragt: „Und was esst ihr dort?“"),
    ("Pablo", "Le hablé de la tortilla de patatas y del jamón.", "Ich habe ihr von der Kartoffeltortilla und vom Schinken erzählt."),
    ("Pablo", "Al final, ella me dijo: «¡Aquí estás en tu casa, mijo!»", "Am Ende hat sie gesagt: „Hier bist du zu Hause, mein Junge!“"),
    ("Pablo", "Y vosotros, ¿cuándo venís a Madrid? ¡Os espero!", "Und ihr, wann kommt ihr nach Madrid? Ich warte auf euch!"),
], [
    ("Worüber haben alle gelacht?", ["Pablo hat vosotros gesagt", "Pablo hat keine Arepas gemocht", "Pablo ist zu spät gekommen"], "Andrés: „Aquí decimos ustedes, chamo.“"),
    ("Was hat Pablo bestellt und was bekommen?", ["zumo bestellt, jugo bekommen: dasselbe, ein Saft", "Kaffee bestellt, Tee bekommen", "Bier bestellt, Wasser bekommen"], ""),
    ("Wie sagt man in Acarigua statt vale?", ["dale oder está bien", "chévere", "ahorita"], ""),
    ("Was lädt Pablo am Ende ein?", ["Euch alle nach Madrid", "Rosa zum Essen", "Andrés zum Fußball"], "„¿Cuándo venís a Madrid? ¡Os espero!“"),
], [("el zumo", "der Saft (Spanien) = el jugo"), ("el coche", "das Auto (Spanien) = el carro"), ("reírse", "lachen"), ("la tortilla de patatas", "die spanische Kartoffeltortilla"),
    ("¡Os espero!", "Ich warte auf euch! (Spanien)")],
   voices={"Pablo": "m"})
STORIES[-1]["regions"] = {"Pablo": "ES"}

if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for s in STORIES:
        (OUT / f"{s['id']}.json").write_text(json.dumps(s, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
        print("geschrieben:", s["id"])
