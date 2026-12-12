package com.veltix.a5spam_c_241084_grace_tugasakhir.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.veltix.a5spam_c_241084_grace_tugasakhir.Category
import com.veltix.a5spam_c_241084_grace_tugasakhir.DatabaseHelper
import com.veltix.a5spam_c_241084_grace_tugasakhir.Product
import com.veltix.a5spam_c_241084_grace_tugasakhir.R

class ProductActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var spCategory: Spinner
    private lateinit var etName: EditText
    private lateinit var etPrice: EditText
    private lateinit var etStock: EditText
    private lateinit var btnSave: Button
    private lateinit var btnCancelEdit: Button
    private lateinit var lvProducts: ListView

    private var categoryList: List<Category> = emptyList()
    private var productList: List<Product> = emptyList()
    private var editingProductId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product)

        dbHelper = DatabaseHelper(this)
        spCategory = findViewById(R.id.spProductCategory)
        etName = findViewById(R.id.etProductName)
        etPrice = findViewById(R.id.etProductPrice)
        etStock = findViewById(R.id.etProductStock)
        btnSave = findViewById(R.id.btnSaveProduct)
        btnCancelEdit = findViewById(R.id.btnCancelProductEdit)
        lvProducts = findViewById(R.id.lvProducts)

        loadCategoriesIntoSpinner()
        loadProducts()

        btnSave.setOnClickListener {
            if (categoryList.isEmpty()) {
                Toast.makeText(this, "Tambahkan kategori terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val name = etName.text.toString().trim()
            val priceText = etPrice.text.toString().trim()
            val stockText = etStock.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Nama produk wajib diisi"
                etName.requestFocus()
                 Toast.makeText(this, "Gagal: nama produk tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceText.toIntOrNull()
            if (price == null || price <= 0) {
                etPrice.error = "Harga harus lebih dari 0"
                etPrice.requestFocus()
                Toast.makeText(this, "Gagal: masukkan harga yang valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val stock = stockText.toIntOrNull()
            if (stock == null || stock < 0) {
                etStock.error = "Stok tidak boleh negatif"
                etStock.requestFocus()
                Toast.makeText(this, "Gagal: masukkan stok yang valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedCategory = categoryList[spCategory.selectedItemPosition]

            if (editingProductId == null) {
                val ok = dbHelper.insertProduct(selectedCategory.id, name, price, stock)
                if (ok) {
                    Toast.makeText(this, "Produk berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                    resetForm()
                    loadProducts()
                } else {
                    Toast.makeText(this, "Gagal menambah produk", Toast.LENGTH_SHORT).show()
                }
            } else {
                val id = editingProductId!!
                val ok = dbHelper.updateProduct(id, selectedCategory.id, name, price, stock)
                if (ok) {
                    Toast.makeText(this, "Produk berhasil diubah", Toast.LENGTH_SHORT).show()
                    resetForm()
                    loadProducts()
                } else {
                    Toast.makeText(this, "Gagal mengubah produk", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnCancelEdit.setOnClickListener {
            resetForm()
        }

        lvProducts.setOnItemClickListener { _, _, position, _ ->
            val selected = productList[position]
            editingProductId = selected.id
            etName.setText(selected.name)
            etPrice.setText(selected.price.toString())
            etStock.setText(selected.stock.toString())
            btnSave.text = "Update"

            val catIndex = categoryList.indexOfFirst { it.id == selected.categoryId }
            if (catIndex >= 0) {
                spCategory.setSelection(catIndex)
            }
            Toast.makeText(this, "Mode edit: ${selected.name}", Toast.LENGTH_SHORT).show()
        }

        lvProducts.setOnItemLongClickListener { _, _, position, _ ->
            val selected = productList[position]
            showDeleteConfirmDialog(selected)
            true
        }
    }

    override fun onResume() {
        super.onResume()
        loadCategoriesIntoSpinner()
        loadProducts()
    }

    private fun loadCategoriesIntoSpinner() {
        categoryList = dbHelper.getAllCategories()
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categoryList.map { it.name }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spCategory.adapter = adapter
    }

    private fun showDeleteConfirmDialog(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Hapus")
            .setMessage("Yakin ingin menghapus produk \"${product.name}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                val deleted = dbHelper.deleteProduct(product.id)
                if (deleted) {
                    Toast.makeText(this, "Produk dihapus", Toast.LENGTH_SHORT).show()
                    if (editingProductId == product.id) resetForm()
                    loadProducts()
                } else {
                    Toast.makeText(
                        this,
                        "Gagal menghapus: produk sudah tercatat di transaksi",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun resetForm() {
        editingProductId = null
        etName.text.clear()
        etPrice.text.clear()
        etStock.text.clear()
        etName.error = null
        etPrice.error = null
        etStock.error = null
        btnSave.text = "Simpan"
        if (categoryList.isNotEmpty()) {
            spCategory.setSelection(0)
        }
    }

    private fun loadProducts() {
        productList = dbHelper.getAllProducts()
        val items = productList.map { p ->
            "${p.name} [${p.categoryName}] — Rp${p.price} (Stok: ${p.stock})"
        }
        lvProducts.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            items
        )
    }
}