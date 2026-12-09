package com.example.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LauncherIconBackdrop
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  isDataReady: Boolean,
  onFinished: () -> Unit,
) {
  var startAnimation by remember { mutableStateOf(false) }
  var minDurationElapsed by remember { mutableStateOf(false) }

  val scale by
    animateFloatAsState(
      targetValue = if (startAnimation) 1f else 0.85f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
      label = "SplashScale",
    )

  val alpha by
    animateFloatAsState(
      targetValue = if (startAnimation) 1f else 0f,
      animationSpec = tween(durationMillis = 380),
      label = "SplashAlpha",
    )

  LaunchedEffect(Unit) {
    startAnimation = true
    delay(1150L)
    minDurationElapsed = true
  }

  LaunchedEffect(minDurationElapsed, isDataReady) {
    if (minDurationElapsed && isDataReady) {
      onFinished()
    }
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors =
              listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                MaterialTheme.colorScheme.background,
              )
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 24.dp)
        .testTag("custom_splash_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.scale(scale).alpha(alpha),
    ) {
      Surface(
        shape = RoundedCornerShape(36.dp),
        color = LauncherIconBackdrop,
        shadowElevation = 10.dp,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.size(152.dp).testTag("splash_app_icon"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Image(
            painter = painterResource(R.drawable.utsav_calendar_icon_1796712604253),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(116.dp).clip(RoundedCornerShape(24.dp)),
          )
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      Text(
        text = stringResource(R.string.app_name),
        style =
          MaterialTheme.typography.headlineMedium.copy(
            fontSize = 38.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.Bold,
          ),
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("splash_app_name"),
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = stringResource(R.string.about_developer_name),
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
          ),
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("splash_developer_name"),
      )
    }
  }
}
