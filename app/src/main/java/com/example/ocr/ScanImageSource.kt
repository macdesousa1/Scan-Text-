package com.example.ocr

import android.net.Uri
import androidx.annotation.DrawableRes

sealed interface ScanImageSource {
  data class PickedPhoto(val uri: Uri) : ScanImageSource

  data class SampleNote(@DrawableRes val drawableResId: Int) : ScanImageSource
}

sealed interface OcrResult {
  data class Success(val text: String, val blockCount: Int) : OcrResult

  data object NoWordsFound : OcrResult

  data class Error(val message: String, val cause: Throwable? = null) : OcrResult
}

interface TextOcrEngine : AutoCloseable {
  suspend fun recognize(source: ScanImageSource): OcrResult
}
