package com.nexora.teacher.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.tutorialDataStore: DataStore<Preferences> by preferencesDataStore(name = "tutorial_state")

/**
 * Persists only the onboarding flags (gift shown, tour finished). It lives in its own DataStore,
 * so resetting or replaying the tour can never touch students, attendance or payments.
 */
class TutorialStore(private val data: DataStore<Preferences>) {

    data class Snapshot(val giftSeen: Boolean, val completed: Boolean)

    private val giftSeenKey = booleanPreferencesKey("gift_seen")
    private val completedKey = booleanPreferencesKey("tutorial_completed")

    suspend fun read(): Snapshot {
        val prefs = data.data.first()
        return Snapshot(
            giftSeen = prefs[giftSeenKey] ?: false,
            completed = prefs[completedKey] ?: false
        )
    }

    suspend fun markGiftSeen() {
        data.edit { it[giftSeenKey] = true }
    }

    suspend fun markCompleted() {
        data.edit { it[completedKey] = true }
    }

    companion object {
        fun from(context: Context) = TutorialStore(context.applicationContext.tutorialDataStore)
    }
}
