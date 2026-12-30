package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
internal fun CalendarTopBar(
  currentYearMonth: YearMonth,
  showPanchang: Boolean,
  selectableYears: List<Int>,
  onSelectMonth: (Int) -> Unit,
  onSelectYear: (Int) -> Unit,
  onTogglePanchang: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  var monthMenuExpanded by remember { mutableStateOf(false) }
  var yearMenuExpanded by remember { mutableStateOf(false) }

  Surface(
    color = MaterialTheme.colorScheme.background,
    modifier =
      Modifier.fillMaxWidth()
        .windowInsetsPadding(
          WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
        ),
  ) {
    Box(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
      IconButton(
        onClick = onTogglePanchang,
        modifier =
          Modifier.align(Alignment.CenterStart)
            .minimumInteractiveComponentSize()
            .testTag("swastika_panchang_button"),
      ) {
        Surface(
          shape = CircleShape,
          color =
            if (showPanchang) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          border =
            BorderStroke(
              width = 1.dp,
              color =
                if (showPanchang) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            ),
          modifier = Modifier.size(36.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              painter = painterResource(R.drawable.ic_swastika),
              contentDescription = stringResource(R.string.action_toggle_panchang),
              tint =
                if (showPanchang) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.align(Alignment.Center).testTag("month_year_pill"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        ) {
          Box {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier =
                Modifier.clip(RoundedCornerShape(50))
                  .clickable { monthMenuExpanded = true }
                  .minimumInteractiveComponentSize()
                  .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
                  .testTag("month_dropdown_button"),
            ) {
              Text(
                text = currentYearMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.width(2.dp))
              Icon(
                painter = painterResource(R.drawable.ic_arrow_drop_down),
                contentDescription = stringResource(R.string.action_select_month),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
            }

            MonthDropdownMenu(
              expanded = monthMenuExpanded,
              selectedMonth = currentYearMonth.monthValue,
              onDismiss = { monthMenuExpanded = false },
              onSelectMonth = onSelectMonth,
            )
          }

          VerticalDivider(
            modifier = Modifier.height(22.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
          )

          Box {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier =
                Modifier.clip(RoundedCornerShape(50))
                  .clickable { yearMenuExpanded = true }
                  .minimumInteractiveComponentSize()
                  .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp)
                  .testTag("year_dropdown_button"),
            ) {
              Text(
                text = currentYearMonth.year.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Icon(
                painter = painterResource(R.drawable.ic_arrow_drop_down),
                contentDescription = stringResource(R.string.action_select_year),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
            }

            YearDropdownMenu(
              expanded = yearMenuExpanded,
              selectedYear = currentYearMonth.year,
              selectableYears = selectableYears,
              onDismiss = { yearMenuExpanded = false },
              onSelectYear = onSelectYear,
            )
          }
        }
      }

      IconButton(
        onClick = onOpenSettings,
        modifier =
          Modifier.align(Alignment.CenterEnd)
            .minimumInteractiveComponentSize()
            .testTag("settings_button"),
      ) {
        Icon(
          painter = painterResource(R.drawable.ic_settings),
          contentDescription = stringResource(R.string.action_settings),
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
private fun MonthDropdownMenu(
  expanded: Boolean,
  selectedMonth: Int,
  onDismiss: () -> Unit,
  onSelectMonth: (Int) -> Unit,
) {
  DropdownMenu(
    expanded = expanded,
    onDismissRequest = onDismiss,
    modifier = Modifier.heightIn(max = 360.dp).testTag("month_dropdown_menu"),
  ) {
    Month.entries.forEach { month ->
      SelectorDropdownItem(
        label = month.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
        isSelected = month.value == selectedMonth,
        onClick = {
          onDismiss()
          onSelectMonth(month.value)
        },
      )
    }
  }
}

@Composable
private fun YearDropdownMenu(
  expanded: Boolean,
  selectedYear: Int,
  selectableYears: List<Int>,
  onDismiss: () -> Unit,
  onSelectYear: (Int) -> Unit,
) {
  val yearScrollState = rememberScrollState()
  val density = LocalDensity.current
  LaunchedEffect(expanded, selectedYear) {
    if (expanded) {
      val index = selectableYears.indexOf(selectedYear).coerceAtLeast(0)
      val itemHeightPx = with(density) { 48.dp.toPx() }
      val offsetPx = (index * itemHeightPx - itemHeightPx * 2.5f).toInt().coerceAtLeast(0)
      yearScrollState.scrollTo(offsetPx)
    }
  }

  DropdownMenu(
    expanded = expanded,
    onDismissRequest = onDismiss,
    scrollState = yearScrollState,
    modifier = Modifier.heightIn(max = 320.dp).testTag("year_dropdown_menu"),
  ) {
    selectableYears.forEach { year ->
      SelectorDropdownItem(
        label = year.toString(),
        isSelected = year == selectedYear,
        onClick = {
          onDismiss()
          onSelectYear(year)
        },
      )
    }
  }
}

@Composable
private fun SelectorDropdownItem(
  label: String,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  DropdownMenuItem(
    text = {
      Text(
        text = label,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
        color =
          if (isSelected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurface,
      )
    },
    trailingIcon = {
      if (isSelected) {
        Icon(
          painter = painterResource(R.drawable.ic_check),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
      }
    },
    onClick = onClick,
  )
}
