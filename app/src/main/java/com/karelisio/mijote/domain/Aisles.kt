package com.karelisio.mijote.domain

/* Supermarket aisles and ingredient → aisle guessing, as v1 `src/config/aisles.ts`. */

/** Aisles used to group the shopping list, in walking order. */
val AISLES = listOf("produce", "bakery", "meat", "fish", "dairy", "frozen", "pantry", "spices", "drinks", "household", "other")

data class AisleLabel(val fr: String, val en: String, val emoji: String)

val AISLE_LABELS: Map<String, AisleLabel> = mapOf(
    "produce" to AisleLabel("Fruits & légumes", "Fruit & vegetables", "🥕"),
    "bakery" to AisleLabel("Boulangerie", "Bakery", "🥖"),
    "meat" to AisleLabel("Boucherie & charcuterie", "Meat & deli", "🥩"),
    "fish" to AisleLabel("Poissonnerie", "Fish & seafood", "🐟"),
    "dairy" to AisleLabel("Crèmerie & œufs", "Dairy & eggs", "🧀"),
    "frozen" to AisleLabel("Surgelés", "Frozen", "🧊"),
    "pantry" to AisleLabel("Épicerie", "Pantry", "🥫"),
    "spices" to AisleLabel("Épices & condiments", "Spices & condiments", "🧂"),
    "drinks" to AisleLabel("Boissons", "Drinks", "🧃"),
    "household" to AisleLabel("Maison", "Household", "🧻"),
    "other" to AisleLabel("Autres", "Other", "🛒"),
)

/**
 * Keyword → aisle. Keys are accent-free and lower-case; a keyword matches a whole word (or word
 * prefix for plurals) of the ingredient name. The longest match wins.
 */
private val RULES: List<Pair<String, List<String>>> = listOf(
    "frozen" to listOf(
        "surgele", "surgeles", "glace", "sorbet", "frozen", "ice cream",
    ),
    "spices" to listOf(
        "sel", "poivre", "epice", "epices", "curry", "cumin", "paprika", "cannelle", "muscade", "curcuma",
        "piment", "herbes de provence", "thym seche", "laurier", "vanille", "moutarde", "ketchup", "mayonnaise",
        "vinaigre", "sauce soja", "soja", "bouillon", "cube", "pate de curry", "harissa", "gingembre moulu",
        "origan", "salt", "pepper", "spice", "cinnamon", "nutmeg", "turmeric", "chili", "mustard", "vinegar",
        "soy sauce", "stock", "curry paste", "oregano", "bay leaf", "garam masala", "ras el hanout",
    ),
    "fish" to listOf(
        "poisson", "saumon", "thon", "cabillaud", "crevette", "crevettes", "moules", "colin", "truite",
        "sardine", "maquereau", "lieu", "dorade", "bar", "calamar", "noix de saint-jacques", "saint-jacques",
        "fish", "salmon", "tuna", "cod", "prawn", "prawns", "shrimp", "mussels", "trout", "mackerel", "squid",
        "scallops", "anchois", "anchovies",
    ),
    "meat" to listOf(
        "poulet", "boeuf", "veau", "porc", "agneau", "dinde", "canard", "lardons", "lardon", "jambon", "bacon",
        "saucisse", "saucisses", "chorizo", "steak", "viande", "hache", "escalope", "filet mignon", "cuisse",
        "cuisses", "blanc de poulet", "blancs de poulet", "merguez", "rôti", "roti", "chicken", "beef", "veal",
        "pork", "lamb", "turkey", "duck", "ham", "sausage", "sausages", "mince", "minced", "meat",
        "lardons fumes",
    ),
    "dairy" to listOf(
        "lait", "beurre", "creme", "creme fraiche", "yaourt", "yaourts", "fromage", "gruyere", "emmental",
        "parmesan", "mozzarella", "comte", "chevre", "feta", "ricotta", "mascarpone", "oeuf", "oeufs", "jaune",
        "jaunes", "blanc", "blancs", "fromage blanc", "petit suisse", "milk", "butter", "cream", "yogurt",
        "yoghurt", "cheese", "egg", "eggs", "cheddar", "creme epaisse", "pate brisee", "pate feuilletee",
        "pate sablee", "pate a pizza", "puff pastry", "shortcrust",
    ),
    "bakery" to listOf(
        "pain", "baguette", "brioche", "pain de mie", "croissant", "tortilla", "tortillas", "chapelure",
        "bread", "breadcrumbs", "bun", "buns", "pita",
    ),
    "drinks" to listOf(
        "vin", "biere", "jus", "eau gazeuse", "cidre", "rhum", "cognac", "porto", "wine", "beer", "juice",
        "rum", "soda", "cafe", "the", "coffee", "tea",
    ),
    "produce" to listOf(
        "pomme", "pommes", "poire", "banane", "citron", "citrons", "orange", "fraise", "fraises", "framboise",
        "framboises", "myrtille", "myrtilles", "abricot", "peche", "cerise", "raisin", "mangue", "ananas",
        "kiwi", "avocat", "tomate", "tomates", "carotte", "carottes", "oignon", "oignons", "echalote",
        "echalotes", "ail", "poireau", "poireaux", "courgette", "courgettes", "aubergine", "aubergines",
        "poivron", "poivrons", "champignon", "champignons", "salade", "laitue", "epinard", "epinards", "chou",
        "brocoli", "chou-fleur", "haricot vert", "haricots verts", "petits pois", "pomme de terre",
        "pommes de terre", "patate", "patate douce", "navet", "celeri", "concombre", "radis", "betterave",
        "potiron", "butternut", "citrouille", "fenouil", "asperge", "asperges", "persil", "coriandre",
        "basilic", "menthe", "ciboulette", "thym", "romarin", "aneth", "estragon", "gingembre", "citron vert",
        "lime", "apple", "apples", "pear", "banana", "lemon", "lemons", "strawberries", "raspberries",
        "blueberries", "tomato", "tomatoes", "carrot", "carrots", "onion", "onions", "shallot", "shallots",
        "garlic", "leek", "zucchini", "courgette", "eggplant", "aubergine", "pepper", "bell pepper", "mushroom",
        "mushrooms", "lettuce", "spinach", "cabbage", "broccoli", "cauliflower", "green beans", "peas",
        "potato", "potatoes", "sweet potato", "celery", "cucumber", "pumpkin", "squash", "parsley", "coriander",
        "cilantro", "basil", "mint", "chives", "thyme", "rosemary", "dill", "ginger", "avocado", "fruit",
        "fruits", "legume", "legumes",
    ),
    "pantry" to listOf(
        "farine", "sucre", "huile", "riz", "pates", "spaghetti", "penne", "tagliatelle", "lentilles",
        "pois chiches", "haricots", "semoule", "quinoa", "boulgour", "levure", "maizena", "fecule", "chocolat",
        "cacao", "miel", "confiture", "amande", "amandes", "noisette", "noisettes", "noix", "pignons",
        "raisins secs", "lait de coco", "creme de coco", "conserve", "tomates concassees", "coulis",
        "concentre de tomate", "olive", "olives", "cornichon", "cornichons", "cafe", "flocons", "avoine",
        "cereales", "sirop", "flour", "sugar", "oil", "rice", "pasta", "noodles", "lentils", "chickpeas",
        "beans", "couscous", "yeast", "baking powder", "cornstarch", "chocolate", "cocoa", "honey", "jam",
        "almonds", "hazelnuts", "walnuts", "nuts", "coconut milk", "oats", "syrup", "canned", "tomato paste",
    ),
    "household" to listOf(
        "papier", "essuie-tout", "sac", "sacs", "lessive", "liquide vaisselle", "eponge", "aluminium", "film",
        "paper", "foil", "detergent", "sponge",
    ),
)

private val COMPILED = RULES.map { (aisle, words) ->
    aisle to words.map { w -> jsRegex("(^|[^a-z])${w.replace("-", "[- ]")}s?($|[^a-z])") }
}

/** Guesses the supermarket aisle of an ingredient from its name. */
fun guessAisle(name: String): String {
    val n = normalizeText(name)
    // Multi-word ingredients like "lait de coco" must beat "lait": the longest match wins.
    var best: String? = null
    var bestLen = 0
    for ((aisle, res) in COMPILED) {
        for (re in res) {
            val m = re.find(n) ?: continue
            if (best == null || m.value.length > bestLen) {
                best = aisle
                bestLen = m.value.length
            }
        }
    }
    return best ?: "other"
}
