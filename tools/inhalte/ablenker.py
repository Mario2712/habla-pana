"""Ablenker überarbeiten: falsche Antworten bei Hören und Verständnisfragen, die so lang und plausibel sind
wie die richtige (vorher verriet sich die richtige oft durch ihre Länge). Schlüssel: Lektion|Teil|Index."""
import json, pathlib

ROOT = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/assets"
N = {
"l02|steps|24": ["Spanisch, wie fast überall", "Brasilianisch-Englisch"],
"l02|steps|47": ["Ja, ich bin aus Mexiko, aus der Stadt.", "Bist du nicht aus Mexiko, oder doch?"],
"l03|steps|82": ["Einen Kaffee mit Milch und eine Arepa", "Eine Empanada mit Käse und einen Tee"],
"l03|steps|83": ["Lukas lädt ihn zum Kaffee ein.", "Das Café ist heute geschlossen."],
"l06|steps|50": ["Mit Straßennamen und Hausnummern", "Mit Postleitzahl und Bezirksnummer"],
"l06|steps|70": ["Neben der Bank, gleich links", "Am Busbahnhof, gegenüber"],
"l07|steps|75": ["Lehrer", "Ingenieur"],
"l08|steps|44": ["Ich mag Tee, aber ich hasse Kaffee.", "Ich mag weder Tee noch Kaffee sehr."],
"l08|steps|49": ["Aus Mexiko, genauer aus Veracruz", "Aus Kolumbien, von der Karibikküste"],
"l08|steps|70": ["Fußball mit seinem Bruder spielen", "Mit Carmen Salsa tanzen gehen"],
"l09|steps|46": ["Acht", "Neun"],
"l11|steps|42": ["Ein Glas Rotwein zum Essen", "Einen Tee mit etwas Zucker"],
"l11|steps|60": ["Um halb acht", "Um sieben Uhr"],
"l12|steps|38": ["Ich will nicht, ich muss nicht arbeiten.", "Ich kann, aber ich muss erst arbeiten."],
"l15|steps|43": ["Wo ist der Ausgang mit der Bank?", "Gibt es am Ausgang eine Wechselstube?"],
"l16|steps|34": ["Das Frühstück kostet sieben bis zehn.", "Das Abendessen ist von sieben bis zehn."],
"l16|steps|42": ["Das Einzelzimmer kostet 14 Dollar pro Nacht, ohne Frühstück.", "Das Frühstück kostet 40 Dollar, das Zimmer ist inklusive."],
"l17|steps|33": ["Der Bus nach Mérida fährt um fünf ab und kommt um neun an.", "Der Bus nach Mérida kostet neun Dollar und fährt um fünf."],
"l17|steps|40": ["Halten Sie an der Ecke und biegen Sie links ab.", "Fahren Sie rechts und warten Sie an der Ecke."],
"l18|steps|33": ["Für mich eine Mangosuppe und zu trinken einen Saft.", "Für mich Hähnchen und zu trinken eine Limonade."],
"l18|steps|40": ["Pabellón criollo", "Tapas del día"],
"l18|steps|43": ["Heute gibt es leider keinen Pabellón, er ist aus.", "Heute ist der Pabellón sehr scharf, nehmen Sie Fisch."],
"l19|steps|38": ["Es ist mir zu groß. Haben Sie eine kleinere Größe?", "Das ist zu teuer. Haben Sie etwas Günstigeres?"],
"l19|steps|43": ["Ein geflochtener Strohhut", "Ein süßes Maisgetränk"],
"l20|steps|17": ["Ich fahre nach Wien, bleibe zehn Tage und besuche meine Familie.", "Meine Familie kommt aus Wien und bleibt zehn Tage bei mir."],
"l20|steps|27": ["Es regnet seit Tagen", "Sie war im Angebot"],
"l20|steps|29": ["Guten Abend, ich möchte zwei Zimmer für Lukas und seine Frau.", "Guten Abend, ich habe leider keine Reservierung für heute."],
"l21|steps|39": ["Heute regnet es überall, aber in Mérida ist es sehr heiß.", "Heute ist es kalt, aber in Mérida scheint gerade die Sonne."],
"l21|steps|47": ["Ich esse jetzt nicht, ich rede gerade mit dir.", "Ich kann jetzt nicht essen, ich arbeite gerade."],
"l22|steps|34": ["Nehmen Sie acht Tabletten am Tag und trinken Sie kein Wasser.", "Nehmen Sie eine Tablette um acht Uhr und trinken Sie viel Tee."],
"l22|steps|40": ["Kaltes Wasser und viel Sonne", "Nichts, man gewöhnt sich daran"],
"l23|steps|64": ["Seinen Reisepass", "Sein Handy im Bus"],
"l24|steps|37": ["Ruf mich später an, ich höre dich nicht.", "Ich höre dich gut. Ich rufe dich gleich an."],
"l24|steps|44": ["Ich höre dich nicht, sprich bitte etwas lauter, okay?", "Ruf mich morgen früh an, jetzt geht es nicht, okay?"],
"l24|steps|45": ["Schick mir um acht eine Sprachnachricht mit der Adresse.", "Ich schicke dir die Adresse morgen und warte um acht."],
"l24|steps|66": ["Ein Foto vom Strand", "Die Adresse der Posada"],
"l25|steps|46": ["Danke für das Essen. Ich komme morgen Abend wieder.", "Danke für alles. Ich war letztes Jahr schon einmal hier."],
"l25|steps|52": ["Die Tischdecke für besondere Feste", "Der Nachtisch, den man gemeinsam isst"],
"l25|steps|55": ["Ich kenne Mérida schon gut, aber ich habe keine Zeit.", "Ich war gestern in Mérida, aber nur für kurze Zeit."],
"l25|steps|56": ["Morgen fahre ich an den Strand und mache viele Fotos.", "Gestern war ich am Strand, aber Fotos waren verboten."],
"l25|steps|76": ["Er war den ganzen Tag am Strand", "Er hat bei Andrés gearbeitet"],
"l25|steps|77": ["Nächste Woche, ganz allein", "Nie, die Reise ist zu weit"],
"l26|steps|29": ["Meine Großeltern wohnen jetzt bei uns auf dem Land.", "Als Kind besuchte ich meine Großeltern in der Stadt."],
"l26|steps|38": ["Jetzt arbeite ich mehr als früher und habe wenig Zeit.", "Früher hatte ich viel Zeit, aber jetzt arbeite ich viel."],
"l26|steps|58": ["Schüchtern und still", "Sehr ernst und fleißig"],
"l26|steps|59": ["In Caracas, im Zentrum", "In Mérida, in den Bergen"],
"l27|steps|35": ["Ich bin größer als mein Bruder, aber er ist sympathischer.", "Mein Bruder ist kleiner als ich, aber sympathischer."],
"l27|steps|40": ["Aus dem Arabischen, über Spanien", "Aus dem Englischen, über die USA"],
"l27|steps|43": ["Andrés ist immer müde, aber heute ist er sehr fröhlich.", "Heute ist Andrés sehr fröhlich, normalerweise ist er müde."],
"l28|steps|33": ["Meine Frau findet Spanisch leicht, aber ich bin nicht einverstanden.", "Ich finde Spanisch schwer, und meine Frau ist einverstanden."],
"l28|steps|39": ["¡No, nada!", "¡Qué va, no!"],
"l28|steps|41": ["Ich finde Caracas schöner, aber Mérida interessanter.", "Ich finde Mérida und Caracas gleich schön und interessant."],
"l28|steps|42": ["Ich bin einverstanden, weil der Bus billiger ist.", "Ich bin nicht einverstanden, weil das Taxi billiger ist."],
"l28|steps|63": ["Der Strand ist besser, eindeutig", "Die Berge sind besser, wegen der Kühle"],
"l29|steps|29": ["Es regnete sehr, als wir am Strand ankamen.", "Es wurde sehr heiß, als wir vom Strand gingen."],
"l29|steps|38": ["Andrés ging mit mir durchs Zentrum, als ich ihn sah.", "Ich suchte Andrés im Zentrum, aber ich sah ihn nicht."],
"l29|steps|59": ["Mit dem letzten Bus", "Mit ihrem eigenen Auto"],
"l30|steps|13": ["Als Kind lebte ich in der Stadt, jetzt auf dem Land, und nächstes Jahr ziehe ich in die Stadt.", "Ich habe immer auf dem Land gelebt, und nächstes Jahr ziehe ich zum ersten Mal in die Stadt."],
"l30|steps|23": ["Sehr gut, er war ein richtiger Profi", "Gar nicht, er saß die ganze Zeit da"],
"l30|steps|25": ["Als Kind wohnte ich in Wien. Jetzt wohne ich in Acarigua.", "Als Kind war ich in Acarigua. Jetzt möchte ich nach Wien."],
"l30|steps|26": ["Ich finde den Bus teurer, aber er ist schneller.", "Ich finde das Taxi besser, weil es billiger ist."],
"l31|steps|27": ["Du solltest nachts allein gehen. Taxis sind zu teuer.", "Nachts fahren keine Taxis. Besser du bleibst zu Hause."],
"l31|steps|32": ["Alte Leute hören keinen Rat mehr an", "Wer zu viel fragt, wird nie erwachsen"],
"l31|steps|35": ["Das Taxi ist zu teuer, es ist schon sehr spät.", "Es ist noch früh, geh lieber zu Fuß."],
"l31|steps|36": ["Ich empfehle dir Mérida nicht, es ist sehr teuer.", "Ich empfehle dir den Strand, in Mérida gibt es keinen."],
"l31|steps|56": ["Es ist billiger als mit Karte", "Karten gehen dort fast nie"],
"l31|steps|57": ["Mit dem Bus und der Fähre", "Mit dem Auto über die Brücke"],
"l32|steps|31": ["Ich hoffe, Venezuela gefällt dir nicht. Gute Nacht!", "Mir gefällt Venezuela sehr. Gute Reise nach Hause!"],
"l32|steps|38": ["Die Prüfung war gut, herzlichen Glückwunsch!", "Morgen ist keine Prüfung, alles ist gut."],
"l32|steps|59": ["Sie fliegt morgen weg", "Sie ist seit gestern krank"],
"l33|steps|30": ["Bei mir zu Hause feiert man Weihnachten nie mit der Familie.", "Bei mir zu Hause feiert man Geburtstag mit der ganzen Familie."],
"l33|steps|36": ["Am 24. und 25. Dezember", "Am 1. und 2. Februar"],
"l33|steps|38": ["In Venezuela feiert man Weihnachten am Strand und hört Gaitas.", "In Venezuela isst man zu Weihnachten Gaitas und hört Hallacas."],
"l33|steps|39": ["Gestern bin ich dreißig geworden und habe zu Hause gefeiert.", "Morgen wird Andrés dreißig und macht eine Party bei sich."],
"l33|steps|59": ["Blumen aus dem Garten", "Kaffee aus Kolumbien"],
"l33|steps|60": ["Nur zu Abend essen, ganz still", "Früh schlafen gehen und beten"],
"l34|steps|28": ["Letztes Jahr hatte ich mehr Zeit und habe tanzen gelernt.", "Nächstes Jahr habe ich keine Zeit, ich lerne nicht tanzen."],
"l34|steps|36": ["Letztes Jahr reiste ich nach Venezuela und lernte die Familie kennen.", "Nächstes Jahr kommt die ganze Familie aus Venezuela zu uns."],
"l34|steps|37": ["Morgen scheint in Caracas die Sonne, aber in Mérida regnet es.", "Heute regnet es in Caracas, und morgen auch in Mérida."],
"l34|steps|57": ["In Europa leben", "Arzt in Caracas werden"],
"l35|steps|13": ["Ich empfehle dir, im Dezember nicht zu fahren. Es regnet immer, und Hallaca gibt es nicht.", "Ich empfehle dir den Sommer. Im Dezember isst man Hallaca, aber das Wetter ist schlecht."],
"l35|steps|22": ["Nie wieder, die Reise war zu anstrengend", "Nächsten Monat, ganz allein und ohne Frau"],
"l35|steps|23": ["Mehr zu schlafen und zu essen", "Weniger zu arbeiten und zu reisen"],
"l35|steps|25": ["Du hast Mérida besucht, es hat dir gefallen!", "Warum hast du Mérida nicht besucht?"],
"l35|steps|26": ["Vor zehn Jahren hatte ich meine eigene Posada am Strand.", "Seit zehn Jahren wohne ich in einer Posada am Strand."],
"l36|steps|34": ["Ich bin froh, weil morgen die Familie meiner Frau zu uns kommt.", "Die Familie meiner Frau ist nervös, weil sie mich morgen kennenlernt."],
"l36|steps|40": ["Das gute Wetter das ganze Jahr", "Der Fußball und die Musik"],
"l36|steps|42": ["Die Prüfung war gestern, jetzt bin ich nicht mehr nervös.", "Ich bin nie nervös, auch nicht vor einer Prüfung."],
"l36|steps|43": ["Ich bin traurig, dass du gehst. Ich werde dich vermissen!", "Ich freue mich, dich morgen zu sehen. Bis dann!"],
"l37|steps|33": ["Zuerst knetet man den Teig. Dann gibt man Mehl und Salz dazu.", "Zuerst mischt man Mehl mit Öl. Dann gibt man kein Wasser dazu."],
"l37|steps|41": ["Misch zwei Löffel Salz mit Öl und etwas Mehl.", "Misch zwei Tassen Wasser mit Käse und Salz."],
"l38|steps|4": ["Ich war am Strand, als es aufhörte zu regnen.", "Es regnete am Strand, als ich ankam."],
"l38|steps|27": ["Die Landschaft war hässlich und es gab keine Vögel.", "Die Landschaft war schön, aber es gab kaum Vögel."],
"l38|steps|37": ["Morgen steigen wir auf den Berg und sehen viele Vögel.", "Gestern sind wir auf den Berg gestiegen, aber Vögel gab es keine."],
"l38|steps|57": ["Den Tepuy Roraima", "Den Orinoco-Fluss"],
"l38|steps|58": ["Mit dem Bus und dann zu Fuß", "Mit dem Hubschrauber über den Fluss"],
"l39|steps|29": ["Vor einem Jahr verstand ich alles. Jetzt verstehe ich fast nichts.", "Seit einem Jahr verstehe ich alles, auch schnelles Spanisch."],
"l39|steps|34": ["Ungefähr die Hälfte", "Etwa ein Fünftel"],
"l39|steps|37": ["Seit einem Jahr spreche ich kein Spanisch mehr, ich verstehe nichts.", "Vor einem Jahr verstand ich fast alles, jetzt spreche ich gut."],
"l39|steps|57": ["Seit zehn Jahren", "Seit letzter Woche"],
"l40|steps|17": ["Seit einem Jahr spreche ich Spanisch mit der Familie meiner Frau, und letztes Jahr waren wir schon in Venezuela.", "Vor einem Jahr sprach ich schon gut Spanisch. Heute spreche ich mit meiner Frau, und nächstes Jahr reist sie allein nach Venezuela."],
"l40|steps|29": ["Als ich nach Venezuela kam, verstand ich alles. Jetzt rede ich mit niemandem.", "Ich war noch nie in Venezuela, aber ich verstehe schon fast alles."],
"l40|steps|30": ["Danke für alles, ich komme leider nie wieder.", "Danke, wann kommst du uns in Wien besuchen?"],
"w03|steps|35": ["Der Schlüssel? Ich habe ihn hier, nicht Andrés.", "Andrés sucht den Schlüssel, ich habe ihn nicht."],
"w04|steps|31": ["Danke für alles. Dieses Geschenk ist für mich.", "Danke für das Geschenk. Warum ist es für dich?"],
"w05|steps|63": ["Schenkst du mir ein Glas zum Mitnehmen?", "Kaufst du mir bitte eine Flasche Wasser?"],
"w06|steps|25": ["Ohne ñ ist es egal, man versteht es trotzdem", "Mit ñ klingt es einfach venezolanischer"],
"w07|steps|11": ["v klingt wie ein deutsches w, b wie ein b", "b wird stärker betont als v, man hört es"],
"w10|steps|2": ["Ein ganz anderes Wort aus der Karibik", "Ein Fehler, so sagt man es nicht"],
"w10|steps|3": ["lo do (ein Ausruf beim Tanzen)", "los ojos (die Augen)"],
}

def run():
    done = 0
    for folder in ("lessons", "toolbox"):
        for f in sorted((ROOT / folder).glob("*.json")):
            d = json.loads(f.read_text(encoding="utf-8")); changed = False
            for part in ("steps", "exercises"):
                for i, s in enumerate(d.get(part, [])):
                    key = f"{d['id']}|{part}|{i}"
                    if key in N and s["type"] in ("listen", "quiz"):
                        right = s["options"][s["answer"]]
                        opts = [right] + N[key]
                        # Reihenfolge ist egal: die App mischt die Antworten bei der Anzeige
                        s["options"], s["answer"] = opts, 0
                        changed = True; done += 1
            if changed:
                f.write_text(json.dumps(d, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
    print("überarbeitet:", done)

if __name__ == "__main__":
    run()
