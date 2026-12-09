package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.ColorIntensity
import com.example.model.HolidayCategory

// Warm Indian Almanac Light Palette
val WarmIvoryBackground = Color(0xFFFAF6F0)
val WarmPaperSurface = Color(0xFFFFFFFF)
val WarmSandVariant = Color(0xFFF3ECE1)
val SaffronTerracotta = Color(0xFFC84B11)
val SaffronContainer = Color(0xFFFFDBD0)
val DeepTerracotta = Color(0xFF8C2D04)
val PeacockTeal = Color(0xFF00695C)
val PeacockContainer = Color(0xFFCFECE7)
val RoyalPlum = Color(0xFF5E35B1)
val PlumContainer = Color(0xFFEDE7F6)
val CharcoalInk = Color(0xFF1F1A17)
val MutedStone = Color(0xFF6B5E57)
val WarmOutline = Color(0xFFE3D8CC)
val LauncherIconBackdrop = Color(0xFFBF4307)

// Warm Almanac Dark Palette
val DarkEspressoBackground = Color(0xFF151210)
val DarkSurface = Color(0xFF1F1A17)
val DarkSurfaceVariant = Color(0xFF2C241F)
val DarkSaffron = Color(0xFFFF8A50)
val DarkSaffronContainer = Color(0xFF5D2105)
val DarkPeacock = Color(0xFF4DB6AC)
val DarkPlum = Color(0xFFCE93D8)
val WarmCreamInk = Color(0xFFF5EFE8)
val DarkMutedStone = Color(0xFFB5A89F)
val DarkOutline = Color(0xFF423730)

data class DayColorStyle(
  val background: Color,
  val dateText: Color,
  val accent: Color,
  val badgeBackground: Color,
)

data class WeekdayHeaderColors(
  val background: Color,
  val text: Color,
)

fun resolveWeekdayHeaderColors(isSunday: Boolean, isDark: Boolean): WeekdayHeaderColors =
  if (isSunday) {
    WeekdayHeaderColors(
      background = if (isDark) Color(0xFF2D1919) else Color(0xFFFDECEC),
      text = if (isDark) Color(0xFFEF9A9A) else Color(0xFFC62828),
    )
  } else {
    WeekdayHeaderColors(
      background = if (isDark) Color(0xFF172D1C) else Color(0xFFE4F4E7),
      text = if (isDark) Color(0xFF81C784) else Color(0xFF1B6E2D),
    )
  }

fun categoryAccentColor(category: HolidayCategory, isDark: Boolean): Color =
  when (category) {
    HolidayCategory.NATIONAL -> if (isDark) Color(0xFFFF7961) else Color(0xFFC62828)
    HolidayCategory.FESTIVAL -> if (isDark) Color(0xFFFFB74D) else Color(0xFFD96B00)
    HolidayCategory.JAYANTI -> if (isDark) Color(0xFFCE93D8) else Color(0xFF5E35B1)
    HolidayCategory.DAYS -> if (isDark) Color(0xFF80CBC4) else Color(0xFF00838F)
    HolidayCategory.REGIONAL -> if (isDark) Color(0xFF4DB6AC) else Color(0xFF00796B)
    HolidayCategory.PANCHANG -> if (isDark) Color(0xFF90CAF9) else Color(0xFF283593)
  }

fun resolveDayColorStyle(
  primaryCategory: HolidayCategory?,
  isSunday: Boolean,
  isDark: Boolean,
  intensity: ColorIntensity,
): DayColorStyle? {
  val vivid = intensity == ColorIntensity.VIVID
  return when (primaryCategory) {
    HolidayCategory.NATIONAL ->
      DayColorStyle(
        background =
          when {
            isDark && vivid -> Color(0xFF4E1B16)
            isDark -> Color(0xFF381714)
            vivid -> Color(0xFFFFDDD7)
            else -> Color(0xFFFFEEEC)
          },
        dateText = if (isDark) Color(0xFFFF9E94) else Color(0xFFB71C1C),
        accent = categoryAccentColor(HolidayCategory.NATIONAL, isDark),
        badgeBackground = if (isDark) Color(0xFF69231C) else Color(0xFFFFC9C1),
      )

    HolidayCategory.FESTIVAL ->
      DayColorStyle(
        background =
          when {
            isDark && vivid -> Color(0xFF47300A)
            isDark -> Color(0xFF33240C)
            vivid -> Color(0xFFFFE8BD)
            else -> Color(0xFFFFF4DC)
          },
        dateText = if (isDark) Color(0xFFFFCC80) else Color(0xFFA04700),
        accent = categoryAccentColor(HolidayCategory.FESTIVAL, isDark),
        badgeBackground = if (isDark) Color(0xFF61420D) else Color(0xFFFFDA99),
      )

    HolidayCategory.JAYANTI ->
      DayColorStyle(
        background =
          when {
            isDark && vivid -> Color(0xFF33214D)
            isDark -> Color(0xFF261B38)
            vivid -> Color(0xFFE7DCFA)
            else -> Color(0xFFF3EEFC)
          },
        dateText = if (isDark) Color(0xFFE1BEE7) else Color(0xFF4A148C),
        accent = categoryAccentColor(HolidayCategory.JAYANTI, isDark),
        badgeBackground = if (isDark) Color(0xFF482E6B) else Color(0xFFD6C4F5),
      )

    HolidayCategory.DAYS ->
      DayColorStyle(
        background =
          when {
            isDark && vivid -> Color(0xFF10343B)
            isDark -> Color(0xFF0E252B)
            vivid -> Color(0xFFD0F0F5)
            else -> Color(0xFFE6F7FA)
          },
        dateText = if (isDark) Color(0xFF80DEEA) else Color(0xFF006064),
        accent = categoryAccentColor(HolidayCategory.DAYS, isDark),
        badgeBackground = if (isDark) Color(0xFF164A54) else Color(0xFFB2EBF2),
      )

    HolidayCategory.REGIONAL ->
      DayColorStyle(
        background =
          when {
            isDark && vivid -> Color(0xFF0E3934)
            isDark -> Color(0xFF0E2926)
            vivid -> Color(0xFFD1F2EB)
            else -> Color(0xFFE8F8F5)
          },
        dateText = if (isDark) Color(0xFF80CBC4) else Color(0xFF005B4F),
        accent = categoryAccentColor(HolidayCategory.REGIONAL, isDark),
        badgeBackground = if (isDark) Color(0xFF14524B) else Color(0xFFB3E8DD),
      )

    HolidayCategory.PANCHANG ->
      DayColorStyle(
        background =
          when {
            isDark && vivid -> Color(0xFF192642)
            isDark -> Color(0xFF151E33)
            vivid -> Color(0xFFE3ECFC)
            else -> Color(0xFFEEF3FC)
          },
        dateText = if (isDark) Color(0xFF90CAF9) else Color(0xFF1A237E),
        accent = categoryAccentColor(HolidayCategory.PANCHANG, isDark),
        badgeBackground = if (isDark) Color(0xFF243761) else Color(0xFFC8D9FA),
      )

    null ->
      if (isSunday) {
        DayColorStyle(
          background = if (isDark) Color(0xFF2A1818) else Color(0xFFFDF0EF),
          dateText = if (isDark) Color(0xFFEF9A9A) else Color(0xFFC62828),
          accent = if (isDark) Color(0xFFEF9A9A) else Color(0xFFC62828),
          badgeBackground = if (isDark) Color(0xFF3D2121) else Color(0xFFFBE0DE),
        )
      } else {
        null
      }
  }
}
