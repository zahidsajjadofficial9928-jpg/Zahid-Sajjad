package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Context.luckyGiftDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lgw_data_store"
)

class LuckyGiftRepository(private val context: Context) {

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val BEST_SCORE = intPreferencesKey("best_score")
        val ROUNDS_PLAYED = intPreferencesKey("rounds_played")
        val DAILY_BONUS_DATE = stringPreferencesKey("daily_bonus_date")
        val ACTIVITY_LOG_JSON = stringPreferencesKey("activity_log_json")
    }

    val progressFlow: Flow<PersistedProgress> = context.luckyGiftDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            PersistedProgress(
                coins = prefs[Keys.COINS] ?: 0,
                bestScore = prefs[Keys.BEST_SCORE] ?: 0,
                roundsPlayed = prefs[Keys.ROUNDS_PLAYED] ?: 0,
                dailyBonusDate = prefs[Keys.DAILY_BONUS_DATE] ?: "",
                activityLog = decodeActivityLog(prefs[Keys.ACTIVITY_LOG_JSON])
            )
        }

    suspend fun claimDailyBonus(): Boolean {
        val today = currentDayKey()
        var claimed = false
        context.luckyGiftDataStore.edit { prefs ->
            if (prefs[Keys.DAILY_BONUS_DATE] == today) {
                claimed = false
                return@edit
            }
            val currentCoins = prefs[Keys.COINS] ?: 0
            prefs[Keys.COINS] = currentCoins + DAILY_BONUS_COINS
            prefs[Keys.DAILY_BONUS_DATE] = today
            val log = decodeActivityLog(prefs[Keys.ACTIVITY_LOG_JSON]).toMutableList()
            log.add(
                0,
                ActivityRecord(
                    id = UUID.randomUUID().toString(),
                    title = "Daily visit bonus",
                    coinDelta = DAILY_BONUS_COINS,
                    timestampLabel = currentTimestampLabel(),
                    kind = ActivityKind.DAILY_BONUS
                )
            )
            prefs[Keys.ACTIVITY_LOG_JSON] = encodeActivityLog(log.take(MAX_LOG_ITEMS))
            claimed = true
        }
        return claimed
    }

    suspend fun recordGameRound(score: Int): RoundSummary {
        val safeScore = score.coerceAtLeast(0)
        val giftCoins = safeScore * 2
        val roundBonus = 15
        val score20Bonus = if (safeScore >= 20) 20 else 0
        val totalEarned = giftCoins + roundBonus + score20Bonus
        var isNewBest = false

        context.luckyGiftDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 0
            val currentBest = prefs[Keys.BEST_SCORE] ?: 0
            val currentPlayed = prefs[Keys.ROUNDS_PLAYED] ?: 0

            isNewBest = safeScore > currentBest
            prefs[Keys.COINS] = currentCoins + totalEarned
            prefs[Keys.BEST_SCORE] = maxOf(currentBest, safeScore)
            prefs[Keys.ROUNDS_PLAYED] = currentPlayed + 1

            val log = decodeActivityLog(prefs[Keys.ACTIVITY_LOG_JSON]).toMutableList()
            log.add(
                0,
                ActivityRecord(
                    id = UUID.randomUUID().toString(),
                    title = "Gift Catcher • Score $safeScore",
                    coinDelta = totalEarned,
                    timestampLabel = currentTimestampLabel(),
                    kind = ActivityKind.GAME_ROUND
                )
            )
            prefs[Keys.ACTIVITY_LOG_JSON] = encodeActivityLog(log.take(MAX_LOG_ITEMS))
        }

        return RoundSummary(
            score = safeScore,
            giftCoins = giftCoins,
            roundBonus = roundBonus,
            score20Bonus = score20Bonus,
            totalEarned = totalEarned,
            isNewBest = isNewBest
        )
    }

    suspend fun redeemGift(giftName: String, costCoins: Int): Boolean {
        var success = false
        context.luckyGiftDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 0
            if (currentCoins < costCoins) {
                success = false
                return@edit
            }
            prefs[Keys.COINS] = currentCoins - costCoins
            val log = decodeActivityLog(prefs[Keys.ACTIVITY_LOG_JSON]).toMutableList()
            log.add(
                0,
                ActivityRecord(
                    id = UUID.randomUUID().toString(),
                    title = "Demo gift: $giftName",
                    coinDelta = -costCoins,
                    timestampLabel = currentTimestampLabel(),
                    kind = ActivityKind.GIFT_REDEEM
                )
            )
            prefs[Keys.ACTIVITY_LOG_JSON] = encodeActivityLog(log.take(MAX_LOG_ITEMS))
            success = true
        }
        return success
    }

    fun currentDayKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    private fun currentTimestampLabel(): String {
        return SimpleDateFormat("MMM d, h:mm a", Locale.US).format(Date())
    }

    private fun encodeActivityLog(items: List<ActivityRecord>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
                .put("id", item.id)
                .put("title", item.title)
                .put("coinDelta", item.coinDelta)
                .put("timestampLabel", item.timestampLabel)
                .put("kind", item.kind.name)
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeActivityLog(raw: String?): List<ActivityRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val kindName = obj.optString("kind", ActivityKind.GAME_ROUND.name)
                    val kind = runCatching { ActivityKind.valueOf(kindName) }
                        .getOrDefault(ActivityKind.GAME_ROUND)
                    add(
                        ActivityRecord(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            title = obj.optString("title", "Activity"),
                            coinDelta = obj.optInt("coinDelta", 0),
                            timestampLabel = obj.optString("timestampLabel", ""),
                            kind = kind
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        const val DAILY_BONUS_COINS = 10
        private const val MAX_LOG_ITEMS = 30
    }
}
