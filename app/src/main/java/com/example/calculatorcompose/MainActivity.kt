package com.example.calculatorcompose


import android.icu.text.DecimalFormat
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculatorcompose.ui.theme.CalculatorComposeTheme
import java.util.Stack

class CalculatorComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorComposeTheme {
                CalculatorScreen()
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var outputColor by remember { mutableStateOf(Color.White) }


    val orangeColor = colorResource(id = R.color.orange)


    fun addToInputText(value: String) {
        input += value
    }


    fun getInputExpression(): String {
        var expression = input.replace("÷", "/")
        expression = expression.replace("×", "*")
        return expression
    }


    fun precedence(op: Char): Int {
        return when (op) {
            '+', '-' -> 1
            '*', '/' -> 2
            else -> -1
        }
    }

    fun applyOp(a: Double, b: Double, op: Char): Double {
        return when (op) {
            '+' -> a + b
            '-' -> a - b
            '*' -> a * b
            '/' -> a / b
            else -> 0.0
        }
    }

    fun evaluateExpression(expr: String): Double {
        val values = Stack<Double>()
        val ops = Stack<Char>()
        var i = 0

        while (i < expr.length) {
            val c = expr[i]

            when {
                c == ' ' -> i++

                c.isDigit() || c == '.' -> {
                    val sb = StringBuilder()
                    while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                        sb.append(expr[i])
                        i++
                    }
                    values.push(sb.toString().toDouble())
                }

                c == '(' -> {
                    ops.push(c)
                    i++
                }

                c == ')' -> {
                    while (ops.isNotEmpty() && ops.peek() != '(') {
                        val b = values.pop()
                        val a = values.pop()
                        values.push(applyOp(a, b, ops.pop()))
                    }
                    if (ops.isNotEmpty() && ops.peek() == '(') ops.pop()
                    i++
                }

                c == '+' || c == '-' || c == '*' || c == '/' -> {
                    while (ops.isNotEmpty() && precedence(ops.peek()) >= precedence(c)) {
                        val b = values.pop()
                        val a = values.pop()
                        values.push(applyOp(a, b, ops.pop()))
                    }
                    ops.push(c)
                    i++
                }

                else -> i++
            }
        }

        while (ops.isNotEmpty()) {
            val b = values.pop()
            val a = values.pop()
            values.push(applyOp(a, b, ops.pop()))
        }

        return if (values.isNotEmpty()) values.pop() else Double.NaN
    }


    fun showResult() {
        try {
            val expression = getInputExpression()
            val result = evaluateExpression(expression)

            if (result.isNaN()) {
                output = "Error"
                outputColor = Color.Red
            } else {
                output = DecimalFormat("0.######").format(result)
                outputColor = orangeColor // <- pake variabel, bukan colorResource()
            }
        } catch (e: Exception) {
            output = "Error"
            outputColor = Color.Red
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(id = R.color.window_backgroud))
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colorResource(id = R.color.io_background))
                .padding(20.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = input,
                fontSize = 30.sp,
                color = Color.White
            )
            Text(
                text = output,
                fontSize = 50.sp,
                color = outputColor,
                fontWeight = FontWeight.Bold
            )
        }


        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CalcButton("C") { input = ""; output = "" }
                CalcButton("(") { addToInputText("(") }
                CalcButton(")") { addToInputText(")") }
                CalcButton("÷", orange = true) { addToInputText("÷") }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CalcButton("7") { addToInputText("7") }
                CalcButton("8") { addToInputText("8") }
                CalcButton("9") { addToInputText("9") }
                CalcButton("×", orange = true) { addToInputText("×") }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CalcButton("4") { addToInputText("4") }
                CalcButton("5") { addToInputText("5") }
                CalcButton("6") { addToInputText("6") }
                CalcButton("-", orange = true) { addToInputText("-") }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CalcButton("1") { addToInputText("1") }
                CalcButton("2") { addToInputText("2") }
                CalcButton("3") { addToInputText("3") }
                CalcButton("+", orange = true) { addToInputText("+") }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CalcButton("0") { addToInputText("0") }
                CalcButton(".") { addToInputText(".") }
                CalcButton("=", orange = true, modifier = Modifier.weight(1f)) { showResult() }
            }
        }
    }
}

@Composable
fun CalcButton(
    text: String,
    orange: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .padding(4.dp)
            .height(80.dp)
            .width(80.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (orange) colorResource(id = R.color.orange) else Color.DarkGray
        )
    ) {
        Text(text = text, fontSize = 24.sp, color = Color.White)
    }
}