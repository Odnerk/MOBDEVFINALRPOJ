package com.example.voltvise.profile
import com.example.voltvise.R
import com.example.voltvise.model.*

import android.content.Context

class ProfilePresenter(
    private val view: ProfileContract.View,
    private val context: Context
) : ProfileContract.Presenter {

    private val repository = VoltViseRepository.getInstance(context)

    override fun loadUserProfile() {
        val user = repository.getCurrentUser()
        if (user != null) {
            view.displayUserProfile(user)
            val projects = repository.getUserProjects(user.username)
            val customComps = repository.getUserCustomComponents(user.username)
            view.displayUserStats(projects.size, customComps.size)
        }
    }

    override fun updateUserExpertise(expertise: String) {
        val user = repository.getCurrentUser() ?: return
        repository.updateUserExpertise(user.username, expertise)
        // Reload to update stats
        loadUserProfile()
    }

    override fun onBackClicked() {
        view.goBack()
    }
}
