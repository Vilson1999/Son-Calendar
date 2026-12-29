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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.ui.theme.isDarkThemeActive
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
  onTogglePanchang: () -> Unit,
  onSelectDate: (LocalDate) -> Unit,
  onOpenSettings: () -> Unit,
) {
  val isDark = isDarkThemeActive(uiState.settings.themePreference)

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
        showPanchang = uiState.settings.showPanchangObservances,
        selectableYears = selectableYears,
        onSelectMonth = onSelectMonth,
        onSelectYear = onSelectYear,
        onTogglePanchang = onTogglePanchang,
        onOpenSettings = onOpenSettings,
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 14.dp)
    ) {
      val isWideLayout = maxWidth >= 700.dp
      val calendarCard: @Composable () -> Unit = {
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
      val detailsList: @Composable (Modifier) -> Unit = { paneModifier ->
        CalendarDetailsAndHolidaysList(
          currentYearMonth = uiState.currentYearMonth,
          today = uiState.today,
          selectedDate = uiState.selectedDate,
          selectedDayHolidays = uiState.holidaysByDate[uiState.selectedDate].orEmpty(),
          selectedPanchang = uiState.panchangByDate[uiState.selectedDate],
          showPanchang = uiState.settings.showPanchangObservances,
          monthHolidays = uiState.monthHolidays,
          isDark = isDark,
          onSelectDate = onSelectDate,
          modifier = paneModifier,
        )
      }

      if (isWideLayout) {
        Row(
          modifier = Modifier.fillMaxSize().padding(bottom = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(
            modifier = Modifier.weight(1.15f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            calendarCard()
          }
          detailsList(Modifier.weight(0.95f).fillMaxHeight())
        }
      } else {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          calendarCard()
          detailsList(Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun CalendarTopBar(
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
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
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
      val dateTextStyle =
        MaterialTheme.typography.titleSmall.copy(
          fontFamily = FontFamily.SansSerif,
          fontSize = 16.sp,
          lineHeight = 20.sp,
          fontWeight = FontWeight.Bold,
        )
      Box(
        modifier =
          if (isToday) {
            Modifier.size(26.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
          } else {
            Modifier
          },
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = date.dayOfMonth.toString(),
          style = dateTextStyle,
          color = if (isToday) MaterialTheme.colorScheme.onPrimary else dateTextColor,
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
      if (dayFestivals.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(6.dp))
        dayFestivals.forEachIndexed { idx, holiday ->
          if (idx > 0) Spacer(modifier = Modifier.height(6.dp))
          Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier.padding(top = 6.dp)
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(categoryAccentColor(holiday.category, isDark))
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
      }

      if (panchang != null && showPanchang) {
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(6.dp))
        Column(
          verticalArrangement = Arrangement.spacedBy(2.dp),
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

@Composable
private fun CalendarDetailsAndHolidaysList(
  currentYearMonth: YearMonth,
  today: LocalDate,
  selectedDate: LocalDate,
  selectedDayHolidays: List<IndianHoliday>,
  selectedPanchang: PanchangDayInfo?,
  showPanchang: Boolean,
  monthHolidays: List<IndianHoliday>,
  isDark: Boolean,
  onSelectDate: (LocalDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val groupedByDate =
    remember(monthHolidays) {
      monthHolidays
        .groupBy { it.date }
        .entries
        .sortedBy { it.key }
        .map { it.key to it.value }
    }

  val targetScrollIndex =
    remember(currentYearMonth, today, groupedByDate) {
      firstUpcomingHolidayGroupIndex(
        currentYearMonth = currentYearMonth,
        today = today,
        groupedDates = groupedByDate.map { it.first },
      )
    }
  val listState = rememberLazyListState(initialFirstVisibleItemIndex = targetScrollIndex)
  LaunchedEffect(currentYearMonth, targetScrollIndex) {
    listState.scrollToItem(targetScrollIndex)
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(max = 220.dp)
          .verticalScroll(rememberScrollState()),
    ) {
      SelectedDayCard(
        selectedDate = selectedDate,
        holidays = selectedDayHolidays,
        panchang = selectedPanchang,
        showPanchang = showPanchang,
        isDark = isDark,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.festivals_and_holidays),
        style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, lineHeight = 22.sp),
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = "${monthHolidays.size}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
      )
    }

    LazyColumn(
      state = listState,
      modifier = Modifier.weight(1f).fillMaxWidth().testTag("month_holidays_list"),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(bottom = 20.dp),
    ) {
      if (groupedByDate.isNotEmpty()) {
        items(
          items = groupedByDate,
          key = { (date, _) -> date.toString() },
        ) { (date, dayHolidays) ->
        val primaryHoliday =
          dayHolidays.minByOrNull { it.category.priority } ?: dayHolidays.first()
        val style =
          resolveDayColorStyle(
            primaryCategory = primaryHoliday.category,
            isSunday = date.dayOfWeek.value == 7,
            isDark = isDark,
            intensity = ColorIntensity.SOFT,
          )
        val isDateSelected = date == selectedDate

        Surface(
          onClick = { onSelectDate(date) },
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
          modifier = Modifier.fillMaxWidth().testTag("holiday_date_card_$date"),
        ) {
          val hasMultiple = dayHolidays.size > 1
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .then(if (hasMultiple) Modifier.height(IntrinsicSize.Min) else Modifier)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = style?.badgeBackground ?: MaterialTheme.colorScheme.surfaceVariant,
              modifier =
                if (hasMultiple) {
                  Modifier.width(46.dp)
                    .fillMaxHeight()
                    .heightIn(min = 46.dp)
                    .testTag("holiday_date_badge_$date")
                } else {
                  Modifier.size(width = 46.dp, height = 46.dp)
                    .testTag("holiday_date_badge_$date")
                },
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize(),
              ) {
                Text(
                  text = date.dayOfMonth.toString(),
                  style =
                    MaterialTheme.typography.titleMedium.copy(
                      fontSize = 16.sp,
                      fontWeight = FontWeight.Bold,
                    ),
                  color = style?.dateText ?: MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text =
                    date.dayOfWeek
                      .getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                      .uppercase(Locale.ENGLISH),
                  style =
                    MaterialTheme.typography.labelSmall.copy(
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                    ),
                  color = style?.dateText ?: MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              dayHolidays.forEachIndexed { idx, holiday ->
                if (idx > 0) {
                  HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = holiday.title,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = "${holiday.category.label} • ${holiday.stateTag}",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    }
  }
}
}

/**
 * Returns the index of the first date group on or after [today] when viewing the current month,
 * or 0 when viewing another month or when no upcoming observances remain in the month.
 */
internal fun firstUpcomingHolidayGroupIndex(
  currentYearMonth: YearMonth,
  today: LocalDate,
  groupedDates: List<LocalDate>,
): Int {
  if (currentYearMonth != YearMonth.from(today) || groupedDates.isEmpty()) return 0
  return groupedDates.indexOfFirst { !it.isBefore(today) }.coerceAtLeast(0)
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
