package br.com.smarttarget.android.airdeck.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PresentToAll
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.smarttarget.android.airdeck.R
import br.com.smarttarget.android.airdeck.domain.ControlProfile
import br.com.smarttarget.android.airdeck.domain.ProfileIconType
import br.com.smarttarget.android.airdeck.domain.localizedName
import br.com.smarttarget.android.airdeck.ui.LocalAppLanguage
import br.com.smarttarget.android.airdeck.ui.appString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSwitcherBar(
    profiles: List<ControlProfile>,
    activeProfile: ControlProfile,
    onSelectProfile: (String) -> Unit,
    onCreateProfile: () -> Unit,
    onEditActiveProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            profiles.forEach { profile ->
                val selected = profile.id == activeProfile.id
                val displayName = profile.localizedName(lang)
                val tooltipState = rememberTooltipState()
                TooltipBox(
                    positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                    tooltip = {
                        PlainTooltip(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    },
                    state = tooltipState
                ) {
                    Surface(
                        onClick = { onSelectProfile(profile.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (selected) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        ),
                        modifier = Modifier
                            .height(38.dp)
                            .widthIn(min = 44.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("profile_chip_${profile.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            if (profile.iconEmoji.isNotBlank()) {
                                Text(
                                    text = profile.iconEmoji,
                                    fontSize = 18.sp,
                                    modifier = Modifier.semantics {
                                        contentDescription = displayName
                                    }
                                )
                            } else {
                                Icon(
                                    imageVector = profileIcon(profile.iconType),
                                    contentDescription = displayName,
                                    tint = if (selected) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileActionButton(
                icon = Icons.Rounded.Add,
                label = appString(R.string.profile_new),
                tint = MaterialTheme.colorScheme.primary,
                buttonTag = "create_profile_button",
                onClick = onCreateProfile
            )
            ProfileActionButton(
                icon = Icons.Rounded.Edit,
                label = appString(R.string.action_edit),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                buttonTag = "edit_active_profile_button",
                onClick = onEditActiveProfile
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    buttonTag: String,
    onClick: () -> Unit
) {
    val tooltipState = rememberTooltipState()
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        },
        state = tooltipState
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .size(38.dp)
                .minimumInteractiveComponentSize()
                .testTag(buttonTag)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

fun profileIcon(type: ProfileIconType): ImageVector = when (type) {
    ProfileIconType.WORK -> Icons.Rounded.Work
    ProfileIconType.GAMING -> Icons.Rounded.SportsEsports
    ProfileIconType.MEDIA -> Icons.Rounded.Tv
    ProfileIconType.PRESENTATION -> Icons.Rounded.PresentToAll
    ProfileIconType.CUSTOM -> Icons.Rounded.Tune
}
