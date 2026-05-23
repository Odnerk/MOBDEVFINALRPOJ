package com.example.voltvise.login
import com.example.voltvise.R
import com.example.voltvise.model.*

interface LoginContract {
    interface View {
        fun showLoading()
        fun hideLoading()
        fun onLoginSuccess()
        fun onLoginError(message: String)
        fun navigateToRegister()
    }

    interface Presenter {
        fun login(username: String, password: String)
        fun onRegisterClicked()
    }
}
