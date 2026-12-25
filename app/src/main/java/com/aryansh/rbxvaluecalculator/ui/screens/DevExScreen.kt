package com.aryansh.rbxvaluecalculator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aryansh.rbxvaluecalculator.data.DevExRate
import com.aryansh.rbxvaluecalculator.data.RobuxCalculator
import com.aryansh.rbxvaluecalculator.data.formatCurrency
import com.aryansh.rbxvaluecalculator.data.CurrencyCode
import com.aryansh.rbxvaluecalculator.ui.components.AnimatedValueText
import com.aryansh.rbxvaluecalculator.ui.components.DisclaimerBanner
import com.aryansh.rbxvaluecalculator.ui.components.SectionCard
import com.aryansh.rbxvaluecalculator.viewmodel.CalculatorViewModel

@Composable
fun DevExScreen(viewModel: CalculatorViewModel) {
    var earnedRobux by remember { mutableStateOf("30000") }
    var selectedRate by remember { mutableStateOf(DevExRate.STANDARD) }

    val robuxValue = earnedRobux.toDoubleOrNull() ?: 0.0
    val usdValue by remember(robuxValue, selectedRate) {
        derivedStateOf { RobuxCalculator.robuxToDevExUsd(robuxValue, selectedRate) }
    }
    val inrValue by remember(usdValue) {
        derivedStateOf { RobuxCalculator.usdToCurrency(usdValue, CurrencyCode.INR) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { DisclaimerBanner() }
        item { Text("Developer Exchange Cashout", style = MaterialTheme.typography.headlineMedium) }
        item {
            Text(
                "For Roblox creators cashing out Earned Robux. Roblox pays a lower " +
                        "wholesale rate to developers than the retail price players pay to buy Robux.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        item {
            SectionCard(title = "Earned Robux") {
                OutlinedTextField(
                    value = earnedRobux,
                    onValueChange = { earnedRobux = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Earned Robux amount") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DevExRate.entries.forEach { rate ->
                        FilterChip(
                            selected = rate == selectedRate,
                            onClick = { selectedRate = rate },
                            label = { Text(rate.label) }
                        )
                    }
                }
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Text("Cashout value (USD)", style = MaterialTheme.typography.bodySmall)
                    AnimatedValueText(formatCurrency(usdValue, CurrencyCode.USD))
                    Text(
                        "≈ ${formatCurrency(inrValue, CurrencyCode.INR)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(onClick = {
                        viewModel.addHistory(
                            "DevEx Cashout",
                            "$earnedRobux R$ → ${formatCurrency(usdValue, CurrencyCode.USD)} (${selectedRate.label})"
                        )
                    }) { Text("Save to history") }
                }
            }
        }
    }
}
