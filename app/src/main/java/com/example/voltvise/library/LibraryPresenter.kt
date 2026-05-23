package com.example.voltvise.library
import com.example.voltvise.R
import com.example.voltvise.model.*

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class LibraryPresenter(
    private val view: LibraryContract.View,
    private val context: Context
) : LibraryContract.Presenter {

    private val repository = VoltViseRepository.getInstance(context)

    override fun loadLibraryData(query: String, category: String) {
        val user = repository.getCurrentUser() ?: return
        val presets = ComponentPresets.library
        val custom = repository.getUserCustomComponents(user.username)
        val fullLib = presets + custom

        val filtered = fullLib.filter { comp ->
            val matchesQuery = comp.name.contains(query, ignoreCase = true) ||
                    comp.description.contains(query, ignoreCase = true) ||
                    comp.category.contains(query, ignoreCase = true)
            
            val matchesCategory = category.equals("All", ignoreCase = true) ||
                    category.equals("All Categories", ignoreCase = true) ||
                    comp.category.equals(category, ignoreCase = true)

            matchesQuery && matchesCategory
        }

        view.displayComponents(filtered)
    }

    override fun addCustomComponent(
        name: String,
        minV: Double,
        maxV: Double,
        current: Int,
        category: String,
        description: String
    ) {
        val user = repository.getCurrentUser() ?: return

        if (name.trim().isEmpty()) {
            view.showToast("Component name cannot be empty")
            return
        }

        if (minV > maxV) {
            view.showToast("Min operating voltage cannot exceed Max operating voltage")
            return
        }

        val newComp = Component(
            id = "custom_" + UUID.randomUUID().toString(),
            name = name.trim(),
            category = category.lowercase(Locale.getDefault()),
            minV = minV,
            maxV = maxV,
            current = current,
            qty = 1,
            description = description.trim()
        )

        val customComps = repository.getUserCustomComponents(user.username).toMutableList()
        customComps.add(newComp)
        repository.saveUserCustomComponents(user.username, customComps)

        view.showToast("Custom component saved to Specs Library")
        loadLibraryData("", "All")
    }

    override fun deleteCustomComponent(id: String) {
        val user = repository.getCurrentUser() ?: return
        val customComps = repository.getUserCustomComponents(user.username).toMutableList()
        val index = customComps.indexOfFirst { it.id == id }
        if (index != -1) {
            customComps.removeAt(index)
            repository.saveUserCustomComponents(user.username, customComps)
            view.showToast("Custom component deleted")
            loadLibraryData("", "All")
        }
    }

    override fun addComponentToWorkspace(componentId: String) {
        val user = repository.getCurrentUser() ?: return
        val presets = ComponentPresets.library
        val custom = repository.getUserCustomComponents(user.username)
        val fullLib = presets + custom
        val comp = fullLib.find { it.id == componentId } ?: return

        val projects = repository.getUserProjects(user.username).toMutableList()
        val lastProject = projects.lastOrNull()

        if (lastProject == null) {
            // Create a new board since none exist
            val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
            val dateString = dateFormat.format(Date())
            val newProj = Project(
                id = UUID.randomUUID().toString(),
                name = "Quick Board - ${comp.name}",
                date = dateString
            )
            newProj.components.add(comp.copy(qty = 1))
            projects.add(newProj)
            repository.saveUserProjects(user.username, projects)
            view.showToast("Created new board: \"${newProj.name}\"")
            view.navigateToWorkspace(newProj.id)
        } else {
            // Add component to last active board
            val existing = lastProject.components.find { it.id == componentId }
            if (existing != null) {
                existing.qty++
            } else {
                lastProject.components.add(comp.copy(qty = 1))
            }
            repository.saveUserProjects(user.username, projects)
            view.showToast("Added ${comp.name} to \"${lastProject.name}\"")
            view.navigateToWorkspace(lastProject.id)
        }
    }

    override fun onBackClicked() {
        view.goBack()
    }
}
