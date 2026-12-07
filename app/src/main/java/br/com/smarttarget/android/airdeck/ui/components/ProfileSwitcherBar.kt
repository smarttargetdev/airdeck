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
import androidx.compose.ui.unit.dp
import br.com.smarttarget.android.airdeck.R
import br.com.smarttarget.android.airdeck.domain.ControlProfile
import br.com.smarttarget.android.airdeck.domain.ProfileIconType
import br.com.smarttarget.android.airdeck.domain.localizedName
import br.com.smarttarget.android.airdeck.ui.LocalAppLanguage
import br.com.smarttarget.android.airdeck.ui.appString
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.Bolt
import compose.icons.fontawesomeicons.solid.Briefcase
import compose.icons.fontawesomeicons.solid.Desktop
import compose.icons.fontawesomeicons.solid.Film
import compose.icons.fontawesomeicons.solid.Gamepad
import compose.icons.fontawesomeicons.solid.Globe
import compose.icons.fontawesomeicons.solid.Headphones
import compose.icons.fontawesomeicons.solid.Home
import compose.icons.fontawesomeicons.solid.Keyboard
import compose.icons.fontawesomeicons.solid.Laptop
import compose.icons.fontawesomeicons.solid.Mouse
import compose.icons.fontawesomeicons.solid.Music
import compose.icons.fontawesomeicons.solid.Palette
import compose.icons.fontawesomeicons.solid.Rocket
import compose.icons.fontawesomeicons.solid.SlidersH
import compose.icons.fontawesomeicons.solid.Tv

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
                            Icon(
                                imageVector = profileIcon(profile),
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

data class ProfileFaIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

val availableProfileFaIcons: List<ProfileFaIconOption> = listOf(
    ProfileFaIconOption("briefcase", "Trabalho", FontAwesomeIcons.Solid.Briefcase),
    ProfileFaIconOption("gamepad", "Jogos", FontAwesomeIcons.Solid.Gamepad),
    ProfileFaIconOption("tv", "TV", FontAwesomeIcons.Solid.Tv),
    ProfileFaIconOption("desktop", "Desktop", FontAwesomeIcons.Solid.Desktop),
    ProfileFaIconOption("sliders-h", "Controles", FontAwesomeIcons.Solid.SlidersH),
    ProfileFaIconOption("film", "Cinema", FontAwesomeIcons.Solid.Film),
    ProfileFaIconOption("music", "Música", FontAwesomeIcons.Solid.Music),
    ProfileFaIconOption("laptop", "Notebook", FontAwesomeIcons.Solid.Laptop),
    ProfileFaIconOption("keyboard", "Teclado", FontAwesomeIcons.Solid.Keyboard),
    ProfileFaIconOption("mouse", "Mouse", FontAwesomeIcons.Solid.Mouse),
    ProfileFaIconOption("headphones", "Áudio", FontAwesomeIcons.Solid.Headphones),
    ProfileFaIconOption("rocket", "Produtividade", FontAwesomeIcons.Solid.Rocket),
    ProfileFaIconOption("palette", "Design", FontAwesomeIcons.Solid.Palette),
    ProfileFaIconOption("globe", "Web", FontAwesomeIcons.Solid.Globe),
    ProfileFaIconOption("bolt", "Rápido", FontAwesomeIcons.Solid.Bolt),
    ProfileFaIconOption("home", "Casa", FontAwesomeIcons.Solid.Home)
)

fun profileIcon(type: ProfileIconType): ImageVector = when (type) {
    ProfileIconType.WORK -> FontAwesomeIcons.Solid.Briefcase
    ProfileIconType.GAMING -> FontAwesomeIcons.Solid.Gamepad
    ProfileIconType.MEDIA -> FontAwesomeIcons.Solid.Tv
    ProfileIconType.PRESENTATION -> FontAwesomeIcons.Solid.Desktop
    ProfileIconType.CUSTOM -> FontAwesomeIcons.Solid.SlidersH
}

fun profileIcon(profile: ControlProfile): ImageVector {
    val selectedOption = availableProfileFaIcons.firstOrNull { it.key == profile.iconKey }
    return selectedOption?.icon ?: profileIcon(profile.iconType)
}
