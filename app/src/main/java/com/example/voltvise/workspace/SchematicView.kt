package com.example.voltvise.workspace
import com.example.voltvise.R
import com.example.voltvise.model.*

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import java.util.Locale

class SchematicView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var project: Project? = null
    private val componentEvals = HashMap<String, String>() // compId -> status ("COMPATIBLE", "WARNING", "DANGER")

    // Paint configurations
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2a2a35")
        strokeWidth = 1f
        style = Paint.Style.STROKE
    }

    private val bgPaint = Paint().apply {
        color = Color.parseColor("#121216")
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 32f
        style = Paint.Style.FILL
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#888899")
        textSize = 24f
        style = Paint.Style.FILL
    }

    private val wirePaintVcc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#ff4444")
        strokeWidth = 5f
        style = Paint.Style.STROKE
    }

    private val wirePaintGnd = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4444ff")
        strokeWidth = 5f
        style = Paint.Style.STROKE
    }

    private val wirePaintWarning = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#ffaa00")
        strokeWidth = 5f
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f)
    }

    private val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    private val terminalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    fun setProjectData(proj: Project, evals: Map<String, String>) {
        this.project = proj
        this.componentEvals.clear()
        this.componentEvals.putAll(evals)
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        
        // Dynamic height: power card + spacing or space for components stack
        val compsSize = project?.components?.size ?: 0
        val baseHeight = 400
        val heightPerComp = 160
        val desiredHeight = baseHeight + (compsSize * heightPerComp)

        val height = resolveSize(desiredHeight, heightMeasureSpec)
        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        // 1. Draw Slate Background
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Draw Grid Lines
        val gridSize = 40f
        for (x in 0 until (width / gridSize.toInt())) {
            canvas.drawLine(x * gridSize, 0f, x * gridSize, height.toFloat(), gridPaint)
        }
        for (y in 0 until (height / gridSize.toInt())) {
            canvas.drawLine(0f, y * gridSize, width.toFloat(), y * gridSize, gridPaint)
        }

        val proj = project ?: return

        // 3. Draw Power Source Node (Left side)
        val pX = 50f
        val pY = 100f
        val pW = 220f
        val pH = 160f
        val pRect = RectF(pX, pY, pX + pW, pY + pH)

        // Gradient for power box
        val powerGradient = LinearGradient(pX, pY, pX + pW, pY + pH,
            Color.parseColor("#003f74"), Color.parseColor("#002342"), Shader.TileMode.CLAMP)
        boxPaint.shader = powerGradient
        borderPaint.color = Color.parseColor("#00a0ff")
        canvas.drawRoundRect(pRect, 16f, 16f, boxPaint)
        canvas.drawRoundRect(pRect, 16f, 16f, borderPaint)
        boxPaint.shader = null // clear shader

        // Text inside Power box
        textPaint.textSize = 28f
        textPaint.color = Color.WHITE
        textPaint.isFakeBoldText = true
        val pName = if (proj.powerSource.isCustom) "CUSTOM DC" else getPowerName(proj.powerSource)
        canvas.drawText(pName, pX + 20f, pY + 50f, textPaint)

        labelPaint.textSize = 22f
        canvas.drawText("${String.format(Locale.US, "%.1f", proj.powerSource.voltage)}V RAIL", pX + 20f, pY + 95f, labelPaint)
        canvas.drawText("Max ${String.format(Locale.US, "%.0f", proj.powerSource.maxCurrent * 1000)}mA", pX + 20f, pY + 130f, labelPaint)

        // Terminals positions on the right edge of power box
        val termVccX = pX + pW
        val termVccY = pY + (pH * 0.35f)
        
        val termGndX = pX + pW
        val termGndY = pY + (pH * 0.65f)

        // Draw Power terminal pins
        terminalPaint.color = Color.parseColor("#ff4444")
        canvas.drawCircle(termVccX, termVccY, 12f, terminalPaint) // VCC
        terminalPaint.color = Color.parseColor("#4444ff")
        canvas.drawCircle(termGndX, termGndY, 12f, terminalPaint) // GND

        // 4. Draw Component Stack and Wires (Right side)
        val compX = width.toFloat() - 300f
        val compW = 250f
        val compH = 110f

        val pathVcc = Path()
        val pathGnd = Path()

        var currentY = 100f

        for (comp in proj.components) {
            val compRect = RectF(compX, currentY, compX + compW, currentY + compH)
            val eval = componentEvals[comp.id] ?: "COMPATIBLE"

            // Card Color based on safety evaluation
            val compBoxColor: Int
            val compBorderColor: Int
            when (eval) {
                "DANGER" -> {
                    compBoxColor = Color.parseColor("#3d1414")
                    compBorderColor = Color.parseColor("#ff4444")
                }
                "WARNING" -> {
                    compBoxColor = Color.parseColor("#3d2e14")
                    compBorderColor = Color.parseColor("#ffaa00")
                }
                else -> {
                    compBoxColor = Color.parseColor("#182b20")
                    compBorderColor = Color.parseColor("#44ff44")
                }
            }

            boxPaint.color = compBoxColor
            borderPaint.color = compBorderColor
            canvas.drawRoundRect(compRect, 12f, 12f, boxPaint)
            canvas.drawRoundRect(compRect, 12f, 12f, borderPaint)

            // Text inside Component Box
            textPaint.textSize = 24f
            textPaint.isFakeBoldText = true
            textPaint.color = Color.WHITE
            canvas.drawText("${comp.qty}x ${limitName(comp.name)}", compX + 15f, currentY + 45f, textPaint)

            labelPaint.textSize = 19f
            canvas.drawText("${comp.minV}V-${comp.maxV}V | ${comp.current * comp.qty}mA", compX + 15f, currentY + 85f, labelPaint)

            // Component Terminals (Left edge of component box)
            val cTermVccX = compX
            val cTermVccY = currentY + (compH * 0.3f)

            val cTermGndX = compX
            val cTermGndY = currentY + (compH * 0.7f)

            // Draw component terminal pins
            terminalPaint.color = Color.parseColor("#ff4444")
            canvas.drawCircle(cTermVccX, cTermVccY, 8f, terminalPaint)
            terminalPaint.color = Color.parseColor("#4444ff")
            canvas.drawCircle(cTermGndX, cTermGndY, 8f, terminalPaint)

            // 5. Draw Wires (Bezier Curves)
            // VCC Wire
            pathVcc.reset()
            pathVcc.moveTo(termVccX, termVccY)
            val controlXVcc = (termVccX + cTermVccX) / 2
            pathVcc.cubicTo(controlXVcc, termVccY, controlXVcc, cTermVccY, cTermVccX, cTermVccY)
            
            val activeVccPaint = if (eval == "DANGER") wirePaintWarning else wirePaintVcc
            canvas.drawPath(pathVcc, activeVccPaint)

            // GND Wire
            pathGnd.reset()
            pathGnd.moveTo(termGndX, termGndY)
            val controlXGnd = (termGndX + cTermGndX) / 2
            pathGnd.cubicTo(controlXGnd, termGndY, controlXGnd, cTermGndY, cTermGndX, cTermGndY)
            canvas.drawPath(pathGnd, wirePaintGnd)

            // Draw Warning exclamation badge
            if (eval == "DANGER" || eval == "WARNING") {
                val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (eval == "DANGER") Color.parseColor("#ff4444") else Color.parseColor("#ffaa00")
                    style = Paint.Style.FILL
                }
                val badgeX = compX + compW - 20f
                val badgeY = currentY + 20f
                canvas.drawCircle(badgeX, badgeY, 15f, badgePaint)
                
                textPaint.color = Color.BLACK
                textPaint.textSize = 22f
                textPaint.isFakeBoldText = true
                canvas.drawText("!", badgeX - 4f, badgeY + 8f, textPaint)
            }

            currentY += compH + 50f
        }
    }

    private fun getPowerName(power: PowerSource): String {
        return when {
            power.voltage == 5.0 && power.maxCurrent == 2.0 -> "USB 5V"
            power.voltage == 9.0 && power.maxCurrent == 0.5 -> "9V BATTERY"
            power.voltage == 3.7 && power.maxCurrent == 1.5 -> "3.7V LI-ION"
            power.voltage == 12.0 && power.maxCurrent == 3.0 -> "12V ADAPTER"
            else -> "DC POWER"
        }
    }

    private fun limitName(name: String): String {
        return if (name.length > 14) name.substring(0, 11) + "..." else name
    }
}
