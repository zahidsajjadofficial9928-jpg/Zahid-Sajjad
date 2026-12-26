package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.LuckyGiftUiState
import com.example.ui.components.CompactTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.LuckyTheme

@Composable
fun MissionsScreen(
    uiState: LuckyGiftUiState,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        CompactTopBar(
            title = stringResource(R.string.missions_title),
            coins = uiState.coins
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    text = stringResource(R.string.missions_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .widthIn(max = 650.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            item {
                MissionCard(
                    title = stringResource(R.string.mission_play_title),
                    rewardText = stringResource(R.string.mission_play_reward),
                    current = uiState.missionPlayProgress,
                    target = 1,
                    icon = Icons.Rounded.SportsEsports,
                    modifier = Modifier.widthIn(max = 650.dp)
                )
            }

            item {
                MissionCard(
                    title = stringResource(R.string.mission_score_title),
                    rewardText = stringResource(R.string.mission_score_reward),
                    current = uiState.missionScoreProgress,
                    target = 20,
                    icon = Icons.Rounded.Star,
                    modifier = Modifier.widthIn(max = 650.dp)
                )
            }

            item {
                MissionCard(
                    title = stringResource(R.string.mission_bonus_title),
                    rewardText = stringResource(R.string.mission_bonus_reward),
                    current = uiState.missionDailyProgress,
                    target = 1,
                    icon = Icons.Rounded.CardGiftcard,
                    modifier = Modifier.widthIn(max = 650.dp)
                )
            }
        }
    }
}

@Composable
private fun MissionCard(
    title: String,
    rewardText: String,
    current: Int,
    target: Int,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val completed = current >= target
    val extended = LuckyTheme.colors
    val progress by animateFloatAsState(
        targetValue = (current.toFloat() / target.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.8f),
        label = "mission_progress"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (completed) extended.onSuccess.copy(alpha = 0.35f) else extended.cardBorder
        ),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (completed) extended.successContainer else extended.subtlePillBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (completed) Icons.Rounded.CheckCircle else icon,
                        contentDescription = null,
                        tint = if (completed) extended.onSuccess else extended.subtlePillText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = rewardText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                StatusPill(
                    text = if (completed) stringResource(R.string.mission_completed) else "$current/$target",
                    containerColor = if (completed) extended.successContainer else extended.subtlePillBg,
                    contentColor = if (completed) extended.onSuccess else extended.subtlePillText
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = if (completed) extended.onSuccess else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )
        }
    }
}
