"""Übungs-Erweiterung Teil 3 (Lektion 26–40): mehr Übung, „Von früher“ und „Umbauen“."""
from erweiterung_helfer import P, T, L, G, R, erweitern

E = {}

E[26] = dict(extra=[
    L("Cuando era niño, vivía en el campo con mis abuelos.", ["Als Kind wohnte ich mit meinen Großeltern auf dem Land.", "Als Kind besuchte ich oft meine Großeltern.", "Meine Großeltern wohnen jetzt auf dem Land."], 0),
    L("Antes trabajaba mucho, pero ahora tengo más tiempo.", ["Früher habe ich viel gearbeitet, aber jetzt habe ich mehr Zeit.", "Jetzt arbeite ich mehr als früher.", "Früher hatte ich viel Zeit."], 0),
    G("Als Kind war ich sehr schüchtern.", "De niño ___ muy tímido.", ["era", "fui", "soy"], 0, "Wie jemand früher war: era."),
    G("Früher wohnte ich in Linz.", "Antes ___ en Linz.", ["vivía", "viví", "vivo"], 0, "Früher, über längere Zeit: vivía."),
    R("Andrés' Mama fragt nach deiner Kindheit.", "Rosa", "¿Y dónde vivías de niño?", ["vivia", "viviamos"], female=True, tip="Zum Beispiel: De niño vivía en un pueblo cerca de Linz."),
], frueher=[
    P("Als Kind mochte ich Fußball, jetzt mag ich Baseball.", "De niño me gustaba el fútbol, ahora me gusta el béisbol.", note="🔁 Lektion 8 + 26"),
    P("Früher bin ich früh aufgestanden, jetzt stehe ich spät auf.", "Antes me levantaba temprano, ahora me levanto tarde.", note="🔁 Lektion 11 + 26"),
    P("Jeden Sonntag fuhren wir an den Strand.", "Todos los domingos íbamos a la playa.", note="🔁 Lektion 10 + 26"),
    P("Mein Opa hatte einen Hund und eine Katze.", "Mi abuelo tenía un perro y un gato.", note="🔁 Lektion 4 + 8 + 26"),
], umbau=[
    T("Vivo en Viena.", "Sag es für früher", "Antes vivía en Viena.", "Früher wohnte ich in Wien.", alt=["Vivía en Viena."]),
    T("Juego fútbol.", "Sag es für deine Kindheit", "De niño jugaba fútbol.", "Als Kind spielte ich Fußball.", alt=["Cuando era niño, jugaba fútbol."]),
    T("Soy tímido.", "Sag es für früher", "Antes era tímido.", "Früher war ich schüchtern.", alt=["Era tímido."]),
    T("Tengo un perro.", "Sag es für früher", "Antes tenía un perro.", "Früher hatte ich einen Hund.", alt=["Tenía un perro."]),
    T("Vamos al mar.", "Sag: früher jeden Sommer", "Todos los veranos íbamos al mar.", "Jeden Sommer fuhren wir ans Meer."),
])

E[27] = dict(extra=[
    L("Mi hermana es más alta que yo y muy divertida.", ["Meine Schwester ist größer als ich und sehr lustig.", "Meine Schwester ist kleiner als ich und ruhig.", "Ich bin größer als meine Schwester."], 0),
    L("Hoy Andrés está cansado, pero normalmente es muy alegre.", ["Heute ist Andrés müde, aber normalerweise ist er sehr fröhlich.", "Andrés ist immer müde.", "Heute ist Andrés sehr fröhlich."], 0),
    G("Er ist sehr nett.", "___ muy simpático.", ["Es", "Está", "Tiene"], 0, "Charakter → ser."),
    G("Sie ist heute müde.", "Hoy ___ cansada.", ["está", "es", "tiene"], 0, "Zustand → estar."),
    G("Caracas ist größer als Acarigua.", "Caracas es más grande ___ Acarigua.", ["que", "como", "de"], 0),
    R("Deine Frau fragt nach Andrés.", "Ana", "¿Y cómo es Andrés?", ["alto", "bajo", "simpatico", "amable", "divertido", "tranquilo", "alegre"], female=True, tip="Zum Beispiel: Es alto, muy simpático y divertido."),
], frueher=[
    P("Als Kind war ich klein, jetzt bin ich groß.", "De niño era bajo, ahora soy alto.", note="🔁 Lektion 26 + 27"),
    P("Meine Frau ist lustig und spricht sehr gut Deutsch.", "Mi esposa es divertida y habla muy bien alemán.", note="🔁 Lektion 4 + 7 + 27"),
    P("Der Kaffee aus Venezuela ist besser als der aus Wien.", "El café de Venezuela es mejor que el de Viena.", note="🔁 Lektion 3 + 27"),
    P("Heute bin ich müde, gestern habe ich viel gearbeitet.", "Hoy estoy cansado, ayer trabajé mucho.", note="🔁 Lektion 13 + 27"),
], umbau=[
    T("Andrés es alto.", "Sag es über Carmen", "Carmen es alta.", "Carmen ist groß."),
    T("Es simpático.", "Sag es für mehrere Personen", "Son simpáticos.", "Sie sind nett."),
    T("Caracas es más grande que Acarigua.", "Sag es umgekehrt: Acarigua ist kleiner", "Acarigua es más pequeña que Caracas.", "Acarigua ist kleiner als Caracas.", alt=["Acarigua es menos grande que Caracas."]),
    T("El café es bueno.", "Sag: Der Kaffee hier ist besser", "El café aquí es mejor.", "Der Kaffee hier ist besser."),
    T("Mi hermano es alto.", "Sag: so groß wie ich", "Mi hermano es tan alto como yo.", "Mein Bruder ist so groß wie ich."),
])

E[28] = dict(extra=[
    L("Creo que Mérida es más bonita, pero Caracas es más interesante.", ["Ich finde Mérida schöner, aber Caracas interessanter.", "Ich finde Caracas schöner als Mérida.", "Mérida und Caracas sind gleich schön."], 0),
    L("No estoy de acuerdo, porque el bus es más barato.", ["Ich bin nicht einverstanden, weil der Bus billiger ist.", "Ich stimme zu, der Bus ist billiger.", "Der Bus ist teurer als das Taxi."], 0),
    G("Ich glaube, das ist eine gute Idee.", "___ que es una buena idea.", ["Creo", "Creer", "Cree"], 0),
    G("Du hast recht.", "___ razón.", ["Tienes", "Eres", "Estás"], 0, "Recht haben = tener razón."),
    R("Andrés fragt nach deiner Meinung.", "Andrés", "¿Qué te parece Acarigua?", ["me parece", "creo que", "para mi"], tip="Zum Beispiel: Me parece muy tranquila, y la gente es muy amable."),
], frueher=[
    P("Ich finde, Spanisch ist nicht so schwer wie Russisch.", "Creo que el español no es tan difícil como el ruso.", note="🔁 Lektion 27 + 28"),
    P("Einverstanden, morgen fahren wir an den Strand.", "Estoy de acuerdo, mañana vamos a la playa.", note="🔁 Lektion 10 + 28"),
    P("Ich nehme ein Taxi, weil es regnet.", "Tomo un taxi porque está lloviendo.", note="🔁 Lektion 17 + 21 + 28"),
    P("Früher mochte ich keinen Kaffee, jetzt liebe ich ihn.", "Antes no me gustaba el café, ahora me encanta.", note="🔁 Lektion 8 + 26"),
], umbau=[
    T("Es una buena idea.", "Sag es als Meinung mit creo que", "Creo que es una buena idea.", "Ich glaube, das ist eine gute Idee."),
    T("Estoy de acuerdo.", "Verneine den Satz", "No estoy de acuerdo.", "Ich bin nicht einverstanden."),
    T("Creo que sí.", "Sag das Gegenteil", "Creo que no.", "Ich glaube nicht."),
    T("Es caro.", "Sag es mit me parece", "Me parece caro.", "Ich finde es teuer.", alt=["Me parece que es caro."]),
    T("Me gusta Mérida.", "Frag nach der Meinung zu Mérida", "¿Qué te parece Mérida?", "Wie findest du Mérida?"),
])

E[29] = dict(extra=[
    L("Hacía calor y había mucha gente en la playa.", ["Es war heiß, und am Strand waren viele Leute.", "Es war kalt, und der Strand war leer.", "Morgen wird es am Strand heiß."], 0),
    L("Caminaba por el centro cuando de repente vi a Andrés.", ["Ich ging durchs Zentrum, als ich plötzlich Andrés sah.", "Andrés ging mit mir ins Zentrum.", "Ich habe Andrés im Zentrum gesucht."], 0),
    G("Ich war am Strand, als es zu regnen begann.", "___ en la playa cuando empezó a llover.", ["Estaba", "Estuve", "Estoy"], 0, "Hintergrund (Bühne): estaba."),
    G("Plötzlich kam Andrés.", "De repente, ___ Andrés.", ["llegó", "llegaba", "llega"], 0, "Ereignis (Handlung): llegó."),
    R("Valentina will wissen, warum du zu spät bist.", "Valentina", "¿Por qué llegaste tarde?", ["porque", "estaba", "perdi", "empezo"], female=True, tip="Zum Beispiel: Porque estaba en el centro y de repente empezó a llover."),
], frueher=[
    P("Gestern war ich müde, deshalb bin ich früh schlafen gegangen.", "Ayer estaba cansado, por eso me acosté temprano.", note="🔁 Lektion 11 + 29"),
    P("Als ich in Mérida war, war es sehr kalt.", "Cuando estuve en Mérida, hacía mucho frío.", note="🔁 Lektion 21 + 25 + 29"),
    P("Zuerst haben wir Arepas gegessen, danach haben wir getanzt.", "Primero comimos arepas, luego bailamos.", note="🔁 Lektion 23 + 29"),
    P("Ich war auf dem Weg zur Bank, als mir das Handy gestohlen wurde.", "Iba al banco cuando me robaron el celular.", note="🔁 Lektion 23 + 29"),
], umbau=[
    T("Hace sol.", "Sag es als Hintergrund einer Geschichte", "Hacía sol.", "Die Sonne schien."),
    T("Hay mucha gente.", "Sag es als Hintergrund einer Geschichte", "Había mucha gente.", "Es waren viele Leute da."),
    T("Llega Andrés.", "Erzähl es als Ereignis in der Vergangenheit", "Llegó Andrés.", "Andrés kam.", alt=["Andrés llegó."]),
    T("Estoy en la playa.", "Sag es als Hintergrund für gestern", "Ayer estaba en la playa.", "Gestern war ich am Strand.", alt=["Estaba en la playa."]),
    T("Empieza a llover.", "Erzähl es mit „plötzlich“, in der Vergangenheit", "De repente, empezó a llover.", "Plötzlich begann es zu regnen."),
])

E[30] = dict(extra=[
    L("Cuando era niña, vivía en Acarigua. Ahora vivo en Viena.", ["Als Kind wohnte ich in Acarigua. Jetzt wohne ich in Wien.", "Ich will einmal in Acarigua wohnen.", "Als Kind war ich in Wien."], 0),
    L("Me parece que el bus es mejor, porque es más barato.", ["Ich finde den Bus besser, weil er billiger ist.", "Der Bus ist teurer, aber schneller.", "Ich nehme lieber das Taxi."], 0),
    G("Als Kind hatte ich einen Hund.", "De niño ___ un perro.", ["tenía", "tuve", "tengo"], 0),
    G("Es ist billiger als das Taxi.", "Es más barato ___ el taxi.", ["que", "como", "de"], 0),
    G("Ich ging nach Hause, als es zu regnen begann.", "Iba a casa cuando ___ a llover.", ["empezó", "empezaba", "empieza"], 0),
    R("Andrés fragt nach deiner Kindheit.", "Andrés", "¿Cómo eras de niño?", ["era", "tenia", "jugaba", "me gustaba"], tip="Zum Beispiel: Era muy travieso y jugaba fútbol todos los días."),
    R("Carmen macht einen Vorschlag.", "Carmen", "¿Vamos a Mérida en bus? ¿Qué te parece?", ["me parece", "creo que", "de acuerdo", "buena idea"], female=True, tip="Zum Beispiel: Me parece una buena idea."),
], frueher=[
    P("Früher war ich schüchtern, aber jetzt rede ich mit allen.", "Antes era tímido, pero ahora hablo con todos.", note="🔁 Lektion 26"),
    P("Meine Mama ist größer als mein Papa.", "Mi mamá es más alta que mi papá.", note="🔁 Lektion 4 + 27"),
    P("Ich glaube, du hast recht.", "Creo que tienes razón.", note="🔁 Lektion 28"),
    P("Ich war in der Posada, als Andrés anrief.", "Estaba en la posada cuando llamó Andrés.", note="🔁 Lektion 16 + 29"),
], umbau=[
    T("Juego béisbol.", "Sag es für deine Kindheit", "De niño jugaba béisbol.", "Als Kind spielte ich Baseball."),
    T("Mérida es bonita.", "Vergleiche: schöner als Caracas", "Mérida es más bonita que Caracas.", "Mérida ist schöner als Caracas."),
    T("Es una buena idea.", "Sag es mit me parece", "Me parece una buena idea.", "Ich finde, das ist eine gute Idee."),
    T("Empieza a llover.", "Erzähl es für gestern", "Ayer empezó a llover.", "Gestern begann es zu regnen."),
    T("Estoy cansado.", "Sag es als Hintergrund für gestern Abend", "Anoche estaba cansado.", "Gestern Abend war ich müde."),
])

E[31] = dict(extra=[
    L("Es mejor tomar un taxi, ya es muy tarde.", ["Nimm besser ein Taxi, es ist schon sehr spät.", "Das Taxi ist zu teuer.", "Es ist noch früh, geh zu Fuß."], 0),
    L("Te recomiendo visitar Mérida, hay montañas muy bonitas.", ["Ich empfehle dir Mérida, dort gibt es sehr schöne Berge.", "Mérida ist sehr teuer.", "In Mérida gibt es keinen Strand."], 0),
    G("Du solltest dich ausruhen.", "___ descansar.", ["Deberías", "Debo", "Hay"], 0),
    G("Man muss früh aufstehen.", "___ que levantarse temprano.", ["Hay", "Tiene", "Es"], 0),
    R("Andrés ist gestresst.", "Andrés", "Estoy muy cansado, trabajo tanto. ¿Qué hago?", ["deberias", "te recomiendo", "por que no", "es mejor"], tip="Zum Beispiel: Deberías descansar. ¿Por qué no vas a la playa?"),
], frueher=[
    P("Du hast Fieber, du solltest zum Arzt gehen.", "Tienes fiebre, deberías ir al médico.", note="🔁 Lektion 22 + 31"),
    P("Ich empfehle dir den Pabellón, er ist sehr lecker.", "Te recomiendo el pabellón, está muy rico.", note="🔁 Lektion 18 + 31"),
    P("Warum rufst du Andrés nicht an?", "¿Por qué no llamas a Andrés?", note="🔁 Lektion 24 + 31"),
    P("Früher habe ich so viel gearbeitet, jetzt ruhe ich mich mehr aus.", "Antes trabajaba tanto, ahora descanso más.", note="🔁 Lektion 26 + 31"),
], umbau=[
    T("Descansas.", "Mach einen Rat daraus", "Deberías descansar.", "Du solltest dich ausruhen."),
    T("Trabajas mucho.", "Rat: nicht so viel arbeiten", "No deberías trabajar tanto.", "Du solltest nicht so viel arbeiten."),
    T("Tomo un taxi.", "Sag: Es ist besser, ein Taxi zu nehmen", "Es mejor tomar un taxi.", "Nimm besser ein Taxi."),
    T("Vas al médico.", "Mach einen Vorschlag mit ¿por qué no …?", "¿Por qué no vas al médico?", "Warum gehst du nicht zum Arzt?"),
    T("¿Qué me recomienda?", "Frag einen Freund (tú)", "¿Qué me recomiendas?", "Was empfiehlst du mir?"),
])

E[32] = dict(extra=[
    L("¡Que te vaya bien en el examen! Ojalá todo salga bien.", ["Viel Erfolg bei der Prüfung! Hoffentlich klappt alles.", "Die Prüfung war gut, gratuliere!", "Morgen ist keine Prüfung."], 0),
    L("Espero que te guste Venezuela.", ["Ich hoffe, Venezuela gefällt dir.", "Ich weiß, dass du Venezuela magst.", "Gefällt dir Venezuela?"], 0),
    G("Hoffentlich regnet es nicht!", "¡Ojalá no ___!", ["llueva", "llueve", "llovió"], 0, "Nach ojalá: Wunschform llueva."),
    G("Gute Besserung!", "¡Que te ___!", ["mejores", "mejoras", "mejor"], 0),
    R("Andrés fliegt morgen nach Wien.", "Andrés", "Mañana viajo a Viena.", ["buen viaje", "que te vaya bien", "que disfrutes"], tip="Zum Beispiel: ¡Buen viaje! ¡Que disfrutes Viena!"),
], frueher=[
    P("Du bist krank? Gute Besserung!", "¿Estás enfermo? ¡Que te mejores!", note="🔁 Lektion 22 + 32"),
    P("Hoffentlich ist es morgen sonnig, wir fahren an den Strand.", "Ojalá mañana haga sol, vamos a la playa.", note="🔁 Lektion 10 + 21 + 32"),
    P("Ich hoffe, dir schmeckt die Arepa.", "Espero que te guste la arepa.", note="🔁 Lektion 8 + 32"),
    P("Du solltest dich ausruhen. Schlaf gut!", "Deberías descansar. ¡Que descanses!", note="🔁 Lektion 31 + 32"),
], umbau=[
    T("Hace sol.", "Wünsch es dir mit ojalá", "¡Ojalá haga sol!", "Hoffentlich scheint die Sonne!"),
    T("No llueve.", "Wünsch es dir mit ojalá", "¡Ojalá no llueva!", "Hoffentlich regnet es nicht!"),
    T("Estás bien.", "Sag: Ich hoffe, dass es dir gut geht", "Espero que estés bien.", "Ich hoffe, es geht dir gut."),
    T("Vienes.", "Sag: Ich will, dass du kommst", "Quiero que vengas.", "Ich will, dass du kommst."),
    T("Tienes un buen día.", "Mach einen Wunsch daraus", "¡Que tengas un buen día!", "Hab einen schönen Tag!"),
])

E[33] = dict(extra=[
    L("En Venezuela, en Navidad se come hallaca y se escuchan gaitas.", ["In Venezuela isst man zu Weihnachten Hallacas und hört Gaitas.", "In Venezuela feiert man Weihnachten am Strand.", "Gaitas isst man zu Weihnachten."], 0),
    L("Mañana cumplo treinta años y hago una fiesta en casa.", ["Morgen werde ich dreißig und mache eine Party zu Hause.", "Gestern bin ich dreißig geworden.", "Die Party ist bei Andrés."], 0),
    G("Wie sagt man das auf Spanisch?", "¿Cómo ___ dice esto en español?", ["se", "es", "me"], 0, "man = se."),
    G("Wie alt wirst du?", "¿Cuántos años ___?", ["cumples", "cumplo", "cumplir"], 0),
    R("Carmen hat Geburtstag.", "Carmen", "¡Hoy es mi cumpleaños!", ["feliz cumpleanos", "felicidades"], female=True, tip="Zum Beispiel: ¡Feliz cumpleaños! ¿Cuántos años cumples?"),
], frueher=[
    P("Alles Gute zum Geburtstag! Ich hoffe, das Geschenk gefällt dir.", "¡Feliz cumpleaños! Espero que te guste el regalo.", note="🔁 Lektion 32 + 33"),
    P("Letztes Jahr habe ich Weihnachten in Acarigua gefeiert.", "El año pasado celebré la Navidad en Acarigua.", note="🔁 Lektion 13 + 33"),
    P("Als Kind habe ich an meinem Geburtstag immer Torte gegessen.", "De niño, en mi cumpleaños siempre comía torta.", note="🔁 Lektion 26 + 33"),
    P("In Österreich spricht man Deutsch.", "En Austria se habla alemán.", note="🔁 Lektion 2 + 33"),
], umbau=[
    T("Hablamos español.", "Sag es allgemein mit se: Hier spricht man Spanisch", "Aquí se habla español.", "Hier spricht man Spanisch."),
    T("Comemos hallaca en Navidad.", "Sag es allgemein mit se", "En Navidad se come hallaca.", "Zu Weihnachten isst man Hallaca."),
    T("Tengo cuarenta años.", "Sag: Ich werde vierzig", "Cumplo cuarenta años.", "Ich werde vierzig."),
    T("¿Cuántos años tienes?", "Frag am Geburtstag: Wie alt wirst du?", "¿Cuántos años cumples?", "Wie alt wirst du?"),
    T("¡Feliz cumpleaños!", "Wünsch frohe Weihnachten", "¡Feliz Navidad!", "Frohe Weihnachten!"),
])

E[34] = dict(extra=[
    L("El próximo año viajaré a Venezuela y conoceré a toda la familia.", ["Nächstes Jahr reise ich nach Venezuela und lerne die ganze Familie kennen.", "Letztes Jahr war ich in Venezuela.", "Die Familie kommt nächstes Jahr nach Wien."], 0),
    L("Mañana lloverá en Caracas, pero en Mérida hará sol.", ["Morgen regnet es in Caracas, aber in Mérida scheint die Sonne.", "Heute regnet es in Mérida.", "Morgen ist es überall sonnig."], 0),
    G("Nächstes Jahr werde ich besser Spanisch sprechen.", "El próximo año ___ mejor español.", ["hablaré", "hablé", "hablo"], 0),
    G("Ich werde Zeit haben.", "___ tiempo.", ["Tendré", "Teneré", "Tuve"], 0, "tener → tendré (unregelmäßig)."),
    R("Andrés fragt nach deinen Plänen.", "Andrés", "¿Qué harás el próximo año?", ["viajare", "hablare", "voy a", "estudiare", "tendre", "hare", "visitare"], tip="Zum Beispiel: El próximo año viajaré a Venezuela, si Dios quiere."),
], frueher=[
    P("Nächstes Jahr werde ich mit meiner Frau nach Mérida reisen.", "El próximo año viajaré a Mérida con mi esposa.", note="🔁 Lektion 4 + 34"),
    P("Früher wohnte ich in Linz, eines Tages werde ich am Meer wohnen.", "Antes vivía en Linz, algún día viviré cerca del mar.", note="🔁 Lektion 26 + 34"),
    P("Hoffentlich habe ich nächstes Jahr mehr Zeit.", "Ojalá tenga más tiempo el próximo año.", note="🔁 Lektion 32 + 34"),
    P("Ich glaube, morgen wird es regnen.", "Creo que mañana lloverá.", note="🔁 Lektion 28 + 34"),
], umbau=[
    T("Viajo a Venezuela.", "Sag es für nächstes Jahr, im Futur", "El próximo año viajaré a Venezuela.", "Nächstes Jahr werde ich nach Venezuela reisen.", alt=["Viajaré a Venezuela el próximo año."]),
    T("Voy a hablar mejor español.", "Sag es im Futur", "Hablaré mejor español.", "Ich werde besser Spanisch sprechen."),
    T("Vivo en Mérida.", "Sag es für in zehn Jahren", "En diez años viviré en Mérida.", "In zehn Jahren werde ich in Mérida wohnen."),
    T("Tengo tiempo.", "Sag es im Futur", "Tendré tiempo.", "Ich werde Zeit haben."),
    T("¿Qué haces?", "Frag im Futur", "¿Qué harás?", "Was wirst du machen?"),
])

E[35] = dict(extra=[
    L("Deberías visitar Mérida, ¡te va a encantar!", ["Du solltest Mérida besuchen, es wird dir gefallen!", "Mérida war sehr schön.", "Warum warst du nicht in Mérida?"], 0),
    L("En diez años tendré mi propia posada en la playa.", ["In zehn Jahren werde ich meine eigene Posada am Strand haben.", "Vor zehn Jahren hatte ich eine Posada.", "Ich wohne seit zehn Jahren am Strand."], 0),
    G("Du solltest mehr Wasser trinken.", "___ tomar más agua.", ["Deberías", "Ojalá", "Hay"], 0),
    G("Hoffentlich sehen wir uns bald!", "¡Ojalá nos ___ pronto!", ["veamos", "vemos", "vimos"], 0),
    G("Nächstes Jahr werde ich nach Venezuela reisen.", "El próximo año ___ a Venezuela.", ["viajaré", "viajé", "viajaba"], 0),
    R("Deine Frau hat morgen eine Prüfung.", "Ana", "Mañana tengo el examen y estoy nerviosa.", ["que te vaya bien", "buena suerte", "no te preocupes", "animo", "tranquila"], female=True, tip="Zum Beispiel: ¡Tranquila! ¡Que te vaya bien!"),
    R("Ein Freund plant eine Reise nach Venezuela.", "Daniel", "¿Qué me recomiendas en Venezuela?", ["te recomiendo", "deberias", "por que no"], tip="Zum Beispiel: Te recomiendo visitar Mérida y Los Roques."),
], frueher=[
    P("Ich empfehle dir, Spanisch zu lernen, es ist nicht so schwer.", "Te recomiendo estudiar español, no es tan difícil.", note="🔁 Lektion 27 + 31"),
    P("Letztes Jahr hatte ich keine Zeit, nächstes Jahr werde ich mehr haben.", "El año pasado no tuve tiempo, el próximo año tendré más.", note="🔁 Lektion 25 + 34"),
    P("Frohe Weihnachten! Hoffentlich sehen wir uns bald.", "¡Feliz Navidad! Ojalá nos veamos pronto.", note="🔁 Lektion 32 + 33"),
    P("Als Kind wollte ich Lehrer werden.", "De niño quería ser profesor.", note="🔁 Lektion 26 + 34"),
], umbau=[
    T("Visitas Mérida.", "Empfiehl es mit te recomiendo", "Te recomiendo visitar Mérida.", "Ich empfehle dir, Mérida zu besuchen."),
    T("Nos vemos pronto.", "Wünsch es dir mit ojalá", "¡Ojalá nos veamos pronto!", "Hoffentlich sehen wir uns bald!"),
    T("Viajo a Venezuela.", "Sag es im Futur, mit si Dios quiere", "Viajaré a Venezuela, si Dios quiere.", "Ich werde nach Venezuela reisen, so Gott will."),
    T("Tienes un buen viaje.", "Mach einen Wunsch daraus", "¡Que tengas un buen viaje!", "Gute Reise!", alt=["¡Buen viaje!"]),
    T("Voy a tener tiempo.", "Sag es im Futur", "Tendré tiempo.", "Ich werde Zeit haben."),
])

E[36] = dict(extra=[
    L("Estoy un poco nervioso porque mañana tengo un examen.", ["Ich bin etwas nervös, weil ich morgen eine Prüfung habe.", "Die Prüfung war gestern, ich bin froh.", "Ich bin nie nervös."], 0),
    L("Me alegra mucho verte. ¡Te extrañaba!", ["Ich freue mich sehr, dich zu sehen. Ich habe dich vermisst!", "Ich bin traurig, dass du gehst.", "Wir sehen uns morgen."], 0),
    G("Ich bin besorgt.", "___ preocupado.", ["Estoy", "Soy", "Tengo"], 0, "Gefühle → estar."),
    G("Musik macht mich glücklich.", "La música me ___ feliz.", ["pone", "pongo", "hace"], 0),
    R("Valentina wirkt traurig.", "Valentina", "Hoy no me siento bien…", ["que te pasa", "no te preocupes", "animo", "tranquila"], female=True, tip="Zum Beispiel: ¿Qué te pasa? ¡Ánimo!"),
], frueher=[
    P("Ich bin froh, weil ich nächstes Jahr nach Venezuela reise.", "Estoy contento porque el próximo año viajaré a Venezuela.", note="🔁 Lektion 34 + 36"),
    P("Mach dir keine Sorgen, du solltest dich ausruhen.", "No te preocupes, deberías descansar.", note="🔁 Lektion 31 + 36"),
    P("Als Kind machten mich Prüfungen nervös.", "De niño, los exámenes me ponían nervioso.", note="🔁 Lektion 26 + 36"),
    P("Ich vermisse meine Familie, hoffentlich sehen wir uns bald.", "Extraño a mi familia, ojalá nos veamos pronto.", note="🔁 Lektion 32 + 36"),
], umbau=[
    T("Estoy contento.", "Sag es als Frau", "Estoy contenta.", "Ich bin froh (als Frau)."),
    T("Estoy triste.", "Frag dein Gegenüber, was los ist", "¿Qué te pasa?", "Was ist los mit dir?"),
    T("Estoy nervioso.", "Sag es über deine Frau", "Mi esposa está nerviosa.", "Meine Frau ist nervös."),
    T("Me siento bien.", "Verneine den Satz", "No me siento bien.", "Ich fühle mich nicht gut."),
    T("La lluvia me pone triste.", "Sag es für Musik, die dich glücklich macht", "La música me pone feliz.", "Musik macht mich glücklich."),
])

E[37] = dict(extra=[
    L("Mezcla dos tazas de harina con agua y un poco de sal.", ["Misch zwei Tassen Mehl mit Wasser und etwas Salz.", "Misch zwei Löffel Salz mit Öl.", "Back zwei Arepas mit Käse."], 0),
    L("Cuando la arepa suena hueca, está lista.", ["Wenn die Arepa hohl klingt, ist sie fertig.", "Die Arepa muss noch zehn Minuten backen.", "Die Arepa ist innen leer."], 0),
    G("Gib etwas Salz dazu.", "___ un poco de sal.", ["Agrega", "Agrego", "Agregar"], 0, "Anweisung an eine Person (tú): agrega."),
    G("Schneid den Käse!", "___ el queso.", ["Corta", "Corto", "Cortar"], 0),
    R("Rosa fragt, ob du beim Kochen hilfst.", "Rosa", "¿Me ayudas a cocinar?", ["claro", "dale", "si"], female=True, tip="Zum Beispiel: ¡Claro! ¿Qué hago primero?"),
], frueher=[
    P("Als Kind habe ich mit meiner Oma gekocht.", "De niño cocinaba con mi abuela.", note="🔁 Lektion 26 + 37"),
    P("Die Arepas deiner Mama sind die besten.", "Las arepas de tu mamá son las mejores.", note="🔁 Lektion 27 + 37"),
    P("Morgen kochen wir Pabellón.", "Mañana vamos a cocinar pabellón.", note="🔁 Lektion 10 + 18 + 37"),
    P("Probier mal! Ich hoffe, es schmeckt dir.", "¡Prueba! Espero que te guste.", note="🔁 Lektion 32 + 37"),
], umbau=[
    T("Mezclo la harina.", "Mach eine Anweisung daraus (tú)", "Mezcla la harina.", "Misch das Mehl."),
    T("Agrego sal.", "Mach eine Anweisung daraus (tú)", "Agrega sal.", "Gib Salz dazu."),
    T("Corto el queso.", "Mach eine Anweisung daraus (tú)", "Corta el queso.", "Schneid den Käse."),
    T("Caliento el budare.", "Mach eine Anweisung daraus (tú)", "Calienta el budare.", "Heiz die Platte (Budare) auf."),
    T("Pruebo la masa.", "Mach eine Anweisung daraus (tú)", "Prueba la masa.", "Probier den Teig."),
])

E[38] = dict(extra=[
    L("El Salto Ángel es la cascada más alta del mundo.", ["Der Salto Ángel ist der höchste Wasserfall der Welt.", "Der Salto Ángel ist ein sehr langer Fluss.", "Der Salto Ángel ist der größte See."], 0),
    L("Ayer subimos la montaña y vimos muchos pájaros.", ["Gestern sind wir auf den Berg gestiegen und haben viele Vögel gesehen.", "Morgen gehen wir in die Berge.", "Auf dem Berg gab es keine Vögel."], 0),
    G("Der Wasserfall ist superhoch.", "La cascada es ___.", ["altísima", "altísimo", "más alto"], 0, "la cascada → altísima."),
    G("Das ist der schönste Ort.", "Es el lugar ___ bonito.", ["más", "muy", "tan"], 0),
    R("Andrés fragt nach deinem Lieblingsort.", "Andrés", "¿Cuál es el lugar más bonito que conoces?", ["mas bonito", "el lugar", "la playa", "la montana", "el lago", "el mar"], tip="Zum Beispiel: Para mí, el lugar más bonito es un lago cerca de Salzburgo."),
], frueher=[
    P("Als Kind bin ich jeden Sommer im See geschwommen.", "De niño nadaba en el lago todos los veranos.", note="🔁 Lektion 26 + 38"),
    P("Ich finde, Mérida ist der schönste Ort Venezuelas.", "Creo que Mérida es el lugar más bonito de Venezuela.", note="🔁 Lektion 28 + 38"),
    P("Nächstes Jahr werden wir eine Insel besuchen.", "El próximo año visitaremos una isla.", note="🔁 Lektion 34 + 38"),
    P("Es war heiß, deshalb sind wir im Meer geschwommen.", "Hacía calor, por eso nadamos en el mar.", note="🔁 Lektion 29 + 38"),
], umbau=[
    T("La playa es muy bonita.", "Sag es mit -ísima", "La playa es bonitísima.", "Der Strand ist wunderschön."),
    T("El río es muy largo.", "Sag es mit -ísimo", "El río es larguísimo.", "Der Fluss ist superlang.", hint="largo → larguísimo"),
    T("Es una cascada alta.", "Sag: die höchste der Welt", "Es la cascada más alta del mundo.", "Es ist der höchste Wasserfall der Welt."),
    T("Subimos la montaña.", "Sag es für gestern", "Ayer subimos la montaña.", "Gestern sind wir auf den Berg gestiegen."),
    T("Veo muchos pájaros.", "Sag es für gestern", "Ayer vi muchos pájaros.", "Gestern habe ich viele Vögel gesehen."),
])

E[39] = dict(extra=[
    L("Vivo en Viena desde hace diez años, pero todavía extraño Acarigua.", ["Ich wohne seit zehn Jahren in Wien, aber ich vermisse Acarigua immer noch.", "Vor zehn Jahren bin ich aus Acarigua weg und vermisse es nicht.", "Ich wohne noch in Acarigua."], 0),
    L("Hace un año no hablaba español; ahora entiendo casi todo.", ["Vor einem Jahr sprach ich kein Spanisch, jetzt verstehe ich fast alles.", "Ich spreche seit einem Jahr kein Spanisch mehr.", "Ich verstehe noch fast nichts."], 0),
    G("Ich rauche nicht mehr.", "___ fumo.", ["Ya no", "Todavía", "Todavía no"], 0),
    G("Ich lerne seit drei Monaten Spanisch.", "Estudio español ___ tres meses.", ["desde hace", "hace", "desde"], 0),
    R("Andrés fragt, seit wann du Spanisch lernst.", "Andrés", "¿Desde cuándo estudias español?", ["desde hace", "hace", "meses", "ano"], tip="Zum Beispiel: Estudio español desde hace seis meses."),
], frueher=[
    P("Früher war ich schüchtern, jetzt nicht mehr.", "Antes era tímido, pero ya no.", alt=["Antes era tímido, ya no."], note="🔁 Lektion 26 + 39"),
    P("Wohnst du noch in Acarigua? Hoffentlich besuchen wir dich bald.", "¿Todavía vives en Acarigua? Ojalá te visitemos pronto.", note="🔁 Lektion 32 + 39"),
    P("Seit einem Jahr lerne ich Spanisch und bin sehr glücklich.", "Estudio español desde hace un año y estoy muy feliz.", note="🔁 Lektion 36 + 39"),
    P("Vor zwei Jahren war ich in Mérida, es war wunderschön.", "Hace dos años estuve en Mérida, era bonitísimo.", alt=["Hace dos años estuve en Mérida, fue bonitísimo."], note="🔁 Lektion 25 + 38 + 39"),
], umbau=[
    T("Fumo.", "Sag: nicht mehr", "Ya no fumo.", "Ich rauche nicht mehr."),
    T("Vivo en Viena.", "Sag: immer noch", "Todavía vivo en Viena.", "Ich wohne immer noch in Wien."),
    T("Estudio español.", "Sag: seit drei Monaten", "Estudio español desde hace tres meses.", "Ich lerne seit drei Monaten Spanisch."),
    T("No entiendo.", "Sag: noch nicht", "Todavía no entiendo.", "Ich verstehe noch nicht."),
    T("Entiendo mucho.", "Sag: immer mehr", "Cada vez entiendo más.", "Ich verstehe immer mehr."),
])

E[40] = dict(extra=[
    L("Cuando llegué a Venezuela, no entendía nada. Ahora hablo con todos.", ["Als ich nach Venezuela kam, verstand ich nichts. Jetzt rede ich mit allen.", "Ich war noch nie in Venezuela.", "Ich verstehe immer noch nichts."], 0),
    L("Gracias por todo, ojalá vuelvas pronto.", ["Danke für alles, hoffentlich kommst du bald wieder.", "Danke, ich komme nie wieder.", "Wann kommst du zurück?"], 0),
    G("Nächstes Jahr werden wir nach Venezuela reisen.", "El próximo año ___ a Venezuela.", ["viajaremos", "viajamos", "viajábamos"], 0),
    G("Ich finde, die Arepas deiner Mama sind die besten.", "Me parece que las arepas de tu mamá son ___ mejores.", ["las", "los", "más"], 0),
    G("Hoffentlich sehen wir uns zu Weihnachten.", "Ojalá nos ___ en Navidad.", ["veamos", "vemos", "vimos"], 0),
    R("Rosa fragt beim Abschied.", "Rosa", "¿Cuándo vuelven a Acarigua?", ["el proximo", "volveremos", "ojala", "pronto", "navidad"], female=True, tip="Zum Beispiel: Ojalá volvamos en Navidad, si Dios quiere."),
    R("Andrés fragt, wie es mit deinem Spanisch geht.", "Andrés", "¿Y qué tal tu español ahora?", ["entiendo", "hablo", "cada vez", "mejor"], tip="Zum Beispiel: ¡Cada vez mejor! Ahora entiendo casi todo."),
], frueher=[
    P("Vor einem Jahr sprach ich kein Spanisch, jetzt kann ich mit allen reden.", "Hace un año no hablaba español, ahora puedo hablar con todos.", note="🔁 Lektion 12 + 39"),
    P("Ich hoffe, dir gefällt Wien. Du solltest im Sommer kommen.", "Espero que te guste Viena. Deberías venir en verano.", note="🔁 Lektion 31 + 32"),
    P("Als ich in Acarigua war, hat Rosa jeden Tag Arepas gemacht.", "Cuando estuve en Acarigua, Rosa cocinaba arepas todos los días.", note="🔁 Lektion 26 + 29 + 37"),
    P("Danke für alles! Ich werde euch vermissen.", "¡Gracias por todo! Los voy a extrañar.", note="🔁 Lektion 25 + 36: euch = los (Lateinamerika)"),
], umbau=[
    T("Estoy en Acarigua.", "Sag es für letztes Jahr", "El año pasado estuve en Acarigua.", "Letztes Jahr war ich in Acarigua."),
    T("Viajamos a Venezuela.", "Sag es im Futur, für nächstes Jahr", "El próximo año viajaremos a Venezuela.", "Nächstes Jahr werden wir nach Venezuela reisen."),
    T("Nos vemos en Navidad.", "Wünsch es dir mit ojalá", "Ojalá nos veamos en Navidad.", "Hoffentlich sehen wir uns zu Weihnachten."),
    T("Vienes a Viena.", "Gib einen Rat mit deberías", "Deberías venir a Viena.", "Du solltest nach Wien kommen."),
    T("Hablo español.", "Sag: immer besser", "Cada vez hablo mejor español.", "Ich spreche immer besser Spanisch.", alt=["Hablo español cada vez mejor."]),
])

if __name__ == "__main__":
    for n, kw in E.items():
        print(n, "erweitert" if erweitern(n, **kw) else "schon erweitert")
