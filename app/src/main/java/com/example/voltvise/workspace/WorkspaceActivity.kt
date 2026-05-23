package com.example.voltvise.workspace
import com.example.voltvise.R
import com.example.voltvise.model.*

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.Locale

class WorkspaceActivity : AppCompatActivity(), WorkspaceContract.View {

    private lateinit var presenter: WorkspaceContract.Presenter
    
    // UI elements
    private lateinit var tvProjectName: TextView
    private lateinit var btnSaveBoard: Button
    private lateinit var tvStatus: TextView
    private lateinit var tvLoad: TextView
    private lateinit var schematicCanvas: SchematicView
    
    private lateinit var spinnerPowerPreset: Spinner
    private lateinit var layoutCustomPower: View
    private lateinit var etCustomVolt: EditText
    private lateinit var etCustomCurrent: EditText
    
    private lateinit var spinnerComponentAdder: Spinner
    private lateinit var layoutAddedComponents: LinearLayout
    private lateinit var layoutSolutions: LinearLayout

    private var componentIdsList = ArrayList<String>()
    
    // Flags to prevent recursive callbacks
    private var isUpdatingPowerPreset = false
    private var isUpdatingCustomInputs = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workspace)

        presenter = WorkspacePresenter(this, this)

        // Bind standard views
        tvProjectName = findViewById(R.id.textviewWorkspaceName)
        btnSaveBoard = findViewById(R.id.buttonSaveBoard)
        tvStatus = findViewById(R.id.textviewWorkspaceStatus)
        tvLoad = findViewById(R.id.textviewWorkspaceLoad)
        schematicCanvas = findViewById(R.id.schematicCanvas)
        
        spinnerPowerPreset = findViewById(R.id.spinnerPowerPreset)
        layoutCustomPower = findViewById(R.id.layoutCustomPower)
        etCustomVolt = findViewById(R.id.edittextCustomVolt)
        etCustomCurrent = findViewById(R.id.edittextCustomCurrent)
        
        spinnerComponentAdder = findViewById(R.id.spinnerComponentAdder)
        layoutAddedComponents = findViewById(R.id.layoutAddedComponents)
        layoutSolutions = findViewById(R.id.layoutSolutionsContainer)

        // Navigation
        findViewById<Button>(R.id.buttonWorkspaceBack).setOnClickListener {
            presenter.onBackClicked()
        }

        btnSaveBoard.setOnClickListener {
            presenter.saveProject()
        }

        setupPowerSelectors()
        setupComponentAdder()

        // Load project from intent
        val projectId = intent.getStringExtra("PROJECT_ID")
        if (projectId != null) {
            presenter.loadProject(projectId)
        } else {
            showToast("Error loading project ID")
            finish()
        }
    }

    private fun setupPowerSelectors() {
        val presets = arrayOf(
            "5V USB Power (5V, 2A)",
            "9V Battery (9V, 0.5A)",
            "3.7V Li-ion Battery (3.7V, 1.5A)",
            "12V DC Adapter (12V, 3A)",
            "Custom Power Supply"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, presets)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPowerPreset.adapter = adapter

        spinnerPowerPreset.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (isUpdatingPowerPreset) return
                
                val presetKey = when (position) {
                    0 -> "5v_usb"
                    1 -> "9v_alkaline"
                    2 -> "3v7_liion"
                    3 -> "12v_adapter"
                    else -> "custom"
                }

                if (presetKey == "custom") {
                    layoutCustomPower.visibility = View.VISIBLE
                } else {
                    layoutCustomPower.visibility = View.GONE
                }

                presenter.updatePowerPreset(presetKey)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val customPowerWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isUpdatingCustomInputs) return
                
                try {
                    val volt = etCustomVolt.text.toString().trim().toDouble()
                    val curr = etCustomCurrent.text.toString().trim().toDouble()
                    presenter.updateCustomPower(volt, curr)
                } catch (e: Exception) {
                    // Ignore transient typing formatting errors
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        etCustomVolt.addTextChangedListener(customPowerWatcher)
        etCustomCurrent.addTextChangedListener(customPowerWatcher)
    }

    private fun setupComponentAdder() {
        val user = VoltViseRepository.getInstance(this).getCurrentUser() ?: return
        val presets = ComponentPresets.library
        val custom = VoltViseRepository.getInstance(this).getUserCustomComponents(user.username)
        val fullLib = presets + custom

        componentIdsList.clear()
        val displayNames = ArrayList<String>()

        for (comp in fullLib) {
            componentIdsList.add(comp.id)
            displayNames.add("${comp.name} (${String.format(Locale.US, "%.1f", comp.minV)}V-${String.format(Locale.US, "%.1f", comp.maxV)}V, ${comp.current}mA)")
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, displayNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerComponentAdder.adapter = adapter

        findViewById<Button>(R.id.buttonAddComponent).setOnClickListener {
            if (componentIdsList.isNotEmpty() && spinnerComponentAdder.selectedItemPosition != -1) {
                val compId = componentIdsList[spinnerComponentAdder.selectedItemPosition]
                presenter.addComponent(compId)
            }
        }
    }

    override fun displayProjectName(name: String) {
        tvProjectName.text = name
    }

    override fun displayPowerSource(powerSource: PowerSource) {
        isUpdatingPowerPreset = true
        isUpdatingCustomInputs = true

        val presetIndex = when {
            powerSource.isCustom -> 4
            powerSource.voltage == 5.0 && powerSource.maxCurrent == 2.0 -> 0
            powerSource.voltage == 9.0 && powerSource.maxCurrent == 0.5 -> 1
            powerSource.voltage == 3.7 && powerSource.maxCurrent == 1.5 -> 2
            powerSource.voltage == 12.0 && powerSource.maxCurrent == 3.0 -> 3
            else -> 4 // Custom fallback
        }

        if (spinnerPowerPreset.selectedItemPosition != presetIndex) {
            spinnerPowerPreset.setSelection(presetIndex)
        }

        if (powerSource.isCustom) {
            layoutCustomPower.visibility = View.VISIBLE
            val currentVolt = etCustomVolt.text.toString().trim().toDoubleOrNull()
            if (currentVolt == null || currentVolt != powerSource.voltage) {
                etCustomVolt.setText(powerSource.voltage.toString())
                etCustomVolt.setSelection(etCustomVolt.text.length)
            }
            val currentCurrent = etCustomCurrent.text.toString().trim().toDoubleOrNull()
            if (currentCurrent == null || currentCurrent != powerSource.maxCurrent) {
                etCustomCurrent.setText(powerSource.maxCurrent.toString())
                etCustomCurrent.setSelection(etCustomCurrent.text.length)
            }
        } else {
            layoutCustomPower.visibility = View.GONE
        }

        isUpdatingPowerPreset = false
        isUpdatingCustomInputs = false
    }

    override fun displayComponents(components: List<Component>) {
        layoutAddedComponents.removeAllViews()

        if (components.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "No components added yet. Add items above."
                setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray))
                setPadding(0, 16, 0, 16)
            }
            layoutAddedComponents.addView(emptyTv)
            return
        }

        val inflater = LayoutInflater.from(this)

        for (comp in components) {
            val itemView = inflater.inflate(R.layout.item_added_component, layoutAddedComponents, false)
            
            val tvName = itemView.findViewById<TextView>(R.id.textviewAddedName)
            val tvSpecs = itemView.findViewById<TextView>(R.id.textviewAddedSpecs)
            val tvQty = itemView.findViewById<TextView>(R.id.textviewQty)
            val btnMinus = itemView.findViewById<Button>(R.id.buttonQtyMinus)
            val btnPlus = itemView.findViewById<Button>(R.id.buttonQtyPlus)
            val btnDelete = itemView.findViewById<ImageButton>(R.id.buttonDeleteAdded)

            tvName.text = comp.name
            tvSpecs.text = "${String.format(Locale.US, "%.1f", comp.minV)}V-${String.format(Locale.US, "%.1f", comp.maxV)}V | ${comp.current}mA"
            tvQty.text = "${comp.qty}x"

            btnMinus.setOnClickListener {
                presenter.decrementComponentQty(comp.id)
            }

            btnPlus.setOnClickListener {
                presenter.incrementComponentQty(comp.id)
            }

            btnDelete.setOnClickListener {
                presenter.removeComponent(comp.id)
            }

            layoutAddedComponents.addView(itemView)
        }
    }

    override fun displayCompatibility(status: String, totalCurrent: Int, statusColorRes: Int) {
        tvStatus.text = status
        val color = ContextCompat.getColor(this, statusColorRes)
        tvStatus.setBackgroundColor(color)
        tvLoad.text = "Total Load: ${totalCurrent}mA"
    }

    override fun displaySolutions(alerts: List<WorkspacePresenter.Alert>) {
        layoutSolutions.removeAllViews()

        if (alerts.isEmpty()) {
            val successView = LayoutInflater.from(this).inflate(R.layout.item_solution_alert, layoutSolutions, false)
            val card = successView.findViewById<LinearLayout>(R.id.layoutAlertCard)
            val title = successView.findViewById<TextView>(R.id.textviewAlertTitle)
            val desc = successView.findViewById<TextView>(R.id.textviewAlertDescription)

            card.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_green_light))
            title.text = "Circuit Safe & Compatible"
            title.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
            desc.text = "No electric hazards flagged. Layout matches operational limits."
            
            layoutSolutions.addView(successView)
            return
        }

        val inflater = LayoutInflater.from(this)

        for (alert in alerts) {
            val alertView = inflater.inflate(R.layout.item_solution_alert, layoutSolutions, false)
            val card = alertView.findViewById<LinearLayout>(R.id.layoutAlertCard)
            val title = alertView.findViewById<TextView>(R.id.textviewAlertTitle)
            val desc = alertView.findViewById<TextView>(R.id.textviewAlertDescription)
            val mathBox = alertView.findViewById<View>(R.id.layoutMathBox)
            val mathFormula = alertView.findViewById<TextView>(R.id.textviewMathFormula)

            title.text = alert.title
            desc.text = alert.text

            val isDanger = alert.type == "danger"
            val titleColor = ContextCompat.getColor(this, if (isDanger) android.R.color.holo_red_dark else android.R.color.holo_orange_dark)
            val bgColor = ContextCompat.getColor(this, if (isDanger) android.R.color.holo_red_light else android.R.color.holo_orange_light)

            card.setBackgroundColor(bgColor)
            title.setTextColor(titleColor)

            if (alert.math.isNotEmpty()) {
                mathBox.visibility = View.VISIBLE
                // Replace LaTeX formatting like \\ with newlines for plain rendering
                mathFormula.text = alert.math.replace("\\\\", "\n").replace("\\rightarrow", " -> ").replace("\\text", "").replace("{", "").replace("}", "")
            } else {
                mathBox.visibility = View.GONE
            }

            layoutSolutions.addView(alertView)
        }
    }

    override fun displaySchematic(project: Project, evals: Map<String, String>) {
        schematicCanvas.setProjectData(project, evals)
    }

    override fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun goBack() {
        finish()
    }
}
