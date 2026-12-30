package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HinduMonthPeriodEngine
import com.example.data.HinduMonthRange
import com.example.data.SacredPeriodRange
import com.example.model.LunarSystem
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HinduMonthsSheet(
  year: Int,
  today: LocalDate,
  lunarSystem: LunarSystem,
  onJumpToMonth: (YearMonth) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val periods = remember(year, lunarSystem) { HinduMonthPeriodEngine.getYearPeriods(year, lunarSystem) }
  val dateFmt = remember { DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH) }
  val hasMalmaas = remember(periods) { periods.months.any { it.isAdhika } }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    modifier = Modifier.testTag("hindu_months_sheet"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          painter = painterResource(R.drawable.ic_swastika),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = "${stringResource(R.string.hindu_months_title)} • $year",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f),
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = periods.lunarSystemLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      HorizontalDivider(
        modifier = Modifier.padding(top = 12.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
      )

      LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        item(key = "header_sacred") {
          Text(
            text = stringResource(R.string.section_sacred_periods),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 2.dp),
          )
        }

        items(
          items = periods.sacredPeriods,
          key = { "sacred_${it.title}_${it.startDate}" },
        ) { period ->
          val isActive = !today.isBefore(period.startDate) && !today.isAfter(period.endDate)
          SacredPeriodRow(
            period = period,
            isActive = isActive,
            dateFmt = dateFmt,
            onClick = {
              onJumpToMonth(YearMonth.from(period.startDate))
              onDismiss()
            },
          )
        }

        if (!hasMalmaas) {
          item(key = "no_malmaas") {
            Text(
              text = stringResource(R.string.no_malmaas_year),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
          }
        }

        item(key = "spacer_months") {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.section_hindu_months),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 2.dp),
          )
        }

        items(
          items = periods.months,
          key = { "month_${it.name}_${it.startDate}" },
        ) { month ->
          val isActive = !today.isBefore(month.startDate) && !today.isAfter(month.endDate)
          HinduMonthRow(
            month = month,
            isActive = isActive,
            dateFmt = dateFmt,
            onClick = {
              onJumpToMonth(YearMonth.from(month.startDate))
              onDismiss()
            },
          )
        }
      }
    }
  }
}

@Composable
private fun SacredPeriodRow(
  period: SacredPeriodRange,
  isActive: Boolean,
  dateFmt: DateTimeFormatter,
  onClick: () -> Unit,
) {
  val bgColor =
    when {
      isActive -> MaterialTheme.colorScheme.primaryContainer
      period.isHighlighted -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
      else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }
  val borderColor =
    when {
      isActive -> MaterialTheme.colorScheme.primary
      period.isHighlighted -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
      else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
    }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = bgColor,
    border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = period.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (isActive) {
            ActiveNowBadge()
          }
        }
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

@Composable
private fun HinduMonthRow(
  month: HinduMonthRange,
  isActive: Boolean,
  dateFmt: DateTimeFormatter,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color =
      if (isActive) MaterialTheme.colorScheme.primaryContainer
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
    border =
      BorderStroke(
        width = if (isActive) 1.5.dp else 1.dp,
        color =
          if (isActive) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
      ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = month.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (isActive || month.isAdhika) FontWeight.Bold else FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (isActive) {
            ActiveNowBadge()
          }
        }
        Text(
          text = "${month.startDate.format(dateFmt)} – ${month.endDate.format(dateFmt)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun ActiveNowBadge() {
  Surface(
    shape = RoundedCornerShape(50),
    color = MaterialTheme.colorScheme.primary,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = stringResource(R.string.badge_active_now),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
      )
    }
  }
}
