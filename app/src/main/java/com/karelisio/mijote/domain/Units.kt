package com.karelisio.mijote.domain

/* Canonical units, as v1 (tag v1.2.0) `src/config/units.ts`. `unit` fields store the key when recognised, else free text. */

enum class UnitKind { MASS, VOLUME, COUNT }

/** Rounding step family used when scaling portions. */
enum class Rounding { METRIC, SPOON, WHOLE }

/**
 * @property base converts to the kind's base unit (g for mass, ml for volume).
 * @property fr singular and plural labels; [en] likewise.
 * @property aliases lower-case, accent-free spellings recognised by parsers.
 */
data class UnitDef(
    val key: String,
    val kind: UnitKind,
    val base: Double,
    val fr: Pair<String, String>,
    val en: Pair<String, String>,
    val aliases: List<String>,
    val rounding: Rounding,
)

private fun unit(key: String, kind: UnitKind, base: Double, fr: Pair<String, String>, en: Pair<String, String>, rounding: Rounding, vararg aliases: String) =
    UnitDef(key, kind, base, fr, en, aliases.toList(), rounding)

private fun same(label: String) = label to label

val UNITS: List<UnitDef> = listOf(
    unit("mg", UnitKind.MASS, 0.001, same("mg"), same("mg"), Rounding.METRIC, "mg", "milligramme", "milligrammes", "milligram", "milligrams"),
    unit("g", UnitKind.MASS, 1.0, same("g"), same("g"), Rounding.METRIC, "g", "gr", "gr.", "grs", "gramme", "grammes", "gram", "grams"),
    unit("kg", UnitKind.MASS, 1000.0, same("kg"), same("kg"), Rounding.METRIC, "kg", "kilo", "kilos", "kilogramme", "kilogrammes", "kilogram", "kilograms"),
    unit("oz", UnitKind.MASS, 28.35, same("oz"), same("oz"), Rounding.SPOON, "oz", "ounce", "ounces", "once", "onces"),
    unit("lb", UnitKind.MASS, 453.6, same("lb"), same("lb"), Rounding.SPOON, "lb", "lbs", "pound", "pounds", "livre", "livres"),
    unit("ml", UnitKind.VOLUME, 1.0, same("ml"), same("ml"), Rounding.METRIC, "ml", "millilitre", "millilitres", "milliliter", "milliliters"),
    unit("cl", UnitKind.VOLUME, 10.0, same("cl"), same("cl"), Rounding.METRIC, "cl", "centilitre", "centilitres", "centiliter", "centiliters"),
    unit("dl", UnitKind.VOLUME, 100.0, same("dl"), same("dl"), Rounding.METRIC, "dl", "decilitre", "decilitres", "deciliter", "deciliters"),
    unit("l", UnitKind.VOLUME, 1000.0, same("l"), same("l"), Rounding.METRIC, "l", "litre", "litres", "liter", "liters"),
    unit(
        "tsp", UnitKind.VOLUME, 5.0, same("c. à café"), same("tsp"), Rounding.SPOON,
        "c. a cafe", "c.a cafe", "c a cafe", "cuillere a cafe", "cuilleres a cafe", "cuillère à café", "cac", "c.a.c", "c.a.c.",
        "c. a c.", "cc", "c.c.", "tsp", "teaspoon", "teaspoons", "c. a the", "cuillere a the", "cuilleres a the",
    ),
    unit(
        "tbsp", UnitKind.VOLUME, 15.0, same("c. à soupe"), same("tbsp"), Rounding.SPOON,
        "c. a soupe", "c.a soupe", "c a soupe", "cuillere a soupe", "cuilleres a soupe", "cas", "c.a.s", "c.a.s.", "c. a s.",
        "cs", "c.s.", "tbsp", "tbs", "tablespoon", "tablespoons",
    ),
    unit("cup", UnitKind.VOLUME, 240.0, "tasse" to "tasses", "cup" to "cups", Rounding.SPOON, "tasse", "tasses", "cup", "cups", "bol", "bols"),
    unit("glass", UnitKind.VOLUME, 200.0, "verre" to "verres", "glass" to "glasses", Rounding.SPOON, "verre", "verres", "glass", "glasses"),
    unit("pinch", UnitKind.COUNT, 1.0, "pincée" to "pincées", "pinch" to "pinches", Rounding.WHOLE, "pincee", "pincees", "pinch", "pinches"),
    unit("clove", UnitKind.COUNT, 1.0, "gousse" to "gousses", "clove" to "cloves", Rounding.WHOLE, "gousse", "gousses", "clove", "cloves"),
    unit("slice", UnitKind.COUNT, 1.0, "tranche" to "tranches", "slice" to "slices", Rounding.WHOLE, "tranche", "tranches", "slice", "slices"),
    unit("bunch", UnitKind.COUNT, 1.0, "botte" to "bottes", "bunch" to "bunches", Rounding.WHOLE, "botte", "bottes", "bouquet", "bouquets", "bunch", "bunches"),
    unit("sprig", UnitKind.COUNT, 1.0, "brin" to "brins", "sprig" to "sprigs", Rounding.WHOLE, "brin", "brins", "branche", "branches", "sprig", "sprigs"),
    unit("leaf", UnitKind.COUNT, 1.0, "feuille" to "feuilles", "leaf" to "leaves", Rounding.WHOLE, "feuille", "feuilles", "leaf", "leaves"),
    unit("can", UnitKind.COUNT, 1.0, "boîte" to "boîtes", "can" to "cans", Rounding.WHOLE, "boite", "boites", "conserve", "conserves", "can", "cans", "tin", "tins"),
    unit(
        "packet", UnitKind.COUNT, 1.0, "sachet" to "sachets", "packet" to "packets", Rounding.WHOLE,
        "sachet", "sachets", "paquet", "paquets", "packet", "packets", "package", "packages", "pack", "packs",
    ),
    unit("jar", UnitKind.COUNT, 1.0, "pot" to "pots", "jar" to "jars", Rounding.WHOLE, "pot", "pots", "jar", "jars"),
    unit("knob", UnitKind.COUNT, 1.0, same("noix"), "knob" to "knobs", Rounding.WHOLE, "noix", "noisette", "noisettes", "knob", "knobs"),
    unit("handful", UnitKind.COUNT, 1.0, "poignée" to "poignées", "handful" to "handfuls", Rounding.WHOLE, "poignee", "poignees", "handful", "handfuls"),
    unit("drop", UnitKind.COUNT, 1.0, "goutte" to "gouttes", "drop" to "drops", Rounding.WHOLE, "goutte", "gouttes", "trait", "traits", "drop", "drops", "dash", "dashes"),
    // v1 also listed "pate" and then removed it: too ambiguous ("pâte feuilletée" is an ingredient name).
    unit("sheet", UnitKind.COUNT, 1.0, "rouleau" to "rouleaux", "sheet" to "sheets", Rounding.WHOLE, "rouleau", "rouleaux", "sheet", "sheets", "roll", "rolls"),
    unit("piece", UnitKind.COUNT, 1.0, "pièce" to "pièces", "piece" to "pieces", Rounding.WHOLE, "piece", "pieces", "pc", "pcs", "unite", "unites"),
)

private val BY_KEY = UNITS.associateBy { it.key }

fun getUnit(key: String): UnitDef? = BY_KEY[key]

private val ALIASES: Map<String, String> = buildMap { for (u in UNITS) for (a in u.aliases) put(normalizeText(a), u.key) }
private val SPACES = jsRegex("""\s+""")
private val TRAILING_DOT = jsRegex("""\.$""")

/** Resolves a free-text unit to a canonical key, or null. */
fun resolveUnit(raw: String): String? {
    val n = normalizeText(raw).replace(SPACES, " ")
    return ALIASES[n] ?: ALIASES[n.replaceFirst(TRAILING_DOT, "")]
}

/** Label of a unit for a quantity ("gousses" above 1); an unknown key is returned as is. */
fun formatUnit(key: String, quantity: Double?, lang: String): String {
    val u = BY_KEY[key] ?: return key
    val (s, p) = if (lang == "en") u.en else u.fr
    return if (quantity != null && quantity > 1) p else s
}
