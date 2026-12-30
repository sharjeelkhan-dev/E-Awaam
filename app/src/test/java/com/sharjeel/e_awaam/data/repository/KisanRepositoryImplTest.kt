package com.sharjeel.e_awaam.data.repository

import app.cash.turbine.test
import com.sharjeel.e_awaam.data.local.MandiPriceEntity
import com.sharjeel.e_awaam.data.local.ReminderEntity
import com.sharjeel.e_awaam.data.local.WeatherCacheEntity
import com.sharjeel.e_awaam.data.local.dao.MandiPriceDao
import com.sharjeel.e_awaam.data.local.dao.ReminderDao
import com.sharjeel.e_awaam.data.local.dao.WeatherDao
import com.sharjeel.e_awaam.domain.model.Reminder
import com.sharjeel.e_awaam.domain.model.ReminderKind
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class KisanRepositoryImplTest {

    private lateinit var mandiPriceDao: MandiPriceDao
    private lateinit var weatherDao: WeatherDao
    private lateinit var reminderDao: ReminderDao
    private lateinit var repository: KisanRepositoryImpl

    @Before
    fun setUp() {
        mandiPriceDao = mockk(relaxed = true)
        weatherDao = mockk(relaxed = true)
        reminderDao = mockk(relaxed = true)
        repository = KisanRepositoryImpl(mandiPriceDao, weatherDao, reminderDao)
    }

    @Test
    fun `getMandiPrices returns Flow of MandiPrice`() = runTest {
        val entity = MandiPriceEntity(
            id = "mp_1",
            cropNameUrdu = "گندم",
            cropNameEnglish = "Wheat",
            marketName = "ملتان منڈی",
            pricePer40Kg = 4250.0,
            previousPricePer40Kg = 4200.0,
            date = "2026-03-01"
        )
        every { mandiPriceDao.getAllPrices() } returns flowOf(listOf(entity))

        repository.getMandiPrices().test {
            val prices = awaitItem()
            assertEquals(1, prices.size)
            assertEquals("mp_1", prices.first().id)
            assertEquals("Wheat", prices.first().cropNameEnglish)
            assertEquals(4250.0, prices.first().pricePer40Kg, 0.001)
            awaitComplete()
        }
    }

    @Test
    fun `getWeatherInfo returns WeatherInfo`() = runTest {
        val now = 1_700_000_000_000L
        val entity = WeatherCacheEntity(
            location = "Punjab",
            tempC = 26,
            conditionUrdu = "معتدل اور دھوپ",
            conditionEnglish = "Pleasant Sunny",
            humidityPercent = 45,
            rainForecastPercent = 10,
            advisoryUrdu = "موسم گندم کی فصل کے پکنے کے لیے موزوں ہے۔",
            iconResId = "wb_sunny",
            updatedAtMs = now
        )
        every { weatherDao.getWeather(any()) } returns flowOf(entity)

        repository.getWeatherInfo("Punjab").test {
            val weather = awaitItem()
            assertNotNull(weather)
            assertEquals("Punjab", weather?.location)
            assertEquals(26, weather?.tempC)
            assertEquals("Pleasant Sunny", weather?.conditionEnglish)
            awaitComplete()
        }
    }

    @Test
    fun `getReminders returns Flow of Reminders`() = runTest {
        val dueAt = 1_700_086_400_000L
        val entity = ReminderEntity(
            id = "rem_1",
            titleUrdu = "کھاد کا ٹاسک",
            kind = ReminderKind.CROP_TASK,
            dueAtMs = dueAt,
            isCompleted = false
        )
        every { reminderDao.getAllReminders() } returns flowOf(listOf(entity))

        repository.getReminders().test {
            val reminders = awaitItem()
            assertEquals(1, reminders.size)
            assertEquals("rem_1", reminders.first().id)
            assertEquals(ReminderKind.CROP_TASK, reminders.first().kind)
            assertFalse(reminders.first().isCompleted)
            awaitComplete()
        }
    }

    @Test
    fun `addReminder inserts entity`() = runTest {
        val dueAt = 1_700_086_400_000L
        val reminder = Reminder(
            id = "rem_new",
            titleUrdu = "نیا یاد دہانی",
            kind = ReminderKind.UTILITY_BILL,
            dueAtMs = dueAt,
            isCompleted = false
        )
        coEvery { reminderDao.insertReminder(any()) } returns Unit

        repository.addReminder(reminder)

        coVerify(exactly = 1) {
            reminderDao.insertReminder(
                match { entity ->
                    entity.id == "rem_new" &&
                            entity.kind == ReminderKind.UTILITY_BILL &&
                            entity.dueAtMs == dueAt &&
                            !entity.isCompleted
                }
            )
        }
    }

    @Test
    fun `seedInitialKisanData inserts mandi prices and weather`() = runTest {
        coEvery { mandiPriceDao.insertPrices(any()) } returns Unit
        coEvery { weatherDao.insertWeather(any()) } returns Unit

        repository.seedInitialKisanData()

        coVerify(atLeast = 1) { mandiPriceDao.insertPrices(any()) }
        coVerify(atLeast = 1) { weatherDao.insertWeather(any()) }
    }
}