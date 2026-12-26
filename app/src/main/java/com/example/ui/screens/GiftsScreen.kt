package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GiftItem
import com.example.ui.LuckyGiftUiState
import com.example.ui.components.CompactTopBar
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldInk
import com.example.ui.theme.LuckyTheme

@Composable
fun GiftsScreen(
    uiState: LuckyGiftUiState,
    onRedeemClick: (GiftItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        CompactTopBar(
            title = stringResource(R.string.gifts_title),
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
                Row(
                    modifier = Modifier
                        .widthIn(max = 650.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.gifts_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPill(
                        text = stringResource(R.string.gifts_demo_badge),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            items(uiState.gifts, key = { it.id }) { gift ->
                GiftCatalogCard(
                    gift = gift,
                    currentCoins = uiState.coins,
                    onRedeemClick = { onRedeemClick(gift) },
                    modifier = Modifier.widthIn(max = 650.dp)
                )
            }
        }
    }
}

@Composable
private fun GiftCatalogCard(
    gift: GiftItem,
    currentCoins: Int,
    onRedeemClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LuckyTheme.colors
    val canAfford = currentCoins >= gift.costCoins
    val needed = (gift.costCoins - currentCoins).coerceAtLeast(0)
    val ratio = (currentCoins.toFloat() / gift.costCoins.toFloat()).coerceIn(0f, 1f)
    val name = stringResource(gift.nameRes)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (canAfford) GoldBright.copy(alpha = 0.7f) else extended.cardBorder
        ),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LocalDrawableImage(
                    drawableRes = gift.imageRes,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = stringResource(R.string.gift_cost_format, gift.costCoins),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!canAfford) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.gift_needed_format, needed),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Button(
                    onClick = onRedeemClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = if (canAfford) {
                        ButtonDefaults.buttonColors(
                            containerColor = GoldBright,
                            contentColor = GoldInk
                        )
                    } else {
                        ButtonDefaults.buttonColors(
                            containerColor = extended.subtlePillBg,
                            contentColor = extended.subtlePillText
                        )
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("redeem_${gift.id}_button")
                ) {
                    Text(
                        text = stringResource(R.string.gift_redeem),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (!canAfford) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}
