package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.model.CalendarSettings
import com.example.model.ColorIntensity
import com.example.model.IndiaState
import com.example.model.ThemePreference

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  settings: CalendarSettings,
  onUpdateSettings: ((CalendarSettings) -> CalendarSettings) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val stateRows = remember { IndiaState.entries.chunked(3) }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
          ),
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("settings_back_button"),
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_arrow_back),
              contentDescription = stringResource(R.string.action_back),
            )
          }
        },
        title = {
          Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.titleLarge,
          )
        },
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        SettingsFolderCard(
          title = stringResource(R.string.folder_state_area),
          isExpanded = settings.folderStateAreaOpen,
          testTag = "folder_state_area",
          onToggleExpand = {
            onUpdateSettings { it.copy(folderStateAreaOpen = !it.folderStateAreaOpen) }
          },
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 10.dp),
          ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
              Text(
                text =
                  "Active Area: ${settings.selectedState.displayName} (${settings.selectedState.lunarSystem.label})",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text =
                  "Choose any of the 28 states for local Grahan, Muhurat, Lagna, Snan/Daan & Vrat timings. Festivals & holidays always show from All India.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth().testTag("states_3col_grid"),
          ) {
            stateRows.forEach { rowStates ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                rowStates.forEach { state ->
                  val selected = settings.selectedState == state
                  Surface(
                    onClick = { onUpdateSettings { it.copy(selectedState = state) } },
                    shape = RoundedCornerShape(8.dp),
                    color =
                      if (selected) MaterialTheme.colorScheme.primaryContainer
                      else MaterialTheme.colorScheme.surfaceVariant,
                    border =
                      BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color =
                          if (selected) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                      ),
                    modifier =
                      Modifier.weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("state_item_${state.code.lowercase()}"),
                  ) {
                    Column(
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.Center,
                      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                    ) {
                      Text(
                        text = state.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(
                          fontSize = 11.sp,
                          lineHeight = 13.sp,
                        ),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color =
                          if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                          else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = state.code,
                        style = MaterialTheme.typography.labelSmall.copy(
                          fontSize = 9.sp,
                          lineHeight = 11.sp,
                        ),
                        color =
                          if (selected) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontWeight = FontWeight.SemiBold,
                      )
                    }
                  }
                }
                repeat(3 - rowStates.size) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }
      }

      item {
        SettingsFolderCard(
          title = stringResource(R.string.folder_appearance),
          isExpanded = settings.folderAppearanceOpen,
          testTag = "folder_appearance",
          onToggleExpand = {
            onUpdateSettings { it.copy(folderAppearanceOpen = !it.folderAppearanceOpen) }
          },
        ) {
          Text(
            text = "Theme",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp, bottom = 6.dp),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ThemePreference.entries.forEach { pref ->
              val selected = settings.themePreference == pref
              Surface(
                onClick = { onUpdateSettings { it.copy(themePreference = pref) } },
                shape = RoundedCornerShape(8.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
              ) {
                Text(
                  text =
                    when (pref) {
                      ThemePreference.SYSTEM -> "System"
                      ThemePreference.LIGHT -> "Light"
                      ThemePreference.DARK -> "Dark"
                    },
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  color =
                    if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Color Intensity",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ColorIntensity.entries.forEach { intensity ->
              val selected = settings.colorIntensity == intensity
              Surface(
                onClick = { onUpdateSettings { it.copy(colorIntensity = intensity) } },
                shape = RoundedCornerShape(8.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
              ) {
                Text(
                  text = intensity.label,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  color =
                    if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = "Show Panchang, Grahan & Vrats",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Grahan, Ekadashi, Purnima, Amavasya, Pradosh, Sankashti & Sankranti",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = settings.showPanchangObservances,
              onCheckedChange = { checked ->
                onUpdateSettings { it.copy(showPanchangObservances = checked) }
              },
            )
          }
        }
      }

      item {
        SettingsFolderCard(
          title = stringResource(R.string.folder_about),
          isExpanded = settings.folderAboutOpen,
          testTag = "folder_about",
          onToggleExpand = {
            onUpdateSettings { it.copy(folderAboutOpen = !it.folderAboutOpen) }
          },
        ) {
          AboutInfoRow(label = "App Name", value = stringResource(R.string.app_name))
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
          AboutInfoRow(
            label = "Version",
            value = "${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
          AboutInfoRow(label = "Supported OS", value = "Android 9.0 – 16 (API 28–36)")
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
          AboutInfoRow(label = "Year Range", value = "1980 – 2050")
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
          AboutInfoRow(label = "Mode", value = "100% Offline • No Background Service")
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
          AboutInfoRow(label = "Developer", value = stringResource(R.string.about_developer_name))
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
          AboutInfoRow(label = "Package", value = "com.soncalendar.vilson")
        }
      }
    }
  }
}

@Composable
private fun SettingsFolderCard(
  title: String,
  isExpanded: Boolean,
  testTag: String,
  onToggleExpand: () -> Unit,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Surface(
        onClick = onToggleExpand,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag(testTag),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            painter =
              painterResource(
                if (isExpanded) R.drawable.ic_folder_open else R.drawable.ic_folder_closed
              ),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
          Icon(
            painter =
              painterResource(
                if (isExpanded) R.drawable.ic_expand_less else R.drawable.ic_expand_more
              ),
            contentDescription = if (isExpanded) "Collapse folder" else "Expand folder",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      AnimatedVisibility(visible = isExpanded) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
        ) {
          HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
            modifier = Modifier.padding(bottom = 8.dp),
          )
          content()
        }
      }
    }
  }
}

@Composable
private fun AboutInfoRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyLarge,
      fontWeight = FontWeight.Medium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
