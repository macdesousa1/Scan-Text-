package com.example.ui

import com.example.ocr.ScanImageSource

sealed interface ScanStatus {
  data object Idle : ScanStatus

  data object Scanning : ScanStatus

  data class Recognized(val blockCount: Int) : ScanStatus

  data object NoWordsFound : ScanStatus

  data class Error(val detail: String?) : ScanStatus
}

data class ScanUiState(
  val selectedSource: ScanImageSource? = null,
  val status: ScanStatus = ScanStatus.Idle,
  val editableText: String = "",
) {
  val isScanning: Boolean
    get() = status is ScanStatus.Scanning

  val hasText: Boolean
    get() = editableText.isNotBlank()

  val wordCount: Int
    get() =
      editableText
        .trim()
        .takeIf { it.isNotEmpty() }
        ?.split(Regex("\\s+"))
        ?.size ?: 0

  val charCount: Int
    get() = editableText.length
}
