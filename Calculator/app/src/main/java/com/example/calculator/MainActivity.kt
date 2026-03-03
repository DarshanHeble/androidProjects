package com.example.calculator

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.calculator.databinding.ActivityMainBinding
import org.mariuszgromada.math.mxparser.Expression

class MainActivity : AppCompatActivity() {

    // class-level binding object
    private lateinit var binding: ActivityMainBinding
    private lateinit var tvInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        // Set the content view using the root of the binding object
        setContentView(binding.root)
        tvInput = binding.tvInput
        tvInput.showSoftInputOnFocus = false


        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Single event listener for all buttons
        val onClickListener = View.OnClickListener { v ->
            val button = v as? Button
            button?.let {
                onButtonClick(it)
            }
        }

        // Assign the listener to all buttons
        binding.btnZero.setOnClickListener(onClickListener)
        binding.btnOne.setOnClickListener(onClickListener)
        binding.btnTwo.setOnClickListener(onClickListener)
        binding.btnThree.setOnClickListener(onClickListener)
        binding.btnFour.setOnClickListener(onClickListener)
        binding.btnFive.setOnClickListener(onClickListener)
        binding.btnSix.setOnClickListener(onClickListener)
        binding.btnSeven.setOnClickListener(onClickListener)
        binding.btnEight.setOnClickListener(onClickListener)
        binding.btnNine.setOnClickListener(onClickListener)
        binding.btnDot.setOnClickListener(onClickListener)
        binding.btnAdd.setOnClickListener(onClickListener)
        binding.btnSubtract.setOnClickListener(onClickListener)
        binding.btnMultiply.setOnClickListener(onClickListener)
        binding.btnDivide.setOnClickListener(onClickListener)
        binding.btnPercent.setOnClickListener(onClickListener)

        binding.btnParentheses.setOnClickListener {
            handleParentheses()
        }

        binding.btnAC.setOnClickListener {
            clearInput()
        }

        binding.btnEquals.setOnClickListener {
            calculateResult()
        }

        binding.btnBackspace.setOnClickListener {
            backspace()
        }
    }

    private fun onButtonClick(button: Button) {
        val buttonText = button.text.toString()
        val currentText = tvInput.text.toString()
        val cursorPosition = tvInput.selectionStart

        if (currentText == "0" && buttonText != ".") {
            tvInput.setText(buttonText)
            tvInput.setSelection(1)
        } else {
            tvInput.text.insert(cursorPosition, buttonText)
        }
    }

    private fun handleParentheses() {
        val cursorPosition = tvInput.selectionStart
        val currentText = tvInput.text.toString()

        if (currentText == "0") {
            tvInput.setText("()")
            tvInput.setSelection(1)
        } else {
            tvInput.text.insert(cursorPosition, "()")
            tvInput.setSelection(cursorPosition + 1)
        }
    }

    private fun clearInput() {
        tvInput.setText("0")
        tvInput.setSelection(1)
    }

    private fun backspace() {
        val cursorPosition = tvInput.selectionStart
        val editable = tvInput.text
        if (cursorPosition > 0) {
            if (editable.length == 1 && editable.toString() == "0") {
                return // Don't do anything if we only have a 0
            }
            editable.delete(cursorPosition - 1, cursorPosition)
            if (editable.isEmpty()) {
                editable.append('0')
            }
        }
    }

    private fun calculateResult() {
        val expressionString = tvInput.text.toString()

        // Create an Expression object from the input string
        val expression = Expression(expressionString)

        if (expression.checkSyntax()) {
            val result = expression.calculate()
            // Check if the result is a whole number to format it nicely
            val resultText = if (result == result.toLong().toDouble()) {
                result.toLong().toString()
            } else {
                result.toString()
            }
            tvInput.setText(resultText)
            tvInput.setSelection(tvInput.text.length)
        } else {
            // Display an error if the expression is invalid
            tvInput.setText("Error")
            tvInput.setSelection(tvInput.text.length)
        }
    }
}
