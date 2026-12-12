package com.veltix.a5spam_c_241084_grace_tugasakhir

data class Category(
    val id: Int,
    val name: String,
    val description: String
) {
    override fun toString(): String = name
}

data class Product(
    val id: Int,
    val categoryId: Int,
    val categoryName: String,
    val name: String,
    val price: Int,
    val stock: Int
) {
    override fun toString(): String = "$name (Rp$price | Stok: $stock)"
}

data class TransactionDetail(
    val id: Int,
    val productName: String,
    val categoryName: String,
    val qty: Int,
    val totalPrice: Int,
    val createdAt: String
)