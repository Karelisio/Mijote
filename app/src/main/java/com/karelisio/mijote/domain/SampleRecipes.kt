package com.karelisio.mijote.domain

import java.util.UUID

/* Sample recipes added on first launch: a faithful port of v1 `src/db/seed.ts`. */

private class I(val quantity: Double?, val unit: String, val name: String, val note: String = "")

private class SeedSection(val name: String, val items: List<I>)

private class SeedRecipe(
    val title: String,
    val servings: Int,
    val prep: Int,
    val cook: Int,
    val difficulty: String,
    val category: String,
    val tags: List<String>,
    val notes: String,
    val rating: Int,
    val favorite: Boolean,
    val sections: List<SeedSection>,
    val steps: List<String>,
)

private val FR = listOf(
    SeedRecipe(
        title = "Crêpes de la Chandeleur",
        servings = 4, prep = 10, cook = 20, difficulty = "easy", category = "dessert",
        tags = listOf("classique", "goûter", "végétarien"),
        notes = "Une cuillère de rhum ou de fleur d’oranger dans la pâte, et c’est encore meilleur.",
        rating = 5, favorite = true,
        sections = listOf(
            SeedSection(
                "",
                listOf(
                    I(250.0, "g", "farine"),
                    I(4.0, "", "œufs"),
                    I(50.0, "cl", "lait", "demi-écrémé"),
                    I(50.0, "g", "beurre", "fondu"),
                    I(1.0, "tbsp", "sucre"),
                    I(1.0, "pinch", "sel"),
                ),
            ),
        ),
        steps = listOf(
            "Dans un saladier, mélangez la farine, le sucre et le sel. Creusez un puits.",
            "Ajoutez les œufs puis versez le lait petit à petit en fouettant pour éviter les grumeaux.",
            "Incorporez le beurre fondu, puis laissez reposer la pâte 1 h à température ambiante.",
            "Faites chauffer une poêle légèrement beurrée. Versez une petite louche de pâte et faites cuire 1 à 2 min de chaque côté.",
        ),
    ),
    SeedRecipe(
        title = "Quiche lorraine",
        servings = 6, prep = 25, cook = 35, difficulty = "medium", category = "main",
        tags = listOf("classique", "four"),
        notes = "",
        rating = 4, favorite = false,
        sections = listOf(
            SeedSection(
                "Pâte brisée",
                listOf(
                    I(200.0, "g", "farine"),
                    I(100.0, "g", "beurre", "froid, en dés"),
                    I(1.0, "pinch", "sel"),
                    I(5.0, "cl", "eau", "froide"),
                ),
            ),
            SeedSection(
                "Garniture",
                listOf(
                    I(200.0, "g", "lardons fumés"),
                    I(3.0, "", "œufs"),
                    I(20.0, "cl", "crème fraîche", "épaisse"),
                    I(20.0, "cl", "lait"),
                    I(1.0, "pinch", "noix de muscade"),
                    I(null, "", "poivre"),
                ),
            ),
        ),
        steps = listOf(
            "Sablez la farine, le sel et le beurre du bout des doigts, ajoutez l’eau et formez une boule. Réservez 30 min au frais.",
            "Préchauffez le four à 180 °C. Étalez la pâte dans un moule beurré et piquez le fond à la fourchette.",
            "Faites revenir les lardons 5 min à la poêle, puis égouttez-les sur du papier absorbant.",
            "Battez les œufs avec la crème, le lait, la muscade et le poivre. Répartissez les lardons sur la pâte et versez l’appareil.",
            "Enfournez et faites cuire 35 min, jusqu’à ce que la quiche soit bien dorée.",
        ),
    ),
    SeedRecipe(
        title = "Curry de poulet au lait de coco",
        servings = 4, prep = 15, cook = 30, difficulty = "easy", category = "main",
        tags = listOf("épicé", "rapide", "riz"),
        notes = "Se congèle très bien. Servir avec un riz basmati et un peu de coriandre fraîche.",
        rating = 0, favorite = false,
        sections = listOf(
            SeedSection(
                "",
                listOf(
                    I(600.0, "g", "blancs de poulet", "en morceaux"),
                    I(40.0, "cl", "lait de coco"),
                    I(1.0, "", "oignon", "émincé"),
                    I(2.0, "clove", "ail"),
                    I(1.0, "tbsp", "gingembre", "râpé"),
                    I(2.0, "tbsp", "pâte de curry"),
                    I(1.0, "tbsp", "huile"),
                    I(300.0, "g", "riz basmati"),
                    I(1.0, "bunch", "coriandre"),
                ),
            ),
        ),
        steps = listOf(
            "Faites chauffer l’huile dans une cocotte et faites revenir l’oignon 5 min.",
            "Ajoutez l’ail, le gingembre et la pâte de curry, puis faites revenir 1 min en remuant.",
            "Ajoutez le poulet et faites-le dorer 5 min sur toutes les faces.",
            "Versez le lait de coco et laissez mijoter 20 min à feu doux. Pendant ce temps, faites cuire le riz 11 min.",
            "Parsemez de coriandre ciselée et servez bien chaud.",
        ),
    ),
)

private val EN = listOf(
    SeedRecipe(
        title = "French crêpes",
        servings = 4, prep = 10, cook = 20, difficulty = "easy", category = "dessert",
        tags = listOf("classic", "snack", "vegetarian"),
        notes = "A spoonful of rum or orange blossom water in the batter makes them even better.",
        rating = 5, favorite = true,
        sections = listOf(
            SeedSection(
                "",
                listOf(
                    I(250.0, "g", "flour"),
                    I(4.0, "", "eggs"),
                    I(500.0, "ml", "milk"),
                    I(50.0, "g", "butter", "melted"),
                    I(1.0, "tbsp", "sugar"),
                    I(1.0, "pinch", "salt"),
                ),
            ),
        ),
        steps = listOf(
            "In a bowl, mix the flour, sugar and salt. Make a well in the centre.",
            "Add the eggs, then pour in the milk little by little while whisking to avoid lumps.",
            "Stir in the melted butter and let the batter rest for 1 h at room temperature.",
            "Heat a lightly buttered pan. Pour in a small ladle of batter and cook for 1 to 2 min on each side.",
        ),
    ),
    SeedRecipe(
        title = "Quiche Lorraine",
        servings = 6, prep = 25, cook = 35, difficulty = "medium", category = "main",
        tags = listOf("classic", "oven"),
        notes = "",
        rating = 4, favorite = false,
        sections = listOf(
            SeedSection(
                "Shortcrust pastry",
                listOf(
                    I(200.0, "g", "flour"),
                    I(100.0, "g", "butter", "cold, diced"),
                    I(1.0, "pinch", "salt"),
                    I(50.0, "ml", "water", "cold"),
                ),
            ),
            SeedSection(
                "Filling",
                listOf(
                    I(200.0, "g", "smoked bacon lardons"),
                    I(3.0, "", "eggs"),
                    I(200.0, "ml", "crème fraîche"),
                    I(200.0, "ml", "milk"),
                    I(1.0, "pinch", "nutmeg"),
                    I(null, "", "pepper"),
                ),
            ),
        ),
        steps = listOf(
            "Rub the flour, salt and butter together with your fingertips, add the water and form a ball. Chill for 30 min.",
            "Preheat the oven to 180 °C. Roll out the pastry into a buttered tin and prick the base with a fork.",
            "Fry the lardons for 5 min, then drain them on kitchen paper.",
            "Beat the eggs with the cream, milk, nutmeg and pepper. Spread the lardons over the pastry and pour in the filling.",
            "Bake for 35 min, until golden brown.",
        ),
    ),
    SeedRecipe(
        title = "Coconut chicken curry",
        servings = 4, prep = 15, cook = 30, difficulty = "easy", category = "main",
        tags = listOf("spicy", "quick", "rice"),
        notes = "Freezes very well. Serve with basmati rice and fresh coriander.",
        rating = 0, favorite = false,
        sections = listOf(
            SeedSection(
                "",
                listOf(
                    I(600.0, "g", "chicken breasts", "diced"),
                    I(400.0, "ml", "coconut milk"),
                    I(1.0, "", "onion", "sliced"),
                    I(2.0, "clove", "garlic"),
                    I(1.0, "tbsp", "ginger", "grated"),
                    I(2.0, "tbsp", "curry paste"),
                    I(1.0, "tbsp", "oil"),
                    I(300.0, "g", "basmati rice"),
                    I(1.0, "bunch", "coriander"),
                ),
            ),
        ),
        steps = listOf(
            "Heat the oil in a casserole and cook the onion for 5 min.",
            "Add the garlic, ginger and curry paste and stir for 1 min.",
            "Add the chicken and brown it for 5 min on all sides.",
            "Pour in the coconut milk and simmer for 20 min over low heat. Meanwhile, cook the rice for 11 min.",
            "Sprinkle with chopped coriander and serve hot.",
        ),
    ),
)

fun newId(): String = UUID.randomUUID().toString()

/** The three sample recipes in "fr" or "en", newest first, photos to be set by the caller. */
fun sampleRecipes(lang: String, now: Long): List<Recipe> = (if (lang == "en") EN else FR).mapIndexed { i, s ->
    Recipe(
        id = newId(),
        title = s.title,
        servings = s.servings,
        prepMinutes = s.prep,
        cookMinutes = s.cook,
        difficulty = s.difficulty,
        category = s.category,
        tags = s.tags,
        notes = s.notes,
        rating = s.rating,
        favorite = s.favorite,
        createdAt = now - i * 1000L,
        updatedAt = now - i * 1000L,
        sections = s.sections.map { sec ->
            IngredientSection(newId(), sec.name, sec.items.map { Ingredient(newId(), it.quantity, null, it.unit, it.name, it.note) })
        },
        steps = s.steps.map { Step(newId(), it) },
    )
}
