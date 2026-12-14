package com.kharisma.campusconnect.data.repository

import com.kharisma.campusconnect.data.remote.AnnouncementApi
import com.kharisma.campusconnect.shared.Pengumuman
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

class AnnouncementRepository(
    private val api: AnnouncementApi
) {
    suspend fun getAnnouncements(): Result<List<Pengumuman>> {
        return try {
            val response = api.getAnnouncements()
            // Mapping DTO (bentuk data server) -> model domain (bentuk data aplikasi)
            val data = response.map { item ->
                Pengumuman(
                    id = item.id,
                    judul = item.title,
                    isi = item.body
                )
            }
            Result.Success(data)
        } catch (e: CancellationException) {
            // Jangan ditelan: pembatalan coroutine harus diteruskan.
            throw e
        } catch (e: IOException) {
            Result.Error("Tidak dapat terhubung ke server. Periksa koneksi internet.")
        } catch (e: HttpException) {
            Result.Error("Server mengembalikan error HTTP ${e.code()}.")
        } catch (e: Exception) {
            Result.Error("Gagal memuat pengumuman: ${e.message ?: "Kesalahan tidak diketahui"}")
        }
    }
}
