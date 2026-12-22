package com.grandfrog.quickconsultation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.grandfrog.quickconsultation.ui.navigation.AppNavigation
import com.grandfrog.quickconsultation.ui.screens.DoctorsScreen
import com.grandfrog.quickconsultation.ui.theme.QuickConsultationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuickConsultationTheme {
                AppNavigation()
            }
        }
    }
}