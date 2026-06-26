package com.datec.egx.staff

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.datec.egx.staff.app.AppRootView
import com.datec.egx.staff.core.ui.theme.EGXStaffTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EGXStaffTheme {
                AppRootView()
            }
        }
    }
}
