package com.aryansh.rbxvaluecalculator.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aryansh.rbxvaluecalculator.data.CurrencyCode
import com.aryansh.rbxvaluecalculator.data.RobuxCalculator
import com.aryansh.rbxvaluecalculator.data.RobuxPack
import com.aryansh.rbxvaluecalculator.data.formatCurrency
import com.aryansh.rbxvaluecalculator.data.formatRobux
import com.aryansh.rbxvaluecalculator.ui.components.DisclaimerBanner
import com.aryansh.rbxvaluecalculator.ui.components.SectionCard
import com.aryansh.rbxvaluecalculator.viewmodel.CalculatorViewModel

@Composable
fun PackFinderScreen(viewModel: CalculatorViewModel) {
    var targetInput by remember { mutableStateOf("5000") }
    var combo by remember { mutableStateOf<List<Pair<RobuxPack, Int>>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { DisclaimerBanner() }
        item { Text("Best-Value Pack Finder", style = MaterialTheme.typography.headlineMedium) }
        item {
            Text(
                "Tell us how much Robux you want — we'll find the cheapest combination " +
                        "of official Roblox packs to get there.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        item {
            SectionCard(title = "Target Robux") {
                OutlinedTextField(
                    value = targetInput,
                    onValueChange = { targetInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Robux you want") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    modifier = Modifier.padding(top = 12.dp),
                    onClick = {
                        val target = targetInput.toIntOrNull() ?: 0
                        combo = RobuxCalculator.findBestPackCombo(target)
                        hasSearched = true
                    }
                ) { Text("Find Best Value") }
            }
        }

        if (hasSearched) {
            item {
                SectionCard(title = "Recommended Combination") {
                    if (combo.isEmpty()) {
                        Text("Enter a valid Robux amount above.")
                    } else {
                        combo.forEach { (pack, count) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${count} × ${formatRobux(pack.robux)} pack")
                                Text(formatCurrency(pack.priceUsd * count, CurrencyCode.USD))
                            }
                        }
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        val totalCost = RobuxCalculator.comboTotalCostUsd(combo)
                        val totalRobux = RobuxCalculator.comboTotalRobux(combo)
                        val target = targetInput.toIntOrNull() ?: 0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total cost", fontWeight = FontWeight.Bold)
                            Text(formatCurrency(totalCost, CurrencyCode.USD), fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "You'll receive ${formatRobux(totalRobux)} " +
                                    "(${totalRobux - target} R$ extra beyond your target).",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        TextButton(onClick = {
                            viewModel.addHistory(
                                "Pack Finder",
                                "Target $target R$ → ${formatCurrency(totalCost, CurrencyCode.USD)} for ${formatRobux(totalRobux)}"
                            )
                        }) { Text("Save to history") }
                    }
                }
            }
        }
    }
}

