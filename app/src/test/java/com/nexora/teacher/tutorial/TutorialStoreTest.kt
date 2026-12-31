package com.nexora.teacher.tutorial

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.nexora.teacher.data.prefs.TutorialStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import androidx.datastore.core.DataStore

class TutorialStoreTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun store(): TutorialStore {
        val file = tmp.root.resolve("tutorial_state.preferences_pb")
        val ds: DataStore<Preferences> = PreferenceDataStoreFactory.create(
            produceFile = { file }
        )
        return TutorialStore(ds)
    }

    @Test fun freshInstallHasNothingSeen() = runBlocking {
        val snap = store().read()
        assertEquals(false, snap.giftSeen)
        assertEquals(false, snap.completed)
    }

    @Test fun flagsPersistAfterWriting() = runBlocking {
        val s = store()
        s.markGiftSeen()
        s.markCompleted()
        val snap = s.read()
        assertEquals(true, snap.giftSeen)
        assertEquals(true, snap.completed)
    }
}
