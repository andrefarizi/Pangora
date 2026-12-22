package com.pangora.app.core.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class RecipeDraftEntity(
    val id: String = "active_draft",
    val remoteId: String? = null,
    val title: String,
    val story: String,
    val category: String,
    val difficulty: String,
    val durationMinutes: Int,
    val portions: Int,
    val costPerPortion: Int,
    val ingredientsJson: String,
    val stepsJson: String,
    val updatedAt: Long = System.currentTimeMillis()
)

data class CachedExpenseEntity(
    val id: String,
    val title: String,
    val amount: Int,
    val mealSlot: String,
    val mode: String,
    val dateLabel: String,
    val timeLabel: String,
    val note: String
)

data class CachedShoppingItemEntity(
    val id: String,
    val name: String,
    val qty: String,
    val estimatedPrice: Int,
    val category: String,
    val isChecked: Boolean
)

/**
 * Typed SQLite local database for offline-first recipe draft autosave,
 * daily expense cache, and shopping checklist state (zero KSP/AGP 9 friction).
 */
class PangoraLocalDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS recipe_drafts (
                id TEXT PRIMARY KEY,
                remote_id TEXT,
                title TEXT NOT NULL,
                story TEXT NOT NULL,
                category TEXT NOT NULL,
                difficulty TEXT NOT NULL,
                duration_minutes INTEGER NOT NULL,
                portions INTEGER NOT NULL,
                cost_per_portion INTEGER NOT NULL,
                ingredients_json TEXT NOT NULL,
                steps_json TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS expense_cache (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                amount INTEGER NOT NULL,
                meal_slot TEXT NOT NULL,
                mode TEXT NOT NULL,
                date_label TEXT NOT NULL,
                time_label TEXT NOT NULL,
                note TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS shopping_items_cache (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                qty TEXT NOT NULL,
                estimated_price INTEGER NOT NULL,
                category TEXT NOT NULL,
                is_checked INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS recipe_drafts")
        db.execSQL("DROP TABLE IF EXISTS expense_cache")
        db.execSQL("DROP TABLE IF EXISTS shopping_items_cache")
        onCreate(db)
    }

    suspend fun saveRecipeDraft(draft: RecipeDraftEntity) = withContext(Dispatchers.IO) {
        val cv = ContentValues().apply {
            put("id", draft.id)
            put("remote_id", draft.remoteId)
            put("title", draft.title)
            put("story", draft.story)
            put("category", draft.category)
            put("difficulty", draft.difficulty)
            put("duration_minutes", draft.durationMinutes)
            put("portions", draft.portions)
            put("cost_per_portion", draft.costPerPortion)
            put("ingredients_json", draft.ingredientsJson)
            put("steps_json", draft.stepsJson)
            put("updated_at", draft.updatedAt)
        }
        writableDatabase.insertWithOnConflict("recipe_drafts", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    suspend fun getRecipeDraft(id: String = "active_draft"): RecipeDraftEntity? = withContext(Dispatchers.IO) {
        readableDatabase.rawQuery("SELECT * FROM recipe_drafts WHERE id = ? LIMIT 1", arrayOf(id)).use { c ->
            if (!c.moveToFirst()) return@withContext null
            RecipeDraftEntity(
                id = c.getString(c.getColumnIndexOrThrow("id")),
                remoteId = c.getString(c.getColumnIndexOrThrow("remote_id")),
                title = c.getString(c.getColumnIndexOrThrow("title")),
                story = c.getString(c.getColumnIndexOrThrow("story")),
                category = c.getString(c.getColumnIndexOrThrow("category")),
                difficulty = c.getString(c.getColumnIndexOrThrow("difficulty")),
                durationMinutes = c.getInt(c.getColumnIndexOrThrow("duration_minutes")),
                portions = c.getInt(c.getColumnIndexOrThrow("portions")),
                costPerPortion = c.getInt(c.getColumnIndexOrThrow("cost_per_portion")),
                ingredientsJson = c.getString(c.getColumnIndexOrThrow("ingredients_json")),
                stepsJson = c.getString(c.getColumnIndexOrThrow("steps_json")),
                updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at"))
            )
        }
    }

    suspend fun clearRecipeDraft(id: String = "active_draft") = withContext(Dispatchers.IO) {
        writableDatabase.delete("recipe_drafts", "id = ?", arrayOf(id))
    }

    suspend fun replaceExpenses(items: List<CachedExpenseEntity>) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("expense_cache", null, null)
            items.forEach { e ->
                val cv = ContentValues().apply {
                    put("id", e.id)
                    put("title", e.title)
                    put("amount", e.amount)
                    put("meal_slot", e.mealSlot)
                    put("mode", e.mode)
                    put("date_label", e.dateLabel)
                    put("time_label", e.timeLabel)
                    put("note", e.note)
                }
                db.insert("expense_cache", null, cv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    suspend fun getExpenses(): List<CachedExpenseEntity> = withContext(Dispatchers.IO) {
        val list = mutableListOf<CachedExpenseEntity>()
        readableDatabase.rawQuery("SELECT * FROM expense_cache", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    CachedExpenseEntity(
                        id = c.getString(c.getColumnIndexOrThrow("id")),
                        title = c.getString(c.getColumnIndexOrThrow("title")),
                        amount = c.getInt(c.getColumnIndexOrThrow("amount")),
                        mealSlot = c.getString(c.getColumnIndexOrThrow("meal_slot")),
                        mode = c.getString(c.getColumnIndexOrThrow("mode")),
                        dateLabel = c.getString(c.getColumnIndexOrThrow("date_label")),
                        timeLabel = c.getString(c.getColumnIndexOrThrow("time_label")),
                        note = c.getString(c.getColumnIndexOrThrow("note"))
                    )
                )
            }
        }
        list
    }

    suspend fun replaceShoppingItems(items: List<CachedShoppingItemEntity>) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("shopping_items_cache", null, null)
            items.forEach { s ->
                val cv = ContentValues().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("qty", s.qty)
                    put("estimated_price", s.estimatedPrice)
                    put("category", s.category)
                    put("is_checked", if (s.isChecked) 1 else 0)
                }
                db.insert("shopping_items_cache", null, cv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    suspend fun updateShoppingItemChecked(id: String, checked: Boolean) = withContext(Dispatchers.IO) {
        val cv = ContentValues().apply { put("is_checked", if (checked) 1 else 0) }
        writableDatabase.update("shopping_items_cache", cv, "id = ?", arrayOf(id))
    }

    companion object {
        private const val DB_NAME = "pangora_local.db"
        private const val DB_VERSION = 1
    }
}
