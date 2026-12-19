"""Übungs-Erweiterung Teil 2 (Lektion 14–25): mehr Übung, „Von früher“ und „Umbauen“."""
from erweiterung_helfer import P, T, L, G, R, B, erweitern

E = {}

E[14] = dict(extra=[
    L("Ayer fui al mercado y hoy voy a la playa.", ["Gestern war ich auf dem Markt, heute fahre ich an den Strand.", "Heute gehe ich auf den Markt, morgen an den Strand.", "Gestern war ich am Strand, heute auf dem Markt."], 0),
    L("Mi hermana tiene treinta años y vive en Caracas.", ["Meine Schwester ist dreißig und wohnt in Caracas.", "Meine Schwester ist dreizehn und arbeitet in Caracas.", "Mein Bruder ist dreißig und wohnt in Caracas."], 0),
    G("Gestern habe ich viel gearbeitet.", "Ayer ___ mucho.", ["trabajé", "trabajo", "voy a trabajar"], 0, "Ayer → Vergangenheit: trabajé."),
    G("Morgen werde ich Spanisch lernen.", "Mañana ___ estudiar español.", ["voy a", "fui a", "estudio"], 0, "Pläne: voy a + Verb."),
    G("Ich mag Arepas.", "Me ___ las arepas.", ["gustan", "gusta", "gusto"], 0, "Mehrere Dinge → gustan."),
    R("Andrés fragt dich nach deinem Wochenende.", "Andrés", "¿Qué vas a hacer el sábado?", ["voy a", "vamos a"], tip="Zum Beispiel: El sábado voy a ir a la playa."),
    R("Im Café spricht dich Carmen an.", "Carmen", "Hola, ¿de dónde eres?", ["soy de", "austria", "viena", "vengo de"], female=True, tip="Zum Beispiel: Soy de Austria, de Viena. ¿Y tú?"),
], frueher=[
    P("Ich heiße Lukas, ich bin dreißig und wohne in Wien.", "Me llamo Lukas, tengo treinta años y vivo en Viena.", note="🔁 Lektion 1 + 5 + 7"),
    P("Um wie viel Uhr fahren wir an den Strand?", "¿A qué hora vamos a la playa?", note="🔁 Lektion 9 + 10"),
    P("Gestern Abend habe ich mit Andrés getanzt. Tanzt du gern?", "Anoche bailé con Andrés. ¿Te gusta bailar?", note="🔁 Lektion 8 + 13"),
    P("Meine Mama steht um sechs auf und frühstückt eine Arepa.", "Mi mamá se levanta a las seis y desayuna una arepa.", note="🔁 Lektion 4 + 11"),
], umbau=[
    T("Hoy trabajo mucho.", "Sag es für gestern", "Ayer trabajé mucho.", "Gestern habe ich viel gearbeitet."),
    T("Hoy trabajo mucho.", "Sag es für morgen", "Mañana voy a trabajar mucho.", "Morgen werde ich viel arbeiten."),
    T("Voy a la playa.", "Sag es für gestern", "Ayer fui a la playa.", "Gestern war ich am Strand.", alt=["Fui a la playa."]),
    T("Me gusta el café.", "Sag es über Andrés", "A Andrés le gusta el café.", "Andrés mag Kaffee.", alt=["Le gusta el café."]),
    T("Puedo ir al cine.", "Sag: Ich will ins Kino gehen", "Quiero ir al cine.", "Ich will ins Kino gehen."),
    T("Tengo un hermano.", "Frag dein Gegenüber", "¿Tienes hermanos?", "Hast du Geschwister?", alt=["¿Tienes un hermano?"]),
])

E[15] = dict(extra=[
    L("Me quedo tres semanas, estoy de vacaciones.", ["Ich bleibe drei Wochen, ich bin im Urlaub.", "Ich bleibe drei Tage, ich arbeite hier.", "Ich komme in drei Wochen zurück."], 0),
    L("¿Hay un cajero automático cerca de la salida?", ["Gibt es einen Geldautomaten beim Ausgang?", "Wo ist der Ausgang?", "Gibt es am Ausgang eine Bank?"], 0),
    G("Ich komme aus Wien.", "___ de Viena.", ["Vengo", "Viene", "Vienes"], 0, "Ich → vengo."),
    G("Wie lange bleibst du?", "¿Cuánto tiempo te ___?", ["quedas", "quedo", "queda"], 0, "Du → te quedas."),
    R("Bei der Einreise fragt dich die Beamtin.", "Migración", "¿Cuánto tiempo se va a quedar?", ["semana", "dias", "mes", "me quedo"], female=True, tip="Zum Beispiel: Me quedo dos semanas."),
], frueher=[
    P("Ich komme aus Österreich und besuche die Familie meiner Frau.", "Vengo de Austria y visito a la familia de mi esposa.", note="🔁 Lektion 2 + 4 + 15"),
    P("Ich bleibe zwei Wochen. Am Samstag fahre ich an den Strand.", "Me quedo dos semanas. El sábado voy a la playa.", note="🔁 Lektion 10 + 15"),
    P("Entschuldigung, wo ist der Ausgang? Ist er weit?", "Disculpe, ¿dónde está la salida? ¿Está lejos?", note="🔁 Lektion 6 + 15"),
    P("Ich muss einen Chip kaufen.", "Tengo que comprar un chip.", note="🔁 Lektion 12 + 15"),
], umbau=[
    T("Vengo de Viena.", "Frag dein Gegenüber", "¿De dónde vienes?", "Woher kommst du?"),
    T("Vengo de Austria.", "Sag es über Andrés aus Caracas", "Andrés viene de Caracas.", "Andrés kommt aus Caracas."),
    T("Me quedo dos semanas.", "Frag: Wie lange bleibst du?", "¿Cuánto tiempo te quedas?", "Wie lange bleibst du?"),
    T("Visito a mi hermana.", "Sag es für morgen", "Mañana voy a visitar a mi hermana.", "Morgen besuche ich meine Schwester.", alt=["Voy a visitar a mi hermana mañana."]),
    T("Tengo que comprar un chip.", "Frag, wo du einen Chip kaufen kannst", "¿Dónde puedo comprar un chip?", "Wo kann ich einen Chip kaufen?"),
])

E[16] = dict(extra=[
    L("La habitación doble cuesta cuarenta dólares la noche, con desayuno.", ["Das Doppelzimmer kostet 40 Dollar pro Nacht, mit Frühstück.", "Das Einzelzimmer kostet 14 Dollar.", "Das Frühstück kostet 40 Dollar."], 0),
    L("El desayuno es de siete a diez.", ["Frühstück gibt es von sieben bis zehn.", "Frühstück gibt es um zehn nach sieben.", "Das Frühstück kostet sieben."], 0),
    G("Können Sie mir helfen?", "¿Me ___ ayudar?", ["puede", "puedes", "puedo"], 0, "Höflich (usted) → puede."),
    G("Haben Sie ein Zimmer?", "¿___ una habitación?", ["Tiene", "Tienes", "Tengo"], 0, "usted → tiene."),
    R("Du kommst abends in der Posada an.", "Recepcionista", "Buenas noches, ¿tiene reserva?", ["tengo una reserva", "a nombre de", "si"], female=True, tip="Zum Beispiel: Sí, tengo una reserva a nombre de Lukas."),
], frueher=[
    P("Um wie viel Uhr gibt es Frühstück? Ich stehe um sieben auf.", "¿A qué hora es el desayuno? Me levanto a las siete.", note="🔁 Lektion 11 + 16"),
    P("Die Dusche funktioniert nicht, und es gibt kein warmes Wasser.", "La ducha no funciona y no hay agua caliente.", note="🔁 Lektion 6 + 16"),
    P("Ich bleibe drei Nächte, ich bin im Urlaub.", "Me quedo tres noches, estoy de vacaciones.", note="🔁 Lektion 15 + 16"),
    P("Ein Doppelzimmer, bitte. Ich bin mit meiner Frau da.", "Una habitación doble, por favor. Estoy con mi esposa.", note="🔁 Lektion 4 + 6 + 16: wo/mit wem → estar"),
], umbau=[
    T("¿Puedes ayudarme?", "Frag höflich (usted)", "¿Me puede ayudar?", "Können Sie mir helfen?", alt=["¿Puede ayudarme?"]),
    T("¿Tienes wifi?", "Frag höflich (usted)", "¿Tiene wifi?", "Haben Sie WLAN?"),
    T("¿De dónde vienes?", "Frag höflich (usted)", "¿De dónde viene?", "Woher kommen Sie?"),
    T("La ducha funciona.", "Verneine den Satz", "La ducha no funciona.", "Die Dusche funktioniert nicht."),
    T("Quiero una habitación doble.", "Sag es für ein Einzelzimmer", "Quiero una habitación sencilla.", "Ich möchte ein Einzelzimmer."),
])

E[17] = dict(extra=[
    L("Siga derecho y en la esquina gire a la derecha.", ["Fahren Sie geradeaus und an der Ecke rechts ab.", "Halten Sie an der Ecke rechts.", "Fahren Sie links und warten Sie."], 0),
    L("El último bus sale a las diez de la noche.", ["Der letzte Bus fährt um zehn Uhr abends.", "Der Bus kommt um zehn Uhr früh an.", "Der Bus fährt alle zehn Minuten."], 0),
    G("Warten Sie einen Moment!", "___ un momento, por favor.", ["Espere", "Espera", "Espero"], 0, "Höflich: espere."),
    B("Um wie viel Uhr kommt der Bus in Mérida an?", "¿A qué hora llega el bus a Mérida?", ["sale", "pare"]),
    R("Du steigst am Flughafen ins Taxi.", "Taxista", "¿Para dónde vamos?", ["al", "a la", "me lleva"], tip="Zum Beispiel: A la posada, en el centro, por favor."),
], frueher=[
    P("Bringen Sie mich zur Posada? Ich habe eine Reservierung.", "¿Me lleva a la posada? Tengo una reserva.", note="🔁 Lektion 16 + 17"),
    P("Halten Sie hier, bitte. Wie viel macht das?", "Pare aquí, por favor. ¿Cuánto es?", note="🔁 Lektion 3 + 17"),
    P("Der Bus fährt um acht. Ich muss früh aufstehen.", "El bus sale a las ocho. Me tengo que levantar temprano.", alt=["El bus sale a las ocho. Tengo que levantarme temprano."], note="🔁 Lektion 11 + 12 + 17"),
    P("Gestern bin ich mit dem Bus nach Mérida gefahren.", "Ayer fui a Mérida en bus.", note="🔁 Lektion 13 + 17"),
], umbau=[
    T("Sigo derecho.", "Mach daraus eine Bitte an den Fahrer", "Siga derecho.", "Fahren Sie geradeaus.", hint="Ich-Form nehmen, -o weg, -a oder -e dran: sigo → siga"),
    T("Espero un momento.", "Mach daraus eine Bitte (usted)", "Espere un momento.", "Warten Sie einen Moment.", hint="-ar-Verben bekommen -e: espero → espere"),
    T("Paro aquí.", "Mach daraus eine Bitte (usted)", "Pare aquí.", "Halten Sie hier."),
    T("Giro a la derecha.", "Mach daraus eine Bitte (usted)", "Gire a la derecha.", "Biegen Sie rechts ab."),
    T("El bus sale a las ocho.", "Frag nach der Abfahrtszeit", "¿A qué hora sale el bus?", "Um wie viel Uhr fährt der Bus?"),
])

E[18] = dict(extra=[
    L("Para mí, la sopa, y para mi esposa, el pescado con ensalada.", ["Für mich die Suppe, für meine Frau den Fisch mit Salat.", "Für mich den Fisch, für meine Frau die Suppe.", "Suppe und Salat für alle."], 0),
    L("Hoy le recomiendo el pabellón, está muy rico.", ["Heute empfehle ich Ihnen den Pabellón, er ist sehr gut.", "Heute gibt es keinen Pabellón.", "Der Pabellón ist heute sehr scharf."], 0),
    G("Für mich das Huhn.", "___ mí, el pollo.", ["Para", "Por", "Con"], 0),
    G("Bringen Sie mir die Rechnung?", "¿Me ___ la cuenta?", ["trae", "traes", "traigo"], 0, "Höflich (usted): trae."),
    R("Der Kellner fragt, was du trinken möchtest.", "Mesonero", "¿Y para tomar?", ["jugo", "limonada", "cafe", "agua", "cerveza", "para tomar"], tip="Zum Beispiel: Para tomar, un jugo, por favor."),
], frueher=[
    P("Ich mag Fisch sehr gern, aber ohne Scharfes.", "Me gusta mucho el pescado, pero sin picante.", note="🔁 Lektion 8 + 18"),
    P("Morgen werde ich Pabellón essen.", "Mañana voy a comer pabellón.", note="🔁 Lektion 10 + 18"),
    P("Um wie viel Uhr isst du zu Abend? Ich lade dich ein.", "¿A qué hora cenas? Te invito.", note="🔁 Lektion 11 + 12"),
    P("Was empfehlen Sie? Ich bin Vegetarier.", "¿Qué me recomienda? Soy vegetariano.", note="🔁 Lektion 18"),
], umbau=[
    T("Quiero el pollo.", "Bestell mit „para mí“", "Para mí, el pollo.", "Für mich das Huhn.", alt=["Para mí, el pollo, por favor."]),
    T("Para mí, el pollo.", "Bestell für deine Frau den Fisch", "Para mi esposa, el pescado.", "Für meine Frau den Fisch."),
    T("Como carne.", "Verneine den Satz", "No como carne.", "Ich esse kein Fleisch."),
    T("Soy vegetariano.", "Sag es als Frau", "Soy vegetariana.", "Ich bin Vegetarierin."),
    T("Está rico.", "Sag es begeistert, mit muy", "¡Está muy rico!", "Das ist sehr lecker!"),
])

E[19] = dict(extra=[
    L("La camisa azul cuesta treinta y el pantalón negro cuarenta.", ["Das blaue Hemd kostet 30, die schwarze Hose 40.", "Das schwarze Hemd kostet 30, die blaue Hose 40.", "Hemd und Hose kosten zusammen 30."], 0),
    L("Me queda pequeño. ¿Tiene una talla más grande?", ["Es ist mir zu klein. Haben Sie eine Nummer größer?", "Es passt mir gut. Ich nehme es.", "Es ist mir zu groß. Haben Sie es kleiner?"], 0),
    G("Ein weißes Kleid.", "Un vestido ___.", ["blanco", "blanca", "blancos"], 0, "el vestido → blanco."),
    G("Die schwarzen Schuhe.", "Los zapatos ___.", ["negros", "negro", "negras"], 0, "Mehrzahl, männlich → negros."),
    R("Die Verkäuferin spricht dich im Laden an.", "Vendedora", "¿Le puedo ayudar en algo?", ["busco", "solo estoy mirando", "gracias"], female=True, tip="Zum Beispiel: Busco una camisa azul, talla M."),
], frueher=[
    P("Ich suche ein weißes Hemd für meinen Bruder.", "Busco una camisa blanca para mi hermano.", note="🔁 Lektion 4 + 19"),
    P("Kann ich mit Karte zahlen? Ich habe kein Bargeld.", "¿Puedo pagar con tarjeta? No tengo efectivo.", alt=["¿Puedo pagar con tarjeta? No tengo real."], note="🔁 Lektion 12 + 19"),
    P("Mir gefallen die roten Schuhe, aber sie sind mir zu klein.", "Me gustan los zapatos rojos, pero me quedan pequeños.", note="🔁 Lektion 8 + 19: mehrere → gustan, quedan"),
    P("Morgen gehe ich mit meiner Frau einkaufen.", "Mañana voy de compras con mi esposa.", note="🔁 Lektion 10 + 19"),
], umbau=[
    T("Una camisa roja.", "Sag es für eine Hose", "Un pantalón rojo.", "Eine rote Hose.", hint="el pantalón → rojo"),
    T("Un vestido blanco.", "Sag es für zwei Kleider", "Dos vestidos blancos.", "Zwei weiße Kleider."),
    T("Me queda grande.", "Sag das Gegenteil", "Me queda pequeño.", "Es ist mir zu klein."),
    T("Pago con tarjeta.", "Sag es für Bargeld", "Pago en efectivo.", "Ich zahle bar."),
    T("¿Tiene esto en azul?", "Frag nach Grün", "¿Tiene esto en verde?", "Haben Sie das in Grün?"),
])

E[20] = dict(extra=[
    L("Buenas noches, tengo una reserva a nombre de Lukas para dos noches.", ["Guten Abend, ich habe eine Reservierung auf Lukas für zwei Nächte.", "Guten Abend, ich möchte zwei Zimmer.", "Ich habe keine Reservierung."], 0),
    L("¿Me lleva al terminal? El bus sale a las seis.", ["Bringen Sie mich zum Busbahnhof? Der Bus fährt um sechs.", "Bringen Sie mich zum Flughafen? Der Flug geht um sechs.", "Wo ist die Haltestelle?"], 0),
    G("Bringen Sie mich ins Zentrum?", "¿Me ___ al centro?", ["lleva", "llevo", "llevas"], 0),
    G("Es ist mir zu groß.", "Me ___ grande.", ["queda", "quedo", "quedas"], 0),
    G("Ich komme aus Österreich.", "___ de Austria.", ["Vengo", "Viene", "Voy"], 0),
    R("Die Kellnerin fragt nach deiner Bestellung.", "Mesonera", "¿Qué le traigo?", ["para mi", "me trae", "quiero", "pollo", "pescado", "carne", "sopa", "ensalada", "pabellon"], female=True, tip="Zum Beispiel: Para mí, el pollo, sin picante."),
    R("Der Rezeptionist fragt nach deinem Aufenthalt.", "Recepcionista", "¿Cuántas noches se queda?", ["noche", "me quedo"], tip="Zum Beispiel: Me quedo tres noches."),
], frueher=[
    P("Ich bin aus Wien und bleibe zehn Tage. Ich besuche meine Familie.", "Soy de Viena y me quedo diez días. Visito a mi familia.", note="🔁 Lektion 2 + 15"),
    P("Gestern bin ich mit dem Taxi zur Posada gefahren.", "Ayer fui a la posada en taxi.", note="🔁 Lektion 13 + 16 + 17"),
    P("Ich mag Fisch, aber heute möchte ich das Huhn.", "Me gusta el pescado, pero hoy quiero el pollo.", note="🔁 Lektion 8 + 18"),
    P("Morgen suche ich ein rotes Kleid für meine Frau.", "Mañana voy a buscar un vestido rojo para mi esposa.", note="🔁 Lektion 10 + 19"),
], umbau=[
    T("¿Tienes una habitación?", "Frag höflich (usted)", "¿Tiene una habitación?", "Haben Sie ein Zimmer?"),
    T("Paro aquí.", "Mach daraus eine Bitte an den Fahrer", "Pare aquí, por favor.", "Halten Sie hier, bitte.", alt=["Pare aquí."]),
    T("Una camisa blanca.", "Sag es für Schuhe", "Unos zapatos blancos.", "Weiße Schuhe.", alt=["Los zapatos blancos."]),
    T("Me quedo dos semanas.", "Sag es über Andrés", "Andrés se queda dos semanas.", "Andrés bleibt zwei Wochen.", alt=["Se queda dos semanas."]),
    T("Hoy voy al centro.", "Sag es für gestern", "Ayer fui al centro.", "Gestern war ich im Zentrum."),
])

E[21] = dict(extra=[
    L("En Mérida hace frío por la noche, necesitas una chaqueta.", ["In Mérida ist es nachts kalt, du brauchst eine Jacke.", "In Mérida ist es heiß, du brauchst Sonnencreme.", "In Mérida regnet es immer."], 0),
    L("No puedo hablar ahora, estoy comiendo.", ["Ich kann jetzt nicht reden, ich esse gerade.", "Ich esse jetzt nicht, ich rede.", "Ich habe keinen Hunger."], 0),
    G("Ich arbeite gerade.", "Estoy ___.", ["trabajando", "trabajo", "trabajé"], 0, "estar + -ando."),
    G("Es ist heiß.", "___ calor.", ["Hace", "Está", "Es"], 0, "Wetter mit hacer: hace calor."),
    R("Andrés ruft dich an.", "Andrés", "¡Epa! ¿Qué estás haciendo?", ["estoy"], tip="Zum Beispiel: Estoy estudiando español. ¿Y tú?"),
], frueher=[
    P("Es ist heiß, ich fahre an den Strand.", "Hace calor, voy a la playa.", note="🔁 Lektion 10 + 21"),
    P("Es regnet, ich muss einen Regenschirm kaufen.", "Está lloviendo, tengo que comprar un paraguas.", note="🔁 Lektion 12 + 21"),
    P("Ich trage gern Shorts, in Acarigua ist es immer heiß.", "Me gusta llevar pantalones cortos, en Acarigua siempre hace calor.", note="🔁 Lektion 8 + 21"),
    P("Meine Schwester lernt gerade Deutsch.", "Mi hermana está estudiando alemán.", note="🔁 Lektion 4 + 7 + 21"),
], umbau=[
    T("Trabajo.", "Sag: gerade jetzt", "Estoy trabajando.", "Ich arbeite gerade."),
    T("Como.", "Sag: gerade jetzt", "Estoy comiendo.", "Ich esse gerade.", hint="-er → -iendo"),
    T("Estoy estudiando.", "Sag es über Andrés", "Andrés está estudiando.", "Andrés lernt gerade."),
    T("Hace calor.", "Sag das Gegenteil", "Hace frío.", "Es ist kalt."),
    T("Estoy trabajando.", "Frag dein Gegenüber, was es gerade macht", "¿Qué estás haciendo?", "Was machst du gerade?"),
])

E[22] = dict(extra=[
    L("Me duele la garganta y tengo fiebre desde ayer.", ["Mir tut der Hals weh und ich habe seit gestern Fieber.", "Mir tut der Kopf weh, aber ich habe kein Fieber.", "Ich habe seit einer Woche Husten."], 0),
    L("Tome una pastilla cada ocho horas.", ["Nehmen Sie alle acht Stunden eine Tablette.", "Nehmen Sie acht Tabletten.", "Kommen Sie in acht Stunden wieder."], 0),
    G("Mir tun die Füße weh.", "Me ___ los pies.", ["duelen", "duele", "dolor"], 0, "Mehrere Dinge → duelen, wie gustan."),
    G("Mir tut der Bauch weh.", "Me duele ___ estómago.", ["el", "mi", "un"], 0, "Bei Körperteilen sagt man el, nicht mi."),
    R("Die Ärztin fragt, was los ist.", "Médica", "¿Qué le pasa?", ["me duele", "tengo", "estoy enfermo", "estoy enferma"], female=True, tip="Zum Beispiel: Me duele la cabeza y tengo fiebre."),
], frueher=[
    P("Es ist kalt, und mir tut der Hals weh.", "Hace frío y me duele la garganta.", note="🔁 Lektion 21 + 22"),
    P("Ich bin krank, heute kann ich nicht arbeiten.", "Estoy enfermo, hoy no puedo trabajar.", note="🔁 Lektion 12 + 22"),
    P("Gestern habe ich viel getanzt, heute tun mir die Füße weh.", "Ayer bailé mucho, hoy me duelen los pies.", note="🔁 Lektion 13 + 22"),
    P("Entschuldigung, wo ist die Apotheke? Mein Sohn hat Fieber.", "Disculpe, ¿dónde está la farmacia? Mi hijo tiene fiebre.", note="🔁 Lektion 4 + 6 + 22"),
], umbau=[
    T("Me duele la cabeza.", "Sag es für die Füße", "Me duelen los pies.", "Mir tun die Füße weh."),
    T("Me duele la espalda.", "Frag höflich, was der Person wehtut", "¿Qué le duele?", "Was tut Ihnen weh?"),
    T("Estoy enfermo.", "Sag es über deine Frau", "Mi esposa está enferma.", "Meine Frau ist krank."),
    T("Tengo fiebre.", "Sag: seit gestern", "Tengo fiebre desde ayer.", "Ich habe seit gestern Fieber."),
    T("¿Tiene algo para la tos?", "Frag nach etwas gegen Kopfweh", "¿Tiene algo para el dolor de cabeza?", "Haben Sie etwas gegen Kopfweh?"),
])

E[23] = dict(extra=[
    L("Perdí mi pasaporte en el bus. ¿Dónde está la embajada?", ["Ich habe meinen Pass im Bus verloren. Wo ist die Botschaft?", "Mein Pass wurde gestohlen. Wo ist die Polizei?", "Ich habe den Bus verpasst."], 0),
    L("¡Pilas! Aquí roban celulares.", ["Pass auf! Hier werden Handys gestohlen.", "Achtung, hier kann man Handys kaufen.", "Ruf schnell die Polizei!"], 0),
    G("Ich habe meine Brieftasche verloren.", "___ mi cartera.", ["Perdí", "Pierdo", "Perdió"], 0, "-er-Verben: perdí."),
    G("Gestern habe ich Arepas gegessen.", "Ayer ___ arepas.", ["comí", "como", "comió"], 0),
    R("Der Polizist fragt, was passiert ist.", "Policía", "¿Qué le pasó?", ["me robaron", "perdi"], tip="Zum Beispiel: Me robaron el celular en el centro."),
], frueher=[
    P("Gestern habe ich Pabellón gegessen. Sehr lecker!", "Ayer comí pabellón. ¡Muy rico!", alt=["Ayer comí pabellón. ¡Qué rico!"], note="🔁 Lektion 18 + 23"),
    P("Mir wurde das Handy gestohlen, ich muss die Polizei anrufen.", "Me robaron el celular, tengo que llamar a la policía.", note="🔁 Lektion 12 + 23"),
    P("Können Sie langsamer sprechen? Ich verstehe nicht.", "¿Puede hablar más despacio? No entiendo.", note="🔁 Lektion 12 + 16 + 23"),
    P("Andrés hat seinen Schlüssel in der Posada verloren.", "Andrés perdió su llave en la posada.", note="🔁 Lektion 16 + 23"),
], umbau=[
    T("Perdí mi pasaporte.", "Sag es über Andrés", "Andrés perdió su pasaporte.", "Andrés hat seinen Pass verloren.", hint="mi → su"),
    T("Perdí mi celular.", "Frag dein Gegenüber", "¿Perdiste tu celular?", "Hast du dein Handy verloren?"),
    T("Hoy como arepas.", "Sag es für gestern", "Ayer comí arepas.", "Gestern habe ich Arepas gegessen."),
    T("¿Hablas inglés?", "Frag höflich (usted)", "¿Habla inglés?", "Sprechen Sie Englisch?"),
    T("¡Llama a la policía!", "Sag es höflich (usted)", "¡Llame a la policía!", "Rufen Sie die Polizei!"),
])

E[24] = dict(extra=[
    L("Se cortó. Te llamo más tarde, ¿okey?", ["Die Verbindung ist weg. Ich ruf dich später an, okay?", "Ich höre dich nicht, sprich lauter.", "Ruf mich morgen früh an."], 0),
    L("Mándame la dirección por WhatsApp y te espero a las ocho.", ["Schick mir die Adresse per WhatsApp, ich warte um acht auf dich.", "Schick mir um acht eine Sprachnachricht.", "Ich schicke dir die Adresse morgen."], 0),
    G("Ruf mich an!", "¡___!", ["Llámame", "Me llama", "Llamo"], 0, "Unter Freunden: llama + me = llámame."),
    G("Ich höre dich nicht gut.", "No te ___ bien.", ["escucho", "escuchas", "escucha"], 0),
    R("Das Telefon klingelt.", "Valentina", "¿Aló? ¿Quién habla?", ["habla", "soy"], female=True, tip="Zum Beispiel: Hola, Valentina, habla Lukas."),
], frueher=[
    P("Ruf mich morgen um neun an, heute arbeite ich.", "Llámame mañana a las nueve, hoy trabajo.", note="🔁 Lektion 9 + 24"),
    P("Jetzt kann ich nicht, ich esse gerade. Ich ruf dich später an.", "Ahora no puedo, estoy comiendo. Te llamo más tarde.", note="🔁 Lektion 21 + 24"),
    P("Schick mir die Adresse der Posada.", "Mándame la dirección de la posada.", note="🔁 Lektion 16 + 24"),
    P("Gestern habe ich mit Valentina telefoniert.", "Ayer hablé con Valentina por teléfono.", note="🔁 Lektion 13 + 24"),
], umbau=[
    T("Me llamas.", "Mach eine Aufforderung daraus", "¡Llámame!", "Ruf mich an!"),
    T("Me escribes.", "Mach eine Aufforderung daraus", "¡Escríbeme!", "Schreib mir!"),
    T("Me esperas.", "Mach eine Aufforderung daraus", "¡Espérame!", "Warte auf mich!"),
    T("¡Llámame!", "Sag es für morgen", "¡Llámame mañana!", "Ruf mich morgen an!"),
    T("Te llamo.", "Sag: später", "Te llamo más tarde.", "Ich ruf dich später an."),
])

E[25] = dict(extra=[
    L("Me gustaría conocer Mérida, pero no tengo tiempo.", ["Ich würde gern Mérida kennenlernen, aber ich habe keine Zeit.", "Ich kenne Mérida schon gut.", "Ich war gestern in Mérida."], 0),
    L("Ayer estuve en la playa e hice muchas fotos.", ["Gestern war ich am Strand und habe viele Fotos gemacht.", "Morgen fahre ich an den Strand.", "Am Strand darf man keine Fotos machen."], 0),
    G("Ich würde gern tanzen.", "Me ___ bailar.", ["gustaría", "gusta", "gustan"], 0, "Höflicher Wunsch: me gustaría."),
    G("Gestern war ich in Caracas.", "Ayer ___ en Caracas.", ["estuve", "estoy", "estás"], 0, "Wo man war: estuve en …"),
    R("Rosa bietet dir Nachschlag an.", "Rosa", "¿Quieres más hallacas?", ["un poquito", "estoy lleno", "estoy llena", "no, gracias", "si"], female=True, tip="Zum Beispiel: Un poquito, ¡están deliciosas!"),
], frueher=[
    P("Ich würde gern Venezuela kennenlernen, ich liebe Arepas.", "Me gustaría conocer Venezuela, me encantan las arepas.", note="🔁 Lektion 8 + 25"),
    P("Gestern war ich krank, heute geht es mir gut.", "Ayer estuve enfermo, hoy estoy bien.", note="🔁 Lektion 1 + 22 + 25"),
    P("Was hast du am Samstag gemacht? Ich war am Strand.", "¿Qué hiciste el sábado? Fui a la playa.", alt=["¿Qué hiciste el sábado? Estuve en la playa."], note="🔁 Lektion 13 + 25"),
    P("Ich hatte keine Zeit, ich musste arbeiten.", "No tuve tiempo, tuve que trabajar.", note="🔁 Lektion 12 + 25: tengo que → tuve que"),
], umbau=[
    T("Quiero un café.", "Sag es höflicher, mit gustaría", "Me gustaría un café.", "Ich hätte gern einen Kaffee."),
    T("¿Quieres bailar?", "Frag höflicher, mit gustaría", "¿Te gustaría bailar?", "Würdest du gern tanzen?"),
    T("Hoy estoy en Mérida.", "Sag es für gestern", "Ayer estuve en Mérida.", "Gestern war ich in Mérida."),
    T("Tengo un viaje largo.", "Sag es für gestern", "Ayer tuve un viaje largo.", "Gestern hatte ich eine lange Reise.", alt=["Tuve un viaje largo."]),
    T("¿Qué haces hoy?", "Frag nach gestern", "¿Qué hiciste ayer?", "Was hast du gestern gemacht?"),
])

if __name__ == "__main__":
    for n, kw in E.items():
        print(n, "erweitert" if erweitern(n, **kw) else "schon erweitert")
