package com.smartcallmanager.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcallmanager.app.navigation.ScmNavGraph
import com.smartcallmanager.app.presentation.theme.SmartCallManagerTheme
import com.smartcallmanager.app.viewmodel.SmartCallViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SmartCallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            SmartCallManagerTheme(darkTheme = uiState.preferences.isDarkTheme) {
                ScmNavGraph(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionsAndSims()
    }
}
