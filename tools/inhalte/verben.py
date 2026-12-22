"""Verbtabellen für die Grammatikecke: 25 wichtige Verben, 5 Personen (ohne vosotros), 7 Formen.
Regelmäßiges wird nach Regeln gebildet, Unregelmäßiges ist ausdrücklich hinterlegt.
Schreibt app/src/main/assets/grammar/verbs.json."""
import json, pathlib

OUT = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/assets/grammar/verbs.json"
PERSONS = ["yo", "tú", "él / ella / usted", "nosotros", "ellos / ustedes"]
TENSES = [
    ("presente", "Gegenwart", 2),
    ("indefinido", "Vergangenheit (abgeschlossen)", 13),
    ("imperfecto", "Imperfekt (früher, Hintergrund)", 26),
    ("futuro", "Futur", 34),
    ("condicional", "Möglichkeitsform (würde)", 44),
    ("subjuntivo", "Wunschform (nach ojalá, espero que)", 32),
    ("imperativo_tu", "Befehl (tú)", 24),
    ("imperativo_usted", "Befehl (usted)", 17),
]
END = {
    "presente": {"ar": ["o", "as", "a", "amos", "an"], "er": ["o", "es", "e", "emos", "en"], "ir": ["o", "es", "e", "imos", "en"]},
    "indefinido": {"ar": ["é", "aste", "ó", "amos", "aron"], "er": ["í", "iste", "ió", "imos", "ieron"], "ir": ["í", "iste", "ió", "imos", "ieron"]},
    "imperfecto": {"ar": ["aba", "abas", "aba", "ábamos", "aban"], "er": ["ía", "ías", "ía", "íamos", "ían"], "ir": ["ía", "ías", "ía", "íamos", "ían"]},
    "subjuntivo": {"ar": ["e", "es", "e", "emos", "en"], "er": ["a", "as", "a", "amos", "an"], "ir": ["a", "as", "a", "amos", "an"]},
}
FUT = ["é", "ás", "á", "emos", "án"]
COND = ["ía", "ías", "ía", "íamos", "ían"]

def regular(inf):
    stem, g = inf[:-2], inf[-2:]
    t = {k: [stem + e for e in END[k][g]] for k in ("presente", "indefinido", "imperfecto", "subjuntivo")}
    t["futuro"] = [inf + e for e in FUT]
    t["condicional"] = [inf + e for e in COND]
    return t

# (Infinitiv, Deutsch, eingeführt in Lektion, Überschreibungen)
V = [
    ("ser", "sein (Wesen, Herkunft)", 2, dict(presente="soy eres es somos son", indefinido="fui fuiste fue fuimos fueron",
        imperfecto="era eras era éramos eran", subjuntivo="sea seas sea seamos sean", imperativo_tu="sé")),
    ("estar", "sein (Ort, Zustand)", 1, dict(presente="estoy estás está estamos están", indefinido="estuve estuviste estuvo estuvimos estuvieron",
        subjuntivo="esté estés esté estemos estén")),
    ("tener", "haben", 4, dict(presente="tengo tienes tiene tenemos tienen", indefinido="tuve tuviste tuvo tuvimos tuvieron",
        fut="tendr", subjuntivo="tenga tengas tenga tengamos tengan", imperativo_tu="ten")),
    ("ir", "gehen, fahren", 10, dict(presente="voy vas va vamos van", indefinido="fui fuiste fue fuimos fueron",
        imperfecto="iba ibas iba íbamos iban", subjuntivo="vaya vayas vaya vayamos vayan", imperativo_tu="ve")),
    ("hacer", "machen", 7, dict(presente="hago haces hace hacemos hacen", indefinido="hice hiciste hizo hicimos hicieron",
        fut="har", subjuntivo="haga hagas haga hagamos hagan", imperativo_tu="haz")),
    ("poder", "können", 12, dict(presente="puedo puedes puede podemos pueden", indefinido="pude pudiste pudo pudimos pudieron",
        fut="podr", subjuntivo="pueda puedas pueda podamos puedan")),
    ("querer", "wollen, mögen", 3, dict(presente="quiero quieres quiere queremos quieren", indefinido="quise quisiste quiso quisimos quisieron",
        fut="querr", subjuntivo="quiera quieras quiera queramos quieran")),
    ("venir", "kommen", 15, dict(presente="vengo vienes viene venimos vienen", indefinido="vine viniste vino vinimos vinieron",
        fut="vendr", subjuntivo="venga vengas venga vengamos vengan", imperativo_tu="ven")),
    ("decir", "sagen", 23, dict(presente="digo dices dice decimos dicen", indefinido="dije dijiste dijo dijimos dijeron",
        fut="dir", subjuntivo="diga digas diga digamos digan", imperativo_tu="di")),
    ("dar", "geben", 18, dict(presente="doy das da damos dan", indefinido="di diste dio dimos dieron", subjuntivo="dé des dé demos den")),
    ("ver", "sehen", 25, dict(presente="veo ves ve vemos ven", indefinido="vi viste vio vimos vieron",
        imperfecto="veía veías veía veíamos veían", subjuntivo="vea veas vea veamos vean")),
    ("saber", "wissen", 28, dict(presente="sé sabes sabe sabemos saben", indefinido="supe supiste supo supimos supieron",
        fut="sabr", subjuntivo="sepa sepas sepa sepamos sepan")),
    ("poner", "stellen, legen", 37, dict(presente="pongo pones pone ponemos ponen", indefinido="puse pusiste puso pusimos pusieron",
        fut="pondr", subjuntivo="ponga pongas ponga pongamos pongan", imperativo_tu="pon")),
    ("salir", "hinausgehen, abfahren", 17, dict(presente="salgo sales sale salimos salen", fut="saldr",
        subjuntivo="salga salgas salga salgamos salgan", imperativo_tu="sal")),
    ("conocer", "kennen, kennenlernen", 25, dict(presente="conozco conoces conoce conocemos conocen",
        subjuntivo="conozca conozcas conozca conozcamos conozcan")),
    ("dormir", "schlafen", 31, dict(presente="duermo duermes duerme dormimos duermen", indefinido="dormí dormiste durmió dormimos durmieron",
        subjuntivo="duerma duermas duerma durmamos duerman")),
    ("pedir", "bestellen, bitten", 18, dict(presente="pido pides pide pedimos piden", indefinido="pedí pediste pidió pedimos pidieron",
        subjuntivo="pida pidas pida pidamos pidan")),
    ("volver", "zurückkommen", 25, dict(presente="vuelvo vuelves vuelve volvemos vuelven",
        subjuntivo="vuelva vuelvas vuelva volvamos vuelvan")),
    ("empezar", "anfangen", 29, dict(presente="empiezo empiezas empieza empezamos empiezan", indefinido="empecé empezaste empezó empezamos empezaron",
        subjuntivo="empiece empieces empiece empecemos empiecen")),
    ("llegar", "ankommen", 17, dict(indefinido="llegué llegaste llegó llegamos llegaron", subjuntivo="llegue llegues llegue lleguemos lleguen")),
    ("pagar", "bezahlen", 19, dict(indefinido="pagué pagaste pagó pagamos pagaron", subjuntivo="pague pagues pague paguemos paguen")),
    ("buscar", "suchen", 19, dict(indefinido="busqué buscaste buscó buscamos buscaron", subjuntivo="busque busques busque busquemos busquen")),
    ("hablar", "sprechen", 7, {}),
    ("comer", "essen", 10, {}),
    ("vivir", "wohnen, leben", 7, {}),
]

def vosotros(inf, t):
    """vosotros-Formen (Spanien, nur zum Verstehen), aus den vorhandenen Formen abgeleitet."""
    stem, g = inf[:-2], inf[-2:]
    pres = {"ser": "sois", "ir": "vais", "dar": "dais", "ver": "veis"}.get(inf) or stem + {"ar": "áis", "er": "éis", "ir": "ís"}[g]
    subj = t["subjuntivo"][3]
    subj = "deis" if inf == "dar" else subj[:-4] + ("éis" if subj.endswith("emos") else "áis")
    return {
        "presente": pres,
        "indefinido": t["indefinido"][1] + "is",          # hablaste → hablasteis
        "imperfecto": t["imperfecto"][0] + "is",          # hablaba → hablabais
        "futuro": t["futuro"][0][:-1] + "éis",            # hablaré → hablaréis
        "condicional": t["condicional"][0] + "is",        # hablaría → hablaríais
        "subjuntivo": subj,                               # hablemos → habléis
        "imperativo_tu": inf[:-1] + "d",                  # hablar → hablad, ir → id
    }

verbs = []
for inf, de, lesson, ov in V:
    t = regular(inf)
    irregular = bool(ov)
    for k, v in ov.items():
        if k == "fut":
            t["futuro"] = [v + e for e in FUT]
            t["condicional"] = [v + e for e in COND]
        elif k != "imperativo_tu":
            t[k] = v.split()
    t["imperativo_tu"] = [ov.get("imperativo_tu", t["presente"][2])]
    t["imperativo_usted"] = [t["subjuntivo"][2]]
    for k, forms in t.items():
        assert len(forms) == (1 if k.startswith("imperativo") else 5), (inf, k, forms)
    verbs.append({"infinitive": inf, "de": de, "lesson": lesson, "irregular": irregular, "forms": t, "extra": vosotros(inf, t)})

OUT.parent.mkdir(parents=True, exist_ok=True)
OUT.write_text(json.dumps({"persons": PERSONS, "tenses": [{"id": i, "de": d, "lesson": l} for i, d, l in TENSES], "verbs": verbs,
                          "extraPerson": {"name": "vosotros", "note": "🇪🇸 Spanien, nur verstehen", "lesson": 16}},
                          ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
print("geschrieben:", OUT, len(verbs), "Verben")
