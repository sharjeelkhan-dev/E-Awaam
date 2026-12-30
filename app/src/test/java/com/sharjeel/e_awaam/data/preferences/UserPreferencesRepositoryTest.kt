package com.sharjeel.e_awaam.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import app.cash.turbine.test
import com.sharjeel.e_awaam.domain.model.LanguageTag
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class UserPreferencesRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var repository: UserPreferencesRepository

    @Before
    fun setUp() {
        dataStore = PreferenceDataStoreFactory.create(
            scope = testScope,
            produceFile = { tempFolder.newFile("user_prefs_${System.nanoTime()}.preferences_pb") }
        )
        repository = UserPreferencesRepository(dataStore)
    }

    @Test
    fun `selectedLanguage flow emits URDU by default`() = runTest(testDispatcher) {
        assertEquals(LanguageTag.URDU, repository.selectedLanguage.first())
    }

    @Test
    fun `setLanguage updates and emits selected language`() = runTest(testDispatcher) {
        repository.selectedLanguage.test {
            assertEquals(LanguageTag.URDU, awaitItem())

            repository.setLanguage(LanguageTag.PUNJABI)
            assertEquals(LanguageTag.PUNJABI, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isDataSaverEnabled defaults to false and updates on setDataSaver`() = runTest(testDispatcher) {
        assertFalse(repository.isDataSaverEnabled.first())

        repository.setDataSaver(true)
        assertTrue(repository.isDataSaverEnabled.first())
    }

    @Test
    fun `isConsentGiven defaults to false and updates on setConsent`() = runTest(testDispatcher) {
        assertFalse(repository.isConsentGiven.first())

        repository.setConsent(true)
        assertTrue(repository.isConsentGiven.first())
    }

    @Test
    fun `isAssistedMode defaults to false and updates on setAssistedMode`() = runTest(testDispatcher) {
        assertFalse(repository.isAssistedMode.first())

        repository.setAssistedMode(true)
        assertTrue(repository.isAssistedMode.first())
    }

    @Test
    fun `isLoggedIn defaults to false and updates on setLoggedIn`() = runTest(testDispatcher) {
        assertFalse(repository.isLoggedIn.first())

        repository.setLoggedIn(true)
        assertTrue(repository.isLoggedIn.first())
    }
}