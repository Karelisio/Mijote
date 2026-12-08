package com.karelisio.mijote.domain

/* Recipe editor state ↔ recipe, the pure part of v1 (tag v1.2.0) `src/features/recipes/editorModel.ts`. */

/** An ingredient line as typed, with what the parser read from it. */
data class EditIngredient(val id: String, val text: String, val data: IngredientData)

data class EditSection(val id: String, val name: String, val items: List<EditIngredient>)

/** Editor fields; times are the text typed in their fields. */
data class EditState(
    val title: String = "",
    val photo: String? = null,
    val servings: Int = 4,
    val prep: String = "",
    val cook: String = "",
    val difficulty: String? = null,
    val category: String = "main",
    val tags: String = "",
    val sourceUrl: String = "",
    val notes: String = "",
    val sections: List<EditSection> = emptyList(),
    val steps: List<Step> = emptyList(),
)

fun ingredientFromText(text: String, id: String = newId()) = EditIngredient(id, text, parseIngredientLine(text))

fun emptyState() = EditState(
    sections = listOf(EditSection(newId(), "", listOf(ingredientFromText("")))),
    steps = listOf(Step(newId(), "")),
)

fun stateFromRecipe(r: Recipe, lang: String) = EditState(
    title = r.title,
    photo = r.photo,
    servings = r.servings,
    prep = r.prepMinutes?.toString().orEmpty(),
    cook = r.cookMinutes?.toString().orEmpty(),
    difficulty = r.difficulty,
    category = r.category,
    tags = r.tags.joinToString(", "),
    sourceUrl = r.sourceUrl.orEmpty(),
    notes = r.notes,
    sections = r.sections.map { s ->
        EditSection(s.id, s.name, s.items.map { EditIngredient(it.id, formatIngredientLine(it.data(), lang), it.data()) })
    },
    steps = r.steps.ifEmpty { listOf(Step(newId(), "")) },
)

fun stateFromImported(r: ImportedRecipe) = EditState(
    title = r.title,
    servings = r.servings ?: 4,
    prep = r.prepMinutes?.toString().orEmpty(),
    cook = r.cookMinutes?.toString().orEmpty(),
    category = r.category ?: guessCategoryFromTitle(r.title) ?: "main",
    tags = r.tags.joinToString(", "),
    sourceUrl = r.sourceUrl.orEmpty(),
    notes = r.notes,
    sections = r.sections.ifEmpty { listOf(ImportedSection("", emptyList())) }.map { s ->
        EditSection(newId(), s.name, s.lines.map { ingredientFromText(it) }.ifEmpty { listOf(ingredientFromText("")) })
    },
    steps = r.steps.map { Step(newId(), it) }.ifEmpty { listOf(Step(newId(), "")) },
)

private val LEADING_INT = Regex("^[+-]?[0-9]+")
private val TAG_SEPARATORS = Regex("[,;#]")

/** JS `parseInt(s, 10)` kept when ≥ 0. */
private fun toMinutes(s: String): Int? = LEADING_INT.find(s.trimStart { it.isJsSpace() })?.value?.toDouble()?.toInt()?.takeIf { it >= 0 }

fun recipeFromState(s: EditState, base: Recipe?, now: Long = System.currentTimeMillis()) = Recipe(
    id = base?.id ?: newId(),
    title = s.title.jsTrim(),
    photo = s.photo,
    servings = maxOf(1, s.servings),
    prepMinutes = toMinutes(s.prep),
    cookMinutes = toMinutes(s.cook),
    difficulty = s.difficulty,
    category = s.category,
    tags = s.tags.split(TAG_SEPARATORS).map { it.jsTrim().lowercase() }.filter { it.isNotEmpty() },
    sourceUrl = normalizeSourceUrl(s.sourceUrl),
    notes = s.notes.jsTrim(),
    rating = base?.rating ?: 0,
    favorite = base?.favorite ?: false,
    cookedCount = base?.cookedCount ?: 0,
    lastCookedAt = base?.lastCookedAt,
    createdAt = base?.createdAt ?: now,
    updatedAt = now,
    sections = s.sections
        .map { sec ->
            IngredientSection(
                sec.id,
                sec.name.jsTrim(),
                sec.items
                    .filter { it.data.name.jsTrim().isNotEmpty() || it.text.jsTrim().isNotEmpty() }
                    // A line the parser could not name (e.g. "250 g") is kept as typed rather than dropped.
                    .map { if (it.data.name.jsTrim().isNotEmpty()) it.data.withId(it.id) else Ingredient(it.id, name = it.text.jsTrim()) },
            )
        }
        .filterIndexed { idx, sec -> idx == 0 || sec.items.isNotEmpty() || sec.name.isNotEmpty() },
    steps = s.steps.filter { it.text.jsTrim().isNotEmpty() }.map { Step(it.id, it.text.jsTrim()) },
)

/** A copy with new ids, "(copie)" appended and no cooking history, as v1 `duplicateRecipe`. */
fun duplicateRecipe(r: Recipe, copySuffix: String, now: Long = System.currentTimeMillis()) = r.copy(
    id = newId(),
    title = "${r.title} $copySuffix",
    cookedCount = 0,
    lastCookedAt = null,
    createdAt = now,
    updatedAt = now,
    sections = r.sections.map { s -> s.copy(id = newId(), items = s.items.map { it.copy(id = newId()) }) },
    steps = r.steps.map { it.copy(id = newId()) },
)
