package com.example.projek_rafiraka

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.projek_rafiraka.databinding.ActivityHalamanLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHalamanLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHalamanLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sharedPref = getSharedPreferences("user_pref", Context.MODE_PRIVATE)

        binding.btnlogin.setOnClickListener {
            val username = binding.edtUsername.text.toString().trim()
            val password = binding.edtPassword.text.toString()

            if (username.isNotEmpty() && username == password) {
                val editor = sharedPref.edit()
                // Menggunakan key "isLoggedIn" agar sesuai dengan SplashActivity
                editor.putBoolean("isLoggedIn", true)
                editor.putString("username", username)
                editor.apply()

                // Diarahkan ke BaseActivity (bukan MainActivity lagi)
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("nama", username)
                startActivity(intent)
                finish()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("Login Gagal")
                    .setMessage("Silahkan coba lagi")
                    .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                    .show()
            }
        }
    }
}