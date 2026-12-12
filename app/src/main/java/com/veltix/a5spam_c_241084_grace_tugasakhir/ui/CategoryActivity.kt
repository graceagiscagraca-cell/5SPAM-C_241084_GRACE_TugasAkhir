package com.veltix.a5spam_c_241084_grace_tugasakhir.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.veltix.a5spam_c_241084_grace_tugasakhir.Category
import com.veltix.a5spam_c_241084_grace_tugasakhir.DatabaseHelper
import com.veltix.a5spam_c_241084_grace_tugasakhir.R

class CategoryActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var etName: EditText
    private lateinit var etDesc: EditText
    private lateinit var btnSave: Button
    private lateinit var btnCancelEdit: Button
    private lateinit var lvCategories: ListView

    private var categoryList: List<Category> = emptyList()
    private var editingCategoryId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category)

        dbHelper = DatabaseHelper(this)
        etName = findViewById(R.id.etCategoryName)
        etDesc = findViewById(R.id.etCategoryDesc)
        btnSave = findViewById(R.id.btnSaveCategory)
        btnCancelEdit = findViewById(R.id.btnCancelCategoryEdit)
        lvCategories = findViewById(R.id.lvCategories)

        loadCategories()

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val desc = etDesc.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Nama kategori wajib diisi"
                etName.requestFocus()
                Toast.makeText(this, "Gagal: nama kategori tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (editingCategoryId == null) {
                val ok = dbHelper.insertCategory(name, desc)
                if (ok) {
                    Toast.makeText(this, "Kategori berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                    resetForm()
                    loadCategories()
                } else {
                    Toast.makeText(this, "Gagal menambah kategori (mungkin nama sudah ada)", Toast.LENGTH_SHORT).show()
                }
            } else {
                val id = editingCategoryId!!
                val ok = dbHelper.updateCategory(id, name, desc)
                if (ok) {
                    Toast.makeText(this, "Kategori berhasil diubah", Toast.LENGTH_SHORT).show()
                    resetForm()
                    loadCategories()
                } else {
                    Toast.makeText(this, "Gagal mengubah kategori", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnCancelEdit.setOnClickListener {
            resetForm()
        }

        lvCategories.setOnItemClickListener { _, _, position, _ ->
            val selected = categoryList[position]
            editingCategoryId = selected.id
            etName.setText(selected.name)
            etDesc.setText(selected.description)
            btnSave.text = "Update"
            Toast.makeText(this, "Mode edit: ${selected.name}", Toast.LENGTH_SHORT).show()
        }

        lvCategories.setOnItemLongClickListener { _, _, position, _ ->
            val selected = categoryList[position]
            showDeleteConfirmDialog(selected)
            true
        }
    }

    private fun showDeleteConfirmDialog(category: Category) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Hapus")
            .setMessage("Yakin ingin menghapus kategori \"${category.name}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                val deleted = dbHelper.deleteCategory(category.id)
                if (deleted) {
                    Toast.makeText(this, "Kategori dihapus", Toast.LENGTH_SHORT).show()
                    if (editingCategoryId == category.id) resetForm()
                    loadCategories()
                } else {
                    Toast.makeText(
                        this,
                        "Gagal menghapus: kategori masih dipakai produk",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun resetForm() {
        editingCategoryId = null
        etName.text.clear()
        etDesc.text.clear()
        etName.error = null
        btnSave.text = "Simpan"
    }

    private fun loadCategories() {
        categoryList = dbHelper.getAllCategories()
        val displayItems = categoryList.map { cat ->
            val descText = if (cat.description.isNotBlank()) " — ${cat.description}" else ""
            "${cat.name}$descText"
        }
        lvCategories.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            displayItems
        )
    }
}