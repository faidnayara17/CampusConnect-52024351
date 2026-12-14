package com.kharisma.campusconnect.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kharisma.campusconnect.data.repository.AnnouncementRepository
import com.kharisma.campusconnect.data.repository.Result
import com.kharisma.campusconnect.shared.Pengumuman
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnnouncementViewModel @Inject constructor(
    private val repository: AnnouncementRepository
) : ViewModel() {

    // Sumber data daftar: Room (via Repository), bukan hasil REST langsung.
    private val _announcements = MutableStateFlow<List<Pengumuman>>(emptyList())
    val announcements: StateFlow<List<Pengumuman>> = _announcements.asStateFlow()

    // Awalnya true agar saat pertama dibuka UI menampilkan loading,
    // bukan sekilas pesan "belum ada pengumuman".
    private val _isRefreshing = MutableStateFlow(true)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _refreshError = MutableStateFlow<String?>(null)
    val refreshError: StateFlow<String?> = _refreshError.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAnnouncements().collect { data ->
                _announcements.value = data
            }
        }
        refreshAnnouncements()
    }

    fun refreshAnnouncements() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _refreshError.value = null
            when (val hasil = repository.refresh()) {
                is Result.Success -> Unit // Room memancarkan data baru lewat Flow
                is Result.Error -> _refreshError.value = hasil.message
            }
            _isRefreshing.value = false
        }
    }
}
