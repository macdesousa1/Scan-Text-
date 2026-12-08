package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ScanTextScreen
import com.example.ui.ScanViewModel
import com.example.ui.theme.ScanTextTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      ScanTextTheme {
        val context = LocalContext.current
        val scanViewModel: ScanViewModel = viewModel(factory = ScanViewModel.factory(context))
        val uiState by scanViewModel.uiState.collectAsStateWithLifecycle()

        val photoPickerLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
          ) { selectedUri ->
            scanViewModel.onPhotoPicked(selectedUri)
          }

        ScanTextScreen(
          uiState = uiState,
          onPickPhotoClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          onTrySampleClick = scanViewModel::onTrySample,
          onTextChanged = scanViewModel::onTextChanged,
          onRescanClick = scanViewModel::onRescanCurrent,
          onClearClick = scanViewModel::onClear,
        )
      }
    }
  }
}
