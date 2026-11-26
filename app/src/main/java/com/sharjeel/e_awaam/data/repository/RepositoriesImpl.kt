package com.sharjeel.e_awaam.data.repository

import com.sharjeel.e_awaam.data.local.AgriSchemeEntity
import com.sharjeel.e_awaam.data.local.CitizenProfileEntity
import com.sharjeel.e_awaam.data.local.ComplaintEntity
import com.sharjeel.e_awaam.data.local.EvidenceCaseEntity
import com.sharjeel.e_awaam.data.local.EvidenceItemEntity
import com.sharjeel.e_awaam.data.local.MandiPriceEntity
import com.sharjeel.e_awaam.data.local.ReminderEntity
import com.sharjeel.e_awaam.data.local.ServiceDefinitionEntity
import com.sharjeel.e_awaam.data.local.SyncQueueEntity
import com.sharjeel.e_awaam.data.local.VaultItemEntity
import com.sharjeel.e_awaam.data.local.WeatherCacheEntity
import com.sharjeel.e_awaam.data.local.dao.AgriSchemeDao
import com.sharjeel.e_awaam.data.local.dao.CitizenProfileDao
import com.sharjeel.e_awaam.data.local.dao.ComplaintDao
import com.sharjeel.e_awaam.data.local.dao.EvidenceDao
import com.sharjeel.e_awaam.data.local.dao.MandiPriceDao
import com.sharjeel.e_awaam.data.local.dao.ReminderDao
import com.sharjeel.e_awaam.data.local.dao.ServiceRegistryDao
import com.sharjeel.e_awaam.data.local.dao.SyncQueueDao
import com.sharjeel.e_awaam.data.local.dao.VaultDao
import com.sharjeel.e_awaam.data.local.dao.WeatherDao
import com.sharjeel.e_awaam.domain.engine.ServiceRegistryEngine
import com.sharjeel.e_awaam.domain.model.AgriScheme
import com.sharjeel.e_awaam.domain.model.CitizenProfile
import com.sharjeel.e_awaam.domain.model.Complaint
import com.sharjeel.e_awaam.domain.model.EvidenceCaseModel
import com.sharjeel.e_awaam.domain.model.EvidenceItemModel
import com.sharjeel.e_awaam.domain.model.MandiPrice
import com.sharjeel.e_awaam.domain.model.QueueStatus
import com.sharjeel.e_awaam.domain.model.Reminder
import com.sharjeel.e_awaam.domain.model.SchemeCategory
import com.sharjeel.e_awaam.domain.model.ServiceDefinition
import com.sharjeel.e_awaam.domain.model.SubmissionTruthStatus
import com.sharjeel.e_awaam.domain.model.VaultItem
import com.sharjeel.e_awaam.domain.model.WeatherInfo
import com.sharjeel.e_awaam.domain.repository.CitizenRepository
import com.sharjeel.e_awaam.domain.repository.ComplaintRepository
import com.sharjeel.e_awaam.domain.repository.EvidenceRepository
import com.sharjeel.e_awaam.domain.repository.KisanRepository
import com.sharjeel.e_awaam.domain.repository.SchemeRepository
import com.sharjeel.e_awaam.domain.repository.ServiceRegistryRepository
import com.sharjeel.e_awaam.domain.repository.VaultRepository
import com.sharjeel.e_awaam.security.EvidenceSigner
import com.sharjeel.e_awaam.security.KeystoreManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class SchemeRepositoryImpl(
    private val agriSchemeDao: AgriSchemeDao
) : SchemeRepository {

    override fun getSchemes(): Flow<List<AgriScheme>> {
        return agriSchemeDao.getAllSchemes().map { list ->
            list.map { entity ->
                AgriScheme(
                    id = entity.id,
                    titleUrdu = entity.titleUrdu,
                    titleEnglish = entity.titleEnglish,
                    descriptionUrdu = entity.descriptionUrdu,
                    category = entity.category,
                    subsidyAmountPkr = entity.subsidyAmountPkr,
                    isFarmerOnly = entity.isFarmerOnly,
                    maxLandAcres = entity.maxLandAcres,
                    requiredDocuments = listOf("CNIC", "Land Record"),
                    validTill = entity.validTill,
                    rulesJson = entity.rulesJson
                )
            }
        }
    }

    override suspend fun getSchemeById(id: String): AgriScheme? {
        val entity = agriSchemeDao.getSchemeById(id) ?: return null
        return AgriScheme(
            id = entity.id,
            titleUrdu = entity.titleUrdu,
            titleEnglish = entity.titleEnglish,
            descriptionUrdu = entity.descriptionUrdu,
            category = entity.category,
            subsidyAmountPkr = entity.subsidyAmountPkr,
            isFarmerOnly = entity.isFarmerOnly,
            maxLandAcres = entity.maxLandAcres,
            requiredDocuments = listOf("CNIC", "Land Record"),
            validTill = entity.validTill,
            rulesJson = entity.rulesJson
        )
    }

    override suspend fun seedInitialSchemes() {
        val seeds = listOf(
            AgriSchemeEntity(
                id = "sch_gandum_subsidy",
                titleUrdu = "گندم بیج اور کھاد سبسڈی",
                titleEnglish = "Wheat Seed & Fertilizer Subsidy",
                descriptionUrdu = "چھوٹے کسانوں کے لیے گندم کے بیج اور ڈی اے پی کھاد پر 5,000 روپے فی ایکڑ براہ راست رعایت۔",
                category = SchemeCategory.AGRICULTURE,
                subsidyAmountPkr = 5000.0,
                isFarmerOnly = true,
                maxLandAcres = 12.5,
                requiredDocumentsJson = "[\"CNIC\",\"Fard\"]",
                validTill = "2026-12-31",
                rulesJson = "{}"
            ),
            AgriSchemeEntity(
                id = "sch_bisp_kafaalat",
                titleUrdu = "بینظیر کفالت سہ ماہی امداد",
                titleEnglish = "BISP Kafaalat Quarterly Cash Grant",
                descriptionUrdu = "مستحق خواتین کے لیے 10,500 روپے کی سہ ماہی مالی امداد جو براہ راست اکاؤنٹ میں منتقل کی جاتی ہے۔",
                category = SchemeCategory.WELFARE,
                subsidyAmountPkr = 10500.0,
                isFarmerOnly = false,
                maxLandAcres = 0.0,
                requiredDocumentsJson = "[\"CNIC\"]",
                validTill = "2026-12-31",
                rulesJson = "{}"
            ),
            AgriSchemeEntity(
                id = "sch_solar_tubewell",
                titleUrdu = "سولر ٹیوب ویل رعایت اسکیم",
                titleEnglish = "Solar Tubewell Green Scheme",
                descriptionUrdu = "ڈیزل اور بجلی ٹیوب ویل کو سولر پر منتقل کرنے کے لیے 50 فیصد بلا سود قرضہ اور سبسڈی۔",
                category = SchemeCategory.AGRICULTURE,
                subsidyAmountPkr = 250000.0,
                isFarmerOnly = true,
                maxLandAcres = 25.0,
                requiredDocumentsJson = "[\"CNIC\",\"Land Certificate\"]",
                validTill = "2027-06-30",
                rulesJson = "{}"
            )
        )
        agriSchemeDao.insertSchemes(seeds)
    }
}

class CitizenRepositoryImpl(
    private val citizenProfileDao: CitizenProfileDao
) : CitizenRepository {

    override fun getProfile(): Flow<CitizenProfile?> {
        return citizenProfileDao.getProfile().map { entity ->
            entity?.let {
                CitizenProfile(
                    cnicHash = it.cnicHash,
                    name = it.name,
                    district = it.district,
                    isFarmer = it.isFarmer,
                    landSizeAcres = it.landSizeAcres,
                    incomeBracket = it.incomeBracket,
                    familyMembersCount = it.familyMembersCount
                )
            }
        }
    }

    override suspend fun saveProfile(profile: CitizenProfile) {
        val entity = CitizenProfileEntity(
            cnicHash = profile.cnicHash,
            name = profile.name,
            district = profile.district,
            isFarmer = profile.isFarmer,
            landSizeAcres = profile.landSizeAcres,
            incomeBracket = profile.incomeBracket,
            familyMembersCount = profile.familyMembersCount
        )
        citizenProfileDao.insertProfile(entity)
    }
}

class ComplaintRepositoryImpl(
    private val complaintDao: ComplaintDao,
    private val syncQueueDao: SyncQueueDao
) : ComplaintRepository {

    override fun getComplaints(): Flow<List<Complaint>> {
        return complaintDao.getAllComplaints().map { list ->
            list.map { entity ->
                Complaint(
                    id = entity.id,
                    category = entity.category,
                    description = entity.description,
                    voiceNotePath = entity.voiceNotePath,
                    photoPath = entity.photoPath,
                    trackingNo = entity.trackingNo,
                    status = entity.status,
                    createdAtMs = entity.createdAtMs
                )
            }
        }
    }

    override suspend fun submitComplaint(complaint: Complaint) {
        val complaintEntity = ComplaintEntity(
            id = complaint.id,
            category = complaint.category,
            description = complaint.description,
            voiceNotePath = complaint.voiceNotePath,
            photoPath = complaint.photoPath,
            trackingNo = null,
            status = SubmissionTruthStatus.WAITING_NET,
            createdAtMs = complaint.createdAtMs
        )

        val queueEntity = SyncQueueEntity(
            queueId = UUID.randomUUID().toString(),
            endpoint = "/v1/complaints",
            payloadJson = complaint.id,
            idempotencyKey = "complaint_${complaint.id}",
            status = QueueStatus.PENDING,
            retryCount = 0,
            nextAttemptAt = System.currentTimeMillis()
        )

        complaintDao.insertComplaint(complaintEntity)
        syncQueueDao.insert(queueEntity)
    }
}

class KisanRepositoryImpl(
    private val mandiPriceDao: MandiPriceDao,
    private val weatherDao: WeatherDao,
    private val reminderDao: ReminderDao
) : KisanRepository {

    override fun getMandiPrices(): Flow<List<MandiPrice>> {
        return mandiPriceDao.getAllPrices().map { list ->
            list.map { entity ->
                MandiPrice(
                    id = entity.id,
                    cropNameUrdu = entity.cropNameUrdu,
                    cropNameEnglish = entity.cropNameEnglish,
                    marketName = entity.marketName,
                    pricePer40Kg = entity.pricePer40Kg,
                    previousPricePer40Kg = entity.previousPricePer40Kg,
                    forecastTrendUrdu = "قیمت میں معمولی اضافہ متوقع (AI Trend)",
                    date = entity.date
                )
            }
        }
    }

    override fun getWeatherInfo(location: String): Flow<WeatherInfo?> {
        return weatherDao.getWeather(location).map { entity ->
            entity?.let {
                WeatherInfo(
                    location = it.location,
                    tempC = it.tempC,
                    conditionUrdu = it.conditionUrdu,
                    conditionEnglish = it.conditionEnglish,
                    humidityPercent = it.humidityPercent,
                    rainForecastPercent = it.rainForecastPercent,
                    AdvisoryUrdu = it.advisoryUrdu,
                    iconResId = it.iconResId
                )
            }
        }
    }

    override fun getReminders(): Flow<List<Reminder>> {
        return reminderDao.getAllReminders().map { list ->
            list.map { entity ->
                Reminder(
                    id = entity.id,
                    titleUrdu = entity.titleUrdu,
                    kind = entity.kind,
                    dueAtMs = entity.dueAtMs,
                    isCompleted = entity.isCompleted
                )
            }
        }
    }

    override suspend fun addReminder(reminder: Reminder) {
        val entity = ReminderEntity(
            id = reminder.id,
            titleUrdu = reminder.titleUrdu,
            kind = reminder.kind,
            dueAtMs = reminder.dueAtMs,
            isCompleted = reminder.isCompleted
        )
        reminderDao.insertReminder(entity)
    }

    override suspend fun seedInitialKisanData() {
        val mandiSeeds = listOf(
            MandiPriceEntity("mp_1", "گندم (Wheat)", "Wheat", "ملتان منڈی", 4250.0, 4200.0, "2026-03-01"),
            MandiPriceEntity("mp_2", "کپاس (Cotton)", "Cotton", "بہاولپور منڈی", 8900.0, 9100.0, "2026-03-01"),
            MandiPriceEntity("mp_3", "چاول سپر باسپاتی (Rice)", "Rice Super Basmati", "گوجرانوالہ منڈی", 9800.0, 9750.0, "2026-03-01"),
            MandiPriceEntity("mp_4", "مکئی (Maize)", "Maize", "ساہیوال منڈی", 2350.0, 2300.0, "2026-03-01")
        )
        mandiPriceDao.insertPrices(mandiSeeds)

        val weatherSeed = WeatherCacheEntity(
            location = "Punjab",
            tempC = 26,
            conditionUrdu = "معتدل اور دھوپ",
            conditionEnglish = "Pleasant Sunny",
            humidityPercent = 45,
            rainForecastPercent = 10,
            advisoryUrdu = "موسم گندم کی فصل کے پکنے کے لیے موزوں ہے۔ آبپاشی سے گریز کریں۔",
            iconResId = "wb_sunny",
            updatedAtMs = System.currentTimeMillis()
        )
        weatherDao.insertWeather(weatherSeed)
    }
}

class VaultRepositoryImpl(
    private val vaultDao: VaultDao,
    private val keystoreManager: KeystoreManager
) : VaultRepository {

    override fun getVaultItems(): Flow<List<VaultItem>> {
        return vaultDao.getAllVaultItems().map { list ->
            list.map { entity ->
                VaultItem(
                    id = entity.id,
                    title = entity.title,
                    category = entity.category,
                    encryptedBlobHex = entity.encryptedBlobHex,
                    ivHex = entity.ivHex,
                    createdAtMs = entity.createdAtMs
                )
            }
        }
    }

    override suspend fun addVaultItem(title: String, category: String, rawContent: String) {
        val (cipherBytes, ivBytes) = keystoreManager.encrypt(rawContent)
        val entity = VaultItemEntity(
            id = UUID.randomUUID().toString(),
            title = title,
            category = category,
            encryptedBlobHex = bytesToHex(cipherBytes),
            ivHex = bytesToHex(ivBytes),
            createdAtMs = System.currentTimeMillis()
        )
        vaultDao.insertItem(entity)
    }

    override suspend fun decryptVaultItem(item: VaultItem): String {
        val cipherBytes = hexToBytes(item.encryptedBlobHex)
        val ivBytes = hexToBytes(item.ivHex)
        return keystoreManager.decrypt(cipherBytes, ivBytes)
    }

    override suspend fun deleteVaultItem(id: String) {
        vaultDao.deleteItem(id)
    }

    private fun bytesToHex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }
    private fun hexToBytes(hex: String): ByteArray {
        val result = ByteArray(hex.length / 2)
        for (i in result.indices) {
            val index = i * 2
            result[i] = hex.substring(index, index + 2).toInt(16).toByte()
        }
        return result
    }
}

class EvidenceRepositoryImpl(
    private val evidenceDao: EvidenceDao,
    private val evidenceSigner: EvidenceSigner
) : EvidenceRepository {

    override fun getEvidenceCases(): Flow<List<EvidenceCaseModel>> {
        return evidenceDao.getAllCases().map { list ->
            list.map { entity ->
                EvidenceCaseModel(
                    caseId = entity.caseId,
                    titleUrdu = entity.titleUrdu,
                    category = entity.category,
                    items = emptyList(),
                    isAnchored = entity.isAnchored,
                    merkleRootHex = entity.merkleRootHex
                )
            }
        }
    }

    override suspend fun createEvidenceCase(titleUrdu: String, category: String, mediaPaths: List<String>): EvidenceCaseModel {
        val caseId = "ev_" + UUID.randomUUID().toString().take(8)
        val itemEntities = mutableListOf<EvidenceItemEntity>()
        val itemHashes = mutableListOf<ByteArray>()

        var prevHashHex = "0000000000000000000000000000000000000000000000000000000000000000"

        mediaPaths.forEachIndexed { index, path ->
            val mediaSha256 = evidenceSigner.sha256(path.toByteArray(Charsets.UTF_8))
            val mediaSha256Hex = evidenceSigner.bytesToHex(mediaSha256)
            val seq = index + 1
            val deviceTime = System.currentTimeMillis()

            val itemHash = evidenceSigner.computeItemHash(prevHashHex, mediaSha256Hex, seq, deviceTime, 31.5204, 74.3587)
            val sigHex = evidenceSigner.signItem(itemHash)

            val itemEntity = EvidenceItemEntity(
                itemId = "item_$seq" + UUID.randomUUID().toString().take(4),
                caseId = caseId,
                seq = seq,
                mediaSha256Hex = mediaSha256Hex,
                lat = 31.5204,
                lon = 74.3587,
                deviceTimeMs = deviceTime,
                prevHashHex = prevHashHex,
                signatureHex = sigHex
            )
            itemEntities.add(itemEntity)
            itemHashes.add(itemHash)

            prevHashHex = evidenceSigner.bytesToHex(itemHash)
        }

        val merkleRootHex = evidenceSigner.bytesToHex(evidenceSigner.computeMerkleRoot(itemHashes))

        val caseEntity = EvidenceCaseEntity(
            caseId = caseId,
            titleUrdu = titleUrdu,
            category = category,
            isAnchored = true,
            merkleRootHex = merkleRootHex
        )

        evidenceDao.insertCase(caseEntity)
        itemEntities.forEach { evidenceDao.insertItem(it) }

        return EvidenceCaseModel(
            caseId = caseId,
            titleUrdu = titleUrdu,
            category = category,
            items = itemEntities.map {
                EvidenceItemModel(
                    itemId = it.itemId,
                    caseId = it.caseId,
                    seq = it.seq,
                    mediaSha256Hex = it.mediaSha256Hex,
                    lat = it.lat,
                    lon = it.lon,
                    deviceTimeMs = it.deviceTimeMs,
                    prevHashHex = it.prevHashHex,
                    signatureHex = it.signatureHex
                )
            },
            isAnchored = true,
            merkleRootHex = merkleRootHex
        )
    }

    override suspend fun verifyCase(caseModel: EvidenceCaseModel): Boolean {
        val items = evidenceDao.getItemsForCase(caseModel.caseId)
        if (items.isEmpty()) return false

        for ((_, _, seq, mediaSha256Hex, lat, lon, deviceTimeMs, prevHashHex, signatureHex) in items) {
            val hash = evidenceSigner.computeItemHash(
                prevHashHex,
                mediaSha256Hex,
                seq,
                deviceTimeMs,
                lat,
                lon
            )
            val isValid = evidenceSigner.verifyItemSignature(hash, signatureHex)
            if (!isValid) return false
        }
        return true
    }
}

class ServiceRegistryRepositoryImpl(
    private val serviceRegistryDao: ServiceRegistryDao,
    private val serviceRegistryEngine: ServiceRegistryEngine
) : ServiceRegistryRepository {

    override fun getServices(): Flow<List<ServiceDefinition>> {
        return serviceRegistryDao.getAllServices().map { list ->
            list.mapNotNull { entity ->
                serviceRegistryEngine.parseServiceJson(entity.fieldsJson)
            }
        }
    }

    override suspend fun seedInitialServices() {
        val sampleServices = serviceRegistryEngine.getSampleBundledServices()
        val entities = sampleServices.map { service ->
            ServiceDefinitionEntity(
                serviceId = service.serviceId,
                titleUrdu = service.titleUrdu,
                category = service.category,
                fieldsJson = """
                    {
                        "serviceId": "${service.serviceId}",
                        "titleUrdu": "${service.titleUrdu}",
                        "category": "${service.category}",
                        "version": 1,
                        "fields": []
                    }
                """.trimIndent(),
                version = 1
            )
        }
        serviceRegistryDao.insertServices(entities)
    }
}
