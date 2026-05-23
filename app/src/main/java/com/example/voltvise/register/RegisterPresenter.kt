package com.example.voltvise.register
import com.example.voltvise.R
import com.example.voltvise.model.*

import android.content.Context

class RegisterPresenter(
    private val view: RegisterContract.View,
    private val context: Context
) : RegisterContract.Presenter {

    private val repository = VoltViseRepository.getInstance(context)
    
    override fun register(username: String, pass: String, rePass: String, expertise: String) {
        if (username.trim().isEmpty() || pass.isEmpty()) {
            view.onRegistrationError("Fields cannot be empty")
            return
        }
        
        if (pass != rePass) {
            view.onRegistrationError("Passwords do not match")
            return
        }
        
        val user = User(
            username = username.trim(),
            password = pass,
            expertise = expertise
        )
        
        val success = repository.registerUser(user)
        if (success) {
            view.onRegistrationSuccess()
        } else {
            view.onRegistrationError("Username already exists")
        }
    }
}
