package com.sharjeel.e_awaam.data.repository

import app.cash.turbine.test
import com.sharjeel.e_awaam.data.local.ServiceDefinitionEntity
import com.sharjeel.e_awaam.data.local.dao.ServiceRegistryDao
import com.sharjeel.e_awaam.domain.engine.ServiceRegistryEngine
import com.sharjeel.e_awaam.domain.model.ServiceDefinition
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ServiceRegistryRepositoryImplTest {

    private lateinit var serviceRegistryDao: ServiceRegistryDao
    private lateinit var serviceRegistryEngine: ServiceRegistryEngine
    private lateinit var repository: ServiceRegistryRepositoryImpl

    @Before
    fun setUp() {
        serviceRegistryDao = mockk(relaxed = true)
        serviceRegistryEngine = mockk(relaxed = true)
        repository = ServiceRegistryRepositoryImpl(serviceRegistryDao, serviceRegistryEngine)
    }

    @Test
    fun `getServices returns Flow of ServiceDefinitions`() = runTest {
        val json = """{"serviceId":"srv_test","titleUrdu":"Test","category":"Agriculture","version":1,"fields":[]}"""
        val entity = ServiceDefinitionEntity(
            serviceId = "srv_test",
            titleUrdu = "Test Service",
            category = "Agriculture",
            fieldsJson = json,
            version = 1
        )
        val expectedDef = ServiceDefinition(
            serviceId = "srv_test",
            titleUrdu = "Test",
            category = "Agriculture",
            version = 1,
            fields = emptyList()
        )

        every { serviceRegistryDao.getAllServices() } returns flowOf(listOf(entity))
        every { serviceRegistryEngine.parseServiceJson(json) } returns expectedDef

        repository.getServices().test {
            val services = awaitItem()
            assertEquals(1, services.size)
            assertEquals("srv_test", services.first().serviceId)
            assertEquals("Agriculture", services.first().category)
            assertEquals(1, services.first().version)
            awaitComplete()
        }
    }

    @Test
    fun `seedInitialServices seeds bundled services`() = runTest {
        repository.seedInitialServices()

        coVerify(atLeast = 1) { serviceRegistryDao.insertServices(any()) }
    }
}