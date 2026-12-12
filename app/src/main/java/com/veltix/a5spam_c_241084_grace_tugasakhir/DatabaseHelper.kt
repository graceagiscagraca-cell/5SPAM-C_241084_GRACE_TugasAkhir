package com.veltix.a5spam_c_241084_grace_tugasakhir

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "kedai_tugas_akhir.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_USERS = "users"
        const val TABLE_CATEGORIES = "categories"
        const val TABLE_PRODUCTS = "products"
        const val TABLE_TRANSACTIONS = "transactions"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                full_name TEXT NOT NULL,
                username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL
            )
        """.trimIndent()

        val createCategoriesTable = """
            CREATE TABLE $TABLE_CATEGORIES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE,
                description TEXT
            )
        """.trimIndent()

        val createProductsTable = """
            CREATE TABLE $TABLE_PRODUCTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                category_id INTEGER NOT NULL,
                name TEXT NOT NULL,
                price INTEGER NOT NULL,
                stock INTEGER NOT NULL,
                FOREIGN KEY (category_id) REFERENCES $TABLE_CATEGORIES(id)
                    ON UPDATE CASCADE ON DELETE RESTRICT
            )
        """.trimIndent()

        val createTransactionsTable = """
            CREATE TABLE $TABLE_TRANSACTIONS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_id INTEGER NOT NULL,
                user_id INTEGER,
                qty INTEGER NOT NULL,
                total_price INTEGER NOT NULL,
                created_at TEXT NOT NULL,
                FOREIGN KEY (product_id) REFERENCES $TABLE_PRODUCTS(id)
                    ON UPDATE CASCADE ON DELETE RESTRICT,
                FOREIGN KEY (user_id) REFERENCES $TABLE_USERS(id)
                    ON UPDATE CASCADE ON DELETE SET NULL
            )
        """.trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createCategoriesTable)
        db.execSQL(createProductsTable)
        db.execSQL(createTransactionsTable)

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORIES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val adminId = db.insert(TABLE_USERS, null, ContentValues().apply {
            put("full_name", "Grace Admin")
            put("username", "admin")
            put("password_hash", hashPassword("admin123"))
        })

        val kopiId = db.insert(TABLE_CATEGORIES, null, ContentValues().apply {
            put("name", "Kopi")
            put("description", "Minuman kopi panas dan dingin")
        })

        val nonKopiId = db.insert(TABLE_CATEGORIES, null, ContentValues().apply {
            put("name", "Non-Kopi")
            put("description", "Teh, matcha, dan minuman segar")
        })

        val latteId = db.insert(TABLE_PRODUCTS, null, ContentValues().apply {
            put("category_id", kopiId)
            put("name", "Kopi Susu Gula Aren")
            put("price", 22000)
            put("stock", 30)
        })

        db.insert(TABLE_PRODUCTS, null, ContentValues().apply {
            put("category_id", nonKopiId)
            put("name", "Matcha Latte")
            put("price", 25000)
            put("stock", 20)
        })

        val now = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        db.insert(TABLE_TRANSACTIONS, null, ContentValues().apply {
            put("product_id", latteId)
            put("user_id", adminId)
            put("qty", 2)
            put("total_price", 44000)
            put("created_at", now)
        })
    }

    fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun isUsernameExists(username: String): Boolean {
        val cursor = readableDatabase.rawQuery(
            "SELECT id FROM $TABLE_USERS WHERE username = ?",
            arrayOf(username.trim().lowercase())
        )
        cursor.use {
            return it.moveToFirst()
        }
    }

    fun registerUser(fullName: String, username: String, password: String): Boolean {
        if (isUsernameExists(username)) return false
        val values = ContentValues().apply {
            put("full_name", fullName.trim())
            put("username", username.trim().lowercase())
            put("password_hash", hashPassword(password))
        }
        return writableDatabase.insert(TABLE_USERS, null, values) != -1L
    }

    fun loginUser(username: String, password: String): Triple<Int, String, String>? {
        val cleanUsername = username.trim().lowercase()
        val hashed = hashPassword(password)
        val cursor = readableDatabase.rawQuery(
            "SELECT id, full_name, username FROM $TABLE_USERS WHERE username = ? AND password_hash = ?",
            arrayOf(cleanUsername, hashed)
        )
        cursor.use {
            if (it.moveToFirst()) {
                return Triple(
                    it.getInt(0),
                    it.getString(1),
                    it.getString(2)
                )
            }
        }
        return null
    }

    fun insertCategory(name: String, description: String): Boolean {
        return try {
            writableDatabase.insert(TABLE_CATEGORIES, null, ContentValues().apply {
                put("name", name.trim())
                put("description", description.trim())
            }) != -1L
        } catch (_: Exception) {
            false
        }
    }

    fun getAllCategories(): List<Category> {
        val list = mutableListOf<Category>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, name, description FROM $TABLE_CATEGORIES ORDER BY name ASC",
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    Category(
                        id = it.getInt(0),
                        name = it.getString(1),
                        description = it.getString(2) ?: ""
                    )
                )
            }
        }
        return list
    }

    fun updateCategory(id: Int, name: String, description: String): Boolean {
        return try {
            writableDatabase.update(
                TABLE_CATEGORIES,
                ContentValues().apply {
                    put("name", name.trim())
                    put("description", description.trim())
                },
                "id = ?",
                arrayOf(id.toString())
            ) > 0
        } catch (_: Exception) {
            false
        }
    }

    fun deleteCategory(id: Int): Boolean {
        return try {
            writableDatabase.delete(TABLE_CATEGORIES, "id = ?", arrayOf(id.toString())) > 0
        } catch (_: Exception) {
            false
        }
    }

    fun insertProduct(categoryId: Int, name: String, price: Int, stock: Int): Boolean {
        return try {
            writableDatabase.insert(TABLE_PRODUCTS, null, ContentValues().apply {
                put("category_id", categoryId)
                put("name", name.trim())
                put("price", price)
                put("stock", stock)
            }) != -1L
        } catch (_: Exception) {
            false
        }
    }

    fun getAllProducts(): List<Product> {
        val list = mutableListOf<Product>()
        val query = """
            SELECT p.id, p.category_id, c.name, p.name, p.price, p.stock
            FROM $TABLE_PRODUCTS p
            INNER JOIN $TABLE_CATEGORIES c ON p.category_id = c.id
            ORDER BY p.name ASC
        """.trimIndent()
        val cursor = readableDatabase.rawQuery(query, null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    Product(
                        id = it.getInt(0),
                        categoryId = it.getInt(1),
                        categoryName = it.getString(2),
                        name = it.getString(3),
                        price = it.getInt(4),
                        stock = it.getInt(5)
                    )
                )
            }
        }
        return list
    }

    fun updateProduct(id: Int, categoryId: Int, name: String, price: Int, stock: Int): Boolean {
        return try {
            writableDatabase.update(
                TABLE_PRODUCTS,
                ContentValues().apply {
                    put("category_id", categoryId)
                    put("name", name.trim())
                    put("price", price)
                    put("stock", stock)
                },
                "id = ?",
                arrayOf(id.toString())
            ) > 0
        } catch (_: Exception) {
            false
        }
    }

    fun deleteProduct(id: Int): Boolean {
        return try {
            writableDatabase.delete(TABLE_PRODUCTS, "id = ?", arrayOf(id.toString())) > 0
        } catch (_: Exception) {
            false
        }
    }

    fun insertTransaction(productId: Int, userId: Int, qty: Int, unitPrice: Int): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        return try {
            val stockCursor = db.rawQuery(
                "SELECT stock FROM $TABLE_PRODUCTS WHERE id = ?",
                arrayOf(productId.toString())
            )
            val currentStock = stockCursor.use {
                if (it.moveToFirst()) it.getInt(0) else -1
            }

            if (qty <= 0 || currentStock < qty) return false

            val totalPrice = qty * unitPrice
            val now = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())

            val trxRowId = db.insert(TABLE_TRANSACTIONS, null, ContentValues().apply {
                put("product_id", productId)
                put("user_id", if (userId > 0) userId else null)
                put("qty", qty)
                put("total_price", totalPrice)
                put("created_at", now)
            })
            if (trxRowId == -1L) return false

            val updatedStock = db.update(
                TABLE_PRODUCTS,
                ContentValues().apply { put("stock", currentStock - qty) },
                "id = ?",
                arrayOf(productId.toString())
            )
            if (updatedStock <= 0) return false

            db.setTransactionSuccessful()
            true
        } finally {
            db.endTransaction()
        }
    }

    fun getTransactionDetails(): List<TransactionDetail> {
        val list = mutableListOf<TransactionDetail>()
        val query = """
            SELECT t.id, p.name, c.name, t.qty, t.total_price, t.created_at
            FROM $TABLE_TRANSACTIONS t
            INNER JOIN $TABLE_PRODUCTS p ON t.product_id = p.id
            INNER JOIN $TABLE_CATEGORIES c ON p.category_id = c.id
            ORDER BY t.id DESC
        """.trimIndent()
        val cursor = readableDatabase.rawQuery(query, null)
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    TransactionDetail(
                        id = it.getInt(0),
                        productName = it.getString(1),
                        categoryName = it.getString(2),
                        qty = it.getInt(3),
                        totalPrice = it.getInt(4),
                        createdAt = it.getString(5)
                    )
                )
            }
        }
        return list
    }
}