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
import com.example.data.HinduMonthPeriodEngine
import com.example.model.ColorIntensity
import com.example.model.HolidayCategory
import com.example.model.IndianHoliday
import com.example.model.LunarSystem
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
    }
  }
}

@Composable
internal fun SelectedDayHinduMonthCard(
  selectedDate: LocalDate,
  lunarSystem: LunarSystem,
  onClick: () -> Unit,
) {
  val periods =
    remember(selectedDate.year, lunarSystem) {
      HinduMonthPeriodEngine.getYearPeriods(selectedDate.year, lunarSystem)
    }
  val activeMonth =
    remember(periods, selectedDate) {
      periods.months.firstOrNull { !selectedDate.isBefore(it.startDate) && !selectedDate.isAfter(it.endDate) }
    }
  val activePeriods =
    remember(periods, selectedDate) {
      periods.sacredPeriods.filter { !selectedDate.isBefore(it.startDate) && !selectedDate.isAfter(it.endDate) }
    }
  val dateFmt = remember { DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH) }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().testTag("selected_day_hindu_month_card"),
  ) {
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          painter = painterResource(R.drawable.ic_swastika),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = stringResource(R.string.heading_hindu_month),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
      Spacer(modifier = Modifier.height(8.dp))

      if (activeMonth != null) {
        Text(
          text = activeMonth.name,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.testTag("selected_day_hindu_month_name"),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "${activeMonth.startDate.format(dateFmt)} – ${activeMonth.endDate.format(dateFmt)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (activePeriods.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          activePeriods.forEach { period ->
            Surface(
              shape = RoundedCornerShape(8.dp),
              color =
                if (period.isHighlighted) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              border =
                BorderStroke(
                  width = 1.dp,
                  color =
                    if (period.isHighlighted) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                ),
              modifier = Modifier.fillMaxWidth().testTag("selected_day_period_${period.title}"),
            ) {
              Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Text(
                  text = period.title,
                  style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = period.subtitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "${period.startDate.format(dateFmt)} – ${period.endDate.format(dateFmt)}",
                  style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      } else {
        Text(
          text = stringResource(R.string.no_active_period_day),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
