package com.aryansh.rbxvaluecalculator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aryansh.rbxvaluecalculator.data.CurrencyCode
import com.aryansh.rbxvaluecalculator.data.RobuxCalculator
import com.aryansh.rbxvaluecalculator.data.formatCurrency
import com.aryansh.rbxvaluecalculator.ui.components.AnimatedValueText
import com.aryansh.rbxvaluecalculator.ui.components.DisclaimerBanner
import com.aryansh.rbxvaluecalculator.ui.components.SectionCard
import com.aryansh.rbxvaluecalculator.viewmodel.CalculatorViewModel

@Composable
fun ConverterScreen(viewModel: CalculatorViewModel) {
    var robuxInput by remember { mutableStateOf("400") }
    var selectedCurrency by remember { mutableStateOf(CurrencyCode.INR) }

    var itemRobuxInput by remember { mutableStateOf("100") }

    val robuxValue = robuxInput.toDoubleOrNull() ?: 0.0
    val convertedUsd by remember(robuxValue) { derivedStateOf { RobuxCalculator.robuxToUsd(robuxValue) } }
    val convertedDisplay by remember(convertedUsd, selectedCurrency) {
        derivedStateOf { RobuxCalculator.usdToCurrency(convertedUsd, selectedCurrency) }
    }

    val itemRobuxValue = itemRobuxInput.toDoubleOrNull() ?: 0.0
    val itemUsd by remember(itemRobuxValue) { derivedStateOf { RobuxCalculator.robuxToUsd(itemRobuxValue) } }
    val itemDisplay by remember(itemUsd, selectedCurrency) {
        derivedStateOf { RobuxCalculator.usdToCurrency(itemUsd, selectedCurrency) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { DisclaimerBanner() }

        item {
            Text(
                "Currency Converter",
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
            )
        }

        item {
            CurrencySelector(selected = selectedCurrency, onSelect = { selectedCurrency = it })
        }

        item {
            SectionCard(title = "Robux → Currency") {
                OutlinedTextField(
                    value = robuxInput,
                    onValueChange = { robuxInput = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Robux amount") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Text("Estimated purchase cost", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                    AnimatedValueText(formatCurrency(convertedDisplay, selectedCurrency))
                    androidx.compose.material3.TextButton(onClick = {
                        viewModel.addHistory(
                            "Converter",
                            "${robuxInput} R$ ≈ ${formatCurrency(convertedDisplay, selectedCurrency)}"
                        )
                    }) { Text("Save to history") }
                }
            }
        }

        item {
            SectionCard(title = "Gamepass / Item Price Helper") {
                Text(
                    "Enter an item or gamepass price in Robux to see its real-world cost.",
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = itemRobuxInput,
                    onValueChange = { itemRobuxInput = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Item price (Robux)") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Text("Real-world cost", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                    AnimatedValueText(formatCurrency(itemDisplay, selectedCurrency))
                    androidx.compose.material3.TextButton(onClick = {
                        viewModel.addHistory(
                            "Converter",
                            "Item ${itemRobuxInput} R$ ≈ ${formatCurrency(itemDisplay, selectedCurrency)}"
                        )
                    }) { Text("Save to history") }
                }
            }
        }
    }
}

@Composable
fun CurrencySelector(selected: CurrencyCode, onSelect: (CurrencyCode) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CurrencyCode.entries.forEach { currency ->
            FilterChip(
                selected = currency == selected,
                onClick = { onSelect(currency) },
                label = { Text("${currency.symbol} ${currency.name}") }
            )
        }
    }
}
