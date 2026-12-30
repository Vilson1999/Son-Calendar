package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ColorIntensity
import com.example.model.HolidayCategory
import com.example.model.IndianHoliday
import com.example.model.PanchangDayInfo
import com.example.ui.theme.categoryAccentColor
import com.example.ui.theme.resolveDayColorStyle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

internal enum class DetailsTab {
  TODAY,
  ALL,
}

@Composable
internal fun CalendarTabPills(
  selectedTab: DetailsTab,
  onSelectTab: (DetailsTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val currentOnSelectTab by rememberUpdatedState(onSelectTab)
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .pointerInput(Unit) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var totalDragX = 0f
            val dragStart =
              awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                totalDragX += over
                change.consume()
              }
            if (dragStart != null) {
              horizontalDrag(dragStart.id) { change ->
                totalDragX += change.positionChange().x
                change.consume()
              }
              if (totalDragX < -50f) {
                currentOnSelectTab(DetailsTab.ALL)
              } else if (totalDragX > 50f) {
                currentOnSelectTab(DetailsTab.TODAY)
              }
            }
          }
        }
        .testTag("tab_pill_bar"),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    NarrowLongPill(
      label = stringResource(R.string.tab_today),
      selected = selectedTab == DetailsTab.TODAY,
      onClick = { onSelectTab(DetailsTab.TODAY) },
      modifier = Modifier.weight(1f).testTag("tab_pill_today"),
    )
    NarrowLongPill(
      label = stringResource(R.string.tab_all),
      selected = selectedTab == DetailsTab.ALL,
      onClick = { onSelectTab(DetailsTab.ALL) },
      modifier = Modifier.weight(1f).testTag("tab_pill_all"),
    )
  }
}

@Composable
private fun NarrowLongPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surface,
      animationSpec = tween(durationMillis = 180),
      label = "TabPillBg",
    )
  val borderColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
      animationSpec = tween(durationMillis = 180),
      label = "TabPillBorder",
    )
  val textColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      animationSpec = tween(durationMillis = 180),
      label = "TabPillText",
    )

  // Preserve a 48.dp touch target height while rendering a sleek 32.dp narrow capsule pill.
  Box(
    modifier = modifier.heightIn(min = 48.dp).clip(CircleShape).clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = CircleShape,
      color = bgColor,
      border = BorderStroke(1.dp, borderColor),
      modifier = Modifier.fillMaxWidth().height(32.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Text(
          text = label,
          style =
            MaterialTheme.typography.labelLarge.copy(
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
            ),
          color = textColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
internal fun SelectedDayCard(
  selectedDate: LocalDate,
  holidays: List<IndianHoliday>,
  panchang: PanchangDayInfo?,
  showPanchang: Boolean,
  isDark: Boolean,
) {
  val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH) }
  val primaryCategory = holidays.minByOrNull { it.category.priority }?.category
  val style =
    resolveDayColorStyle(
      primaryCategory = primaryCategory,
      isSunday = selectedDate.dayOfWeek.value == 7,
      isDark = isDark,
      intensity = ColorIntensity.SOFT,
    )

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = style?.background ?: MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    border =
      BorderStroke(1.dp, (style?.accent ?: MaterialTheme.colorScheme.outline).copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().testTag("selected_day_card"),
  ) {
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
      Text(
        text = selectedDate.format(dateFormatter),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = style?.dateText ?: MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (panchang != null) {
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text =
            "${panchang.masaName} ${panchang.paksha} ${panchang.tithiName} • ${panchang.nakshatraName}",
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.testTag("panchang_lunar_date"),
        )
      }

      val dayFestivals =
        remember(holidays) { holidays.filter { it.category != HolidayCategory.PANCHANG } }
      Spacer(modifier = Modifier.height(8.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
      Spacer(modifier = Modifier.height(8.dp))

      if (dayFestivals.isNotEmpty()) {
        dayFestivals.forEachIndexed { idx, holiday ->
          if (idx > 0) Spacer(modifier = Modifier.height(8.dp))
          Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              painter = painterResource(resolveHolidayIconRes(holiday)),
              contentDescription = null,
              tint = categoryAccentColor(holiday.category, isDark),
              modifier = Modifier.padding(top = 2.dp).size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = holiday.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${holiday.category.label} • ${holiday.stateTag}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        Text(
          text = stringResource(R.string.no_festival_today),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (panchang != null && showPanchang) {
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(8.dp))
        Column(
          verticalArrangement = Arrangement.spacedBy(3.dp),
          modifier = Modifier.fillMaxWidth().testTag("panchang_timings"),
        ) {
          PanchangTimingRow(
            label = "Grahan",
            value = panchang.grahanNote ?: "None",
            highlight = panchang.grahanNote != null,
          )
          PanchangTimingRow(
            label = "Muhurat",
            value =
              "Abhijit ${panchang.abhijitMuhurat} • Brahma ${panchang.brahmaMuhurat} • Rahu ${panchang.rahuKaal}",
          )
          PanchangTimingRow(
            label = "Lagna",
            value = "${panchang.udayaLagna} • ${panchang.lagnaMuhuratNote}",
          )
          PanchangTimingRow(
            label = "Snan/Daan",
            value = panchang.snanDaanNote,
          )
          PanchangTimingRow(
            label = "Vrat",
            value = panchang.vratNote,
          )
        }
      }
    }
  }
}

@Composable
private fun PanchangTimingRow(
  label: String,
  value: String,
  highlight: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      text = "$label:",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = if (highlight) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.width(66.dp),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall,
      color =
        if (highlight) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f),
    )
  }
}
