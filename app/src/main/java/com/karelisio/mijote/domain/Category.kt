package com.karelisio.mijote.domain

/* Free-text category → canonical category, as v1 (tag v1.2.0) `src/import/category.ts`. */

/** FR/EN keyword → canonical category, checked as substrings of the normalized input text. */
private val CATEGORY_KEYWORDS: List<Pair<List<String>, String>> = listOf(
    listOf("entree", "starter", "appetizer", "appetiser") to "starter",
    listOf("plat principal", "plat", "main course", "main dish", "main") to "main",
    listOf("accompagnement", "side dish", "side") to "side",
    listOf("dessert") to "dessert",
    listOf("petit-dejeuner", "petit dejeuner", "breakfast", "brunch") to "breakfast",
    listOf("aperitif", "snack", "amuse-gueule", "amuse gueule", "gouter") to "snack",
    listOf("boisson", "cocktail", "drink", "beverage") to "drink",
    listOf("sauce", "condiment") to "sauce",
    listOf("pain", "viennoiserie", "bread") to "bread",
)

/** Maps a free-text category/course label (FR or EN) to a canonical category, or null. */
fun mapCategory(text: String): String? {
    val n = normalizeText(text)
    if (n.isEmpty()) return null
    return CATEGORY_KEYWORDS.firstOrNull { (keywords, _) -> keywords.any { it in n } }?.second
}

/** Dish keywords found in titles → category, used when a source gives no category. */
private val TITLE_KEYWORDS: List<Pair<Regex, String>> = listOf(
    jsRegex(
        """\b(gateau|cake|tarte (aux|au) (pommes|fraises|citron|poires|chocolat)|tiramisu|mousse au chocolat|cookies?|brownies?|muffins?|clafoutis|fondant|creme brulee|panna cotta|flan|crumble|madeleines?|macarons?|cheesecake|sorbet|glace|biscuits?|financiers?|compote)\b""",
    ) to "dessert",
    jsRegex("""\b(crepes?|pancakes?|gaufres?|porridge|granola|smoothie bowl)\b""") to "dessert",
    jsRegex("""\b(soupe|veloute|salade|gaspacho|terrine|tartare|carpaccio|soup|salad)\b""") to "starter",
    jsRegex("""\b(pain|brioche|baguette|focaccia|croissants?|bread|buns?)\b""") to "bread",
    jsRegex("""\b(sauce|vinaigrette|mayonnaise|pesto|coulis|dressing)\b""") to "sauce",
    jsRegex("""\b(cocktail|limonade|smoothie|jus|sirop|lemonade|juice)\b""") to "drink",
    jsRegex("""\b(houmous|hummus|tapenade|guacamole|rillettes|toasts?|verrines?|dip)\b""") to "snack",
    jsRegex("""\b(puree|gratin dauphinois|ratatouille|riz pilaf|frites|legumes rotis|mashed|fries)\b""") to "side",
)

/** Guesses a category from the recipe title (FR/EN), or null. */
fun guessCategoryFromTitle(title: String): String? {
    val n = normalizeText(title)
    return TITLE_KEYWORDS.firstOrNull { (re, _) -> re.containsMatchIn(n) }?.second
}
