package com.example.voltvise.dashboard
import com.example.voltvise.R
import com.example.voltvise.model.*

interface DashboardContract {
    interface View {
        fun displayUsername(username: String)
        fun displayProjects(projects: List<Project>)
        fun displayQuickCheckerResult(status: String, details: String, statusColorRes: Int)
        fun navigateToProfile()
        fun navigateToWorkspace(projectId: String?)
        fun navigateToLibrary()
        fun logout()
    }

    interface Presenter {
        fun loadDashboardData()
        fun createNewProject(name: String)
        fun deleteProject(id: String)
        fun checkQuickCompatibility(voltage: Double, componentId: String)
        fun onProfileClicked()
        fun onLibraryClicked()
        fun onLogoutClicked()
    }
}
