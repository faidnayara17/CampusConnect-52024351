package com.kharisma.campusconnect.data.repository

/**
 * Pembungkus hasil operasi (sukses / gagal) agar ViewModel tidak perlu
 * menangani exception jaringan secara langsung.
 */
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}
