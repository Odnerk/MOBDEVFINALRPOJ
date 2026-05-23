package com.example.voltvise.profile
import com.example.voltvise.R
import com.example.voltvise.model.*

interface ProfileContract {
    interface View {
        fun displayUserProfile(user: User)
        fun displayUserStats(projectsCount: Int, customComponentsCount: Int)
        fun goBack()
    }

    interface Presenter {
        fun loadUserProfile()
        fun updateUserExpertise(expertise: String)
        fun onBackClicked()
    }
}
