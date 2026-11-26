package com.sharjeel.e_awaam.domain.repository

import com.sharjeel.e_awaam.domain.model.AgriScheme
import com.sharjeel.e_awaam.domain.model.CitizenProfile
import com.sharjeel.e_awaam.domain.model.Complaint
import com.sharjeel.e_awaam.domain.model.EvidenceCaseModel
import com.sharjeel.e_awaam.domain.model.EvidenceItemModel
import com.sharjeel.e_awaam.domain.model.MandiPrice
import com.sharjeel.e_awaam.domain.model.PendingAction
import com.sharjeel.e_awaam.domain.model.Reminder
import com.sharjeel.e_awaam.domain.model.ServiceDefinition
import com.sharjeel.e_awaam.domain.model.VaultItem
import com.sharjeel.e_awaam.domain.model.WeatherInfo
import kotlinx.coroutines.flow.Flow

interface SchemeRepository {
    fun getSchemes(): Flow<List<AgriScheme>>
    suspend fun getSchemeById(id: String): AgriScheme?
    suspend fun seedInitialSchemes()
}

interface CitizenRepository {
    fun getProfile(): Flow<CitizenProfile?>
    suspend fun saveProfile(profile: CitizenProfile)
}

interface ComplaintRepository {
    fun getComplaints(): Flow<List<Complaint>>
    suspend fun submitComplaint(complaint: Complaint)
}

interface KisanRepository {
    fun getMandiPrices(): Flow<List<MandiPrice>>
    fun getWeatherInfo(location: String): Flow<WeatherInfo?>
    fun getReminders(): Flow<List<Reminder>>
    suspend fun addReminder(reminder: Reminder)
    suspend fun seedInitialKisanData()
}

interface VaultRepository {
    fun getVaultItems(): Flow<List<VaultItem>>
    suspend fun addVaultItem(title: String, category: String, rawContent: String)
    suspend fun decryptVaultItem(item: VaultItem): String
    suspend fun deleteVaultItem(id: String)
}

interface EvidenceRepository {
    fun getEvidenceCases(): Flow<List<EvidenceCaseModel>>
    suspend fun createEvidenceCase(titleUrdu: String, category: String, mediaPaths: List<String>): EvidenceCaseModel
    suspend fun verifyCase(caseModel: EvidenceCaseModel): Boolean
}

interface ServiceRegistryRepository {
    fun getServices(): Flow<List<ServiceDefinition>>
    suspend fun seedInitialServices()
}
