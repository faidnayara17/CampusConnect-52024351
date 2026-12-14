package com.kharisma.campusconnect.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AnnouncementDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: AnnouncementDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = db.announcementDao()
    }

    @After
    fun tearDown() = db.close()

    private fun sample(n: Int, title: String = "Judul $n") =
        AnnouncementEntity(serverId = n, title = title, body = "Isi $n", cachedAt = 0L)

    @Test
    fun replaceAll_dua_kali_dengan_id_sama_tidak_menggandakan_baris() = runBlocking {
        val data = (1..100).map { sample(it) }
        dao.replaceAll(data)
        dao.replaceAll(data)
        dao.replaceAll(data)
        assertEquals(100, dao.observeAll().first().size)
    }

    @Test
    fun insertAll_dengan_id_sama_menimpa_bukan_menambah() = runBlocking {
        dao.insertAll(listOf(sample(1, "Lama")))
        dao.insertAll(listOf(sample(1, "Baru")))
        val hasil = dao.observeAll().first()
        assertEquals(1, hasil.size)
        assertEquals("Baru", hasil.first().title)
    }

    @Test
    fun data_terbaru_menggantikan_cache_lama() = runBlocking {
        dao.replaceAll(listOf(sample(1), sample(2), sample(3)))
        dao.replaceAll(listOf(sample(2, "Diperbarui"), sample(4)))
        val ids = dao.observeAll().first().map { it.serverId }
        assertEquals(listOf(2, 4), ids)
    }
}
