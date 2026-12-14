package com.kharisma.campusconnect.data.repository

import com.kharisma.campusconnect.data.local.AnnouncementDao
import com.kharisma.campusconnect.data.local.AnnouncementEntity
import com.kharisma.campusconnect.data.remote.AnnouncementApi
import com.kharisma.campusconnect.shared.Pengumuman
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline-first: Room adalah Single Source of Truth bagi UI.
 * REST API hanya dipakai untuk memperbarui isi Room.
 *
 *   REST API -> Repository.refresh() -> Room -> Flow -> ViewModel -> UI
 */
@Singleton
class AnnouncementRepository @Inject constructor(
    private val api: AnnouncementApi,
    private val dao: AnnouncementDao
) {

    // UI selalu membaca data dari Room.
    fun observeAnnouncements(): Flow<List<Pengumuman>> {
        return dao.observeAll().map { entities ->
            entities.map { entity ->
                Pengumuman(
                    id = entity.serverId,
                    judul = entity.title,
                    isi = entity.body
                )
            }
        }
    }

    // Mengambil data terbaru dari REST API lalu mengganti isi cache Room.
    // Jika gagal, cache TIDAK disentuh (dao.replaceAll hanya dipanggil setelah API berhasil).
    suspend fun refresh(): Result<Unit> {
        return try {
            val response = api.getAnnouncements()
            val now = System.currentTimeMillis()
            val entities = response.map { item ->
                AnnouncementEntity(
                    serverId = item.id,
                    title = item.title,
                    body = item.body,
                    cachedAt = now
                )
            }
            dao.replaceAll(entities)
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.Error("Tidak dapat terhubung ke server. Periksa koneksi internet.")
        } catch (e: HttpException) {
            Result.Error("Server mengembalikan error HTTP ${e.code()}.")
        } catch (e: Exception) {
            Result.Error("Gagal memperbarui pengumuman: ${e.message ?: "Kesalahan tidak diketahui"}")
        }
    }
}
