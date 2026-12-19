package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.StudySession
import com.example.model.UiState
import com.example.model.UserSettings
import com.example.ui.i18n.LocalAppStrings

@Composable
fun ProgressScreen(
    sessionsState: UiState<List<StudySession>>,
    settings: UserSettings,
    onAddManualSession: (dateKey: String) -> Unit,
    onEditSession: (StudySession) -> Unit,
    onDeleteSession: (StudySession) -> Unit,
    onOpenFocus: () -> Unit,
    onAddTodaySession: () -> Unit
) {
    val s = LocalAppStrings.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Takvim, 1 = Grafikler

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.penguin_progress_sketch_1797684883450),
                contentDescription = s.titleProgress,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.width(10.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier.weight(1f)
            ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    Triple(0, s.tabCalendar, Icons.Rounded.CalendarMonth),
                    Triple(1, s.tabCharts, Icons.Rounded.AutoGraph)
                ).forEach { (idx, label, icon) ->
                    val active = selectedTab == idx
                    Surface(
                        color = if (active) MaterialTheme.colorScheme.surfaceContainerLowest
                        else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(50.dp),
                        tonalElevation = if (active) 2.dp else 0.dp,
                        onClick = { selectedTab = idx },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("progress_tab_${if (idx == 0) "calendar" else "stats"}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        }

        if (selectedTab == 0) {
            CalendarScreen(
                sessionsState = sessionsState,
                settings = settings,
                onAddManualSession = onAddManualSession,
                onEditSession = onEditSession,
                onDeleteSession = onDeleteSession,
                onOpenStats = { selectedTab = 1 }
            )
        } else {
            StatsScreen(
                sessionsState = sessionsState,
                onOpenFocus = onOpenFocus,
                onAddManualSession = onAddTodaySession
            )
        }
    }
}
