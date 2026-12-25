package com.aryansh.rbxvaluecalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.aryansh.rbxvaluecalculator.navigation.AppNavigation
import com.aryansh.rbxvaluecalculator.ui.theme.RbxCalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RbxCalculatorTheme {
                AppNavigation()
            }
        }
    }
}