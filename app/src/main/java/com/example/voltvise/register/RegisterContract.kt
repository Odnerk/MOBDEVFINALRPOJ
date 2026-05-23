package com.example.voltvise.register
import com.example.voltvise.R
import com.example.voltvise.model.*

interface RegisterContract {
    interface View {
        fun onRegistrationSuccess()
        fun onRegistrationError(message: String)
    }

    interface Presenter {
        fun register(username: String, pass: String, rePass: String, expertise: String)
    }
}
