"""Übungs-Erweiterung Teil 1 (Lektion 1–13): „Von früher“ und „Umbauen“."""
from erweiterung_helfer import P, T, erweitern

E = {}

E[1] = dict(umbau=[
    T("Buenos días, Andrés.", "Sag es für den Nachmittag", "Buenas tardes, Andrés.", "Guten Tag, Andrés (nachmittags)."),
    T("Buenas tardes.", "Sag es für den Abend", "Buenas noches.", "Guten Abend."),
    T("Me llamo Ana.", "Frag nach dem Namen", "¿Cómo te llamas?", "Wie heißt du?"),
    T("Estoy bien.", "Sag: sehr gut", "Estoy muy bien.", "Mir geht es sehr gut.", alt=["Muy bien."]),
    T("¿Cómo estás?", "Frag lockerer, mit qué tal", "¿Qué tal?", "Wie geht's?"),
])

E[2] = dict(frueher=[
    P("Hallo, ich heiße Lukas, ich bin aus Österreich.", "Hola, me llamo Lukas, soy de Austria.", alt=["Hola, soy Lukas, soy de Austria."], note="🔁 Lektion 1 + 2"),
    P("Guten Tag! Woher bist du?", "¡Buenas tardes! ¿De dónde eres?", alt=["¡Buenos días! ¿De dónde eres?"], note="🔁 Lektion 1 + 2"),
    P("Sehr erfreut. Ich bin Österreicher.", "Mucho gusto. Soy austriaco.", note="🔁 Lektion 1 + 2"),
    P("Gut, danke. Und du, woher bist du?", "Bien, gracias. ¿Y tú, de dónde eres?", alt=["Bien, gracias. ¿Y tú? ¿De dónde eres?"], note="🔁 Lektion 1 + 2"),
], umbau=[
    T("Soy de Venezuela.", "Sag es über Andrés", "Andrés es de Venezuela.", "Andrés ist aus Venezuela.", alt=["Es de Venezuela."]),
    T("Soy de México.", "Verneine den Satz", "No soy de México.", "Ich bin nicht aus Mexiko."),
    T("Eres de Colombia.", "Mach eine Frage daraus", "¿Eres de Colombia?", "Bist du aus Kolumbien?"),
    T("Soy venezolano.", "Sag es als Frau", "Soy venezolana.", "Ich bin Venezolanerin."),
    T("Es alemán.", "Sag es über eine Frau", "Es alemana.", "Sie ist Deutsche."),
])

E[3] = dict(frueher=[
    P("Hallo, ich bin Lukas. Ich möchte einen Saft, bitte.", "Hola, soy Lukas. Quiero un jugo, por favor.", alt=["Hola, me llamo Lukas. Quiero un jugo, por favor."], note="🔁 Lektion 1 + 3"),
    P("Bist du aus Mexiko? Möchtest du einen Tee?", "¿Eres de México? ¿Quieres un té?", note="🔁 Lektion 2 + 3"),
    P("Ich bin aus Österreich und ich möchte eine Arepa.", "Soy de Austria y quiero una arepa.", note="🔁 Lektion 2 + 3"),
    P("Nein danke, ich möchte keinen Saft. Wie viel macht das?", "No, gracias, no quiero jugo. ¿Cuánto es?", note="🔁 Lektion 2 + 3: no vor das Verb"),
], umbau=[
    T("Quiero un café.", "Sag es höflich mit ¿me da …?", "¿Me da un café, por favor?", "Geben Sie mir bitte einen Kaffee?", alt=["¿Me da un café?"]),
    T("Un café con leche.", "Sag es ohne Milch", "Un café sin leche.", "Ein Kaffee ohne Milch."),
    T("Quiero una empanada de queso.", "Sag es mit Huhn", "Quiero una empanada de pollo.", "Ich möchte eine Hühner-Empanada."),
    T("Quiero un té.", "Verneine den Satz", "No quiero té.", "Ich möchte keinen Tee.", alt=["No quiero un té."]),
    T("Quiero un jugo.", "Frag dein Gegenüber", "¿Quieres un jugo?", "Möchtest du einen Saft?"),
])

E[4] = dict(frueher=[
    P("Meine Schwester ist aus Mexiko.", "Mi hermana es de México.", note="🔁 Lektion 2 + 4"),
    P("Hast du Geschwister? Ich habe eine Schwester.", "¿Tienes hermanos? Tengo una hermana.", alt=["¿Tienes hermanos? Yo tengo una hermana."], note="🔁 Lektion 4"),
    P("Ich bin verheiratet. Meine Frau heißt Ana und ist aus Venezuela.", "Estoy casado. Mi esposa se llama Ana y es de Venezuela.", note="🔁 Lektion 2 + 4"),
    P("Wie heißt deine Mama? Sehr erfreut!", "¿Cómo se llama tu mamá? ¡Mucho gusto!", note="🔁 Lektion 1 + 4"),
], umbau=[
    T("Tengo un hermano.", "Frag dein Gegenüber", "¿Tienes un hermano?", "Hast du einen Bruder?", alt=["¿Tienes hermanos?"]),
    T("Mi hermano se llama Luis.", "Frag nach dem Namen seines Bruders", "¿Cómo se llama tu hermano?", "Wie heißt dein Bruder?"),
    T("Mi hermana es de Viena.", "Sag es für mehrere Schwestern", "Mis hermanas son de Viena.", "Meine Schwestern sind aus Wien.", hint="mi → mis, es → son"),
    T("Tengo un hijo.", "Sag: Ich habe keine Kinder", "No tengo hijos.", "Ich habe keine Kinder."),
    T("Estoy casado.", "Sag es als Frau", "Estoy casada.", "Ich bin verheiratet (als Frau)."),
])

E[5] = dict(frueher=[
    P("Ich habe zwei Schwestern und einen Bruder.", "Tengo dos hermanas y un hermano.", note="🔁 Lektion 4 + 5"),
    P("Meine Mama heißt Rosa und ist fünfzig.", "Mi mamá se llama Rosa y tiene cincuenta años.", note="🔁 Lektion 4 + 5: Alter mit tener"),
    P("Zwei Kaffee mit Milch, bitte. Wie viel macht das?", "Dos cafés con leche, por favor. ¿Cuánto es?", note="🔁 Lektion 3 + 5"),
    P("Wie viel kostet die Käse-Empanada?", "¿Cuánto cuesta la empanada de queso?", note="🔁 Lektion 3 + 5"),
], umbau=[
    T("Cuesta diez pesos.", "Sag es für mehrere Dinge, zwanzig Pesos", "Cuestan veinte pesos.", "Sie kosten zwanzig Pesos."),
    T("¿Cuánto cuesta el café?", "Frag nach den Empanadas", "¿Cuánto cuestan las empanadas?", "Wie viel kosten die Empanadas?"),
    T("Tengo veinte años.", "Sag es über deine Mama, sechzig", "Mi mamá tiene sesenta años.", "Meine Mama ist sechzig."),
    T("Un café, por favor.", "Bestell drei", "Tres cafés, por favor.", "Drei Kaffee, bitte."),
    T("¡Qué caro!", "Sag das Gegenteil", "¡Qué barato!", "Wie billig!"),
])

E[6] = dict(frueher=[
    P("Entschuldigung, gibt es hier einen Supermarkt? Ich möchte Saft.", "Disculpe, ¿hay un supermercado por aquí? Quiero jugo.", note="🔁 Lektion 3 + 6"),
    P("Die Bank ist zwei Blocks weiter, links.", "El banco está a dos cuadras, a la izquierda.", note="🔁 Lektion 5 + 6"),
    P("Gibt es hier eine Bank? Ich habe kein Geld.", "¿Hay un banco por aquí? No tengo real.", note="🔁 Lektion 5 + 6"),
    P("Andrés ist Venezolaner und er ist hier.", "Andrés es venezolano y está aquí.", note="🔁 Lektion 2 + 6: es = wer/woher, está = wo"),
], umbau=[
    T("¿Dónde está el baño?", "Frag höflich, mit Entschuldigung", "Disculpe, ¿dónde está el baño?", "Entschuldigung, wo ist das Bad?", alt=["Perdón, ¿dónde está el baño?"]),
    T("La farmacia está a la derecha.", "Sag es für links", "La farmacia está a la izquierda.", "Die Apotheke ist links."),
    T("Está cerca.", "Sag das Gegenteil", "Está lejos.", "Es ist weit weg."),
    T("Hay un banco.", "Verneine: Hier gibt es keine Bank", "Aquí no hay banco.", "Hier gibt es keine Bank.", alt=["No hay banco.", "No hay un banco.", "Aquí no hay un banco."]),
    T("¿Dónde está el banco?", "Frag, ob es hier in der Nähe eine Bank gibt", "¿Hay un banco por aquí?", "Gibt es hier eine Bank?"),
])

E[7] = dict(frueher=[
    P("Ich heiße Lukas, ich bin aus Österreich und wohne in Wien.", "Me llamo Lukas, soy de Austria y vivo en Viena.", note="🔁 Lektion 1 + 2 + 7"),
    P("Meine Frau spricht Spanisch und Deutsch.", "Mi esposa habla español y alemán.", note="🔁 Lektion 4 + 7"),
    P("Mein Bruder ist Arzt, er arbeitet in Wien.", "Mi hermano es médico, trabaja en Viena.", note="🔁 Lektion 4 + 7"),
    P("Wo wohnst du? Ist es weit?", "¿Dónde vives? ¿Está lejos?", note="🔁 Lektion 6 + 7"),
    P("Ich arbeite viel, aber ich lerne Spanisch.", "Trabajo mucho, pero estudio español.", note="🔁 Lektion 7"),
], umbau=[
    T("Trabajo en Viena.", "Frag dein Gegenüber", "¿Trabajas en Viena?", "Arbeitest du in Wien?"),
    T("Hablo español.", "Sag es über Andrés", "Andrés habla español.", "Andrés spricht Spanisch."),
    T("Estudio español.", "Frag dein Gegenüber", "¿Estudias español?", "Lernst du Spanisch?"),
    T("Soy profesor.", "Sag es als Frau", "Soy profesora.", "Ich bin Lehrerin."),
    T("Hablo alemán.", "Sag: ein bisschen Spanisch", "Hablo un poco de español.", "Ich spreche ein bisschen Spanisch."),
])

E[8] = dict(frueher=[
    P("Ich wohne in Wien und mag Fußball.", "Vivo en Viena y me gusta el fútbol.", note="🔁 Lektion 7 + 8"),
    P("Meine Schwester tanzt gern Salsa.", "A mi hermana le gusta bailar salsa.", note="🔁 Lektion 4 + 8"),
    P("Ich mag Käse-Arepas.", "Me gustan las arepas de queso.", note="🔁 Lektion 3 + 8: mehrere → gustan"),
    P("Ich arbeite viel, aber ich tanze total gern.", "Trabajo mucho, pero me encanta bailar.", note="🔁 Lektion 7 + 8"),
    P("Magst du Kaffee mit Milch?", "¿Te gusta el café con leche?", note="🔁 Lektion 3 + 8"),
], umbau=[
    T("Me gusta la empanada.", "Sag es für mehrere", "Me gustan las empanadas.", "Ich mag Empanadas."),
    T("Me gusta el té.", "Verneine den Satz", "No me gusta el té.", "Ich mag keinen Tee."),
    T("Me gusta bailar.", "Frag dein Gegenüber", "¿Te gusta bailar?", "Tanzt du gern?"),
    T("Me gusta el béisbol.", "Sag es über Andrés", "A Andrés le gusta el béisbol.", "Andrés mag Baseball.", alt=["Le gusta el béisbol."]),
    T("Me gusta la salsa.", "Sag: Ich liebe Salsa", "Me encanta la salsa.", "Ich liebe Salsa."),
])

E[9] = dict(frueher=[
    P("Am Samstag tanze ich gern Salsa.", "El sábado me gusta bailar salsa.", note="🔁 Lektion 8 + 9"),
    P("Montags arbeite ich um acht Uhr früh.", "Los lunes trabajo a las ocho de la mañana.", note="🔁 Lektion 7 + 9"),
    P("Um drei Uhr nachmittags möchte ich einen Kaffee.", "A las tres de la tarde quiero un café.", note="🔁 Lektion 3 + 9"),
    P("Am Sonntag spreche ich mit meiner Mama.", "El domingo hablo con mi mamá.", note="🔁 Lektion 4 + 7 + 9"),
], umbau=[
    T("Son las dos.", "Sag es für ein Uhr", "Es la una.", "Es ist ein Uhr.", hint="Bei eins: es la una"),
    T("Son las ocho.", "Sag: halb neun", "Son las ocho y media.", "Es ist halb neun."),
    T("Trabajo a las nueve.", "Frag: Um wie viel Uhr arbeitest du?", "¿A qué hora trabajas?", "Um wie viel Uhr arbeitest du?"),
    T("A las tres de la tarde.", "Sag es für zehn Uhr abends", "A las diez de la noche.", "Um zehn Uhr abends."),
    T("El lunes trabajo.", "Sag es für jeden Montag", "Los lunes trabajo.", "Montags arbeite ich."),
])

E[10] = dict(frueher=[
    P("Am Samstag fahre ich an den Strand, ich liebe den Strand.", "El sábado voy a la playa, me encanta la playa.", note="🔁 Lektion 8 + 9 + 10"),
    P("Um acht gehe ich auf den Markt.", "A las ocho voy al mercado.", note="🔁 Lektion 9 + 10"),
    P("Ich gehe zur Bank, ich habe kein Geld.", "Voy al banco, no tengo real.", note="🔁 Lektion 5 + 10"),
    P("Heute Abend werde ich mit meiner Schwester sprechen.", "Esta noche voy a hablar con mi hermana.", note="🔁 Lektion 4 + 7 + 10"),
    P("Gehen wir ins Café? Ich möchte einen Saft.", "¿Vamos al café? Quiero un jugo.", note="🔁 Lektion 3 + 10"),
], umbau=[
    T("Voy a la playa.", "Sag es für „wir“", "Vamos a la playa.", "Wir fahren an den Strand."),
    T("Voy a la farmacia.", "Sag es für den Markt", "Voy al mercado.", "Ich gehe auf den Markt.", hint="a + el = al"),
    T("Trabajo.", "Sag, dass du es morgen machst", "Mañana voy a trabajar.", "Morgen werde ich arbeiten.", alt=["Voy a trabajar mañana."]),
    T("Estudio español.", "Sag, dass du es morgen machst", "Mañana voy a estudiar español.", "Morgen werde ich Spanisch lernen.", alt=["Voy a estudiar español mañana."]),
    T("Andrés va al banco.", "Frag dein Gegenüber", "¿Vas al banco?", "Gehst du zur Bank?"),
])

E[11] = dict(frueher=[
    P("Montags stehe ich um sechs auf.", "Los lunes me levanto a las seis.", note="🔁 Lektion 9 + 11"),
    P("Ich frühstücke eine Käse-Arepa und einen Kaffee.", "Desayuno una arepa de queso y un café.", note="🔁 Lektion 3 + 11"),
    P("Am Samstag stehe ich spät auf und fahre an den Strand.", "El sábado me levanto tarde y voy a la playa.", note="🔁 Lektion 10 + 11"),
    P("Morgen werde ich früh aufstehen.", "Mañana me voy a levantar temprano.", alt=["Mañana voy a levantarme temprano."], note="🔁 Lektion 10 + 11: me wandert nach vorn oder hängt hinten dran"),
    P("Ich esse um eins zu Mittag, aber heute habe ich viel Arbeit.", "Almuerzo a la una, pero hoy tengo mucha chamba.", note="🔁 Lektion 7 + 9 + 11"),
], umbau=[
    T("Me levanto a las seis.", "Frag dein Gegenüber nach der Uhrzeit", "¿A qué hora te levantas?", "Um wie viel Uhr stehst du auf?"),
    T("Me levanto temprano.", "Sag es über Andrés", "Andrés se levanta temprano.", "Andrés steht früh auf.", alt=["Se levanta temprano."]),
    T("Me levanto temprano.", "Sag das Gegenteil", "Me levanto tarde.", "Ich stehe spät auf."),
    T("Ceno a las ocho.", "Sag es fürs Frühstück um sieben", "Desayuno a las siete.", "Ich frühstücke um sieben."),
    T("Me ducho.", "Sag: Zuerst dusche ich, dann frühstücke ich", "Primero me ducho, después desayuno.", "Zuerst dusche ich, dann frühstücke ich."),
])

E[12] = dict(frueher=[
    P("Möchtest du am Samstag an den Strand fahren?", "¿Quieres ir a la playa el sábado?", alt=["¿El sábado quieres ir a la playa?"], note="🔁 Lektion 9 + 10 + 12"),
    P("Ich kann nicht, ich muss um acht aufstehen.", "No puedo, me tengo que levantar a las ocho.", alt=["No puedo, tengo que levantarme a las ocho."], note="🔁 Lektion 11 + 12"),
    P("Ich lade dich ein: Gehen wir einen Kaffee trinken?", "Te invito: ¿vamos a tomar un café?", note="🔁 Lektion 10 + 12"),
    P("Kannst du um halb acht?", "¿Puedes a las siete y media?", note="🔁 Lektion 9 + 12"),
    P("Meine Schwester will Spanisch lernen.", "Mi hermana quiere estudiar español.", note="🔁 Lektion 4 + 7 + 12"),
], umbau=[
    T("Puedo bailar.", "Frag dein Gegenüber", "¿Puedes bailar?", "Kannst du tanzen?"),
    T("Quiero ir al cine.", "Sag es über Andrés", "Andrés quiere ir al cine.", "Andrés will ins Kino gehen."),
    T("Trabajo.", "Sag: Ich muss arbeiten", "Tengo que trabajar.", "Ich muss arbeiten."),
    T("Puedo mañana.", "Sag: Heute kann ich nicht", "Hoy no puedo.", "Heute kann ich nicht."),
    T("Tengo que ir al banco.", "Frag dein Gegenüber", "¿Tienes que ir al banco?", "Musst du zur Bank?"),
])

E[13] = dict(frueher=[
    P("Gestern bin ich um sechs aufgestanden.", "Ayer me levanté a las seis.", note="🔁 Lektion 11 + 13: me bleibt, das Verb geht in die Vergangenheit"),
    P("Letzte Woche war ich am Strand. Wie toll!", "La semana pasada fui a la playa. ¡Qué fino!", note="🔁 Lektion 10 + 13"),
    P("Gestern habe ich mit meiner Mama gesprochen, heute arbeite ich.", "Ayer hablé con mi mamá, hoy trabajo.", note="🔁 Lektion 7 + 13: gestern und heute"),
    P("Gestern Abend habe ich Salsa getanzt, ich liebe Salsa.", "Anoche bailé salsa, me encanta la salsa.", note="🔁 Lektion 8 + 13"),
    P("Gestern war ich auf dem Markt, morgen gehe ich zur Bank.", "Ayer fui al mercado, mañana voy al banco.", alt=["Ayer fui al mercado, mañana voy a ir al banco."], note="🔁 Lektion 10 + 13: drei Zeiten"),
], umbau=[
    T("Hoy trabajo.", "Sag es für gestern", "Ayer trabajé.", "Gestern habe ich gearbeitet."),
    T("Hoy hablo con mi mamá.", "Sag es für gestern", "Ayer hablé con mi mamá.", "Gestern habe ich mit meiner Mama gesprochen."),
    T("Hoy voy al mercado.", "Sag es für gestern", "Ayer fui al mercado.", "Gestern war ich auf dem Markt."),
    T("Ayer bailé.", "Frag dein Gegenüber", "¿Bailaste ayer?", "Hast du gestern getanzt?", alt=["Ayer, ¿bailaste?"]),
    T("Ayer trabajé.", "Sag es über Andrés", "Andrés trabajó ayer.", "Andrés hat gestern gearbeitet.", alt=["Ayer Andrés trabajó.", "Ayer trabajó."]),
    T("Mañana voy a estudiar.", "Sag es für gestern", "Ayer estudié.", "Gestern habe ich gelernt."),
])

if __name__ == "__main__":
    for n, kw in E.items():
        print(n, "erweitert" if erweitern(n, **kw) else "schon erweitert")
