package com.example.voltvise.dashboard
import com.example.voltvise.R
import com.example.voltvise.model.*
import com.example.voltvise.profile.ProfileActivity
import com.example.voltvise.library.LibraryActivity
import com.example.voltvise.workspace.WorkspaceActivity
import com.example.voltvise.login.MainActivity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.Locale

class DashboardActivity : AppCompatActivity(), DashboardContract.View {

    private lateinit var presenter: DashboardContract.Presenter
    private lateinit var tvWelcome: TextView
    private lateinit var layoutProjectsContainer: LinearLayout
    private lateinit var tvEmptyState: TextView

    // Quick Checker Views
    private lateinit var seekbarQuickVoltage: SeekBar
    private lateinit var tvQuickVoltVal: TextView
    private lateinit var spinnerQuickComponent: Spinner
    private lateinit var layoutQuickResults: View
    private lateinit var tvQuickBadge: TextView
    private lateinit var tvQuickAnalysis: TextView

    // Component dropdown data
    private var componentIdsList = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        presenter = DashboardPresenter(this, this)

        tvWelcome = findViewById(R.id.textviewWelcome)
        layoutProjectsContainer = findViewById(R.id.layoutProjectsContainer)
        tvEmptyState = findViewById(R.id.textviewEmptyState)

        // Setup Header navigation
        findViewById<Button>(R.id.buttonLibrary).setOnClickListener {
            presenter.onLibraryClicked()
        }
        findViewById<Button>(R.id.buttonProfile).setOnClickListener {
            presenter.onProfileClicked()
        }
        findViewById<Button>(R.id.buttonLogout).setOnClickListener {
            presenter.onLogoutClicked()
        }

        // New Project trigger
        findViewById<Button>(R.id.buttonNewProject).setOnClickListener {
            showNewProjectDialog()
        }

        // Initialize Quick Checker
        tvQuickVoltVal = findViewById(R.id.textviewQuickVoltVal)
        seekbarQuickVoltage = findViewById(R.id.seekbarQuickVoltage)
        spinnerQuickComponent = findViewById(R.id.spinnerQuickComponent)
        layoutQuickResults = findViewById(R.id.layoutQuickResults)
        tvQuickBadge = findViewById(R.id.textviewQuickBadge)
        tvQuickAnalysis = findViewById(R.id.textviewQuickAnalysis)

        setupQuickChecker()
    }

    override fun onResume() {
        super.onResume()
        presenter.loadDashboardData()
    }

    override fun displayUsername(username: String) {
        tvWelcome.text = "Welcome back, $username!"
        populateQuickComponentSpinner(username)
    }

    override fun displayProjects(projects: List<Project>) {
        layoutProjectsContainer.removeAllViews()

        if (projects.isEmpty()) {
            tvEmptyState.visibility = View.VISIBLE
            return
        }

        tvEmptyState.visibility = View.GONE
        val inflater = LayoutInflater.from(this)

        for (project in projects) {
            val itemView = inflater.inflate(R.layout.item_project, layoutProjectsContainer, false)

            val tvName = itemView.findViewById<TextView>(R.id.textviewProjectName)
            val tvDate = itemView.findViewById<TextView>(R.id.textviewProjectDate)
            val tvSummary = itemView.findViewById<TextView>(R.id.textviewProjectSummary)
            val tvStats = itemView.findViewById<TextView>(R.id.textviewProjectStats)
            val btnDelete = itemView.findViewById<ImageButton>(R.id.buttonDeleteProject)

            tvName.text = project.name
            tvDate.text = "Created on ${project.date}"
            
            val pSource = project.powerSource
            tvSummary.text = "Power: ${String.format(Locale.US, "%.1f", pSource.voltage)}V @ ${String.format(Locale.US, "%.1f", pSource.maxCurrent)}A"

            // Count components qty
            val totalParts = project.components.sumOf { it.qty }
            val totalLoad = project.components.sumOf { it.current * it.qty }
            tvStats.text = "$totalParts components | ${totalLoad}mA load"

            // Card click listener
            itemView.setOnClickListener {
                navigateToWorkspace(project.id)
            }

            // Delete click listener
            btnDelete.setOnClickListener {
                showDeleteConfirmDialog(project)
            }

            layoutProjectsContainer.addView(itemView)
        }
    }

    override fun displayQuickCheckerResult(status: String, details: String, statusColorRes: Int) {
        tvQuickBadge.text = status
        tvQuickAnalysis.text = details

        val color = ContextCompat.getColor(this, statusColorRes)
        tvQuickBadge.setTextColor(color)

        // Set card background colors based on state
        when (statusColorRes) {
            android.R.color.holo_red_dark -> {
                layoutQuickResults.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_red_light))
            }
            android.R.color.holo_orange_dark -> {
                layoutQuickResults.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_orange_light))
            }
            else -> {
                layoutQuickResults.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_green_light))
            }
        }
    }

    override fun navigateToProfile() {
        startActivity(Intent(this, ProfileActivity::class.java))
    }

    override fun navigateToWorkspace(projectId: String?) {
        val intent = Intent(this, WorkspaceActivity::class.java)
        if (projectId != null) {
            intent.putExtra("PROJECT_ID", projectId)
        }
        startActivity(intent)
    }

    override fun navigateToLibrary() {
        startActivity(Intent(this, LibraryActivity::class.java))
    }

    override fun logout() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun showNewProjectDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Create New Project Board")

        val input = EditText(this)
        input.hint = "e.g., Mochi Bot v1, LED Matrix"
        input.setSingleLine()
        builder.setView(input)

        builder.setPositiveButton("Create") { _, _ ->
            val name = input.text.toString().trim()
            if (name.isNotEmpty()) {
                presenter.createNewProject(name)
            } else {
                Toast.makeText(this, "Project name cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    private fun showDeleteConfirmDialog(project: Project) {
        AlertDialog.Builder(this)
            .setTitle("Delete Project")
            .setMessage("Are you sure you want to delete \"${project.name}\"?")
            .setPositiveButton("Delete") { _, _ ->
                presenter.deleteProject(project.id)
                Toast.makeText(this, "Project deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupQuickChecker() {
        seekbarQuickVoltage.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                // Progress max is 230: 0 -> 1.0V, 230 -> 24.0V
                val voltage = 1.0 + (progress / 10.0)
                tvQuickVoltVal.text = String.format(Locale.US, "%.1fV", voltage)
                runQuickCheckerCalculation()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        spinnerQuickComponent.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                runQuickCheckerCalculation()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun populateQuickComponentSpinner(username: String) {
        val repo = VoltViseRepository.getInstance(this)
        val presets = ComponentPresets.library
        val custom = repo.getUserCustomComponents(username)
        val fullLib = presets + custom

        componentIdsList.clear()
        val displayNames = ArrayList<String>()

        for (comp in fullLib) {
            componentIdsList.add(comp.id)
            displayNames.add("${comp.name} (${String.format(Locale.US, "%.1f", comp.minV)}V-${String.format(Locale.US, "%.1f", comp.maxV)}V)")
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, displayNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerQuickComponent.adapter = adapter
    }

    private fun runQuickCheckerCalculation() {
        if (componentIdsList.isEmpty() || spinnerQuickComponent.selectedItemPosition == -1) return
        val progress = seekbarQuickVoltage.progress
        val voltage = 1.0 + (progress / 10.0)
        val selectedCompId = componentIdsList[spinnerQuickComponent.selectedItemPosition]
        presenter.checkQuickCompatibility(voltage, selectedCompId)
    }
}
