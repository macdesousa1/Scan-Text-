package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.ocr.MlKitTextOcrEngine
import com.example.ocr.OcrResult
import com.example.ocr.ScanImageSource
import com.example.ocr.TextOcrEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ScanViewModel(
  private val ocrEngine: TextOcrEngine,
  private val sampleDrawableResId: Int = R.drawable.img_sample_note_1796512233871,
) : ViewModel() {

  private val _uiState = MutableStateFlow(ScanUiState())
  val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

  private var activeScanJob: Job? = null

  fun onPhotoPicked(uri: Uri?) {
    if (uri == null) return
    scanSource(ScanImageSource.PickedPhoto(uri))
  }

  fun onTrySample() {
    scanSource(ScanImageSource.SampleNote(sampleDrawableResId))
  }

  fun onRescanCurrent() {
    val current = _uiState.value.selectedSource ?: return
    scanSource(current)
  }

  fun onTextChanged(updatedText: String) {
    _uiState.update { current -> current.copy(editableText = updatedText) }
  }

  fun onClear() {
    activeScanJob?.cancel()
    activeScanJob = null
    _uiState.value = ScanUiState()
  }

  private fun scanSource(source: ScanImageSource) {
    activeScanJob?.cancel()
    _uiState.update {
      it.copy(selectedSource = source, status = ScanStatus.Scanning, editableText = "")
    }
    activeScanJob =
      viewModelScope.launch {
        when (val result = ocrEngine.recognize(source)) {
          is OcrResult.Success -> {
            _uiState.update { current ->
              current.copy(
                status = ScanStatus.Recognized(blockCount = result.blockCount),
                editableText = result.text,
              )
            }
          }
          is OcrResult.NoWordsFound -> {
            _uiState.update { current ->
              current.copy(status = ScanStatus.NoWordsFound, editableText = "")
            }
          }
          is OcrResult.Error -> {
            _uiState.update { current ->
              current.copy(status = ScanStatus.Error(detail = result.message), editableText = "")
            }
          }
        }
      }
  }

  override fun onCleared() {
    activeScanJob?.cancel()
    ocrEngine.close()
    super.onCleared()
  }

  companion object {
    fun factory(context: Context): ViewModelProvider.Factory {
      val appContext = context.applicationContext
      return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          require(modelClass.isAssignableFrom(ScanViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
          }
          return ScanViewModel(ocrEngine = MlKitTextOcrEngine(appContext)) as T
        }
      }
    }
  }
}
