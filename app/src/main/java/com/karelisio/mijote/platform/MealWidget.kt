package com.karelisio.mijote.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.getSystemService
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.karelisio.mijote.MainActivity
import com.karelisio.mijote.MijoteApp
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.MealWidgetContent
import com.karelisio.mijote.domain.mealWidgetContent
import com.karelisio.mijote.domain.nextWidgetRefresh
import com.karelisio.mijote.domain.pickAnotherRecipe
import com.karelisio.mijote.domain.toIsoDate
import com.karelisio.mijote.ui.common.categoryIcon
import com.karelisio.mijote.ui.theme.seedColorScheme
import kotlinx.coroutines.flow.first
import java.io.File
import java.util.Calendar

/** Home screen widget "Meal of the day": today's lunch or dinner, else a recipe to try ("Another"). */
class MealWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(setOf(COMPACT, WIDE, TALL))
    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val container = (context.applicationContext as MijoteApp).container
        container.awaitReady()
        val today = toIsoDate(System.currentTimeMillis())
        val mealsFlow = container.plan.meals(today, today)
        val recipesFlow = container.recipes.summaries
        val initialMeals = mealsFlow.first()
        val initialRecipes = recipesFlow.first()
        provideContent {
            val meals by mealsFlow.collectAsState(initialMeals)
            val recipes by recipesFlow.collectAsState(initialRecipes)
            val picked = currentState<Preferences>()[PICKED]
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            // A random pick without a stored one stays the same while this session lives.
            val fallback = remember(recipes) { pickAnotherRecipe(recipes, null) }
            val content = mealWidgetContent(meals, recipes, hour, picked ?: fallback)
            GlanceTheme(colors = if (Build.VERSION.SDK_INT >= 31) GlanceTheme.colors else BRAND_COLORS) {
                WidgetBody(context, content)
            }
        }
    }

    companion object {
        private val COMPACT = DpSize(110.dp, 110.dp)
        private val WIDE = DpSize(250.dp, 110.dp)
        private val TALL = DpSize(180.dp, 220.dp)
        internal val PICKED = stringPreferencesKey("pickedRecipe")
        private val BRAND_COLORS = ColorProviders(light = seedColorScheme(false), dark = seedColorScheme(true))

        /** Planning or recipes changed: the widgets on the home screen are drawn again. */
        suspend fun requestUpdate(context: Context) {
            try {
                MealWidget().updateAll(context)
            } catch (e: Exception) {
                Log.w("MijoteWidget", "widget not updated", e)
            }
        }
    }
}

class MealWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MealWidget()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            onUpdate(context, manager, manager.getAppWidgetIds(ComponentName(context, MealWidgetReceiver::class.java)))
        } else {
            super.onReceive(context, intent)
        }
    }

    /** Widget added, system update (daily, after a reboot) or our refresh: drawn, next refresh planned. */
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        context.getSystemService<AlarmManager>()?.set(AlarmManager.RTC, nextWidgetRefresh(System.currentTimeMillis()), refreshIntent(context))
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        context.getSystemService<AlarmManager>()?.cancel(refreshIntent(context))
    }

    private fun refreshIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, MealWidgetReceiver::class.java).setAction(ACTION_REFRESH),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private companion object {
        /** Inexact alarm (no permission): lunch → dinner at 15:00, the next day at midnight. */
        const val ACTION_REFRESH = "com.karelisio.mijote.widget.REFRESH"
    }
}

/** "Another": picks a different random recipe for this widget. */
class AnotherRecipeAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val recipes = (context.applicationContext as MijoteApp).container.recipes.summaries.first()
        updateAppWidgetState(context, glanceId) { prefs ->
            val next = pickAnotherRecipe(recipes, prefs[MealWidget.PICKED])
            if (next != null) prefs[MealWidget.PICKED] = next else prefs.remove(MealWidget.PICKED)
        }
        MealWidget().update(context, glanceId)
    }
}

private fun openLink(context: Context, link: String) =
    actionStartActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link), context, MainActivity::class.java))

@Composable
private fun WidgetBody(context: Context, content: MealWidgetContent) {
    val size = LocalSize.current
    val (label, title, photo, category, link) = when (content) {
        is MealWidgetContent.Planned -> WidgetData(
            context.getString(if (content.slot == "lunch") R.string.widget_lunch else R.string.widget_dinner),
            content.title,
            content.photo,
            content.category,
            content.recipeId?.let { "mijote://recipes/${Uri.encode(it)}" } ?: "mijote://planner",
        )
        is MealWidgetContent.Suggestion -> WidgetData(
            context.getString(R.string.widget_suggestion),
            content.recipe.title,
            content.recipe.photo,
            content.recipe.category,
            "mijote://recipes/${Uri.encode(content.recipe.id)}",
        )
        MealWidgetContent.Empty -> WidgetData(context.getString(R.string.widget_title), context.getString(R.string.widget_empty), null, "other", "mijote://recipes/new")
    }
    val bitmap = remember(photo) { photo?.let { loadThumbnail(File(context.filesDir, it)) } }
    val colors = GlanceTheme.colors
    val image = @Composable { modifier: GlanceModifier ->
        if (bitmap != null) {
            Image(ImageProvider(bitmap), contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier.cornerRadius(16.dp))
        } else {
            Box(modifier.background(colors.primaryContainer).cornerRadius(16.dp), contentAlignment = Alignment.Center) {
                Image(ImageProvider(categoryIcon(category)), contentDescription = null, modifier = GlanceModifier.size(36.dp), colorFilter = ColorFilter.tint(colors.onPrimaryContainer))
            }
        }
    }
    val texts = @Composable {
        Text(label, style = TextStyle(color = colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Medium), maxLines = 1)
        Text(title, style = TextStyle(color = colors.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold), maxLines = if (size.height >= 200.dp) 3 else 2)
        if (content is MealWidgetContent.Suggestion) {
            Spacer(GlanceModifier.height(6.dp))
            Button(
                text = context.getString(R.string.widget_another),
                onClick = actionRunCallback<AnotherRecipeAction>(),
                colors = ButtonDefaults.buttonColors(backgroundColor = colors.secondaryContainer, contentColor = colors.onSecondaryContainer),
            )
        }
    }
    val root = GlanceModifier.fillMaxSize().appWidgetBackground().cornerRadius(24.dp).background(colors.widgetBackground)
        .padding(12.dp).clickable(openLink(context, link))
    when {
        size.width >= 250.dp && size.height < 200.dp -> Row(root, verticalAlignment = Alignment.CenterVertically) {
            image(GlanceModifier.size(size.height - 24.dp))
            Spacer(GlanceModifier.width(12.dp))
            Column(GlanceModifier.fillMaxWidth()) { texts() }
        }
        size.height >= 200.dp -> Column(root) {
            image(GlanceModifier.fillMaxWidth().defaultWeight())
            Spacer(GlanceModifier.height(8.dp))
            texts()
        }
        else -> Column(root, verticalAlignment = Alignment.Bottom) { texts() }
    }
}

private data class WidgetData(val label: String, val title: String, val photo: String?, val category: String, val link: String)

/** A small copy of the photo: widgets are sent to the launcher, whose bitmap memory is limited. */
private fun loadThumbnail(file: File): Bitmap? = try {
    if (!file.isFile) {
        null
    } else {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= THUMBNAIL_PX) sample *= 2
        BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
    }
} catch (e: Exception) {
    null
}

private const val THUMBNAIL_PX = 400
