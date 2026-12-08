package com.karelisio.mijote.ui.recipes

import com.karelisio.mijote.data.DataTest
import com.karelisio.mijote.data.ImageStore
import com.karelisio.mijote.data.RecipeRepository
import com.karelisio.mijote.domain.sampleRecipes
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import java.util.concurrent.Executors

/**
 * ViewModels over a real Room database (Robolectric). Dispatchers.Main is a real thread: the
 * test thread blocks while it waits for a state.
 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class ViewModelTest : DataTest() {
    private val main = Executors.newSingleThreadExecutor()
    protected val repo by lazy { RecipeRepository(database, ImageStore(context)) }

    @Before
    fun setMainDispatcher() = Dispatchers.setMain(main.asCoroutineDispatcher())

    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
        main.shutdown()
    }

    protected fun seedSamples() = runBlocking { sampleRecipes("fr", 1_000).forEach { database.dao().saveRecipe(it) } }

    protected fun <T> StateFlow<T>.await(predicate: (T) -> Boolean): T = runBlocking { withTimeout(10_000) { first(predicate) } }

    /** Runs [action] with a callback and waits for it to be called. */
    protected fun <T> awaitCallback(action: ((T) -> Unit) -> Unit): T = runBlocking {
        val result = CompletableDeferred<T>()
        action { result.complete(it) }
        withTimeout(10_000) { result.await() }
    }
}
