package com.karelisio.mijote.data.db

import android.content.Context
import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

@Database(
    entities = [
        AppMetaEntity::class, RecipeEntity::class, SectionEntity::class, IngredientEntity::class,
        StepEntity::class, TagEntity::class, RecipeTagEntity::class, CollectionEntity::class,
        CollectionRecipeEntity::class, MealPlanEntity::class, ShoppingItemEntity::class, RecipeFtsEntity::class,
        PrepReminderEntity::class,
    ],
    // 2: prep_reminders added (v2 only); the v1 tables are unchanged.
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class MijoteDatabase : RoomDatabase() {
    abstract fun dao(): MijoteDao

    companion object {
        /** Distinct from the v1 file (`mijoteSQLite.db`), which the migration only reads. */
        const val FILE_NAME = "mijote.db"

        /**
         * Version of the v1 schema this database reproduces (v1 `LATEST_VERSION`): written as
         * `schemaVersion` in backups so that v1 can still import them.
         */
        const val V1_SCHEMA_VERSION = 3

        /** Bundled SQLite: same engine on every Android version (FTS4 with remove_diacritics=2). */
        fun build(context: Context, name: String? = FILE_NAME): MijoteDatabase {
            val builder = if (name == null) {
                Room.inMemoryDatabaseBuilder(context, MijoteDatabase::class.java)
            } else {
                Room.databaseBuilder(context, MijoteDatabase::class.java, name)
            }
            return builder.setDriver(BundledSQLiteDriver()).build()
        }
    }
}
