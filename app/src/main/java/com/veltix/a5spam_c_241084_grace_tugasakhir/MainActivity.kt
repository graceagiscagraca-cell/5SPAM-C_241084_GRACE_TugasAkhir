package com.veltix.a5spam_c_241084_grace_tugasakhir

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.veltix.a5spam_c_241084_grace_tugasakhir.ui.CategoryActivity
import com.veltix.a5spam_c_241084_grace_tugasakhir.ui.LoginActivity
import com.veltix.a5spam_c_241084_grace_tugasakhir.ui.ProductActivity
import com.veltix.a5spam_c_241084_grace_tugasakhir.ui.TransactionActivity

class MainActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        if (!sessionManager.isLoggedIn()) {
            goToLogin()
            return
        }

        setContentView(R.layout.activity_main)

        val tvWelcomeUser = findViewById<TextView>(R.id.tvWelcomeUser)
        val btnMenuCategory = findViewById<Button>(R.id.btnMenuCategory)
        val btnMenuProduct = findViewById<Button>(R.id.btnMenuProduct)
        val btnMenuTransaction = findViewById<Button>(R.id.btnMenuTransaction)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val fullName = sessionManager.getFullName()
        tvWelcomeUser.text = "Halo, $fullName"

        btnMenuCategory.setOnClickListener {
            startActivity(Intent(this, CategoryActivity::class.java))
        }

        btnMenuProduct.setOnClickListener {
            startActivity(Intent(this, ProductActivity::class.java))
        }

        btnMenuTransaction.setOnClickListener {
            startActivity(Intent(this, TransactionActivity::class.java))
        }

        btnLogout.setOnClickListener {
            sessionManager.logout()
            Toast.makeText(this, "Anda telah logout", Toast.LENGTH_SHORT).show()
            goToLogin()
        }
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}