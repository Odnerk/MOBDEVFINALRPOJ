package com.example.voltvise.register
import com.example.voltvise.R
import com.example.voltvise.model.*

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

import android.widget.Spinner
import android.widget.ArrayAdapter

class RegisterActivity : AppCompatActivity(), RegisterContract.View {

    private lateinit var presenter: RegisterContract.Presenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        presenter = RegisterPresenter(this, this)

        val etUsername = findViewById<EditText>(R.id.edittextUsername)
        val etPassword = findViewById<EditText>(R.id.edittextPassword)
        val etRePassword = findViewById<EditText>(R.id.edittextRePassword)
        val spinnerExpertise = findViewById<Spinner>(R.id.spinnerExpertise)
        val btnSubmit = findViewById<Button>(R.id.buttonSubmit)

        // Set up the spinner options
        val expertiseOptions = arrayOf("Beginner", "Advanced")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, expertiseOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerExpertise.adapter = adapter

        btnSubmit.setOnClickListener {
            presenter.register(
                etUsername.text.toString(),
                etPassword.text.toString(),
                etRePassword.text.toString(),
                spinnerExpertise.selectedItem.toString()
            )
        }
    }

    override fun onRegistrationSuccess() {
        Toast.makeText(this, "Account Created!", Toast.LENGTH_SHORT).show()
        finish()
    }

    override fun onRegistrationError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
