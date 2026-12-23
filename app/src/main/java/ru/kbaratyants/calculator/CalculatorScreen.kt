package ru.kbaratyants.calculator

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CalculatorSaver = listSaver<Calculator, Any?>(
    save = { listOf(it.display, it.accumulator, it.pending?.name, it.startsNewNumber) },
    restore = { (display, accumulator, pending, startsNewNumber) ->
        Calculator(
            display = display as String,
            accumulator = accumulator as Double?,
            pending = (pending as String?)?.let(Operation::valueOf),
            startsNewNumber = startsNewNumber as Boolean,
        )
    },
)

@Composable
fun CalculatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme(),
        content = content,
    )
}

@Composable
fun CalculatorScreen() {
    var calculator by rememberSaveable(stateSaver = CalculatorSaver) { mutableStateOf(Calculator()) }
    // Reads the state at click time: several clicks may arrive before the next recomposition.
    val onKey: (Calculator.() -> Calculator) -> Unit = { calculator = calculator.it() }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
    ) { insets ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(insets)
            .padding(12.dp)
        if (isLandscape) {
            Row(contentModifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Display(calculator.display, Modifier.weight(1f).fillMaxHeight())
                Keypad(onKey, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(contentModifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Display(calculator.display, Modifier.weight(1f).fillMaxWidth())
                Keypad(onKey, Modifier.weight(2f).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun Display(result: String, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.BottomEnd) {
        Text(
            text = result,
            modifier = Modifier.testTag("result"),
            autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = 72.sp),
            maxLines = 1,
        )
    }
}

@Composable
private fun Keypad(onKey: (Calculator.() -> Calculator) -> Unit, modifier: Modifier = Modifier) {
    val digit: @Composable (Char, Modifier) -> Unit = { char, keyModifier ->
        Key(char.toString(), { onKey { digit(char) } }, keyModifier)
    }
    val operation: @Composable (Operation, Modifier) -> Unit = { operation, keyModifier ->
        Key(
            label = operation.symbol,
            onClick = { onKey { operation(operation) } },
            modifier = keyModifier,
            containerColor = MaterialTheme.colorScheme.secondary,
        )
    }

    Column(modifier) {
        val rowModifier = Modifier.weight(1f).fillMaxWidth()
        KeyRow(rowModifier) { key ->
            Key(
                label = "C",
                onClick = { onKey { Calculator() } },
                modifier = Modifier.weight(3f).fillMaxHeight(),
                containerColor = MaterialTheme.colorScheme.error,
            )
            operation(Operation.Divide, key)
        }
        KeyRow(rowModifier) { key ->
            "789".forEach { digit(it, key) }
            operation(Operation.Multiply, key)
        }
        KeyRow(rowModifier) { key ->
            "456".forEach { digit(it, key) }
            operation(Operation.Subtract, key)
        }
        KeyRow(rowModifier) { key ->
            "123".forEach { digit(it, key) }
            operation(Operation.Add, key)
        }
        KeyRow(rowModifier) { key ->
            digit('0', Modifier.weight(2f).fillMaxHeight())
            Key(".", { onKey { point() } }, key)
            Key("=", { onKey { result() } }, key)
        }
    }
}

@Composable
private fun KeyRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.(Modifier) -> Unit,
) {
    Row(modifier) {
        content(Modifier.weight(1f).fillMaxHeight())
    }
}

@Composable
private fun Key(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
) {
    Button(
        onClick = onClick,
        // Padding instead of row spacing keeps wide keys aligned with the columns.
        modifier = modifier.padding(4.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(label, fontSize = 24.sp)
    }
}
