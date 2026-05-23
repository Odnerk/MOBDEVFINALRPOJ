package com.example.voltvise.workspace
import com.example.voltvise.R
import com.example.voltvise.model.*

import android.content.Context
import java.util.Locale

class WorkspacePresenter(
    private val view: WorkspaceContract.View,
    private val context: Context
) : WorkspaceContract.Presenter {

    private val repository = VoltViseRepository.getInstance(context)
    private var currentUser: User? = null
    private var activeProject: Project? = null
    private var projectIndexInList = -1

    data class Alert(
        val type: String, // "danger" | "warning" | "info"
        val title: String,
        val text: String,
        val math: String = ""
    )

    override fun loadProject(projectId: String) {
        currentUser = repository.getCurrentUser()
        if (currentUser == null) {
            view.goBack()
            return
        }

        val projects = repository.getUserProjects(currentUser!!.username)
        val index = projects.indexOfFirst { it.id == projectId }

        if (index != -1) {
            activeProject = projects[index]
            projectIndexInList = index
        } else {
            view.showToast("Project not found")
            view.goBack()
            return
        }

        view.displayProjectName(activeProject!!.name)
        view.displayPowerSource(activeProject!!.powerSource)
        view.displayComponents(activeProject!!.components)
        recalculateCircuit()
    }

    override fun updatePowerPreset(preset: String) {
        val proj = activeProject ?: return
        val power = proj.powerSource

        when (preset) {
            "5v_usb" -> {
                power.voltage = 5.0
                power.maxCurrent = 2.0
                power.isCustom = false
            }
            "9v_alkaline" -> {
                power.voltage = 9.0
                power.maxCurrent = 0.5
                power.isCustom = false
            }
            "3v7_liion" -> {
                power.voltage = 3.7
                power.maxCurrent = 1.5
                power.isCustom = false
            }
            "12v_adapter" -> {
                power.voltage = 12.0
                power.maxCurrent = 3.0
                power.isCustom = false
            }
            "custom" -> {
                power.isCustom = true
            }
        }

        view.displayPowerSource(power)
        recalculateCircuit()
    }

    override fun updateCustomPower(voltage: Double, current: Double) {
        val proj = activeProject ?: return
        if (proj.powerSource.isCustom) {
            proj.powerSource.voltage = voltage
            proj.powerSource.maxCurrent = current
            view.displayPowerSource(proj.powerSource)
            recalculateCircuit()
        }
    }

    override fun addComponent(componentId: String) {
        val proj = activeProject ?: return
        val user = currentUser ?: return

        val presets = ComponentPresets.library
        val custom = repository.getUserCustomComponents(user.username)
        val fullLib = presets + custom
        val comp = fullLib.find { it.id == componentId } ?: return

        val existing = proj.components.find { it.id == componentId }
        if (existing != null) {
            existing.qty++
        } else {
            proj.components.add(comp.copy(qty = 1))
        }

        view.displayComponents(proj.components)
        recalculateCircuit()
    }

    override fun removeComponent(componentId: String) {
        val proj = activeProject ?: return
        proj.components.removeAll { it.id == componentId }
        view.displayComponents(proj.components)
        recalculateCircuit()
    }

    override fun incrementComponentQty(componentId: String) {
        val proj = activeProject ?: return
        val comp = proj.components.find { it.id == componentId }
        if (comp != null) {
            comp.qty++
            view.displayComponents(proj.components)
            recalculateCircuit()
        }
    }

    override fun decrementComponentQty(componentId: String) {
        val proj = activeProject ?: return
        val comp = proj.components.find { it.id == componentId }
        if (comp != null) {
            if (comp.qty > 1) {
                comp.qty--
            } else {
                proj.components.removeAll { it.id == componentId }
            }
            view.displayComponents(proj.components)
            recalculateCircuit()
        }
    }

    override fun saveProject() {
        val user = currentUser ?: return
        val proj = activeProject ?: return

        val projects = repository.getUserProjects(user.username).toMutableList()
        if (projectIndexInList != -1 && projectIndexInList < projects.size) {
            projects[projectIndexInList] = proj
        } else {
            projects.add(proj)
        }

        repository.saveUserProjects(user.username, projects)
        view.showToast("Project layout saved successfully")
    }

    override fun onBackClicked() {
        view.goBack()
    }

    // --- Calculation and Analysis Engine ---

    private fun recalculateCircuit() {
        val proj = activeProject ?: return
        val user = currentUser ?: return
        val isAdvanced = user.expertise == "Advanced"

        val volt = proj.powerSource.voltage
        val currentLimit = proj.powerSource.maxCurrent
        val components = proj.components

        var status = "COMPATIBLE"
        var totalCurrent = 0
        val alerts = ArrayList<Alert>()
        val compEvals = HashMap<String, String>() // compId -> evalStatus

        // 1. Calculate Load
        components.forEach { comp ->
            totalCurrent += comp.current * comp.qty
        }

        // 2. Overcurrent check
        val maxCurrentMa = currentLimit * 1000.0
        if (totalCurrent > maxCurrentMa) {
            status = "DANGER"
            val mathStr = if (isAdvanced) {
                "I_{load} = \\sum(I_{comp} \\times qty) = $totalCurrent mA > I_{supply} = ${String.format(Locale.US, "%.0f", maxCurrentMa)} mA"
            } else ""
            alerts.add(Alert(
                type = "danger",
                title = "Overcurrent Hazard",
                text = "Total current draw is ${totalCurrent}mA, exceeding power supply limit of ${String.format(Locale.US, "%.0f", maxCurrentMa)}mA. Risk of fires or power supply resets.",
                math = mathStr
            ))
        } else if (totalCurrent > maxCurrentMa * 0.85 && totalCurrent > 0) {
            if (status != "DANGER") status = "WARNING"
            val mathStr = if (isAdvanced) {
                "I_{load} = $totalCurrent mA > 85\\% \\times I_{supply} = ${String.format(Locale.US, "%.0f", maxCurrentMa * 0.85)} mA"
            } else ""
            alerts.add(Alert(
                type = "warning",
                title = "High Load warning",
                text = "Circuit utilizes over 85% of supply limit. Sudden activation spikes could reset control microcontrollers.",
                math = mathStr
            ))
        }

        // 3. Component voltage checks
        components.forEach { comp ->
            var compStatus = "COMPATIBLE"

            when {
                volt > comp.maxV -> {
                    status = "DANGER"
                    compStatus = "DANGER"
                    
                    var solText = ""
                    var mathText = ""

                    if (comp.category == "led") {
                        val vF = (comp.minV + comp.maxV) / 2.0
                        val iF = comp.current / 1000.0
                        val rReq = (volt - vF) / iF
                        val stdR = VoltViseMathUtils.getStandardResistor(rReq)
                        val bands = VoltViseMathUtils.getResistorColorBands(stdR)
                        val bandsStr = bands.joinToString(", ").uppercase(Locale.getDefault())

                        solText = "Connect a $stdR ohm resistor in series. Color bands: $bandsStr."
                        if (isAdvanced) {
                            val powerDiss = iF * iF * stdR
                            val rating = if (powerDiss > 0.5) "1W" else if (powerDiss > 0.25) "1/2W" else "1/4W"
                            mathText = "R_{req} = \\frac{V_{in} - V_f}{I_f} = \\frac{${String.format(Locale.US, "%.1f", volt)} - ${String.format(Locale.US, "%.1f", vF)}}{${String.format(Locale.US, "%.3f", iF)}} = ${String.format(Locale.US, "%.0f", rReq)}\\Omega \\rightarrow \\text{Use } $stdR \\Omega\\\\Power = I_f^2 \\times R = ${String.format(Locale.US, "%.3f", powerDiss)}W \\rightarrow \\text{Use } $rating"
                        }
                    } else if (comp.category == "microcontroller") {
                        solText = "Use a Step-Down Buck Converter or LDO Linear Regulator (e.g. LM7805 or LD1117V33) to step down ${String.format(Locale.US, "%.1f", volt)}V to ${comp.maxV}V."
                        if (isAdvanced) {
                            val currentA = (comp.current * comp.qty) / 1000.0
                            val heatW = (volt - comp.maxV) * currentA
                            val heatWarn = if (heatW > 0.5) "Heatsink REQUIRED (linear regulator) or use switching Buck Converter." else "LM7805/LM317 requires no extra cooling."
                            mathText = "P_{loss} = (V_{in} - V_{out}) \\times I = (${String.format(Locale.US, "%.1f", volt)} - ${comp.maxV}) \\times ${String.format(Locale.US, "%.3f", currentA)} = ${String.format(Locale.US, "%.2f", heatW)} W\\\\$heatWarn"
                        }
                    } else {
                        solText = "Use a switching Buck Converter to step down supply voltage to ${comp.maxV}V."
                    }

                    alerts.add(Alert(
                        type = "danger",
                        title = "Overvoltage: ${comp.name}",
                        text = "Operating voltage (${String.format(Locale.US, "%.1f", volt)}V) exceeds ${comp.name}'s maximum safety rating of ${comp.maxV}V. $solText",
                        math = mathText
                    ))
                }
                volt < comp.minV -> {
                    if (status != "DANGER") status = "WARNING"
                    compStatus = "WARNING"
                    alerts.add(Alert(
                        type = "warning",
                        title = "Undervoltage: ${comp.name}",
                        text = "Voltage (${String.format(Locale.US, "%.1f", volt)}V) is below the minimum required for ${comp.name} (${comp.minV}V). Component will fail to function. Suggest using a Step-Up Boost Converter."
                    ))
                }
            }
            compEvals[comp.id] = compStatus
        }

        // 4. Multi-Component logical checks
        val has3v3MCU = components.any { it.category == "microcontroller" && it.maxV <= 3.6 }
        val has5vSensors = components.any { (it.category == "sensor" || it.category == "led") && it.minV >= 4.5 }
        if (has3v3MCU && has5vSensors) {
            if (status == "COMPATIBLE") status = "WARNING"
            alerts.add(Alert(
                type = "warning",
                title = "Logic Level Mismatch",
                text = "Blending 3.3V logic (ESP32/Pico) with 5.0V devices risks pin burnout. Use a Bi-directional Logic Level Shifter for signal lines."
            ))
        }

        val hasMCU = components.any { it.category == "microcontroller" }
        val hasMotors = components.any { it.category == "actuator" && it.current >= 400 }
        if (hasMCU && hasMotors) {
            if (status == "COMPATIBLE") status = "WARNING"
            alerts.add(Alert(
                type = "warning",
                title = "Power Rail Noise Warning",
                text = "Motors introduce voltage drops/browouts. decouple microcontrollers using a 100uF capacitor in parallel, and bridge high-current lines via Transistors (TIP120) or MOSFETs (IRF540N)."
            ))
        }

        val hasInductive = components.any { it.category == "actuator" && (it.name.contains("solenoid", ignoreCase = true) || it.name.contains("motor", ignoreCase = true)) }
        if (hasInductive) {
            alerts.add(Alert(
                type = "warning",
                title = "Flyback Protection Recommended",
                text = "Inductive loads generate high flyback voltage spikes. Place a flyback diode (1N4007) in parallel with coils to protect electronics."
            ))
        }

        val colorRes = when (status) {
            "DANGER" -> android.R.color.holo_red_dark
            "WARNING" -> android.R.color.holo_orange_dark
            else -> android.R.color.holo_green_dark
        }

        view.displayCompatibility(status, totalCurrent, colorRes)
        view.displaySolutions(alerts)
        view.displaySchematic(proj, compEvals)
    }
}
