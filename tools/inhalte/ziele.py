"""Setzt Ziele (Kannst du das?), Aufgabe für den Alltag und Spickzettel-Sätze der Lektionen 1–13."""
import json, sys, pathlib
d = pathlib.Path(sys.argv[1])

INFO = {
 1: (["Ich kann jemanden zu jeder Tageszeit begrüßen.", "Ich kann fragen, wie es jemandem geht, und antworten.", "Ich kann mich vorstellen und nach dem Namen fragen."],
     "Begrüß deine Frau heute auf Spanisch und frag sie, wie es ihr geht. Antworte auch auf ihre Frage!",
     [("Hola, ¿qué tal?","Hallo, wie geht's?"),("Me llamo …","Ich heiße …"),("Mucho gusto.","Freut mich."),("Gracias.","Danke.")]),
 2: (["Ich kann sagen, woher ich komme.", "Ich kann nach der Herkunft fragen.", "Ich kann verneinen: No, no soy de …"],
     "Frag deine Frau auf Spanisch, woher ihre Eltern sind. Erzähl ihr, woher deine kommen.",
     [("Soy de Austria.","Ich bin aus Österreich."),("¿De dónde eres?","Woher bist du?"),("Soy austriaco / austriaca.","Ich bin Österreicher / Österreicherin.")]),
 3: (["Ich kann im Café etwas bestellen.", "Ich kann sagen: mit oder ohne Milch, Zucker, Käse.", "Ich kann nach dem Preis und der Rechnung fragen."],
     "Bestell beim nächsten Kaffee zu Hause auf Spanisch: Quiero un café con leche, por favor.",
     [("¿Me da un café, por favor?","Bekomme ich einen Kaffee, bitte?"),("Con leche, sin azúcar.","Mit Milch, ohne Zucker."),("¿Cuánto es?","Was macht das?"),("La cuenta, por favor.","Die Rechnung, bitte.")]),
 4: (["Ich kann von meiner Familie erzählen.", "Ich kann nach Geschwistern, Kindern und Namen fragen."],
     "Zeig deiner Frau ein Familienfoto und erzähl auf Spanisch, wer darauf ist: Mi hermano se llama …",
     [("Estoy casado / casada.","Ich bin verheiratet."),("Tengo un hijo / una hija.","Ich habe einen Sohn / eine Tochter."),("Mi esposa es de Venezuela.","Meine Frau ist aus Venezuela.")]),
 5: (["Ich kann bis hundert zählen.", "Ich kann mein Alter sagen und nach dem Alter fragen.", "Ich kann nach Preisen fragen und darauf reagieren."],
     "Lies beim Einkaufen die Preise leise auf Spanisch mit. Und frag deine Frau: ¿Cuánto cuesta?",
     [("¿Cuánto cuesta?","Was kostet das?"),("¡Qué caro!","Wie teuer!"),("¿Me hace un descuento?","Machen Sie mir einen Rabatt?")]),
 6: (["Ich kann nach dem Weg fragen.", "Ich kann einen Weg beschreiben: rechts, links, geradeaus.", "Ich kann fragen, ob es etwas in der Nähe gibt."],
     "Erklär deiner Frau auf Spanisch den Weg von eurer Wohnung zum nächsten Supermarkt.",
     [("Disculpe, ¿dónde está el baño?","Entschuldigung, wo ist die Toilette?"),("¿Hay una farmacia por aquí?","Gibt es hier in der Nähe eine Apotheke?"),
      ("A la derecha. A la izquierda. Derecho.","Rechts. Links. Geradeaus."),("¿Está lejos?","Ist es weit?")]),
 7: (["Ich kann erzählen, was ich beruflich mache.", "Ich kann sagen, wo ich wohne und welche Sprachen ich spreche."],
     "Erzähl deiner Frau beim Abendessen auf Spanisch, was du heute gearbeitet hast. Ein, zwei Sätze reichen!",
     [("Hablo un poco de español.","Ich spreche ein bisschen Spanisch."),("Vivo en Viena.","Ich wohne in Wien."),("Soy ingeniero.","Ich bin Ingenieur.")]),
 8: (["Ich kann sagen, was ich mag und was nicht.", "Ich kann fragen, was jemand gern macht."],
     "Frag deine Frau auf Spanisch, was sie gern macht. Erzähl ihr dann, was du magst.",
     [("Me gusta mucho.","Das gefällt mir sehr."),("Me encanta la comida.","Ich liebe das Essen."),("No me gusta el picante.","Ich mag kein scharfes Essen.")]),
 9: (["Ich kann die Uhrzeit sagen und fragen.", "Ich kann Termine mit Wochentag und Uhrzeit ausmachen."],
     "Sag heute jedes Mal, wenn du auf die Uhr schaust, die Uhrzeit leise auf Spanisch.",
     [("¿Qué hora es?","Wie spät ist es?"),("¿A qué hora?","Um wie viel Uhr?"),("A las ocho de la mañana.","Um acht Uhr morgens.")]),
 10: (["Ich kann sagen, wohin ich gehe.", "Ich kann von meinen Plänen erzählen: voy a + Verb."],
     "Erzähl deiner Frau auf Spanisch, was du am Wochenende vorhast: El sábado voy a …",
     [("Voy al centro.","Ich gehe ins Zentrum."),("¿Qué vas a hacer?","Was wirst du machen?"),("¡Vamos!","Los geht's!")]),
 11: (["Ich kann meinen Tagesablauf beschreiben.", "Ich kann sagen, wann ich aufstehe, esse und schlafen gehe."],
     "Beschreib morgen früh beim Aufstehen leise auf Spanisch, was du gerade machst: Me levanto, me ducho …",
     [("Me levanto temprano.","Ich stehe früh auf."),("¿A qué hora es el desayuno?","Um wie viel Uhr ist das Frühstück?")]),
 12: (["Ich kann jemanden einladen.", "Ich kann höflich absagen und einen anderen Tag vorschlagen.", "Ich kann sagen, was ich muss, kann und will."],
     "Lade deine Frau auf Spanisch zu etwas ein: ¿Quieres ir al cine el sábado? ¡Te invito!",
     [("¿Puede hablar más despacio, por favor?","Können Sie bitte langsamer sprechen?"),("Lo siento, no puedo.","Tut mir leid, ich kann nicht."),("¡Claro!","Klar!")]),
 13: (["Ich kann erzählen, was ich gestern gemacht habe.", "Ich kann fragen, was jemand gemacht hat.", "Ich kann von gestern, heute und morgen erzählen."],
     "Erzähl deiner Frau heute Abend auf Spanisch drei Dinge, die du heute gemacht hast: Hoy trabajé …",
     [("Ayer fui a la playa.","Gestern war ich am Strand."),("¡Qué fino! / ¡Qué bien!","Wie toll!")]),
}

for f in sorted(d.glob("l*.json")):
    L = json.loads(f.read_text(encoding="utf-8"))
    if L["number"] not in INFO:
        continue
    goals, homework, travel = INFO[L["number"]]
    out = {}
    for k, v in L.items():
        if k in ("goals", "homework", "travel"):
            continue
        out[k] = v
        if k == "chapter":
            out["goals"], out["homework"] = goals, homework
            out["travel"] = [{"es": a, "de": b} for a, b in travel]
    f.write_text(json.dumps(out, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
    print(L["id"], len(goals), "Ziele,", len(travel), "Spickzettel")
