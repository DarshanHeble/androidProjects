package com.example.calci

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.calci.ui.theme.CalciTheme
import net.objecthunter.exp4j.ExpressionBuilder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalciTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainContent(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainContent(modifier: Modifier = Modifier) {
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var isAdvancedExpanded by remember { mutableStateOf(false) }

    // Custom Factorial Operator
    val factorialOp =
        object : net.objecthunter.exp4j.operator.Operator("!", 1, true, PRECEDENCE_POWER + 1) {
            override fun apply(vararg args: Double): Double {
                val arg = args[0].toInt()
                if (arg < 0) throw IllegalArgumentException()
                var res = 1.0
                for (i in 1..arg) res *= i
                return res
            }
        }

    fun calculate(expression: String) {
        if (expression.isEmpty()) {
            result = ""; return
        }
        try {
            // Refine input for exp4j
            var refinedInput = expression
                .replace("×", "*").replace("÷", "/").replace("−", "-")
                .replace("π", "pi").replace("e", "e").replace("√", "sqrt")

            // Automatically close brackets for real-time evaluation
            val openBrackets = refinedInput.count { it == '(' }
            val closeBrackets = refinedInput.count { it == ')' }
            repeat(openBrackets - closeBrackets) { refinedInput += ")" }

            val eval = ExpressionBuilder(refinedInput).operator(factorialOp).build()
            val evalResult = eval.evaluate()
            result =
                if (evalResult % 1 == 0.0) evalResult.toInt().toString() else evalResult.toString()
        } catch (e: Exception) {
            // Keep previous result if current typing is mid-expression
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 1. Display Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f)
                .padding(24.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = input,
                style = MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.End
            )
            Text(
                text = result,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 2. Expand/Collapse Icon Button
        IconButton(
            onClick = { isAdvancedExpanded = !isAdvancedExpanded },
            modifier = Modifier
                .align(Alignment.Start)
                .padding(horizontal = 16.dp)
        ) {
            Icon(
                imageVector = if (isAdvancedExpanded) androidx.compose.material.icons.Icons.Default.KeyboardArrowUp
                else androidx.compose.material.icons.Icons.Default.KeyboardArrowDown,
                contentDescription = "Toggle Advanced",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        // 3. Combined Keypad Area
        Column(
            modifier = Modifier
                .weight(3f)
                .padding(8.dp)
                .navigationBarsPadding()
        ) {

            if (isAdvancedExpanded) {
                val advButtons = listOf(
                    listOf("√", "π", "^", "!"),
                    listOf("sin", "cos", "tan", "log"),
                    listOf("Inv", "e", "ln", "Deg")
                )
                advButtons.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        row.forEach { label ->
                            CalcButton(
                                label = label,
                                isSmall = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(6.dp)
                            ) {
                                input += when (label) {
                                    "√" -> "sqrt("
                                    "sin", "cos", "tan", "log", "ln" -> "$label("
                                    else -> label
                                }
                                calculate(input)
                            }
                        }
                    }
                }
            }

            val mainButtons = listOf(
                listOf("AC", "( )", "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "−"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "⌫", "=")
            )
            mainButtons.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    row.forEach { label ->
                        CalcButton(
                            label = label,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(6.dp)
                        ) {
                            when (label) {
                                "AC" -> {
                                    input = ""; result = ""
                                }

                                "⌫" -> {
                                    if (input.isNotEmpty()) input = input.dropLast(1); calculate(
                                        input
                                    )
                                }

                                "=" -> {
                                    if (result.isNotEmpty()) {
                                        input = result; result = ""
                                    }
                                }

                                "( )" -> {
                                    val openBrackets = input.count { it == '(' }
                                    val closeBrackets = input.count { it == ')' }
                                    val lastChar = input.lastOrNull()

                                    input += if (
                                        input.isEmpty() ||
                                        lastChar == '(' ||
                                        "+−×÷".contains(lastChar ?: ' ')
                                    ) {
                                        "("
                                    } else if (openBrackets > closeBrackets) {
                                        ")"
                                    } else {
                                        "×("
                                    }
                                    calculate(input)
                                }

                                else -> {
                                    input += label; calculate(input)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalcButton(
    label: String,
    isSmall: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val containerColor = when {
        label == "=" -> MaterialTheme.colorScheme.primaryContainer
        label == "AC" -> MaterialTheme.colorScheme.tertiaryContainer
        label.all { it.isDigit() || it == '.' } -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.secondaryContainer
    }

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = if (isSmall) CircleShape else CircleShape,
        color = containerColor,
        contentColor = contentColorFor(containerColor)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = if (isSmall) Modifier.padding(vertical = 7.dp) else Modifier
        ) {
            Text(
                text = label,
                style = if (isSmall) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleLarge
            )
        }
    }
}