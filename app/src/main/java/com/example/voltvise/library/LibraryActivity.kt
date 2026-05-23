package com.example.voltvise.library
import com.example.voltvise.R
import com.example.voltvise.model.*
import com.example.voltvise.workspace.WorkspaceActivity

import android.content.Intent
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
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class LibraryActivity : AppCompatActivity(), LibraryContract.View {

    private lateinit var presenter: LibraryContract.Presenter
    private lateinit var etSearch: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var layoutContainer: LinearLayout
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_library)

        presenter = LibraryPresenter(this, this)

        etSearch = findViewById(R.id.edittextSearch)
        spinnerCategory = findViewById(R.id.spinnerCategoryFilter)
        layoutContainer = findViewById(R.id.layoutLibraryContainer)
        tvEmpty = findViewById(R.id.textviewLibraryEmpty)

        // Header controls
        findViewById<Button>(R.id.buttonBack).setOnClickListener {
            presenter.onBackClicked()
        }
        findViewById<Button>(R.id.buttonCreateCustom).setOnClickListener {
            showCreateCustomDialog()
        }

        // Setup Category Filter Dropdown
        val categories = arrayOf("All Categories", "Microcontroller", "Actuator", "Sensor", "LED", "Other")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter

        // Setup listeners
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        triggerFilter()
    }

    private fun setupListeners() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                triggerFilter()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                triggerFilter()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun triggerFilter() {
        val query = etSearch.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()
        presenter.loadLibraryData(query, category)
    }

    override fun displayComponents(components: List<Component>) {
        layoutContainer.removeAllViews()

        if (components.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            return
        }

        tvEmpty.visibility = View.GONE
        val inflater = LayoutInflater.from(this)

        for (comp in components) {
            val itemView = inflater.inflate(R.layout.item_library_component, layoutContainer, false)

            val tvName = itemView.findViewById<TextView>(R.id.textviewCompName)
            val tvCategory = itemView.findViewById<TextView>(R.id.textviewCompCategory)
            val tvDesc = itemView.findViewById<TextView>(R.id.textviewCompDescription)
            val tvMinV = itemView.findViewById<TextView>(R.id.textviewMinVolt)
            val tvMaxV = itemView.findViewById<TextView>(R.id.textviewMaxVolt)
            val tvCurr = itemView.findViewById<TextView>(R.id.textviewTypCurrent)
            val btnAdd = itemView.findViewById<Button>(R.id.buttonAddToProject)
            val btnDelete = itemView.findViewById<ImageButton>(R.id.buttonDeleteCustom)

            tvName.text = comp.name
            tvCategory.text = comp.category.uppercase(Locale.getDefault())
            tvDesc.text = comp.description
            tvMinV.text = "${String.format(Locale.US, "%.1f", comp.minV)}V"
            tvMaxV.text = "${String.format(Locale.US, "%.1f", comp.maxV)}V"
            tvCurr.text = "${comp.current}mA"

            // Enable delete only on custom parts
            if (comp.id.startsWith("custom_")) {
                btnDelete.visibility = View.VISIBLE
                btnDelete.setOnClickListener {
                    showDeleteConfirmDialog(comp)
                }
            } else {
                btnDelete.visibility = View.GONE
            }

            btnAdd.setOnClickListener {
                presenter.addComponentToWorkspace(comp.id)
            }

            layoutContainer.addView(itemView)
        }
    }

    override fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun navigateToWorkspace(projectId: String) {
        val intent = Intent(this, WorkspaceActivity::class.java)
        intent.putExtra("PROJECT_ID", projectId)
        startActivity(intent)
    }

    override fun goBack() {
        finish()
    }

    private fun showDeleteConfirmDialog(comp: Component) {
        AlertDialog.Builder(this)
            .setTitle("Delete Custom Component")
            .setMessage("Are you sure you want to delete \"${comp.name}\" from the Specs Library?")
            .setPositiveButton("Delete") { _, _ ->
                presenter.deleteCustomComponent(comp.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showCreateCustomDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Create Custom Component")

        val view = LayoutInflater.from(this).inflate(R.layout.dialog_create_custom, null)
        val etName = view.findViewById<EditText>(R.id.edittextCustomName)
        val etMinV = view.findViewById<EditText>(R.id.edittextCustomMinV)
        val etMaxV = view.findViewById<EditText>(R.id.edittextCustomMaxV)
        val etCurrent = view.findViewById<EditText>(R.id.edittextCustomCurrent)
        val spinnerCat = view.findViewById<Spinner>(R.id.spinnerCustomCategory)
        val etDesc = view.findViewById<EditText>(R.id.edittextCustomDesc)

        // Setup Category selection options in dialog spinner
        val categories = arrayOf("Microcontroller", "Actuator", "Sensor", "LED", "Other")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCat.adapter = adapter

        builder.setView(view)
        builder.setPositiveButton("Save") { _, _ ->
            val name = etName.text.toString().trim()
            val minVStr = etMinV.text.toString().trim()
            val maxVStr = etMaxV.text.toString().trim()
            val currentStr = etCurrent.text.toString().trim()
            val category = spinnerCat.selectedItem.toString()
            val desc = etDesc.text.toString().trim()

            if (name.isEmpty() || minVStr.isEmpty() || maxVStr.isEmpty() || currentStr.isEmpty()) {
                showToast("All fields are required except description")
                return@setPositiveButton
            }

            try {
                val minV = minVStr.toDouble()
                val maxV = maxVStr.toDouble()
                val current = currentStr.toInt()

                presenter.addCustomComponent(name, minV, maxV, current, category, desc)
            } catch (e: Exception) {
                showToast("Invalid number formats entered")
            }
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }
}
