package com.example.voltvise.login
import com.example.voltvise.R
import com.example.voltvise.model.*
import com.example.voltvise.dashboard.DashboardActivity
import com.example.voltvise.register.RegisterActivity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(), LoginContract.View {

    private lateinit var presenter: LoginContract.Presenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Session check for auto-login
        val repository = VoltViseRepository.getInstance(this)
        if (repository.getCurrentUser() != null) {
            onLoginSuccess()
            return
        }

        setContentView(R.layout.activity_login)

        presenter = LoginPresenter(this, this)

        val etUsername = findViewById<EditText>(R.id.edittextUsername)
        val etPassword = findViewById<EditText>(R.id.edittextPassword)
        val btnLogin = findViewById<Button>(R.id.buttonLogin)
        val tvRegister = findViewById<TextView>(R.id.textviewRegisterLink)

        btnLogin.setOnClickListener {
            presenter.login(etUsername.text.toString(), etPassword.text.toString())
        }

        tvRegister.setOnClickListener {
            presenter.onRegisterClicked()
        }
    }

    override fun showLoading() {
        // Implementation for showing loading
    }

    override fun hideLoading() {
        // Implementation for hiding loading
    }

    override fun onLoginSuccess() {
        val intent = Intent(this, DashboardActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onLoginError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun navigateToRegister() {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }
}
