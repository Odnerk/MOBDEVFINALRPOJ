package com.example.voltvise.library
import com.example.voltvise.R
import com.example.voltvise.model.*

interface LibraryContract {
    interface View {
        fun displayComponents(components: List<Component>)
        fun showToast(message: String)
        fun navigateToWorkspace(projectId: String)
        fun goBack()
    }

    interface Presenter {
        fun loadLibraryData(query: String, category: String)
        fun addCustomComponent(name: String, minV: Double, maxV: Double, current: Int, category: String, description: String)
        fun deleteCustomComponent(id: String)
        fun addComponentToWorkspace(componentId: String)
        fun onBackClicked()
    }
}
