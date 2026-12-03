package br.com.smarttarget.android.airdeck.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import br.com.smarttarget.android.airdeck.R
import br.com.smarttarget.android.airdeck.domain.MarkdownBlock
import br.com.smarttarget.android.airdeck.domain.MarkdownParser
import br.com.smarttarget.android.airdeck.ui.appString
import kotlinx.coroutines.launch

enum class ReadmeLanguage(val fileName: String, val badge: String) {
    EN("README.md", "EN"),
    PT("README-PT.md", "PT")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpReadmeSheet(
    readmeEnglish: String,
    readmePortuguese: String,
    initialLanguage: ReadmeLanguage = ReadmeLanguage.PT,
    onDismiss: () -> Unit,
    onOpenAbout: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedLanguage by remember(initialLanguage) { mutableStateOf(initialLanguage) }
    val activeMarkdown = when (selectedLanguage) {
        ReadmeLanguage.EN -> readmeEnglish
        ReadmeLanguage.PT -> readmePortuguese
    }
    val blocks = remember(activeMarkdown) { MarkdownParser.parse(activeMarkdown) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val quickSections = remember(blocks, selectedLanguage) {
        val startLabel = if (selectedLanguage == ReadmeLanguage.EN) "Overview" else "Início"
        val flowsLabel = if (selectedLanguage == ReadmeLanguage.EN) "Flows" else "Fluxos"
        val diagramsLabel = if (selectedLanguage == ReadmeLanguage.EN) "Mermaid Diagrams" else "Diagramas Mermaid"
        val specsLabel = "HID & ECO"
        val versionsLabel = if (selectedLanguage == ReadmeLanguage.EN) "History" else "Versões"
        val aboutLabel = if (selectedLanguage == ReadmeLanguage.EN) "About" else "Sobre"

        listOf(
            startLabel to 0,
            flowsLabel to blocks.indexOfFirst {
                it is MarkdownBlock.Heading &&
                    (it.text.contains("2. User Experience") || it.text.contains("2. Experiência"))
            },
            diagramsLabel to blocks.indexOfFirst { it is MarkdownBlock.MermaidBlock },
            specsLabel to blocks.indexOfFirst {
                it is MarkdownBlock.Heading &&
                    (it.text.contains("5. HID") || it.text.contains("5. Especificação"))
            },
            versionsLabel to blocks.indexOfFirst {
                it is MarkdownBlock.Heading &&
                    (it.text.contains("6. Incremental") || it.text.contains("6. Histórico"))
            },
            aboutLabel to blocks.indexOfFirst {
                it is MarkdownBlock.Heading &&
                    (it.text.equals("About", ignoreCase = true) || it.text.equals("Sobre", ignoreCase = true))
            }
        ).filter { it.second >= 0 }
    }
    var selectedSectionIdx by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .testTag("help_readme_sheet")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = appString(R.string.help_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = appString(R.string.help_doc_meta, selectedLanguage.fileName),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ReadmeLanguage.entries.forEach { lang ->
                        val active = selectedLanguage == lang
                        Surface(
                            onClick = {
                                selectedLanguage = lang
                                selectedSectionIdx = 0
                                scope.launch { listState.scrollToItem(0) }
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("help_lang_${lang.name.lowercase()}")
                        ) {
                            Text(
                                text = lang.badge,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenAbout,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_about_from_help_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = appString(R.string.cd_about_button),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_help_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = appString(R.string.help_close_cd),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (quickSections.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickSections.forEachIndexed { idx, (label, targetIndex) ->
                        val selected = selectedSectionIdx == idx
                        Surface(
                            onClick = {
                                selectedSectionIdx = idx
                                scope.launch {
                                    listState.animateScrollToItem(targetIndex)
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("help_section_chip_$idx")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            MarkdownRenderer(
                blocks = blocks,
                listState = listState,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}
