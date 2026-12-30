package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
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
import com.example.ui.theme.LauncherIconBackdrop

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
    bottomBar = { SettingsAppFooter() },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding).testTag("settings_list"),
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
          val activeLabel =
            if (settings.showAllIndia) {
              stringResource(R.string.all_india_title)
            } else {
              "${settings.selectedState.displayName} • ${settings.selectedState.region.label}"
            }
          Text(
            text = activeLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
          )

          Surface(
            onClick = { onUpdateSettings { it.copy(showAllIndia = true) } },
            shape = RoundedCornerShape(10.dp),
            color =
              if (settings.showAllIndia) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceVariant,
            border =
              BorderStroke(
                width = if (settings.showAllIndia) 1.5.dp else 1.dp,
                color =
                  if (settings.showAllIndia) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
              ),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(bottom = 8.dp)
                .testTag("state_item_all_india"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Text(
                text = stringResource(R.string.all_india_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color =
                  if (settings.showAllIndia) MaterialTheme.colorScheme.onPrimaryContainer
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = stringResource(R.string.all_india_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (settings.showAllIndia) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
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
                  val selected = !settings.showAllIndia && settings.selectedState == state
                  Surface(
                    onClick = {
                      onUpdateSettings { it.copy(showAllIndia = false, selectedState = state) }
                    },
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
          SettingsSectionLabel(text = "Theme", modifier = Modifier.padding(top = 4.dp, bottom = 6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ThemePreference.entries.forEach { pref ->
              OptionChip(
                label = pref.label,
                selected = settings.themePreference == pref,
                onClick = { onUpdateSettings { it.copy(themePreference = pref) } },
                modifier = Modifier.weight(1f),
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          SettingsSectionLabel(text = "Color Intensity", modifier = Modifier.padding(bottom = 6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ColorIntensity.entries.forEach { intensity ->
              OptionChip(
                label = intensity.label,
                selected = settings.colorIntensity == intensity,
                onClick = { onUpdateSettings { it.copy(colorIntensity = intensity) } },
                modifier = Modifier.weight(1f),
              )
            }
          }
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
private fun SettingsSectionLabel(text: String, modifier: Modifier = Modifier) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.primary,
    fontWeight = FontWeight.Bold,
    modifier = modifier,
  )
}

@Composable
private fun OptionChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(8.dp),
    color =
      if (selected) MaterialTheme.colorScheme.primaryContainer
      else MaterialTheme.colorScheme.surfaceVariant,
    modifier = modifier.minimumInteractiveComponentSize(),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color =
        if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
    )
  }
}

@Composable
private fun SettingsAppFooter() {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier.fillMaxWidth().testTag("settings_app_footer"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .windowInsetsPadding(
            WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
          )
    ) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = LauncherIconBackdrop,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
          modifier = Modifier.size(46.dp).testTag("settings_footer_app_icon"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Image(
              painter = painterResource(R.drawable.utsav_calendar_icon_1796712604253),
              contentDescription = stringResource(R.string.app_name),
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)),
            )
          }
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("settings_footer_app_name"),
          )
          Text(
            text = stringResource(R.string.about_developer_name),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("settings_footer_developer_name"),
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "v${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier =
              Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("settings_footer_app_version"),
          )
        }
      }
    }
  }
}
