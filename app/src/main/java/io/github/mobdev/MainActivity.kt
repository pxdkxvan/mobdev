package io.github.mobdev

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

import com.google.android.material.button.MaterialButton

import io.github.mobdev.R.layout.activity_main

import java.math.BigDecimal

class MainActivity : AppCompatActivity() {

    private lateinit var expressionView: TextView
    private lateinit var displayView: TextView

    private var currentInput = "0"
    private var storedValue: Double? = null
    private var pendingOperation: Operation? = null
    private var shouldResetInput = false
    private var errorState = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(activity_main)

        expressionView = findViewById(R.id.tvExpression)
        displayView = findViewById(R.id.tvDisplay)

        restoreState(savedInstanceState)
        bindKeyboard()
        render()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(StateKey.CURRENT_INPUT.value, currentInput)
        outState.putDouble(StateKey.STORED_VALUE.value, storedValue ?: Double.NaN)
        outState.putChar(StateKey.PENDING_OPERATION.value, pendingOperation?.symbol ?: '\u0000')
        outState.putBoolean(StateKey.SHOULD_RESET_INPUT.value, shouldResetInput)
        outState.putBoolean(StateKey.ERROR_STATE.value, errorState)
    }

    private fun restoreState(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) return

        currentInput = savedInstanceState.getString(StateKey.CURRENT_INPUT.value, "0")
        shouldResetInput = savedInstanceState.getBoolean(StateKey.SHOULD_RESET_INPUT.value, false)
        errorState = savedInstanceState.getBoolean(StateKey.ERROR_STATE.value, false)

        storedValue = savedInstanceState.getDouble(StateKey.STORED_VALUE.value, Double.NaN)
            .takeUnless { it.isNaN() }

        pendingOperation = savedInstanceState.getChar(StateKey.PENDING_OPERATION.value, '\u0000')
            .takeIf { it != '\u0000' }
            ?.let { Operation.fromChar(it) }
    }

    private fun bindKeyboard() {

        val digitButtons = mapOf(
            R.id.btn0 to "0",
            R.id.btn1 to "1",
            R.id.btn2 to "2",
            R.id.btn3 to "3",
            R.id.btn4 to "4",
            R.id.btn5 to "5",
            R.id.btn6 to "6",
            R.id.btn7 to "7",
            R.id.btn8 to "8",
            R.id.btn9 to "9"
        )

        digitButtons.forEach { (id, digit) ->
            findViewById<MaterialButton>(id).setOnClickListener { digit.onPressed() }
        }

        findViewById<MaterialButton>(R.id.btnDot).setOnClickListener { SpecialAction.DOT.onPressed() }
        findViewById<MaterialButton>(R.id.btnClear).setOnClickListener { SpecialAction.CLEAR.onPressed() }
        findViewById<MaterialButton>(R.id.btnBackspace).setOnClickListener { SpecialAction.BACKSPACE.onPressed() }
        findViewById<MaterialButton>(R.id.btnAdd).setOnClickListener { Operation.ADD.onPressed() }
        findViewById<MaterialButton>(R.id.btnSubtract).setOnClickListener { Operation.SUBTRACT.onPressed() }
        findViewById<MaterialButton>(R.id.btnMultiply).setOnClickListener { Operation.MULTIPLY.onPressed() }
        findViewById<MaterialButton>(R.id.btnDivide).setOnClickListener { Operation.DIVIDE.onPressed() }
        findViewById<MaterialButton>(R.id.btnSign).setOnClickListener { SpecialAction.SIGN.onPressed() }
        findViewById<MaterialButton>(R.id.btnEquals).setOnClickListener { SpecialAction.EQUALS.onPressed() }
    }

    private fun String.onPressed() {
        if (errorState) clearAll()

        currentInput = when {
            shouldResetInput -> this
            currentInput == "0" -> this
            currentInput == "-0" -> "-$this"
            else -> currentInput + this
        }

        shouldResetInput = false
        render()
    }

    private fun onDotPressed() {
        if (errorState) clearAll()

        currentInput = when {
            shouldResetInput -> "0."
            currentInput.contains('.') -> currentInput
            else -> "$currentInput."
        }

        shouldResetInput = false
        render()
    }

    private fun onSignPressed() {
        if (errorState) clearAll()

        if (shouldResetInput) {
            currentInput = "0"
            shouldResetInput = false
        }

        currentInput = when {
            currentInput == "0" -> "0"
            currentInput.startsWith("-") -> currentInput.drop(1)
            else -> "-$currentInput"
        }

        render()
    }

    private fun Operation.onPressed() {
        if (errorState) return

        val currentValue = currentInput.toDoubleOrNull()

        if (currentValue == null) {
            showError()
            return
        }

        when {
            storedValue == null -> storedValue = currentValue
            !shouldResetInput -> {
                val operation = pendingOperation ?: this
                val result = operation.apply(
                    left = storedValue!!,
                    right = currentValue
                ) ?: return

                storedValue = result
                currentInput = result.formatDouble()
            }
        }

        pendingOperation = this
        shouldResetInput = true
        render()
    }

    private fun SpecialAction.onPressed() = when (this) {
        SpecialAction.DOT -> onDotPressed()
        SpecialAction.CLEAR -> clearAll()
        SpecialAction.BACKSPACE -> onBackspacePressed()
        SpecialAction.SIGN -> onSignPressed()
        SpecialAction.EQUALS -> onEqualsPressed()
    }

    private fun onEqualsPressed() {
        if (errorState) return

        val left = storedValue ?: return
        val operation = pendingOperation ?: return
        val right = currentInput.toDoubleOrNull()

        if (right == null) {
            showError()
            return
        }

        val result = operation.apply(left, right) ?: return

        currentInput = result.formatDouble()
        storedValue = null
        pendingOperation = null
        shouldResetInput = true
        render()
    }

    private fun onBackspacePressed() {
        if (errorState) {
            clearAll()
            return
        }

        if (shouldResetInput) {
            currentInput = "0"
            shouldResetInput = false
            render()
            return
        }

        currentInput = when {
            currentInput.length == 1 -> "0"
            currentInput.length == 2 && currentInput.startsWith("-") -> "0"
            else -> currentInput.dropLast(1)
        }

        render()
    }

    private fun clearAll() {
        currentInput = "0"
        storedValue = null
        pendingOperation = null
        shouldResetInput = false
        errorState = false
        render()
    }

    private fun Operation.apply(
        left: Double,
        right: Double
    ): Double? {

        val result = when (this) {
            Operation.ADD -> left + right
            Operation.SUBTRACT -> left - right
            Operation.MULTIPLY -> left * right
            Operation.DIVIDE -> left / right
        }

        if (result.isInfinite() || result.isNaN()) {
            showError()
            return null
        }

        return result
    }

    private fun showError() {
        currentInput = "Error"
        storedValue = null
        pendingOperation = null
        shouldResetInput = true
        errorState = true
        render()
    }

    private fun Double.formatDouble() =
        BigDecimal.valueOf(this)
            .stripTrailingZeros()
            .toPlainString()

    private fun render() {
        displayView.text = currentInput
        expressionView.text = when (storedValue != null && pendingOperation != null) {
            true -> "${storedValue!!.formatDouble()} ${pendingOperation!!.symbol}"
            false -> ""
        }
    }

}
