package com.example.voltvise.workspace
import com.example.voltvise.R
import com.example.voltvise.model.*

interface WorkspaceContract {
    interface View {
        fun displayProjectName(name: String)
        fun displayPowerSource(powerSource: PowerSource)
        fun displayComponents(components: List<Component>)
        fun displayCompatibility(status: String, totalCurrent: Int, statusColorRes: Int)
        fun displaySolutions(alerts: List<WorkspacePresenter.Alert>)
        fun displaySchematic(project: Project, evals: Map<String, String>)
        fun showToast(message: String)
        fun goBack()
    }

    interface Presenter {
        fun loadProject(projectId: String)
        fun updatePowerPreset(preset: String)
        fun updateCustomPower(voltage: Double, current: Double)
        fun addComponent(componentId: String)
        fun removeComponent(componentId: String)
        fun incrementComponentQty(componentId: String)
        fun decrementComponentQty(componentId: String)
        fun saveProject()
        fun onBackClicked()
    }
}
