package com.example.simplecalculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private var currentInput = ""
    private var firstOperand = 0.0
    private var pendingOperator = ""
    private var resetNext = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDisplay = findViewById(R.id.tvDisplay)

        val numberButtons = listOf(
            R.id.btn0 to "0", R.id.btn1 to "1", R.id.btn2 to "2",
            R.id.btn3 to "3", R.id.btn4 to "4", R.id.btn5 to "5",
            R.id.btn6 to "6", R.id.btn7 to "7", R.id.btn8 to "8",
            R.id.btn9 to "9"
        )

        for ((id, digit) in numberButtons) {
            findViewById<Button>(id).setOnClickListener { appendDigit(digit) }
        }

        findViewById<Button>(R.id.btnDot).setOnClickListener {
            if (resetNext) {
                currentInput = "0."
                resetNext = false
            } else if (!currentInput.contains(".")) {
                currentInput = if (currentInput.isEmpty()) "0." else "$currentInput."
            }
            tvDisplay.text = currentInput
        }

        findViewById<Button>(R.id.btnClear).setOnClickListener {
            currentInput = ""
            firstOperand = 0.0
            pendingOperator = ""
            resetNext = false
            tvDisplay.text = "0"
        }

        findViewById<Button>(R.id.btnBackspace).setOnClickListener {
            if (currentInput.isNotEmpty() && !resetNext) {
                currentInput = currentInput.dropLast(1)
                tvDisplay.text = if (currentInput.isEmpty()) "0" else currentInput
            }
        }

        findViewById<Button>(R.id.btnPercent).setOnClickListener {
            val value = currentInput.toDoubleOrNull() ?: return@setOnClickListener
            currentInput = formatResult(value / 100.0)
            tvDisplay.text = currentInput
        }

        val operators = listOf(
            R.id.btnAdd to "+",
            R.id.btnSubtract to "-",
            R.id.btnMultiply to "×",
            R.id.btnDivide to "÷"
        )

        for ((id, op) in operators) {
            findViewById<Button>(id).setOnClickListener { setOperator(op) }
        }

        findViewById<Button>(R.id.btnEquals).setOnClickListener { calculateResult() }
    }

    private fun appendDigit(digit: String) {
        if (resetNext) {
            currentInput = digit
            resetNext = false
        } else {
            currentInput = if (currentInput == "0") digit else currentInput + digit
        }
        tvDisplay.text = currentInput
    }

    private fun setOperator(op: String) {
        if (currentInput.isNotEmpty()) {
            if (pendingOperator.isNotEmpty() && !resetNext) {
                calculateResult()
            }
            firstOperand = currentInput.toDoubleOrNull() ?: 0.0
        }
        pendingOperator = op
        resetNext = true
    }

    private fun calculateResult() {
        val secondOperand = currentInput.toDoubleOrNull() ?: return
        if (pendingOperator.isEmpty()) return

        val result = when (pendingOperator) {
            "+" -> firstOperand + secondOperand
            "-" -> firstOperand - secondOperand
            "×" -> firstOperand * secondOperand
            "÷" -> if (secondOperand != 0.0) firstOperand / secondOperand else Double.NaN
            else -> return
        }

        currentInput = if (result.isNaN()) "Error" else formatResult(result)
        tvDisplay.text = currentInput
        pendingOperator = ""
        resetNext = true
    }

    private fun formatResult(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format("%.6f", value).trimEnd('0').trimEnd('.')
        }
    }
}
