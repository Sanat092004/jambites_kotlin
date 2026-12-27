package com.sanat.jambites.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.i18n.AppLanguage

/**
 * Compact utility top bar: corridor selector pill, DEMO pill, EN/हि toggle, and theme toggle icon.
 * All interactive controls honor the >= 48.dp in-car touch target guideline.
 */
@Composable
fun JambitesTopBar(
    corridorTitle: String,
    language: AppLanguage,
    themeMode: ThemeMode,
    onCorridorClick: () -> Unit,
    onDemoClick: () -> Unit,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val corridorCd = stringResource(R.string.action_select_corridor)
    val demoCd = stringResource(R.string.action_open_demo)
    val langCd = stringResource(R.string.action_switch_language)
    val themeCd = stringResource(R.string.action_switch_theme)
    val themeIcon = when (themeMode) {
        ThemeMode.DAYLIGHT_HIGH_GLARE -> Icons.Rounded.LightMode
        ThemeMode.DARK -> Icons.Rounded.DarkMode
        ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
    }
    val themeIconTint = when (themeMode) {
        ThemeMode.DAYLIGHT_HIGH_GLARE -> colors.primaryText
        ThemeMode.DARK -> colors.pharmacyBlue
        ThemeMode.SYSTEM -> colors.expressTeal
    }
    val themeBorderColor = when (themeMode) {
        ThemeMode.DAYLIGHT_HIGH_GLARE -> colors.primary
        ThemeMode.DARK -> colors.pharmacyBlue
        ThemeMode.SYSTEM -> colors.expressTeal
    }
    val themeModeLabel = when (themeMode) {
        ThemeMode.DAYLIGHT_HIGH_GLARE -> stringResource(R.string.theme_daylight)
        ThemeMode.DARK -> stringResource(R.string.theme_dark)
        ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.background,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = JambitesSpacing.sm, vertical = JambitesSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
        ) {
            Surface(
                onClick = onCorridorClick,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = JambitesSpacing.minTouchTarget)
                    .semantics { contentDescription = "$corridorCd: $corridorTitle" },
                shape = JambitesShapeTokens.pill,
                color = colors.surface,
                border = BorderStroke(colors.borderStrokeWidth, colors.border),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = JambitesSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Route,
                        contentDescription = null,
                        tint = colors.primaryText,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = corridorTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Surface(
                onClick = onDemoClick,
                modifier = Modifier
                    .heightIn(min = JambitesSpacing.minTouchTarget)
                    .semantics { contentDescription = demoCd },
                shape = JambitesShapeTokens.pill,
                color = colors.primaryContainer,
                border = BorderStroke(1.dp, colors.primary),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = JambitesSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = stringResource(R.string.badge_demo),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onPrimaryContainer,
                    )
                }
            }

            Surface(
                onClick = onToggleLanguage,
                modifier = Modifier
                    .size(width = JambitesSpacing.minTouchTarget, height = JambitesSpacing.minTouchTarget)
                    .semantics { contentDescription = langCd },
                shape = JambitesShapeTokens.pill,
                color = colors.surface,
                border = BorderStroke(colors.borderStrokeWidth, colors.border),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = if (language == AppLanguage.ENGLISH) {
                            stringResource(R.string.lang_toggle_to_hi)
                        } else {
                            stringResource(R.string.lang_toggle_to_en)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                    )
                }
            }

            Surface(
                onClick = onCycleTheme,
                modifier = Modifier
                    .size(width = JambitesSpacing.minTouchTarget, height = JambitesSpacing.minTouchTarget)
                    .semantics { contentDescription = "$themeCd ($themeModeLabel)" },
                shape = JambitesShapeTokens.pill,
                color = colors.surface,
                border = BorderStroke(colors.borderStrokeWidth, themeBorderColor),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = themeIcon,
                        contentDescription = null,
                        tint = themeIconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
