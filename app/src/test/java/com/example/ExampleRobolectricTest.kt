package com.example

import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.ocr.OcrResult
import com.example.ocr.ScanImageSource
import com.example.ocr.TextOcrEngine
import com.example.ui.ScanTextScreen
import com.example.ui.ScanViewModel
import com.example.ui.theme.ScanTextTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun appMetadataAndSampleDrawableAreConfiguredCorrectly() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("ScanText Test", context.getString(R.string.app_name))
    assertEquals("au.scantext.prototype", context.packageName)

    val options = BitmapFactory.Options().apply { inScaled = false }
    val sampleBitmap =
      BitmapFactory.decodeResource(
        context.resources,
        R.drawable.img_sample_note_1796512233871,
        options,
      )
    assertNotNull("Bundled sample note bitmap should decode cleanly", sampleBitmap)
    assertTrue("Sample bitmap width should be positive", sampleBitmap.width > 0)
    assertTrue("Sample bitmap height should be positive", sampleBitmap.height > 0)
  }

  @Test
  fun trySampleRunsSharedOcrPipelineAllowsEditingAndCopiesToClipboard() {
    val recordedSources = mutableListOf<ScanImageSource>()
    val fakeEngine =
      object : TextOcrEngine {
        override suspend fun recognize(source: ScanImageSource): OcrResult {
          recordedSources += source
          return OcrResult.Success(text = "Two blue folders", blockCount = 1)
        }

        override fun close() = Unit
      }
    val viewModel = ScanViewModel(ocrEngine = fakeEngine)

    composeTestRule.setContent {
      ScanTextTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        ScanTextScreen(
          uiState = uiState,
          onPickPhotoClick = {},
          onTrySampleClick = viewModel::onTrySample,
          onTextChanged = viewModel::onTextChanged,
          onRescanClick = viewModel::onRescanCurrent,
          onClearClick = viewModel::onClear,
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("copy_button").assertIsNotEnabled()

    composeTestRule.onNodeWithTag("try_sample_button").performClick()
    composeTestRule.waitForIdle()

    assertEquals(1, recordedSources.size)
    assertTrue(recordedSources.first() is ScanImageSource.SampleNote)

    composeTestRule
      .onNodeWithTag("recognized_text_field")
      .assertTextContains("Two blue folders")
    composeTestRule.onNodeWithTag("copy_button").assertIsEnabled()

    composeTestRule.onNodeWithTag("recognized_text_field").performTextInput(" on desk")
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("copy_button").performClick()
    composeTestRule.waitForIdle()

    val context = ApplicationProvider.getApplicationContext<Context>()
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val copiedText = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
    assertTrue(
      "Clipboard should contain recognized text after Copy",
      copiedText?.contains("Two blue folders") == true,
    )
  }

  @Test
  fun noWordsFoundDisplaysHelpfulRetryMessage() {
    val fakeEngine =
      object : TextOcrEngine {
        override suspend fun recognize(source: ScanImageSource): OcrResult = OcrResult.NoWordsFound

        override fun close() = Unit
      }
    val viewModel = ScanViewModel(ocrEngine = fakeEngine)

    composeTestRule.setContent {
      ScanTextTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        ScanTextScreen(
          uiState = uiState,
          onPickPhotoClick = {},
          onTrySampleClick = viewModel::onTrySample,
          onTextChanged = viewModel::onTextChanged,
          onRescanClick = viewModel::onRescanCurrent,
          onClearClick = viewModel::onClear,
        )
      }
    }

    viewModel.onPhotoPicked(Uri.parse("content://media/picker/0/photo/1"))
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("no_words_found_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("retry_pick_photo_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("retry_try_sample_button").performScrollTo().assertIsDisplayed()
  }
}
