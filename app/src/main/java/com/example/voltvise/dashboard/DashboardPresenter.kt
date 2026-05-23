package com.example.voltvise.dashboard
import com.example.voltvise.R
import com.example.voltvise.model.*

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class DashboardPresenter(
    private val view: DashboardContract.View,
    private val context: Context
) : DashboardContract.Presenter {

    private val repository = VoltViseRepository.getInstance(context)

    override fun loadDashboardData() {
        val user = repository.getCurrentUser()
        if (user == null) {
            view.logout()
            return
        }
        view.displayUsername(user.username)
        val projects = repository.getUserProjects(user.username)
        view.displayProjects(projects)
    }

    override fun createNewProject(name: String) {
        val user = repository.getCurrentUser() ?: return
        val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
        val dateString = dateFormat.format(Date())

        val newProject = Project(
            id = UUID.randomUUID().toString(),
            name = name,
            date = dateString
        )

        val projects = repository.getUserProjects(user.username).toMutableList()
        projects.add(newProject)
        repository.saveUserProjects(user.username, projects)

        view.navigateToWorkspace(newProject.id)
    }

    override fun deleteProject(id: String) {
        val user = repository.getCurrentUser() ?: return
        val projects = repository.getUserProjects(user.username).toMutableList()
        val index = projects.indexOfFirst { it.id == id }
        if (index != -1) {
            projects.removeAt(index)
            repository.saveUserProjects(user.username, projects)
            view.displayProjects(projects)
        }
    }

    override fun checkQuickCompatibility(voltage: Double, componentId: String) {
        val user = repository.getCurrentUser() ?: return
        
        // Load combined library
        val presets = ComponentPresets.library
        val custom = repository.getUserCustomComponents(user.username)
        val fullLib = presets + custom
        
        val comp = fullLib.find { it.id == componentId } ?: return

        val status: String
        val details: String
        val colorRes: Int

        when {
            voltage > comp.maxV -> {
                status = "OVERVOLTAGE"
                details = "${String.format(Locale.US, "%.1f", voltage)}V is too high for ${comp.name}. Max safe limit is ${comp.maxV}V."
                colorRes = android.R.color.holo_red_dark
            }
            voltage < comp.minV -> {
                status = "UNDERVOLTAGE"
                details = "${String.format(Locale.US, "%.1f", voltage)}V is insufficient. ${comp.name} needs at least ${comp.minV}V to boot."
                colorRes = android.R.color.holo_orange_dark
            }
            else -> {
                status = "COMPATIBLE"
                details = "${String.format(Locale.US, "%.1f", voltage)}V is safe for ${comp.name} (Limits: ${comp.minV}V - ${comp.maxV}V)."
                colorRes = android.R.color.holo_green_dark
            }
        }

        view.displayQuickCheckerResult(status, details, colorRes)
    }

    override fun onProfileClicked() {
        view.navigateToProfile()
    }

    override fun onLibraryClicked() {
        view.navigateToLibrary()
    }

    override fun onLogoutClicked() {
        repository.setCurrentUser(null)
        view.logout()
    }
}
