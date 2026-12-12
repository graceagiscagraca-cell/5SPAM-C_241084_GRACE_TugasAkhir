package com.veltix.a5spam_c_241084_grace_tugasakhir.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.veltix.a5spam_c_241084_grace_tugasakhir.DatabaseHelper
import com.veltix.a5spam_c_241084_grace_tugasakhir.R

class RegisterActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        dbHelper = DatabaseHelper(this)

        val etFullName = findViewById<EditText>(R.id.etFullNameReg)
        val etUsername = findViewById<EditText>(R.id.etUsernameReg)
        val etPassword = findViewById<EditText>(R.id.etPasswordReg)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnBackToLogin = findViewById<Button>(R.id.btnBackToLogin)

        btnRegister.setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString()

            if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
                if (fullName.isEmpty()) etFullName.error = "Nama lengkap wajib diisi"
                if (username.isEmpty()) etUsername.error = "Username wajib diisi"
                if (password.isEmpty()) etPassword.error = "Password wajib diisi"
                Toast.makeText(this, "Pendaftaran gagal: semua field wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 4) {
                etPassword.error = "Password minimal 4 karakter"
                Toast.makeText(this, "Pendaftaran gagal: password minimal 4 karakter", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val success = dbHelper.registerUser(fullName, username, password)
            if (success) {
                Toast.makeText(this, "Registrasi berhasil! Silakan login", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                etUsername.error = "Username sudah digunakan"
                Toast.makeText(this, "Pendaftaran gagal: username sudah terdaftar", Toast.LENGTH_SHORT).show()
            }
        }

        btnBackToLogin.setOnClickListener {
            finish()
        }
    }
}