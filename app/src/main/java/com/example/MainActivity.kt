package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GiftItem
import com.example.data.RoundSummary
import com.example.data.TabDestination
import com.example.ui.LuckyGiftViewModel
import com.example.ui.UiMessageEvent
import com.example.ui.components.StatusPill
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.GiftsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldInk
import com.example.ui.theme.LuckyGiftWorldTheme
import com.example.ui.theme.LuckyTheme
import com.example.ui.theme.NavyDeep

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(NavyDeep.toArgb()),
            navigationBarStyle = SystemBarStyle.auto(
                Color.Transparent.toArgb(),
                Color.Transparent.toArgb()
            )
        )
        setContent {
            LuckyGiftWorldTheme {
                val vm: LuckyGiftViewModel = viewModel(
                    factory = LuckyGiftViewModel.Factory(application)
                )
                LuckyGiftWorldApp(viewModel = vm)
            }
        }
    }
}

@Composable
private fun LuckyGiftWorldApp(viewModel: LuckyGiftViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.messages.collect { event ->
            when (event) {
                is UiMessageEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(context.getString(event.messageRes))
                }
            }
        }
    }

    // Back press on secondary tabs navigates back to Home cleanly
    BackHandler(enabled = uiState.selectedTab != TabDestination.HOME && !uiState.isGameActive) {
        viewModel.selectTab(TabDestination.HOME)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 640.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                )
            },
            bottomBar = {
                if (!useRail) {
                    LuckyBottomNavigationBar(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    LuckyNavigationRail(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = viewModel::selectTab
                    )
                }

                Crossfade(
                    targetState = uiState.selectedTab,
                    animationSpec = tween(durationMillis = 180),
                    label = "tab_crossfade",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) { tab ->
                    when (tab) {
                        TabDestination.HOME -> HomeScreen(
                            uiState = uiState,
                            onPlayNowClick = { viewModel.selectTab(TabDestination.GAMES) },
                            onCollectDailyBonus = viewModel::collectDailyBonus
                        )

                        TabDestination.GAMES -> GamesScreen(
                            uiState = uiState,
                            onStartGame = viewModel::startGame,
                            onRoundFinished = viewModel::finishGameRound
                        )

                        TabDestination.MISSIONS -> MissionsScreen(uiState = uiState)

                        TabDestination.WALLET -> WalletScreen(
                            uiState = uiState,
                            onEasypaisaClick = viewModel::showEasypaisaDialog
                        )

                        TabDestination.GIFTS -> GiftsScreen(
                            uiState = uiState,
                            onRedeemClick = viewModel::requestRedeem
                        )
                    }
                }
            }
        }
    }

    uiState.pendingRoundSummary?.let { summary ->
        RoundCompleteDialog(
            summary = summary,
            onPlayAgain = viewModel::startGame,
            onDismiss = viewModel::dismissRoundSummary
        )
    }

    uiState.pendingRedeemGift?.let { gift ->
        RedeemConfirmDialog(
            gift = gift,
            onConfirm = viewModel::confirmRedeem,
            onDismiss = viewModel::dismissRedeemDialog
        )
    }

    if (uiState.showEasypaisaDialog) {
        EasypaisaInfoDialog(onDismiss = viewModel::dismissEasypaisaDialog)
    }
}

private fun tabIcons(tab: TabDestination): Pair<ImageVector, ImageVector> = when (tab) {
    TabDestination.HOME -> Icons.Rounded.Home to Icons.Outlined.Home
    TabDestination.GAMES -> Icons.Rounded.SportsEsports to Icons.Outlined.SportsEsports
    TabDestination.MISSIONS -> Icons.Rounded.EmojiEvents to Icons.Outlined.EmojiEvents
    TabDestination.WALLET -> Icons.Rounded.AccountBalanceWallet to Icons.Outlined.AccountBalanceWallet
    TabDestination.GIFTS -> Icons.Rounded.CardGiftcard to Icons.Outlined.CardGiftcard
}

@Composable
private fun LuckyBottomNavigationBar(
    selectedTab: TabDestination,
    onSelectTab: (TabDestination) -> Unit
) {
    val extended = LuckyTheme.colors
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 0.5.dp, color = extended.cardBorder)
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                TabDestination.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    val (selectedIcon, unselectedIcon) = tabIcons(tab)
                    val label = stringResource(tab.labelRes)
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectTab(tab) },
                        icon = {
                            Icon(
                                imageVector = if (selected) selectedIcon else unselectedIcon,
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.1.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = extended.subtlePillBg,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("nav_${tab.route}")
                    )
                }
            }
        }
    }
}

@Composable
private fun LuckyNavigationRail(
    selectedTab: TabDestination,
    onSelectTab: (TabDestination) -> Unit
) {
    val extended = LuckyTheme.colors
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        windowInsets = WindowInsets.navigationBars,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        TabDestination.entries.forEach { tab ->
            val selected = tab == selectedTab
            val (selectedIcon, unselectedIcon) = tabIcons(tab)
            val label = stringResource(tab.labelRes)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) selectedIcon else unselectedIcon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.1.sp),
                        maxLines = 1
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = extended.subtlePillBg,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("rail_${tab.route}")
            )
        }
    }
}

@Composable
private fun RoundCompleteDialog(
    summary: RoundSummary,
    onPlayAgain: () -> Unit,
    onDismiss: () -> Unit
) {
    val extended = LuckyTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(GoldBright.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (summary.isNewBest) Icons.Rounded.Star else Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.game_round_complete_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                )
                if (summary.isNewBest) {
                    Spacer(modifier = Modifier.height(6.dp))
                    StatusPill(
                        text = stringResource(R.string.game_new_best_badge),
                        containerColor = extended.goldContainer,
                        contentColor = extended.onGoldContainer
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extended.successContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = extended.onSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.game_earned_summary, summary.totalEarned),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = extended.onSuccess
                        )
                    }
                }

                BreakdownRow(
                    label = stringResource(R.string.game_breakdown_gifts, summary.score),
                    value = "+${summary.giftCoins}"
                )
                BreakdownRow(
                    label = stringResource(R.string.game_breakdown_round),
                    value = "+${summary.roundBonus}"
                )
                if (summary.score20Bonus > 0) {
                    BreakdownRow(
                        label = stringResource(R.string.game_breakdown_score20),
                        value = "+${summary.score20Bonus}"
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onPlayAgain,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldBright,
                    contentColor = GoldInk
                ),
                modifier = Modifier.testTag("play_again_dialog_button")
            ) {
                Text(
                    text = stringResource(R.string.game_play_again),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("done_dialog_button")
            ) {
                Text(stringResource(R.string.game_done))
            }
        }
    )
}

@Composable
private fun BreakdownRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun RedeemConfirmDialog(
    gift: GiftItem,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val giftName = stringResource(gift.nameRes)
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = stringResource(R.string.gift_confirm_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = stringResource(R.string.gift_confirm_body, giftName, gift.costCoins),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldBright,
                    contentColor = GoldInk
                ),
                modifier = Modifier.testTag("confirm_redeem_button")
            ) {
                Text(stringResource(R.string.gift_confirm_action))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_redeem_button")
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun EasypaisaInfoDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = stringResource(R.string.wallet_easypaisa_dialog_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = stringResource(R.string.wallet_easypaisa_dialog_body),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("easypaisa_ok_button")
            ) {
                Text(stringResource(R.string.action_ok))
            }
        }
    )
}
