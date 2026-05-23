package com.example.voltvise.login
import com.example.voltvise.R
import com.example.voltvise.model.*

import android.content.Context

class LoginPresenter(
    private val view: LoginContract.View,
    private val context: Context
) : LoginContract.Presenter {

    private val repository = VoltViseRepository.getInstance(context)
    
    override fun login(username: String, password: String) {
        view.showLoading()
        if (username.trim().isNotEmpty() && password.isNotEmpty()) {
            val user = repository.authenticateUser(username.trim(), password)
            view.hideLoading()
            if (user != null) {
                repository.setCurrentUser(user.username)
                view.onLoginSuccess()
            } else {
                view.onLoginError("Invalid username or password")
            }
        } else {
            view.hideLoading()
            view.onLoginError("Please enter both username and password")
        }
    }

    override fun onRegisterClicked() {
        view.navigateToRegister()
    }
}
