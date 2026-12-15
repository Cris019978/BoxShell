package com.example.boxshell.ui

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.example.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  onSplashFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var showHint by remember { mutableStateOf(false) }

  val gifImageLoader = remember(context) {
    ImageLoader.Builder(context)
      .components {
        if (Build.VERSION.SDK_INT >= 28) {
          add(ImageDecoderDecoder.Factory())
        } else {
          add(GifDecoder.Factory())
        }
      }
      .build()
  }

  LaunchedEffect(Unit) {
    delay(700L)
    showHint = true
    delay(2400L)
    onSplashFinished()
  }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Color.Black)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onSplashFinished,
        )
        .testTag("splash_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(24.dp),
    ) {
      AsyncImage(
        model =
          ImageRequest.Builder(context)
            .data(R.raw.boxshell_intro)
            .build(),
        imageLoader = gifImageLoader,
        contentDescription = stringResource(R.string.app_name),
        contentScale = ContentScale.Fit,
        modifier =
          Modifier
            .size(240.dp)
            .clip(RoundedCornerShape(24.dp)),
      )

      Spacer(modifier = Modifier.height(20.dp))

      Text(
        text = "BOXSHELL",
        style = MaterialTheme.typography.displaySmall,
        color = Color.White,
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = stringResource(R.string.studio_name).uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.secondary,
      )

      Spacer(modifier = Modifier.height(28.dp))

      AnimatedVisibility(visible = showHint, enter = fadeIn()) {
        Text(
          text = stringResource(R.string.splash_skip),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier =
            Modifier
              .background(Color(0xFF14161E), RoundedCornerShape(50))
              .padding(horizontal = 16.dp, vertical = 8.dp),
        )
      }
    }
  }
}
