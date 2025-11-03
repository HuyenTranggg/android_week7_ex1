package com.example.calculator

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var displayTextView: TextView
    private lateinit var historyTextView: TextView

    private var currentNumber = "0"
    private var firstOperand = 0.0
    private var operation: String? = null
    private var newNumber = true
    private var lastOperand = 0.0
    private var lastOperation: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        displayTextView = findViewById(R.id.textView)
        historyTextView = findViewById(R.id.historyTextView)

        val numericButtons = listOf(
            R.id.button28, // 0
            R.id.button23, // 1
            R.id.button24, // 2
            R.id.button25, // 3
            R.id.button17, // 4
            R.id.button18, // 5
            R.id.button19, // 6
            R.id.button13, // 7
            R.id.button14, // 8
            R.id.button15  // 9
        )

        numericButtons.forEachIndexed { index, buttonId ->
            findViewById<Button>(buttonId).setOnClickListener {
                onNumberClick(index.toString())
            }
        }

        // Các nút chức năng
        findViewById<Button>(R.id.button3).setOnClickListener { onBackspaceClick() } // BS
        findViewById<Button>(R.id.button).setOnClickListener { onCEClick() } // CE
        findViewById<Button>(R.id.button2).setOnClickListener { onCClick() } // C

        // Các nút toán tử
        findViewById<Button>(R.id.button26).setOnClickListener { onOperatorClick("+") } // +
        findViewById<Button>(R.id.button22).setOnClickListener { onOperatorClick("-") } // -
        findViewById<Button>(R.id.button16).setOnClickListener { onOperatorClick("×") } // ×
        findViewById<Button>(R.id.button4).setOnClickListener { onOperatorClick("/") } // /
        findViewById<Button>(R.id.button30).setOnClickListener { onEqualsClick() } // =

        // Nút dấu thập phân
        findViewById<Button>(R.id.button29).setOnClickListener { onDecimalClick() }

        // Nút đổi dấu
        findViewById<Button>(R.id.button27).setOnClickListener { onPlusMinusClick() }

        updateDisplay()
    }

    // Xử lý khi nhấn nút số
    private fun onNumberClick(number: String) {
        if (newNumber) {
            currentNumber = number
            newNumber = false
        } else {
            currentNumber = if (currentNumber == "0") number else currentNumber + number
        }
        updateDisplay()
    }

    // Xử lý khi nhấn nút dấu thập phân
    private fun onDecimalClick() {
        if (newNumber) {
            currentNumber = "0."
            newNumber = false
        } else if (!currentNumber.contains(".")) {
            currentNumber += "."
        }
        updateDisplay()
    }

    // Xử lý khi nhấn nút đổi dấu
    private fun onPlusMinusClick() {
        if (currentNumber != "0") {
            currentNumber = if (currentNumber.startsWith("-")) {
                currentNumber.substring(1)
            } else {
                "-$currentNumber"
            }
        }
        updateDisplay()
    }

    // Xử lý khi nhấn nút Backspace
    private fun onBackspaceClick() {
        if (!newNumber) {
            currentNumber = if (currentNumber.length > 1) {
                currentNumber.dropLast(1)
            } else {
                "0"
            }
            updateDisplay()
        }
    }

    // Xử lý khi nhấn nút CE
    private fun onCEClick() {
        currentNumber = "0"
        newNumber = true
        updateDisplay()
    }

    // Xử lý khi nhấn nút C
    private fun onCClick() {
        currentNumber = "0"
        firstOperand = 0.0
        operation = null
        newNumber = true
        lastOperand = 0.0
        lastOperation = null
        historyTextView.visibility = View.GONE
        updateDisplay()
    }

    // Xử lý khi nhấn nút toán tử
    private fun onOperatorClick(op: String) {
        if (!newNumber) {
            calculateResult()
        }
        firstOperand = currentNumber.toDouble()
        operation = op
        newNumber = true

        // Hiển thị lịch sử phép tính
        historyTextView.text = "${formatResult(firstOperand)} $operation"
        historyTextView.visibility = View.VISIBLE
    }

    // Xử lý khi nhấn nút =
    private fun onEqualsClick() {
        if (operation != null) {
            val secondOperand = currentNumber.toDouble()
            // Hiển thị lịch sử phép tính
            val expression = "${formatResult(firstOperand)} $operation ${formatResult(secondOperand)}"
            calculateResult()
            historyTextView.text = "$expression ="
            historyTextView.visibility = View.VISIBLE

            lastOperation = operation
            lastOperand = secondOperand
            operation = null
        } else if (lastOperation != null) {
            firstOperand = currentNumber.toDouble()
            operation = lastOperation
            currentNumber = lastOperand.toString()
            calculateResult()
        }
    }

    // Tính toán kết quả
    private fun calculateResult() {
        val secondOperand = currentNumber.toDouble()
        val result = when (operation) {
            "+" -> firstOperand + secondOperand
            "-" -> firstOperand - secondOperand
            "×" -> firstOperand * secondOperand
            "/" -> if (secondOperand != 0.0) firstOperand / secondOperand else Double.NaN
            else -> secondOperand
        }
        currentNumber = formatResult(result)
        firstOperand = result
        newNumber = true
        updateDisplay()
    }

    // Định dạng kết quả hiển thị
    private fun formatResult(number: Double): String {
        return if (number.isNaN() || number.isInfinite()) {
            "Error"
        } else if (number % 1.0 == 0.0) {
            number.toLong().toString()
        } else {
            number.toString()
        }
    }

    // Cập nhật hiển thị
    private fun updateDisplay() {
        displayTextView.text = currentNumber
    }
}
