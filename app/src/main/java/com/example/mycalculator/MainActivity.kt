package com.example.mycalculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvExpression: TextView
    private lateinit var tvResult: TextView
    private var current = "0"
    private var prev = ""
    private var operator = ""
    private var justEvaled = false
    private var freshOperator = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvExpression = findViewById(R.id.tvExpression)
        tvResult = findViewById(R.id.tvResult)

        val numButtons = mapOf(
            R.id.btn0 to "0", R.id.btn1 to "1", R.id.btn2 to "2",
            R.id.btn3 to "3", R.id.btn4 to "4", R.id.btn5 to "5",
            R.id.btn6 to "6", R.id.btn7 to "7", R.id.btn8 to "8",
            R.id.btn9 to "9"
        )
        numButtons.forEach { (id, value) ->
            findViewById<Button>(id).setOnClickListener { onNumber(value) }
        }

        findViewById<Button>(R.id.btnDot).setOnClickListener { onDot() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { onClear() }
        findViewById<Button>(R.id.btnSign).setOnClickListener { onSign() }
        findViewById<Button>(R.id.btnPercent).setOnClickListener { onPercent() }
        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEquals() }

        mapOf(R.id.btnAdd to "+", R.id.btnSub to "-",
            R.id.btnMul to "*", R.id.btnDiv to "/").forEach { (id, op) ->
            findViewById<Button>(id).setOnClickListener { onOperator(op) }
        }

        updateDisplay()
    }

    private fun onNumber(value: String) {
        when {
            justEvaled -> { current = value; justEvaled = false; freshOperator = false }
            freshOperator -> { current = value; freshOperator = false }
            current == "0" -> current = value
            else -> current += value
        }
        updateDisplay()
    }

    private fun onDot() {
        if (justEvaled || freshOperator) { current = "0."; justEvaled = false; freshOperator = false }
        else if (!current.contains(".")) current += "."
        updateDisplay()
    }

    private fun onClear() {
        current = "0"; prev = ""; operator = ""; justEvaled = false; freshOperator = false
        tvExpression.text = ""
        updateDisplay()
    }

    private fun onSign() {
        current = if (current.startsWith("-")) current.substring(1) else "-$current"
        updateDisplay()
    }

    private fun onPercent() {
        current = formatResult(current.toDouble() / 100)
        updateDisplay()
    }

    private fun onOperator(op: String) {
        if (operator.isNotEmpty() && !freshOperator) {
            current = formatResult(calculate(prev.toDouble(), operator, current.toDouble()))
        }
        prev = current
        operator = op
        freshOperator = true
        justEvaled = false
        tvExpression.text = "$prev ${opSymbol(op)}"
        updateDisplay()
    }

    private fun onEquals() {
        if (operator.isEmpty()) return
        val exprText = "$prev ${opSymbol(operator)} $current ="
        current = formatResult(calculate(prev.toDouble(), operator, current.toDouble()))
        tvExpression.text = exprText
        prev = ""; operator = ""; justEvaled = true; freshOperator = false
        updateDisplay()
    }

    private fun calculate(a: Double, op: String, b: Double) = when (op) {
        "+" -> a + b
        "-" -> a - b
        "*" -> a * b
        "/" -> if (b == 0.0) Double.NaN else a / b
        else -> 0.0
    }

    private fun formatResult(value: Double): String {
        if (value.isNaN()) return "Error"
        return if (value == kotlin.math.floor(value) && !value.isInfinite())
            value.toLong().toString()
        else "%.10g".format(value).trimEnd('0').trimEnd('.')
    }

    private fun opSymbol(op: String) = when (op) {
        "+" -> "+"; "-" -> "−"; "*" -> "×"; "/" -> "÷"; else -> op
    }

    private fun updateDisplay() {
        tvResult.text = if (current.length > 10)
            "%.6g".format(current.toDoubleOrNull() ?: 0.0) else current
    }
}