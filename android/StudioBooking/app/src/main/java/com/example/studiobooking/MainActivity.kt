package com.example.studiobooking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.studiobooking.ui.BookingScreen
import com.example.studiobooking.ui.theme.StudioBookingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudioBookingTheme {
                Surface(Modifier.fillMaxSize()) { BookingScreen() }
            }
        }
    }
}
