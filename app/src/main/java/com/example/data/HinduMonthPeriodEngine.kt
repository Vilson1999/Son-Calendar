package com.example.data

import com.example.data.AstronomyMath.julianDayIst
import com.example.data.AstronomyMath.snapshotAt
import com.example.model.LunarSystem
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap

data class HinduMonthRange(
  val name: String,
  val startDate: LocalDate,
  val endDate: LocalDate,
  val isAdhika: Boolean = false,
)

data class SacredPeriodRange(
  val title: String,
  val subtitle: String,
  val startDate: LocalDate,
  val endDate: LocalDate,
  val isHighlighted: Boolean = false,
)

data class YearHinduPeriods(
  val year: Int,
  val lunarSystemLabel: String,
  val months: List<HinduMonthRange>,
  val sacredPeriods: List<SacredPeriodRange>,
)

/**
 * Pure offline astronomical calculator for Hindu lunar month ranges (Chaitra–Phalguna with
 * popular Hindi names like Sawan, Bhadon, Jeth, Kartik) and sacred periods (Khar Maas,
 * Malmaas / Adhika Maas, Chaturmas, Pitru Paksha, Sawan, Kartik, Magh).
 */
object HinduMonthPeriodEngine {

  private val HINDI_MONTH_DISPLAY_NAMES =
    listOf(
      "Chaitra (Chait)",
      "Vaishakha (Baisakh)",
      "Jyeshtha (Jeth)",
      "Ashadha (Asarh)",
      "Shravana (Sawan)",
      "Bhadrapada (Bhadon)",
      "Ashwin (Kwar)",
      "Kartika (Kartik)",
      "Margashirsha (Aghan)",
      "Pausha (Poos)",
      "Magha (Magh)",
      "Phalguna (Phagun)",
    )

  private val cache = ConcurrentHashMap<Pair<Int, LunarSystem>, YearHinduPeriods>()

  fun getYearPeriods(
    year: Int,
    lunarSystem: LunarSystem = LunarSystem.PURNIMANTA,
  ): YearHinduPeriods =
    cache.getOrPut(year to lunarSystem) { computeYearPeriods(year, lunarSystem) }

  private fun computeYearPeriods(
    year: Int,
    lunarSystem: LunarSystem,
  ): YearHinduPeriods {
    val yearStart = LocalDate.of(year, 1, 1)
    val yearEnd = LocalDate.of(year, 12, 31)
    val scanStart = yearStart.minusDays(35)
    val scanEnd = yearEnd.plusDays(35)

    // Precompute snapshots across scan window once per year (~435 days)
    val snapshots = mutableListOf<Pair<LocalDate, LunarSnapshot>>()
    var cursor = scanStart
    while (!cursor.isAfter(scanEnd)) {
      snapshots.add(cursor to snapshotAt(julianDayIst(cursor, 6.0)))
      cursor = cursor.plusDays(1)
    }

    fun displayMasa(snap: LunarSnapshot): Pair<Int, Boolean> {
      val idx =
        if (lunarSystem == LunarSystem.PURNIMANTA && snap.tithi > 15 && !snap.isAdhikaMasa) {
          (snap.amantaMasaIndex + 1) % 12
        } else snap.amantaMasaIndex
      return idx to snap.isAdhikaMasa
    }

    val months = mutableListOf<HinduMonthRange>()
    var runKey: Pair<Int, Boolean>? = null
    var runStart: LocalDate = scanStart
    var runEnd: LocalDate = scanStart

    for ((date, snap) in snapshots) {
      val key = displayMasa(snap)
      if (runKey == null) {
        runKey = key
        runStart = date
        runEnd = date
      } else if (key == runKey) {
        runEnd = date
      } else {
        if (!runEnd.isBefore(yearStart) && !runStart.isAfter(yearEnd)) {
          val baseName = HINDI_MONTH_DISPLAY_NAMES[runKey.first]
          val label = if (runKey.second) "Adhika $baseName (Malmaas)" else baseName
          months.add(
            HinduMonthRange(
              name = label,
              startDate = runStart,
              endDate = runEnd,
              isAdhika = runKey.second,
            )
          )
        }
        runKey = key
        runStart = date
        runEnd = date
      }
    }
    if (runKey != null && !runEnd.isBefore(yearStart) && !runStart.isAfter(yearEnd)) {
      val baseName = HINDI_MONTH_DISPLAY_NAMES[runKey.first]
      val label = if (runKey.second) "Adhika $baseName (Malmaas)" else baseName
      months.add(HinduMonthRange(name = label, startDate = runStart, endDate = runEnd, isAdhika = runKey.second))
    }

    val sacredPeriods = mutableListOf<SacredPeriodRange>()

    // 1. Khar Maas (Sun in Dhanu rashi == 8, and Sun in Meena rashi == 11)
    addContinuousRanges(
      snapshots = snapshots,
      yearStart = yearStart,
      yearEnd = yearEnd,
      predicate = { it.sunRashi == 11 },
      title = "Khar Maas (Meena)",
      subtitle = "Inauspicious period • Sun in Meena Rashi",
      highlighted = true,
      out = sacredPeriods,
    )
    addContinuousRanges(
      snapshots = snapshots,
      yearStart = yearStart,
      yearEnd = yearEnd,
      predicate = { it.sunRashi == 8 },
      title = "Khar Maas (Dhanu)",
      subtitle = "Inauspicious period • Sun in Dhanu Rashi",
      highlighted = true,
      out = sacredPeriods,
    )

    // 2. Malmaas / Adhika Maas (Purushottam Maas)
    months
      .filter { it.isAdhika }
      .forEach { adhika ->
        sacredPeriods.add(
          SacredPeriodRange(
            title = "Malmaas / Purushottam Maas",
            subtitle = adhika.name,
            startDate = adhika.startDate,
            endDate = adhika.endDate,
            isHighlighted = true,
          )
        )
      }

    // 3. Chaturmas (Devshayani Ekadashi -> Devutthana Ekadashi)
    addContinuousRanges(
      snapshots = snapshots,
      yearStart = yearStart,
      yearEnd = yearEnd,
      predicate = { snap ->
        (!snap.isAdhikaMasa && snap.amantaMasaIndex == 3 && snap.tithi >= 11) ||
          snap.amantaMasaIndex in 4..6 ||
          (snap.amantaMasaIndex == 7 && (snap.isAdhikaMasa || snap.tithi <= 11))
      },
      title = "Chaturmas",
      subtitle = "Devshayani Ekadashi to Devutthana Ekadashi",
      highlighted = true,
      out = sacredPeriods,
    )

    // 4. Pitru Paksha / Shraddha (Ashwin Krishna Pratipada -> Mahalaya Amavasya)
    addContinuousRanges(
      snapshots = snapshots,
      yearStart = yearStart,
      yearEnd = yearEnd,
      predicate = { !it.isAdhikaMasa && it.amantaMasaIndex == 5 && it.tithi in 16..30 },
      title = "Pitru Paksha (Shraddha)",
      subtitle = "Ancestral remembrance fortnight ending on Mahalaya Amavasya",
      highlighted = false,
      out = sacredPeriods,
    )

    // 5. Key Sacred Months quick summary (Sawan, Kartik, Magh)
    val sacredMasaMap =
      listOf(
        4 to ("Sawan (Shravana Maas)" to "Sacred month of Lord Shiva"),
        7 to ("Kartik Maas" to "Sacred month of Diwali, Tulsi Vivah & Snan"),
        10 to ("Magh Maas" to "Sacred month of Sangam Snan & Magh Mela"),
      )
    for ((targetIdx, meta) in sacredMasaMap) {
      addContinuousRanges(
        snapshots = snapshots,
        yearStart = yearStart,
        yearEnd = yearEnd,
        predicate = { snap ->
          val (idx, isAdhika) = displayMasa(snap)
          !isAdhika && idx == targetIdx
        },
        title = meta.first,
        subtitle = meta.second,
        highlighted = false,
        out = sacredPeriods,
      )
    }

    return YearHinduPeriods(
      year = year,
      lunarSystemLabel = lunarSystem.label,
      months = months,
      sacredPeriods = sacredPeriods.sortedBy { it.startDate },
    )
  }

  private fun addContinuousRanges(
    snapshots: List<Pair<LocalDate, LunarSnapshot>>,
    yearStart: LocalDate,
    yearEnd: LocalDate,
    predicate: (LunarSnapshot) -> Boolean,
    title: String,
    subtitle: String,
    highlighted: Boolean,
    out: MutableList<SacredPeriodRange>,
  ) {
    var start: LocalDate? = null
    var end: LocalDate? = null
    for ((date, snap) in snapshots) {
      if (predicate(snap)) {
        if (start == null) start = date
        end = date
      } else if (start != null && end != null) {
        if (!end.isBefore(yearStart) && !start.isAfter(yearEnd)) {
          out.add(SacredPeriodRange(title, subtitle, start, end, highlighted))
        }
        start = null
        end = null
      }
    }
    if (start != null && end != null && !end.isBefore(yearStart) && !start.isAfter(yearEnd)) {
      out.add(SacredPeriodRange(title, subtitle, start, end, highlighted))
    }
  }
}
