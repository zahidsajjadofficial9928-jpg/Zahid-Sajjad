package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.R

enum class TabDestination(
    val route: String,
    @param:StringRes val labelRes: Int
) {
    HOME("home", R.string.nav_home),
    GAMES("games", R.string.nav_games),
    MISSIONS("missions", R.string.nav_missions),
    WALLET("wallet", R.string.nav_wallet),
    GIFTS("gifts", R.string.nav_gifts)
}

enum class ActivityKind {
    DAILY_BONUS,
    GAME_ROUND,
    GIFT_REDEEM
}

data class ActivityRecord(
    val id: String,
    val title: String,
    val coinDelta: Int,
    val timestampLabel: String,
    val kind: ActivityKind
)

data class GiftItem(
    val id: String,
    @param:StringRes val nameRes: Int,
    val nameFallback: String,
    val costCoins: Int,
    @param:DrawableRes val imageRes: Int
)

object GiftCatalog {
    val items: List<GiftItem> = listOf(
        GiftItem(
            id = "mobile_load",
            nameRes = R.string.gift_mobile_load,
            nameFallback = "Mobile Load",
            costCoins = 100,
            imageRes = R.drawable.img_gift_mobile_1798300120392
        ),
        GiftItem(
            id = "earbuds",
            nameRes = R.string.gift_earbuds,
            nameFallback = "Earbuds",
            costCoins = 250,
            imageRes = R.drawable.img_gift_earbuds_1798300121927
        ),
        GiftItem(
            id = "smart_watch",
            nameRes = R.string.gift_smart_watch,
            nameFallback = "Smart Watch",
            costCoins = 500,
            imageRes = R.drawable.img_gift_smartwatch_1798300120902
        )
    )
}

data class PersistedProgress(
    val coins: Int = 0,
    val bestScore: Int = 0,
    val roundsPlayed: Int = 0,
    val dailyBonusDate: String = "",
    val activityLog: List<ActivityRecord> = emptyList()
)

data class RoundSummary(
    val score: Int,
    val giftCoins: Int,
    val roundBonus: Int,
    val score20Bonus: Int,
    val totalEarned: Int,
    val isNewBest: Boolean
)
