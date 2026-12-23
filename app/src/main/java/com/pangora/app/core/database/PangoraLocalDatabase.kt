package com.pangora.app.core.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class RecipeDraftEntity(
    /** ID pemilik draf; satu akun punya satu draf aktif. */
    val id: String,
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
    val photoUrl: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

/** Catatan pengeluaran yang dibuat saat offline dan menunggu dikirim. */
data class PendingExpenseEntity(val id: String, val userId: String, val json: String)

/** Penyimpanan lokal: draf resep per akun, salinan data akun untuk mode offline, dan antrean pengeluaran. */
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
                photo_url TEXT,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE TABLE IF NOT EXISTS user_cache (key TEXT PRIMARY KEY, json TEXT NOT NULL)")
        db.execSQL("CREATE TABLE IF NOT EXISTS pending_expenses (id TEXT PRIMARY KEY, user_id TEXT NOT NULL, json TEXT NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Draf versi 1 hanya berisi contoh bawaan; cache lama digantikan user_cache.
            db.execSQL("DROP TABLE IF EXISTS recipe_drafts")
            db.execSQL("DROP TABLE IF EXISTS expense_cache")
            db.execSQL("DROP TABLE IF EXISTS shopping_items_cache")
        }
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
            put("photo_url", draft.photoUrl)
            put("updated_at", draft.updatedAt)
        }
        writableDatabase.insertWithOnConflict("recipe_drafts", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    suspend fun getRecipeDraft(id: String): RecipeDraftEntity? = withContext(Dispatchers.IO) {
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
                photoUrl = c.getString(c.getColumnIndexOrThrow("photo_url")),
                updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at"))
            )
        }
    }

    suspend fun clearRecipeDraft(id: String) = withContext(Dispatchers.IO) {
        writableDatabase.delete("recipe_drafts", "id = ?", arrayOf(id))
    }

    suspend fun putCache(key: String, json: String) = withContext(Dispatchers.IO) {
        val cv = ContentValues().apply {
            put("key", key)
            put("json", json)
        }
        writableDatabase.insertWithOnConflict("user_cache", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    suspend fun getCache(key: String): String? = withContext(Dispatchers.IO) {
        readableDatabase.rawQuery("SELECT json FROM user_cache WHERE key = ?", arrayOf(key)).use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }

    /** Dipanggil saat keluar akun. Antrean offline tetap disimpan untuk pemiliknya. */
    suspend fun clearUserData() = withContext(Dispatchers.IO) {
        writableDatabase.delete("user_cache", null, null)
    }

    suspend fun savePendingExpense(item: PendingExpenseEntity) = withContext(Dispatchers.IO) {
        val cv = ContentValues().apply {
            put("id", item.id)
            put("user_id", item.userId)
            put("json", item.json)
        }
        writableDatabase.insertWithOnConflict("pending_expenses", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    suspend fun getPendingExpenses(userId: String): List<PendingExpenseEntity> = withContext(Dispatchers.IO) {
        val list = mutableListOf<PendingExpenseEntity>()
        readableDatabase.rawQuery("SELECT id, user_id, json FROM pending_expenses WHERE user_id = ?", arrayOf(userId)).use { c ->
            while (c.moveToNext()) list.add(PendingExpenseEntity(c.getString(0), c.getString(1), c.getString(2)))
        }
        list
    }

    suspend fun deletePendingExpense(id: String) = withContext(Dispatchers.IO) {
        writableDatabase.delete("pending_expenses", "id = ?", arrayOf(id))
    }

    companion object {
        private const val DB_NAME = "pangora_local.db"
        private const val DB_VERSION = 2
    }
}
