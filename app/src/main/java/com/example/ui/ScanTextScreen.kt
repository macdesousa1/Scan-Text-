package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ocr.ScanImageSource
import com.example.ui.theme.ScanTextTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ScanTextScreen(
  uiState: ScanUiState,
  onPickPhotoClick: () -> Unit,
  onTrySampleClick: () -> Unit,
  onTextChanged: (String) -> Unit,
  onRescanClick: () -> Unit,
  onClearClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  var copiedRecently by remember { mutableStateOf(false) }

  LaunchedEffect(copiedRecently) {
    if (copiedRecently) {
      delay(1800L)
      copiedRecently = false
    }
  }

  val copiedMessage = stringResource(R.string.snackbar_copied)
  val nothingToCopyMessage = stringResource(R.string.snackbar_nothing_to_copy)

  val handleCopy: () -> Unit = {
    val textToCopy = uiState.editableText
    if (textToCopy.isBlank()) {
      coroutineScope.launch { snackbarHostState.showSnackbar(nothingToCopyMessage) }
    } else {
      copyToClipboard(context, textToCopy)
      copiedRecently = true
      coroutineScope.launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(copiedMessage)
      }
    }
  }

  val primaryTint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
  val surfaceTint = MaterialTheme.colorScheme.background

  Scaffold(
    modifier =
      modifier
        .fillMaxSize()
        .drawBehind {
          drawRect(color = surfaceTint)
          drawRect(
            brush =
              Brush.verticalGradient(
                colors = listOf(primaryTint, Color.Transparent),
                startY = 0f,
                endY = size.height * 0.34f,
              )
          )
        },
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      val isWideLayout = maxWidth >= 720.dp

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .widthIn(max = if (isWideLayout) 1040.dp else 620.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        StudioHeader()

        ActionDeck(
          isScanning = uiState.isScanning,
          onPickPhotoClick = onPickPhotoClick,
          onTrySampleClick = onTrySampleClick,
        )

        if (isWideLayout) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              SourceSection(
                uiState = uiState,
                onTrySampleClick = onTrySampleClick,
                onRescanClick = onRescanClick,
                onClearClick = onClearClick,
              )
            }
            Column(
              modifier = Modifier.weight(1.1f),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              ResultSection(
                uiState = uiState,
                copiedRecently = copiedRecently,
                onTextChanged = onTextChanged,
                onCopyClick = handleCopy,
                onPickPhotoClick = onPickPhotoClick,
                onTrySampleClick = onTrySampleClick,
                onRescanClick = onRescanClick,
              )
            }
          }
        } else {
          SourceSection(
            uiState = uiState,
            onTrySampleClick = onTrySampleClick,
            onRescanClick = onRescanClick,
            onClearClick = onClearClick,
          )
          ResultSection(
            uiState = uiState,
            copiedRecently = copiedRecently,
            onTextChanged = onTextChanged,
            onCopyClick = handleCopy,
            onPickPhotoClick = onPickPhotoClick,
            onTrySampleClick = onTrySampleClick,
            onRescanClick = onRescanClick,
          )
        }

        OfflineFooter()
      }
    }
  }
}

@Composable
private fun StudioHeader() {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.testTag("app_title"),
      )
      Text(
        text = stringResource(R.string.subtitle_on_device_ocr),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Spacer(modifier = Modifier.width(12.dp))

    Surface(
      color = MaterialTheme.colorScheme.primaryContainer,
      contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
      shape = CircleShape,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
      modifier = Modifier.testTag("local_only_badge"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = stringResource(R.string.cd_local_badge),
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = stringResource(R.string.badge_local_only),
          style = MaterialTheme.typography.labelSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun ActionDeck(
  isScanning: Boolean,
  onPickPhotoClick: () -> Unit,
  onTrySampleClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Button(
      onClick = onPickPhotoClick,
      enabled = !isScanning,
      contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
      shape = MaterialTheme.shapes.medium,
      elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
      modifier =
        Modifier
          .weight(1.15f)
          .heightIn(min = 52.dp)
          .testTag("pick_photo_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.PhotoLibrary,
        contentDescription = stringResource(R.string.cd_pick_photo),
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.action_pick_photo),
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
      )
    }

    FilledTonalButton(
      onClick = onTrySampleClick,
      enabled = !isScanning,
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      shape = MaterialTheme.shapes.medium,
      modifier =
        Modifier
          .weight(1f)
          .heightIn(min = 52.dp)
          .testTag("try_sample_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.AutoFixHigh,
        contentDescription = stringResource(R.string.cd_try_sample),
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.action_try_sample),
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun SourceSection(
  uiState: ScanUiState,
  onTrySampleClick: () -> Unit,
  onRescanClick: () -> Unit,
  onClearClick: () -> Unit,
) {
  val source = uiState.selectedSource
  if (source == null) {
    SampleShowcaseCard(onTrySampleClick = onTrySampleClick)
  } else {
    SelectedImageCard(
      source = source,
      isScanning = uiState.isScanning,
      onRescanClick = onRescanClick,
      onClearClick = onClearClick,
    )
  }
}

@Composable
private fun SampleShowcaseCard(onTrySampleClick: () -> Unit) {
  Card(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.large)
        .clickable(role = Role.Button, onClick = onTrySampleClick)
        .testTag("sample_note_preview_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = stringResource(R.string.hero_title),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.hero_body),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f)
            .clip(MaterialTheme.shapes.medium)
            .border(
              width = 1.dp,
              color = MaterialTheme.colorScheme.outlineVariant,
              shape = MaterialTheme.shapes.medium,
            )
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_sample_note_1796512233871),
          contentDescription = stringResource(R.string.cd_sample_thumbnail),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        ViewfinderCornersOverlay(
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
          modifier = Modifier.fillMaxSize().padding(14.dp),
        )
        Surface(
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
          contentColor = MaterialTheme.colorScheme.onSurface,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.DocumentScanner,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = stringResource(R.string.sample_card_title),
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.sample_card_caption),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = stringResource(R.string.action_try_sample),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
private fun SelectedImageCard(
  source: ScanImageSource,
  isScanning: Boolean,
  onRescanClick: () -> Unit,
  onClearClick: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("source_image_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.section_preview_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = CircleShape,
          ) {
            Text(
              text =
                when (source) {
                  is ScanImageSource.SampleNote -> stringResource(R.string.label_source_sample)
                  is ScanImageSource.PickedPhoto -> stringResource(R.string.label_source_photo)
                },
              style = MaterialTheme.typography.labelSmall,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onRescanClick,
            enabled = !isScanning,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("rescan_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.action_rescan),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onClearClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.cd_clear_button),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(
              width = 1.dp,
              color = MaterialTheme.colorScheme.outlineVariant,
              shape = MaterialTheme.shapes.medium,
            )
      ) {
        when (source) {
          is ScanImageSource.SampleNote -> {
            Image(
              painter = painterResource(id = source.drawableResId),
              contentDescription = stringResource(R.string.cd_source_image),
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize(),
            )
          }
          is ScanImageSource.PickedPhoto -> {
            AsyncImage(
              model = source.uri,
              contentDescription = stringResource(R.string.cd_source_image),
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }

        ViewfinderCornersOverlay(
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
          modifier = Modifier.fillMaxSize().padding(12.dp),
        )

        if (isScanning) {
          ScanningBeamOverlay(modifier = Modifier.fillMaxSize())
        }
      }
    }
  }
}

@Composable
private fun ResultSection(
  uiState: ScanUiState,
  copiedRecently: Boolean,
  onTextChanged: (String) -> Unit,
  onCopyClick: () -> Unit,
  onPickPhotoClick: () -> Unit,
  onTrySampleClick: () -> Unit,
  onRescanClick: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    AnimatedVisibility(
      visible = uiState.status is ScanStatus.Scanning,
      enter = fadeIn(spring()) + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      ScanningStatusBanner()
    }

    AnimatedVisibility(
      visible = uiState.status is ScanStatus.NoWordsFound,
      enter = fadeIn(spring()) + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      NoWordsFoundCallout(
        onPickPhotoClick = onPickPhotoClick,
        onTrySampleClick = onTrySampleClick,
      )
    }

    AnimatedVisibility(
      visible = uiState.status is ScanStatus.Error,
      enter = fadeIn(spring()) + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      val detail = (uiState.status as? ScanStatus.Error)?.detail
      ScanErrorCallout(
        detail = detail,
        onRescanClick = onRescanClick,
        onPickPhotoClick = onPickPhotoClick,
      )
    }

    EditableResultCard(
      uiState = uiState,
      copiedRecently = copiedRecently,
      onTextChanged = onTextChanged,
      onCopyClick = onCopyClick,
    )
  }
}

@Composable
private fun ScanningStatusBanner() {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("scanning_indicator"),
    color = MaterialTheme.colorScheme.primaryContainer,
    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    shape = MaterialTheme.shapes.medium,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      CircularProgressIndicator(
        modifier = Modifier.size(20.dp),
        strokeWidth = 2.5.dp,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = stringResource(R.string.status_scanning),
        style = MaterialTheme.typography.titleSmall,
      )
    }
  }
}

@Composable
private fun NoWordsFoundCallout(
  onPickPhotoClick: () -> Unit,
  onTrySampleClick: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("no_words_found_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.FindInPage,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.tertiary,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = stringResource(R.string.empty_ocr_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
      }

      Text(
        text = stringResource(R.string.empty_ocr_message),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onPickPhotoClick,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("retry_pick_photo_button"),
        ) {
          Text(
            text = stringResource(R.string.action_pick_photo),
            color = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
        OutlinedButton(
          onClick = onTrySampleClick,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("retry_try_sample_button"),
        ) {
          Text(
            text = stringResource(R.string.action_try_sample),
            color = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
      }
    }
  }
}

@Composable
private fun ScanErrorCallout(
  detail: String?,
  onRescanClick: () -> Unit,
  onPickPhotoClick: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("scan_error_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.ErrorOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = stringResource(R.string.error_ocr_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onErrorContainer,
        )
      }
      Text(
        text = detail?.takeIf { it.isNotBlank() } ?: stringResource(R.string.error_ocr_generic),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onErrorContainer,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onRescanClick,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        ) {
          Text(
            text = stringResource(R.string.action_rescan),
            color = MaterialTheme.colorScheme.onErrorContainer,
          )
        }
        OutlinedButton(
          onClick = onPickPhotoClick,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        ) {
          Text(
            text = stringResource(R.string.action_pick_photo),
            color = MaterialTheme.colorScheme.onErrorContainer,
          )
        }
      }
    }
  }
}

@Composable
private fun EditableResultCard(
  uiState: ScanUiState,
  copiedRecently: Boolean,
  onTextChanged: (String) -> Unit,
  onCopyClick: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("result_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = stringResource(R.string.section_result_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          val metricsText =
            if (uiState.wordCount == 1) {
              stringResource(R.string.metrics_single_word_chars, uiState.charCount)
            } else {
              stringResource(R.string.metrics_words_chars, uiState.wordCount, uiState.charCount)
            }
          Text(
            text =
              if (uiState.hasText) metricsText
              else stringResource(R.string.status_ready_prompt),
            style =
              if (uiState.hasText) MaterialTheme.typography.labelSmall
              else MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("text_metrics"),
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Button(
          onClick = onCopyClick,
          enabled = uiState.hasText && !uiState.isScanning,
          shape = MaterialTheme.shapes.medium,
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
          modifier = Modifier.heightIn(min = 48.dp).testTag("copy_button"),
        ) {
          AnimatedContent(
            targetState = copiedRecently,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "copy_button_state",
          ) { isCopied ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_button),
                modifier = Modifier.size(18.dp),
              )
              Text(
                text =
                  if (isCopied) stringResource(R.string.action_copied)
                  else stringResource(R.string.action_copy_text),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }

      OutlinedTextField(
        value = uiState.editableText,
        onValueChange = onTextChanged,
        enabled = !uiState.isScanning,
        placeholder = {
          Text(
            text = stringResource(R.string.hint_editable_text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
          )
        },
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
        minLines = 5,
        maxLines = 12,
        shape = MaterialTheme.shapes.medium,
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          ),
        modifier =
          Modifier
            .fillMaxWidth()
            .heightIn(min = 156.dp)
            .testTag("recognized_text_field"),
      )
    }
  }
}

@Composable
private fun ViewfinderCornersOverlay(color: Color, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val cornerLen = minOf(size.width, size.height) * 0.11f
    val stroke = 3.dp.toPx()

    // Top-left
    drawLine(color, Offset(0f, 0f), Offset(cornerLen, 0f), stroke, StrokeCap.Round)
    drawLine(color, Offset(0f, 0f), Offset(0f, cornerLen), stroke, StrokeCap.Round)

    // Top-right
    drawLine(color, Offset(size.width, 0f), Offset(size.width - cornerLen, 0f), stroke, StrokeCap.Round)
    drawLine(color, Offset(size.width, 0f), Offset(size.width, cornerLen), stroke, StrokeCap.Round)

    // Bottom-left
    drawLine(color, Offset(0f, size.height), Offset(cornerLen, size.height), stroke, StrokeCap.Round)
    drawLine(color, Offset(0f, size.height), Offset(0f, size.height - cornerLen), stroke, StrokeCap.Round)

    // Bottom-right
    drawLine(
      color,
      Offset(size.width, size.height),
      Offset(size.width - cornerLen, size.height),
      stroke,
      StrokeCap.Round,
    )
    drawLine(
      color,
      Offset(size.width, size.height),
      Offset(size.width, size.height - cornerLen),
      stroke,
      StrokeCap.Round,
    )
  }
}

@Composable
private fun ScanningBeamOverlay(modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "scan_beam")
  val progress by
    transition.animateFloat(
      initialValue = 0.08f,
      targetValue = 0.92f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1250, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "scan_beam_y",
    )
  val beamColor = MaterialTheme.colorScheme.primary

  Canvas(modifier = modifier) {
    val y = size.height * progress
    drawRect(
      brush =
        Brush.verticalGradient(
          colors = listOf(Color.Transparent, beamColor.copy(alpha = 0.24f), Color.Transparent),
          startY = (y - 36.dp.toPx()).coerceAtLeast(0f),
          endY = (y + 36.dp.toPx()).coerceAtMost(size.height),
        )
    )
    drawLine(
      color = beamColor,
      start = Offset(0f, y),
      end = Offset(size.width, y),
      strokeWidth = 2.5.dp.toPx(),
    )
  }
}

@Composable
private fun OfflineFooter() {
  Text(
    text = stringResource(R.string.footer_privacy_note),
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
  )
}

private fun copyToClipboard(context: Context, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText("Recognized text", text))
}

@Preview(showBackground = true)
@Composable
private fun ScanTextScreenIdlePreview() {
  ScanTextTheme {
    ScanTextScreen(
      uiState = ScanUiState(),
      onPickPhotoClick = {},
      onTrySampleClick = {},
      onTextChanged = {},
      onRescanClick = {},
      onClearClick = {},
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun ScanTextScreenRecognizedPreview() {
  ScanTextTheme {
    ScanTextScreen(
      uiState =
        ScanUiState(
          selectedSource = ScanImageSource.SampleNote(R.drawable.img_sample_note_1796512233871),
          status = ScanStatus.Recognized(blockCount = 1),
          editableText = "Two blue folders.",
        ),
      onPickPhotoClick = {},
      onTrySampleClick = {},
      onTextChanged = {},
      onRescanClick = {},
      onClearClick = {},
    )
  }
}
