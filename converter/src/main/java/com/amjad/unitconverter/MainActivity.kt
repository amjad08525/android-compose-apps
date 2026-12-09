package com.amjad.unitconverter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A unit, with functions converting to and from the category's base unit. */
data class UnitDef(val name: String, val toBase: (Double) -> Double, val fromBase: (Double) -> Double)

private fun linear(name: String, factor: Double) = UnitDef(name, { it * factor }, { it / factor })

data class Category(val name: String, val units: List<UnitDef>)

private val categories = listOf(
    Category(
        "Length",
        listOf(
            linear("Meter", 1.0),
            linear("Kilometer", 1000.0),
            linear("Centimeter", 0.01),
            linear("Mile", 1609.344),
            linear("Foot", 0.3048),
            linear("Inch", 0.0254)
        )
    ),
    Category(
        "Weight",
        listOf(
            linear("Kilogram", 1.0),
            linear("Gram", 0.001),
            linear("Pound", 0.45359237),
            linear("Ounce", 0.028349523125)
        )
    ),
    Category(
        "Temperature",
        listOf(
            UnitDef("Celsius", { it }, { it }),
            UnitDef("Fahrenheit", { (it - 32) * 5 / 9 }, { it * 9 / 5 + 32 }),
            UnitDef("Kelvin", { it - 273.15 }, { it + 273.15 })
        )
    )
)

fun convert(value: Double, from: UnitDef, to: UnitDef): Double = to.fromBase(from.toBase(value))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF00897B))) {
                Surface(Modifier.fillMaxSize()) { ConverterScreen() }
            }
        }
    }
}

@Composable
fun ConverterScreen() {
    var categoryIndex by remember { mutableIntStateOf(0) }
    val category = categories[categoryIndex]
    var fromIndex by remember(categoryIndex) { mutableIntStateOf(0) }
    var toIndex by remember(categoryIndex) { mutableIntStateOf(1) }
    var input by remember { mutableStateOf("1") }

    val result = input.toDoubleOrNull()?.let {
        val v = convert(it, category.units[fromIndex], category.units[toIndex])
        "%.6f".format(v).trimEnd('0').trimEnd('.')
    } ?: "—"

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Unit Converter", fontSize = 28.sp, fontWeight = FontWeight.Bold)

        TabRow(selectedTabIndex = categoryIndex) {
            categories.forEachIndexed { i, c ->
                Tab(selected = i == categoryIndex, onClick = { categoryIndex = i }, text = { Text(c.name) })
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Value") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            UnitPicker(category.units, fromIndex, Modifier.weight(1f)) { fromIndex = it }
            TextButton(onClick = { val t = fromIndex; fromIndex = toIndex; toIndex = t }) { Text("⇄") }
            UnitPicker(category.units, toIndex, Modifier.weight(1f)) { toIndex = it }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Result", color = Color.Gray)
                Text(
                    "$result ${category.units[toIndex].name}",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun UnitPicker(units: List<UnitDef>, selected: Int, modifier: Modifier, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier) {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(units[selected].name)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            units.forEachIndexed { i, u ->
                DropdownMenuItem(text = { Text(u.name) }, onClick = { onSelect(i); expanded = false })
            }
        }
    }
}
