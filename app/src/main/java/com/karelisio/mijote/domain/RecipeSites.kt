package com.karelisio.mijote.domain

import java.net.URL

/** A recipe website offered in the in-app browser, as v1 (tag v1.2.0) `src/config/recipeSites.ts`. */
data class RecipeSite(
    val id: String,
    val name: String,
    val home: String,
    /** Search results URL for a query, when the site has a stable search page. */
    val search: ((String) -> String)? = null,
)

/** Marmiton comes first and is the default. */
val RECIPE_SITES: List<RecipeSite> = listOf(
    RecipeSite("marmiton", "Marmiton", "https://www.marmiton.org/") { q ->
        "https://www.marmiton.org/recettes/recherche.aspx?aqt=${encodeUriComponent(q)}"
    },
    RecipeSite("750g", "750g", "https://www.750g.com/"),
    RecipeSite("cuisineaz", "CuisineAZ", "https://www.cuisineaz.com/"),
    RecipeSite("cuisineactuelle", "Cuisine Actuelle", "https://www.cuisineactuelle.fr/"),
    RecipeSite("jdf", "Journal des Femmes Cuisine", "https://cuisine.journaldesfemmes.fr/"),
    RecipeSite("ptitchef", "Ptitchef", "https://www.ptitchef.com/"),
)

val DEFAULT_SITE: RecipeSite = RECIPE_SITES[0]

fun siteHost(site: RecipeSite): String = URL(site.home).host.lowercase().removePrefix("www.")
