package com.example.ocr

import android.content.Context
import android.graphics.BitmapFactory
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * Bundled on-device ML Kit Latin OCR engine.
 *
 * Both user-picked photos and the bundled sample note execute through the exact
 * same [processInputImage] recognizer path with zero network or cloud calls.
 */
class MlKitTextOcrEngine(
  private val appContext: Context,
  private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : TextOcrEngine {

  private val recognizer: TextRecognizer by lazy {
    TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
  }

  override suspend fun recognize(source: ScanImageSource): OcrResult {
    return try {
      val inputImage = withContext(ioDispatcher) { buildInputImage(source) }
      processInputImage(inputImage)
    } catch (e: IOException) {
      OcrResult.Error(
        message = "Unable to open the selected image. Please choose another photo.",
        cause = e,
      )
    } catch (e: IllegalStateException) {
      OcrResult.Error(
        message = e.message ?: "Image could not be decoded for recognition.",
        cause = e,
      )
    } catch (e: Exception) {
      OcrResult.Error(
        message = e.localizedMessage ?: "On-device text recognition failed.",
        cause = e,
      )
    }
  }

  private fun buildInputImage(source: ScanImageSource): InputImage {
    return when (source) {
      is ScanImageSource.PickedPhoto -> {
        InputImage.fromFilePath(appContext, source.uri)
      }
      is ScanImageSource.SampleNote -> {
        val options = BitmapFactory.Options().apply { inScaled = false }
        val bitmap =
          BitmapFactory.decodeResource(appContext.resources, source.drawableResId, options)
            ?: throw IllegalStateException("Could not load bundled sample note image.")
        InputImage.fromBitmap(bitmap, 0)
      }
    }
  }

  private suspend fun processInputImage(inputImage: InputImage): OcrResult {
    val visionText = recognizeText(inputImage)
    val formattedText = formatRecognizedText(visionText)
    return if (formattedText.isBlank()) {
      OcrResult.NoWordsFound
    } else {
      OcrResult.Success(text = formattedText, blockCount = visionText.textBlocks.size)
    }
  }

  private suspend fun recognizeText(inputImage: InputImage): Text =
    suspendCancellableCoroutine { continuation ->
      recognizer
        .process(inputImage)
        .addOnSuccessListener { visionText ->
          if (continuation.isActive) {
            continuation.resume(visionText)
          }
        }
        .addOnFailureListener { exception ->
          if (continuation.isActive) {
            continuation.resumeWithException(exception)
          }
        }
    }

  override fun close() {
    recognizer.close()
  }

  companion object {
    internal fun formatRecognizedText(visionText: Text): String {
      if (visionText.textBlocks.isEmpty()) {
        return visionText.text.trim()
      }
      return visionText.textBlocks
        .map { block -> block.text.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(separator = "\n\n")
        .trim()
    }
  }
}
