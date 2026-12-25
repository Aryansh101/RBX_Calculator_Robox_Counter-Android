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
import com.aryansh.rbxvaluecalculator.data.CurrencyCode
import com.aryansh.rbxvaluecalculator.data.RobuxCalculator
import com.aryansh.rbxvaluecalculator.data.SavingsPeriod
import com.aryansh.rbxvaluecalculator.data.formatCurrency
import com.aryansh.rbxvaluecalculator.data.formatRobux
import com.aryansh.rbxvaluecalculator.ui.components.AnimatedValueText
import com.aryansh.rbxvaluecalculator.ui.components.DisclaimerBanner
import com.aryansh.rbxvaluecalculator.ui.components.SectionCard
import com.aryansh.rbxvaluecalculator.viewmodel.CalculatorViewModel
import kotlin.math.ceil

@Composable
fun SavingsScreen(viewModel: CalculatorViewModel) {
    var goalRobux by remember { mutableStateOf("2000") }
    var budgetAmount by remember { mutableStateOf("200") }
    var selectedPeriod by remember { mutableStateOf(SavingsPeriod.WEEKLY) }
    var selectedCurrency by remember { mutableStateOf(CurrencyCode.INR) }

    val goalUsd by remember(goalRobux) {
        derivedStateOf { RobuxCalculator.robuxToUsd(goalRobux.toDoubleOrNull() ?: 0.0) }
    }
    val goalInSelectedCurrency by remember(goalUsd, selectedCurrency) {
        derivedStateOf { RobuxCalculator.usdToCurrency(goalUsd, selectedCurrency) }
    }
    val budgetUsd by remember(budgetAmount, selectedCurrency) {
        derivedStateOf {
            RobuxCalculator.currencyToUsd(budgetAmount.toDoubleOrNull() ?: 0.0, selectedCurrency)
        }
    }
    val periodsNeeded by remember(goalUsd, budgetUsd) {
        derivedStateOf {
            if (budgetUsd <= 0.0) 0 else ceil(goalUsd / budgetUsd).toInt()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { DisclaimerBanner() }
        item { Text("Savings Goal Planner", style = MaterialTheme.typography.headlineMedium) }
        item {
            SectionCard(title = "Your Goal") {
                OutlinedTextField(
                    value = goalRobux,
                    onValueChange = { goalRobux = it.filter { c -> c.isDigit() } },
                    label = { Text("Target Robux") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "≈ ${formatCurrency(goalInSelectedCurrency, selectedCurrency)} to purchase",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
        item {
            SectionCard(title = "Your Budget") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurrencyCode.entries.forEach { c ->
                        FilterChip(
                            selected = c == selectedCurrency,
                            onClick = { selectedCurrency = c },
                            label = { Text(c.symbol) }
                        )
                    }
                }
                OutlinedTextField(
                    value = budgetAmount,
                    onValueChange = { budgetAmount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount you can set aside") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SavingsPeriod.entries.forEach { p ->
                        FilterChip(
                            selected = p == selectedPeriod,
                            onClick = { selectedPeriod = p },
                            label = { Text(p.label) }
                        )
                    }
                }
            }
        }
        item {
            SectionCard(title = "Your Timeline") {
                Text("Periods needed", style = MaterialTheme.typography.bodySmall)
                AnimatedValueText("$periodsNeeded ${selectedPeriod.label.lowercase()} period(s)")
                Text(
                    "Saving ${formatCurrency(budgetAmount.toDoubleOrNull() ?: 0.0, selectedCurrency)} " +
                            "${selectedPeriod.label.lowercase()} gets you ${formatRobux(goalRobux.toIntOrNull() ?: 0)} " +
                            "in about $periodsNeeded ${selectedPeriod.label.lowercase()} period(s).",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
                TextButton(onClick = {
                    viewModel.addHistory(
                        "Savings Plan",
                        "Goal ${goalRobux} R$ in $periodsNeeded ${selectedPeriod.label.lowercase()} period(s)"
                    )
                }) { Text("Save to history") }
            }
        }
    }
}

