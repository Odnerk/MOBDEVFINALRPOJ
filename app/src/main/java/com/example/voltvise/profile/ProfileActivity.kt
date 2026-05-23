package com.example.voltvise.profile
import com.example.voltvise.R
import com.example.voltvise.model.*
import com.example.voltvise.login.MainActivity

import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity(), ProfileContract.View {

    private lateinit var presenter: ProfileContract.Presenter
    private lateinit var tvUsername: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvProjectsCount: TextView
    private lateinit var tvCustomPartsCount: TextView
    private lateinit var rgExpertise: RadioGroup
    private lateinit var rbBeginner: RadioButton
    private lateinit var rbAdvanced: RadioButton

    private var isUpdatingUi = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        presenter = ProfilePresenter(this, this)

        tvUsername = findViewById(R.id.textviewUsername)
        tvEmail = findViewById(R.id.textviewEmail)
        tvProjectsCount = findViewById(R.id.textviewProjectsCount)
        tvCustomPartsCount = findViewById(R.id.textviewCustomPartsCount)
        rgExpertise = findViewById(R.id.radiogroupExpertise)
        rbBeginner = findViewById(R.id.radioExpertiseBeginner)
        rbAdvanced = findViewById(R.id.radioExpertiseAdvanced)

        findViewById<Button>(R.id.buttonBackToDashboard).setOnClickListener {
            presenter.onBackClicked()
        }

        // Expertise listener
        rgExpertise.setOnCheckedChangeListener { _, checkedId ->
            if (!isUpdatingUi) {
                val selectedExpertise = if (checkedId == R.id.radioExpertiseBeginner) "Beginner" else "Advanced"
                presenter.updateUserExpertise(selectedExpertise)
                Toast.makeText(this, "Expertise level set to $selectedExpertise", Toast.LENGTH_SHORT).show()
            }
        }

        presenter.loadUserProfile()
    }

    override fun displayUserProfile(user: User) {
        // Prevent trigger during setChecked
        isUpdatingUi = true
        
        tvUsername.text = "Username: @${user.username}"
        if (user.email.isNotEmpty()) {
            tvEmail.text = "Email: ${user.email}"
        } else {
            tvEmail.text = "Account: Local Device Member"
        }

        if (user.expertise == "Advanced") {
            rbAdvanced.isChecked = true
        } else {
            rbBeginner.isChecked = true
        }
        
        isUpdatingUi = false
    }

    override fun displayUserStats(projectsCount: Int, customComponentsCount: Int) {
        tvProjectsCount.text = projectsCount.toString()
        tvCustomPartsCount.text = customComponentsCount.toString()
    }

    override fun goBack() {
        finish()
    }
}
