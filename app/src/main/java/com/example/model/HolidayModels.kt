package com.example.model

import java.time.LocalDate

enum class HolidayCategory(val label: String, val priority: Int) {
  NATIONAL("National & Gazetted", 1),
  FESTIVAL("Festivals", 2),
  JAYANTI("Jayantis", 3),
  REGIONAL("Regional Events", 4),
  PANCHANG("Panchang & Vrats", 5),
}

enum class IndiaRegion(val label: String) {
  ALL_INDIA("All India"),
  NORTH("North India"),
  SOUTH("South India"),
  EAST("East India"),
  WEST("West India"),
  CENTRAL_NE("Central & North-East"),
}

enum class LunarSystem(val label: String) {
  PURNIMANTA("Purnimanta"),
  AMANTA("Amanta"),
}

enum class IndiaState(
  val displayName: String,
  val code: String,
  val region: IndiaRegion,
  val lunarSystem: LunarSystem,
  val latitude: Double,
  val longitude: Double,
  val sacredRiver: String,
) {
  ANDHRA_PRADESH("Andhra Pradesh", "AP", IndiaRegion.SOUTH, LunarSystem.AMANTA, 16.51, 80.65, "Krishna & Godavari"),
  ARUNACHAL_PRADESH("Arunachal Pradesh", "AR", IndiaRegion.CENTRAL_NE, LunarSystem.PURNIMANTA, 27.08, 93.61, "Siang & Lohit"),
  ASSAM("Assam", "AS", IndiaRegion.EAST, LunarSystem.AMANTA, 26.14, 91.74, "Brahmaputra"),
  BIHAR("Bihar", "BR", IndiaRegion.EAST, LunarSystem.PURNIMANTA, 25.59, 85.14, "Ganga & Gandak"),
  CHHATTISGARH("Chhattisgarh", "CG", IndiaRegion.CENTRAL_NE, LunarSystem.PURNIMANTA, 21.25, 81.63, "Mahanadi"),
  GOA("Goa", "GA", IndiaRegion.WEST, LunarSystem.AMANTA, 15.50, 73.83, "Mandovi & Zuari"),
  GUJARAT("Gujarat", "GJ", IndiaRegion.WEST, LunarSystem.AMANTA, 23.22, 72.64, "Narmada & Sabarmati"),
  HARYANA("Haryana", "HR", IndiaRegion.NORTH, LunarSystem.PURNIMANTA, 30.73, 76.78, "Saraswati & Yamuna"),
  HIMACHAL_PRADESH("Himachal Pradesh", "HP", IndiaRegion.NORTH, LunarSystem.PURNIMANTA, 31.10, 77.17, "Beas & Sutlej"),
  JHARKHAND("Jharkhand", "JH", IndiaRegion.EAST, LunarSystem.PURNIMANTA, 23.34, 85.31, "Subarnarekha & Damodar"),
  KARNATAKA("Karnataka", "KA", IndiaRegion.SOUTH, LunarSystem.AMANTA, 12.97, 77.59, "Kaveri & Tungabhadra"),
  KERALA("Kerala", "KL", IndiaRegion.SOUTH, LunarSystem.AMANTA, 8.52, 76.94, "Periyar & Bharathapuzha"),
  MADHYA_PRADESH("Madhya Pradesh", "MP", IndiaRegion.CENTRAL_NE, LunarSystem.PURNIMANTA, 23.26, 77.41, "Narmada & Shipra"),
  MAHARASHTRA("Maharashtra", "MH", IndiaRegion.WEST, LunarSystem.AMANTA, 19.08, 72.88, "Godavari & Krishna"),
  MANIPUR("Manipur", "MN", IndiaRegion.CENTRAL_NE, LunarSystem.AMANTA, 24.82, 93.94, "Imphal & Barak"),
  MEGHALAYA("Meghalaya", "ML", IndiaRegion.CENTRAL_NE, LunarSystem.AMANTA, 25.58, 91.89, "Umiam & Simsang"),
  MIZORAM("Mizoram", "MZ", IndiaRegion.CENTRAL_NE, LunarSystem.AMANTA, 23.73, 92.72, "Tlawng"),
  NAGALAND("Nagaland", "NL", IndiaRegion.CENTRAL_NE, LunarSystem.AMANTA, 25.67, 94.11, "Dhansiri"),
  ODISHA("Odisha", "OD", IndiaRegion.EAST, LunarSystem.PURNIMANTA, 20.30, 85.82, "Mahanadi & Baitarani"),
  PUNJAB("Punjab", "PB", IndiaRegion.NORTH, LunarSystem.PURNIMANTA, 30.73, 76.78, "Sutlej & Beas"),
  RAJASTHAN("Rajasthan", "RJ", IndiaRegion.NORTH, LunarSystem.PURNIMANTA, 26.91, 75.79, "Chambal & Pushkar"),
  SIKKIM("Sikkim", "SK", IndiaRegion.CENTRAL_NE, LunarSystem.PURNIMANTA, 27.33, 88.61, "Teesta & Rangeet"),
  TAMIL_NADU("Tamil Nadu", "TN", IndiaRegion.SOUTH, LunarSystem.AMANTA, 13.08, 80.27, "Kaveri & Vaigai"),
  TELANGANA("Telangana", "TG", IndiaRegion.SOUTH, LunarSystem.AMANTA, 17.39, 78.49, "Godavari & Krishna"),
  TRIPURA("Tripura", "TR", IndiaRegion.EAST, LunarSystem.AMANTA, 23.83, 91.29, "Gomati"),
  UTTAR_PRADESH("Uttar Pradesh", "UP", IndiaRegion.NORTH, LunarSystem.PURNIMANTA, 26.85, 80.95, "Ganga & Sangam"),
  UTTARAKHAND("Uttarakhand", "UK", IndiaRegion.NORTH, LunarSystem.PURNIMANTA, 30.32, 78.03, "Ganga & Alaknanda"),
  WEST_BENGAL("West Bengal", "WB", IndiaRegion.EAST, LunarSystem.AMANTA, 22.57, 88.36, "Ganga (Hooghly)"),
}

enum class ThemePreference(val label: String) {
  SYSTEM("System Default"),
  LIGHT("Light"),
  DARK("Dark"),
}

enum class ColorIntensity(val label: String) {
  SOFT("Soft Pastel"),
  VIVID("Vivid Festive"),
}

data class IndianHoliday(
  val date: LocalDate,
  val title: String,
  val category: HolidayCategory,
  val region: IndiaRegion,
  val stateTag: String,
  val summary: String,
)

data class PanchangDayInfo(
  val tithiName: String,
  val paksha: String,
  val tithiNumber: Int,
  val masaName: String,
  val isAdhikaMasa: Boolean,
  val nakshatraName: String,
  val yogaName: String,
  val karanaName: String,
  val vikramSamvat: Int,
  val shakaSamvat: Int,
  val rashiName: String,
  val state: IndiaState = IndiaState.UTTAR_PRADESH,
  val lunarSystemLabel: String = LunarSystem.PURNIMANTA.label,
  val sunriseIst: String = "",
  val sunsetIst: String = "",
  val brahmaMuhurat: String = "",
  val abhijitMuhurat: String = "",
  val rahuKaal: String = "",
  val udayaLagna: String = "",
  val lagnaMuhuratNote: String = "",
  val snanDaanNote: String = "",
  val vratNote: String = "",
  val grahanNote: String? = null,
  val isImportantGrahan: Boolean = false,
  val importantMuhuratNote: String? = null,
  val isImportantLagna: Boolean = false,
  val isImportantSnanDaan: Boolean = false,
  val importantVratNote: String? = null,
)

data class CalendarSettings(
  val themePreference: ThemePreference = ThemePreference.SYSTEM,
  val colorIntensity: ColorIntensity = ColorIntensity.VIVID,
  val selectedState: IndiaState = IndiaState.UTTAR_PRADESH,
  val showPanchangObservances: Boolean = true,
  val rememberLastMonth: Boolean = true,
  val lastViewedYear: Int? = null,
  val lastViewedMonth: Int? = null,
  val folderStateAreaOpen: Boolean = true,
  val folderAppearanceOpen: Boolean = true,
  val folderAboutOpen: Boolean = false,
) {
  /**
   * Festivals and holidays always show from All India.
   * When Panchang & Vrats toggle is off, very important Grahan events remain visible.
   */
  fun matches(holiday: IndianHoliday): Boolean =
    showPanchangObservances ||
      holiday.category != HolidayCategory.PANCHANG ||
      "Grahan" in holiday.title
}
