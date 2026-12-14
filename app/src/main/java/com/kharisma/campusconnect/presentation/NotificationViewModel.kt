package com.kharisma.campusconnect.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kharisma.campusconnect.data.NotificationSocketManager
import com.kharisma.campusconnect.data.SocketStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val socketManager: NotificationSocketManager
) : ViewModel() {

    private val _messages = MutableStateFlow<List<String>>(emptyList())
    val messages: StateFlow<List<String>> = _messages.asStateFlow()

    val socketStatus: StateFlow<SocketStatus> = socketManager.status

    init {
        viewModelScope.launch {
            socketManager.messages.collect { message ->
                // Pesan terbaru diletakkan di posisi paling atas.
                _messages.value = listOf(message) + _messages.value
            }
        }
    }

    fun connect() = socketManager.connect()

    fun sendMessage(message: String) {
        if (message.isNotBlank()) {
            socketManager.sendMessage(message)
        }
    }

    fun disconnect() = socketManager.disconnect()

    // Koneksi ditutup saat fitur ditinggalkan (ViewModel dihancurkan).
    override fun onCleared() {
        socketManager.disconnect()
        super.onCleared()
    }
}
