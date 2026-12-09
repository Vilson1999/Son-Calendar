package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CalendarSettings
import com.example.model.ColorIntensity
import com.example.model.HolidayCategory
import com.example.model.IndianHoliday
import com.example.model.PanchangDayInfo
import com.example.model.ThemePreference
import com.example.ui.theme.categoryAccentColor
import com.example.ui.theme.resolveDayColorStyle
import com.example.ui.theme.resolveWeekdayHeaderColors
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val SUNDAY_FIRST_HEADERS = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@Composable
fun CalendarScreen(
  uiState: CalendarUiState,
  selectableYears: List<Int>,
  onSelectMonth: (Int) -> Unit,
  onSelectYear: (Int) -> Unit,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onGoToToday: () -> Unit,
  onSelectDate: (LocalDate) -> Unit,
  onOpenSettings: () -> Unit,
) {
  val isDark =
    when (uiState.settings.themePreference) {
      ThemePreference.SYSTEM -> isSystemInDarkTheme()
      ThemePreference.LIGHT -> false
      ThemePreference.DARK -> true
    }

  val currentOnPreviousMonth by rememberUpdatedState(onPreviousMonth)
  val currentOnNextMonth by rememberUpdatedState(onNextMonth)

  Scaffold(
    modifier =
      Modifier.fillMaxSize().pointerInput(Unit) {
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
            if (totalDragX > 85f) {
              currentOnPreviousMonth()
            } else if (totalDragX < -85f) {
              currentOnNextMonth()
            }
          }
        }
      },
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      CalendarTopBar(
        currentYearMonth = uiState.currentYearMonth,
        today = uiState.today,
        selectableYears = selectableYears,
        onSelectMonth = onSelectMonth,
        onSelectYear = onSelectYear,
        onGoToToday = onGoToToday,
        onOpenSettings = onOpenSettings,
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 14.dp)
    ) {
      val isWideLayout = maxWidth >= 700.dp

      if (isWideLayout) {
        Row(
          modifier = Modifier.fillMaxSize().padding(bottom = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(
            modifier = Modifier.weight(1.15f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SingleMonthCalendarCard(
              yearMonth = uiState.currentYearMonth,
              selectedDate = uiState.selectedDate,
              today = uiState.today,
              holidaysByDate = uiState.holidaysByDate,
              settings = uiState.settings,
              isDark = isDark,
              onSelectDate = onSelectDate,
            )
          }

          CalendarDetailsAndHolidaysList(
            selectedDate = uiState.selectedDate,
            selectedDayHolidays = uiState.holidaysByDate[uiState.selectedDate].orEmpty(),
            selectedPanchang = uiState.panchangByDate[uiState.selectedDate],
            showPanchang = uiState.settings.showPanchangObservances,
            monthHolidays = uiState.monthHolidays,
            isDark = isDark,
            onSelectDate = onSelectDate,
            modifier = Modifier.weight(0.95f).fillMaxHeight(),
          )
        }
      } else {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SingleMonthCalendarCard(
            yearMonth = uiState.currentYearMonth,
            selectedDate = uiState.selectedDate,
            today = uiState.today,
            holidaysByDate = uiState.holidaysByDate,
            settings = uiState.settings,
            isDark = isDark,
            onSelectDate = onSelectDate,
          )

          CalendarDetailsAndHolidaysList(
            selectedDate = uiState.selectedDate,
            selectedDayHolidays = uiState.holidaysByDate[uiState.selectedDate].orEmpty(),
            selectedPanchang = uiState.panchangByDate[uiState.selectedDate],
            showPanchang = uiState.settings.showPanchangObservances,
            monthHolidays = uiState.monthHolidays,
            isDark = isDark,
            onSelectDate = onSelectDate,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun CalendarTopBar(
  currentYearMonth: YearMonth,
  today: LocalDate,
  selectableYears: List<Int>,
  onSelectMonth: (Int) -> Unit,
  onSelectYear: (Int) -> Unit,
  onGoToToday: () -> Unit,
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
      if (currentYearMonth != YearMonth.from(today)) {
        IconButton(
          onClick = onGoToToday,
          modifier =
            Modifier.align(Alignment.CenterStart)
              .minimumInteractiveComponentSize()
              .testTag("today_button"),
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_today),
            contentDescription = stringResource(R.string.action_today),
            tint = MaterialTheme.colorScheme.primary,
          )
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
      val isSelected = month.value == selectedMonth
      DropdownMenuItem(
        text = {
          Text(
            text = month.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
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
      val isSelected = year == selectedYear
      DropdownMenuItem(
        text = {
          Text(
            text = year.toString(),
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
        onClick = {
          onDismiss()
          onSelectYear(year)
        },
      )
    }
  }
}

@Composable
private fun SingleMonthCalendarCard(
  yearMonth: YearMonth,
  selectedDate: LocalDate,
  today: LocalDate,
  holidaysByDate: Map<LocalDate, List<IndianHoliday>>,
  settings: CalendarSettings,
  isDark: Boolean,
  onSelectDate: (LocalDate) -> Unit,
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
      AnimatedContent(
        targetState = yearMonth,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "SingleMonthTransition",
      ) { activeYm ->
        val grid = remember(activeYm) { buildVerticalWeekdayGrid(activeYm) }

        Column(
          verticalArrangement = Arrangement.spacedBy(5.dp),
          modifier = Modifier.fillMaxWidth().testTag("vertical_weekday_grid"),
        ) {
          SUNDAY_FIRST_HEADERS.forEachIndexed { dayRowIndex, dayLabel ->
            val isSunday = dayRowIndex == 0
            val headerColors = resolveWeekdayHeaderColors(isSunday = isSunday, isDark = isDark)
            val rowDates = grid[dayRowIndex]

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = headerColors.background,
                modifier =
                  Modifier.width(48.dp)
                    .height(43.dp)
                    .testTag("weekday_header_${dayLabel.lowercase()}"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = dayLabel,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    style =
                      MaterialTheme.typography.titleSmall.copy(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Bold,
                      ),
                    color = headerColors.text,
                  )
                }
              }

              rowDates.forEach { date ->
                if (date == null) {
                  Spacer(modifier = Modifier.weight(1f).height(43.dp))
                } else {
                  val dayHolidays = holidaysByDate[date].orEmpty()
                  DayCell(
                    date = date,
                    isToday = date == today,
                    isSelected = date == selectedDate,
                    isSunday = isSunday,
                    holidays = dayHolidays,
                    settings = settings,
                    isDark = isDark,
                    onClick = { onSelectDate(date) },
                    modifier = Modifier.weight(1f).height(43.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DayCell(
  date: LocalDate,
  isToday: Boolean,
  isSelected: Boolean,
  isSunday: Boolean,
  holidays: List<IndianHoliday>,
  settings: CalendarSettings,
  isDark: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val primaryCategory = holidays.minByOrNull { it.category.priority }?.category
  val colorStyle =
    resolveDayColorStyle(
      primaryCategory = primaryCategory,
      isSunday = isSunday,
      isDark = isDark,
      intensity = settings.colorIntensity,
    )

  val backgroundColor =
    colorStyle?.background ?: MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
  val dateTextColor = colorStyle?.dateText ?: MaterialTheme.colorScheme.onSurface
  val borderStroke =
    when {
      isSelected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
      isToday -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
      else -> null
    }

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(8.dp))
        .background(backgroundColor)
        .then(
          if (borderStroke != null) Modifier.border(borderStroke, RoundedCornerShape(8.dp))
          else Modifier
        )
        .clickable(onClick = onClick)
        .testTag("day_cell_$date"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.fillMaxSize().padding(2.dp),
    ) {
      if (isToday) {
        Box(
          modifier =
            Modifier.size(24.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = date.dayOfMonth.toString(),
            style =
              MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.SansSerif,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
              ),
            color = MaterialTheme.colorScheme.onPrimary,
          )
        }
      } else {
        Text(
          text = date.dayOfMonth.toString(),
          style =
            MaterialTheme.typography.titleSmall.copy(
              fontFamily = FontFamily.SansSerif,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
            ),
          color = dateTextColor,
        )
      }

      if (holidays.isNotEmpty()) {
        Spacer(modifier = Modifier.height(2.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          holidays.map { it.category }.distinct().take(3).forEach { category ->
            Box(
              modifier =
                Modifier.size(5.dp)
                  .clip(CircleShape)
                  .background(categoryAccentColor(category, isDark))
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SelectedDayCard(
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
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
      Text(
        text = selectedDate.format(dateFormatter),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = style?.dateText ?: MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      if (panchang != null) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text =
            "Vikram Samvat ${panchang.vikramSamvat} • ${panchang.masaName} ${panchang.paksha} ${panchang.tithiName} • ${panchang.nakshatraName}",
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("vikram_samvat_date"),
        )
      }

      val dayFestivals =
        remember(holidays) { holidays.filter { it.category != HolidayCategory.PANCHANG } }
      if (dayFestivals.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(6.dp))
        dayFestivals.forEachIndexed { idx, holiday ->
          if (idx > 0) Spacer(modifier = Modifier.height(5.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier.size(8.dp)
                  .clip(CircleShape)
                  .background(categoryAccentColor(holiday.category, isDark))
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = holiday.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${holiday.category.label} • ${holiday.stateTag}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      if (
        panchang != null &&
          (showPanchang ||
            panchang.isImportantGrahan ||
            panchang.importantMuhuratNote != null ||
            panchang.isImportantLagna ||
            panchang.isImportantSnanDaan ||
            panchang.importantVratNote != null)
      ) {
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(8.dp))
        Column(
          verticalArrangement = Arrangement.spacedBy(4.dp),
          modifier = Modifier.fillMaxWidth().testTag("panchang_timings"),
        ) {
          if (showPanchang || panchang.isImportantGrahan) {
            PanchangTimingRow(
              label = "Grahan",
              value = panchang.grahanNote ?: "None",
              highlight = panchang.grahanNote != null,
            )
          }
          if (showPanchang || panchang.importantMuhuratNote != null) {
            PanchangTimingRow(
              label = "Muhurat",
              value =
                if (showPanchang) {
                  "Abhijit ${panchang.abhijitMuhurat} • Brahma ${panchang.brahmaMuhurat} • Rahu ${panchang.rahuKaal}"
                } else {
                  panchang.importantMuhuratNote!!
                },
            )
          }
          if (showPanchang || panchang.isImportantLagna) {
            PanchangTimingRow(
              label = "Lagna",
              value = "${panchang.udayaLagna} • ${panchang.lagnaMuhuratNote}",
            )
          }
          if (showPanchang || panchang.isImportantSnanDaan) {
            PanchangTimingRow(
              label = "Snan/Daan",
              value = panchang.snanDaanNote,
            )
          }
          if (showPanchang || panchang.importantVratNote != null) {
            PanchangTimingRow(
              label = "Vrat",
              value = if (showPanchang) panchang.vratNote else panchang.importantVratNote!!,
            )
          }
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

@Composable
private fun CalendarDetailsAndHolidaysList(
  selectedDate: LocalDate,
  selectedDayHolidays: List<IndianHoliday>,
  selectedPanchang: PanchangDayInfo?,
  showPanchang: Boolean,
  monthHolidays: List<IndianHoliday>,
  isDark: Boolean,
  onSelectDate: (LocalDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val monthFestivalsAndHolidays =
    remember(monthHolidays) { monthHolidays.filter { it.category != HolidayCategory.PANCHANG } }

  LazyColumn(
    modifier = modifier.fillMaxWidth().testTag("month_holidays_list"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    contentPadding = PaddingValues(bottom = 20.dp),
  ) {
    item(key = "selected_day_card") {
      SelectedDayCard(
        selectedDate = selectedDate,
        holidays = selectedDayHolidays,
        panchang = selectedPanchang,
        showPanchang = showPanchang,
        isDark = isDark,
      )
    }

    item(key = "holidays_header") {
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.festivals_and_holidays),
          style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, lineHeight = 22.sp),
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "${monthFestivalsAndHolidays.size}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    if (monthFestivalsAndHolidays.isNotEmpty()) {
      items(
        items = monthFestivalsAndHolidays,
        key = { "${it.date}_${it.title}" },
      ) { holiday ->
        val style =
          resolveDayColorStyle(
            primaryCategory = holiday.category,
            isSunday = holiday.date.dayOfWeek.value == 7,
            isDark = isDark,
            intensity = ColorIntensity.SOFT,
          )
        val isDateSelected = holiday.date == selectedDate

        Surface(
          onClick = { onSelectDate(holiday.date) },
          shape = RoundedCornerShape(10.dp),
          color =
            if (isDateSelected) {
              style?.background ?: MaterialTheme.colorScheme.primaryContainer
            } else {
              MaterialTheme.colorScheme.surface
            },
          border =
            BorderStroke(
              width = if (isDateSelected) 1.5.dp else 1.dp,
              color =
                if (isDateSelected) {
                  style?.accent ?: MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                },
            ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = style?.badgeBackground ?: MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.size(width = 46.dp, height = 46.dp),
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Text(
                  text = holiday.date.dayOfMonth.toString(),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = style?.dateText ?: MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text =
                    holiday.date.dayOfWeek
                      .getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                      .uppercase(Locale.ENGLISH),
                  style = MaterialTheme.typography.labelSmall,
                  fontSize = 10.sp,
                  color = style?.dateText ?: MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = holiday.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "${holiday.category.label} • ${holiday.stateTag}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Icon(
              painter = painterResource(R.drawable.ic_celebration),
              contentDescription = null,
              tint = categoryAccentColor(holiday.category, isDark),
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

/**
 * Builds a 7-row (Sunday..Saturday) by N-week-column grid for vertical Indian wall-calendar layout.
 */
private fun buildVerticalWeekdayGrid(yearMonth: YearMonth): List<List<LocalDate?>> {
  val firstDay = yearMonth.atDay(1)
  val leadingBlanks = firstDay.dayOfWeek.value % 7
  val totalDays = yearMonth.lengthOfMonth()
  val totalWeeks = (leadingBlanks + totalDays + 6) / 7
  val grid = List(7) { MutableList<LocalDate?>(totalWeeks) { null } }

  for (day in 1..totalDays) {
    val linearIndex = leadingBlanks + day - 1
    val weekdayRow = linearIndex % 7
    val weekCol = linearIndex / 7
    grid[weekdayRow][weekCol] = yearMonth.atDay(day)
  }
  return grid
}
