package com.deino.core.quran.data.download

import com.deino.core.database.dao.PageJuz
import com.deino.core.database.dao.QuranDao
import com.deino.core.database.dao.QuranStorageSummary
import com.deino.core.database.entity.AyahEntity
import com.deino.core.database.entity.SurahEntity
import com.deino.core.network.createHttpClient
import com.deino.core.quran.data.remote.QuranApi
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QuranDownloaderTest {

    @Test
    fun downloadsAllSurahsAcrossPages() = runTest {
        val dao = FakeQuranDao()
        val server = FakeServer()
        val outcome = downloader(server, dao).download()

        assertEquals(DownloadOutcome.Completed, outcome)
        assertEquals(setOf(1, 2), dao.surahs.values.filter { it.isDownloaded }.map { it.number }.toSet())
        assertEquals(3 + 150, dao.ayahs.size)
        assertEquals("الفاتحة", dao.surahs.getValue(1).nameArabic)
        // daftar + surah 1 (1 halaman) + surah 2 (2 halaman)
        assertEquals(listOf("/v3/quran", "/v3/quran/1?1", "/v3/quran/2?1", "/v3/quran/2?2"), server.calls)
    }

    @Test
    fun resumesFromFirstPendingSurah() = runTest {
        val dao = FakeQuranDao().apply {
            surahs[1] = surah(1, 3).copy(isDownloaded = true)
            surahs[2] = surah(2, 150)
        }
        val server = FakeServer()
        downloader(server, dao).download()

        assertEquals(listOf("/v3/quran/2?1", "/v3/quran/2?2"), server.calls)
    }

    @Test
    fun waitsForRetryAfterOn429ThenContinues() = runTest {
        val dao = FakeQuranDao()
        val server = FakeServer(rateLimitOnCall = 2)
        val downloader = downloader(server, dao)
        val outcome = downloader.download()

        assertEquals(DownloadOutcome.Completed, outcome)
        assertEquals(2, server.calls.count { it == "/v3/quran/1?1" })
        assertTrue(testScheduler.currentTime >= 5_000, "harus menunggu Retry-After 5 detik")
    }

    @Test
    fun stopsWhenOfflineAndKeepsSavedSurahs() = runTest {
        val dao = FakeQuranDao()
        val server = FakeServer(offlineFromCall = 3)
        val downloader = downloader(server, dao)
        val outcome = downloader.download()

        assertEquals(DownloadOutcome.Offline, outcome)
        assertEquals(DownloaderStatus.Offline, downloader.status.value)
        assertTrue(dao.surahs.getValue(1).isDownloaded)
        assertTrue(!dao.surahs.getValue(2).isDownloaded)
    }

    private fun downloader(server: FakeServer, dao: FakeQuranDao): QuranDownloader {
        val json = Json { ignoreUnknownKeys = true }
        val client = createHttpClient(MockEngine { request -> server.handle(this, request) }, json)
        return QuranDownloader(api = QuranApi(client), dao = dao)
    }
}

private fun surah(number: Int, ayahs: Int) = SurahEntity(
    number = number,
    nameLatin = "Surah $number",
    translation = "-",
    revelation = "Makkiyah",
    ayahCount = ayahs,
)

/** Server palsu: surah 1 berisi 3 ayat, surah 2 berisi 150 ayat (2 halaman @100). */
private class FakeServer(
    private val rateLimitOnCall: Int? = null,
    private val offlineFromCall: Int? = null,
) {
    val calls = mutableListOf<String>()
    private var count = 0

    fun handle(scope: MockRequestHandleScope, request: HttpRequestData) = with(scope) {
        count++
        if (offlineFromCall != null && count >= offlineFromCall) throw IOException("offline")
        val page = request.url.parameters["page"]
        calls += request.url.encodedPath + (page?.let { "?$it" } ?: "")
        if (count == rateLimitOnCall) {
            return@with respond("", HttpStatusCode.TooManyRequests, headersOf(HttpHeaders.RetryAfter, "5"))
        }
        val body = when (val path = request.url.encodedPath) {
            "/v3/quran" -> LIST
            else -> {
                val number = path.substringAfterLast('/').toInt()
                surahPage(number, page?.toInt() ?: 1)
            }
        }
        respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
    }

    private fun surahPage(number: Int, page: Int): String {
        val total = if (number == 1) 3 else 150
        val from = (page - 1) * 100 + 1
        val to = minOf(total, page * 100)
        val ayahs = (from..to).joinToString(",") {
            """{"surah_number":$number,"ayah_number":$it,"arab":"ا","translation":"t","tafsir":{"x":1},"meta":{"juz":1,"page":1}}"""
        }
        val nameArabic = if (number == 1) "الفاتحة" else "البقرة"
        return """{"status":true,"data":{"number":$number,"name_arabic":"$nameArabic","ayahs":[$ayahs]},
            "pagination":{"page":$page,"limit":100,"total":$total}}"""
    }

    companion object {
        const val LIST = """{"status":true,"data":[
            {"number":1,"name_latin":"Al-Fatihah","number_of_ayahs":3,"translation":"Pembukaan","revelation":"Makkiyah"},
            {"number":2,"name_latin":"Al-Baqarah","number_of_ayahs":150,"translation":"Sapi","revelation":"Madaniyah"}]}"""
    }
}

private class FakeQuranDao : QuranDao {
    val surahs = linkedMapOf<Int, SurahEntity>()
    val ayahs = linkedMapOf<Pair<Int, Int>, AyahEntity>()
    private val changes = MutableStateFlow(0)

    override fun observeSurahs(): Flow<List<SurahEntity>> = changes.map { surahs.values.toList() }
    override fun observeAyahs(surahNumber: Int): Flow<List<AyahEntity>> =
        changes.map { ayahs.values.filter { it.surahNumber == surahNumber } }

    override fun observeSurah(number: Int): Flow<SurahEntity?> = changes.map { surahs[number] }
    override fun observePageAyahs(page: Int): Flow<List<AyahEntity>> =
        changes.map { ayahs.values.filter { it.page == page } }

    override suspend fun getAyah(surahNumber: Int, ayahNumber: Int): AyahEntity? = ayahs[surahNumber to ayahNumber]
    override suspend fun getFirstAyahOfPage(page: Int): AyahEntity? = ayahs.values.firstOrNull { it.page == page }

    override fun observePageJuz(): Flow<List<PageJuz>> =
        changes.map { ayahs.values.groupBy { it.page }.map { (page, list) -> PageJuz(page, list.minOf { it.juz }) } }

    override fun observeStorageSummary(): Flow<QuranStorageSummary> = changes.map {
        QuranStorageSummary(surahs.size, surahs.values.count { it.isDownloaded }, ayahs.size, 0)
    }

    override suspend fun countSurahs(): Int = surahs.size
    override suspend fun getPendingSurahs(): List<SurahEntity> = surahs.values.filter { !it.isDownloaded }

    override suspend fun insertSurahsIfAbsent(surahs: List<SurahEntity>) {
        surahs.forEach { this.surahs.getOrPut(it.number) { it } }
        changes.value++
    }

    override suspend fun upsertAyahs(ayahs: List<AyahEntity>) {
        ayahs.forEach { this.ayahs[it.surahNumber to it.ayahNumber] = it }
        changes.value++
    }

    override suspend fun markDownloaded(surahNumber: Int, nameArabic: String) {
        surahs[surahNumber] = surahs.getValue(surahNumber).copy(isDownloaded = true, nameArabic = nameArabic)
        changes.value++
    }

    override suspend fun saveSurah(surahNumber: Int, nameArabic: String, ayahs: List<AyahEntity>) {
        upsertAyahs(ayahs)
        markDownloaded(surahNumber, nameArabic)
    }
}
