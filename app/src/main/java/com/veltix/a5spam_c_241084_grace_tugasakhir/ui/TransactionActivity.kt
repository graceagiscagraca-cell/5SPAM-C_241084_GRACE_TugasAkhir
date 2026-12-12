package com.veltix.a5spam_c_241084_grace_tugasakhir.ui

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.veltix.a5spam_c_241084_grace_tugasakhir.DatabaseHelper
import com.veltix.a5spam_c_241084_grace_tugasakhir.Product
import com.veltix.a5spam_c_241084_grace_tugasakhir.R
import com.veltix.a5spam_c_241084_grace_tugasakhir.SessionManager
import com.veltix.a5spam_c_241084_grace_tugasakhir.TransactionDetail

class TransactionActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var spProduct: Spinner
    private lateinit var tvProductInfo: TextView
    private lateinit var etQty: EditText
    private lateinit var btnProcess: Button
    private lateinit var lvTransactions: ListView

    private var productList: List<Product> = emptyList()
    private var transactionList: List<TransactionDetail> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaction)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        spProduct = findViewById(R.id.spTransactionProduct)
        tvProductInfo = findViewById(R.id.tvSelectedProductInfo)
        etQty = findViewById(R.id.etTransactionQty)
        btnProcess = findViewById(R.id.btnProcessTransaction)
        lvTransactions = findViewById(R.id.lvTransactions)

        loadProductsIntoSpinner()
        loadTransactionHistory()

        spProduct.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                updateSelectedProductInfo(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                tvProductInfo.text = "Harga: - | Stok: -"
            }
        }

        btnProcess.setOnClickListener {
            if (productList.isEmpty()) {
                Toast.makeText(this, "Belum ada produk tersedia", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val qtyText = etQty.text.toString().trim()
            val qty = qtyText.toIntOrNull()
            if (qty == null || qty <= 0) {
                etQty.error = "Jumlah beli harus lebih dari 0"
                etQty.requestFocus()
                Toast.makeText(this, "Gagal: masukkan jumlah beli yang valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedIndex = spProduct.selectedItemPosition
            val selectedProduct = productList[selectedIndex]

            if (qty > selectedProduct.stock) {
                etQty.error = "Stok tidak cukup (tersedia: ${selectedProduct.stock})"
                etQty.requestFocus()
                Toast.makeText(
                    this,
                    "Gagal: stok ${selectedProduct.name} hanya tersisa ${selectedProduct.stock}",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val userId = sessionManager.getUserId()
            val success = dbHelper.insertTransaction(
                productId = selectedProduct.id,
                userId = userId,
                qty = qty,
                unitPrice = selectedProduct.price
            )

            if (success) {
                val total = qty * selectedProduct.price
                Toast.makeText(
                    this,
                    "Transaksi berhasil! Total: Rp$total",
                    Toast.LENGTH_SHORT
                ).show()
                etQty.text.clear()
                etQty.error = null
                loadProductsIntoSpinner()
                if (selectedIndex < productList.size) {
                    spProduct.setSelection(selectedIndex)
                    updateSelectedProductInfo(selectedIndex)
                }
                loadTransactionHistory()
            } else {
                Toast.makeText(this, "Gagal memproses transaksi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadProductsIntoSpinner()
        loadTransactionHistory()
    }

    private fun loadProductsIntoSpinner() {
        productList = dbHelper.getAllProducts()
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            productList.map { "${it.name} (${it.categoryName})" }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spProduct.adapter = adapter
        if (productList.isNotEmpty()) {
            updateSelectedProductInfo(spProduct.selectedItemPosition)
        } else {
            tvProductInfo.text = "Harga: - | Stok: -"
        }
    }

    private fun updateSelectedProductInfo(position: Int) {
        if (position in productList.indices) {
            val p = productList[position]
            tvProductInfo.text = "Harga: Rp${p.price} | Stok: ${p.stock}"
        } else {
            tvProductInfo.text = "Harga: - | Stok: -"
        }
    }

    private fun loadTransactionHistory() {
        transactionList = dbHelper.getTransactionDetails()
        val items = transactionList.map { trx ->
            "#${trx.id} ${trx.productName} [${trx.categoryName}] x${trx.qty} = Rp${trx.totalPrice} (${trx.createdAt})"
        }
        lvTransactions.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            items
        )
    }
}