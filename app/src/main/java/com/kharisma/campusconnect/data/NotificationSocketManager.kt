package com.kharisma.campusconnect.data

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

enum class SocketStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

class NotificationSocketManager {

    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS) // WebSocket: koneksi dibiarkan terbuka
        .pingInterval(30, TimeUnit.SECONDS)    // jaga koneksi tetap hidup
        .build()

    // Semua akses ke webSocket dilindungi lock ini. Tanpa lock, callback onOpen/onFailure
    // yang datang dari thread OkHttp bisa berjalan SEBELUM `webSocket` selesai diisi.
    private val lock = Any()
    private var webSocket: WebSocket? = null

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 64)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    // Status berupa StateFlow: selalu punya nilai terakhir dan tidak pernah "hilang".
    private val _status = MutableStateFlow(SocketStatus.DISCONNECTED)
    val status: StateFlow<SocketStatus> = _status.asStateFlow()

    fun connect() {
        synchronized(lock) {
            if (webSocket != null) return
            _status.value = SocketStatus.CONNECTING
            val request = Request.Builder().url(SERVER_URL).build()
            webSocket = client.newWebSocket(request, SocketListener())
        }
    }

    fun sendMessage(message: String): Boolean {
        return synchronized(lock) { webSocket?.send(message) ?: false }
    }

    fun disconnect() {
        synchronized(lock) {
            val current = webSocket
            webSocket = null // callback lama dari socket ini akan diabaikan
            current?.close(1000, "Fitur notifikasi ditutup")
            _status.value = SocketStatus.DISCONNECTED
        }
    }

    private inner class SocketListener : WebSocketListener() {

        override fun onOpen(webSocket: WebSocket, response: Response) {
            synchronized(lock) {
                if (this@NotificationSocketManager.webSocket === webSocket) {
                    _status.value = SocketStatus.CONNECTED
                }
            }
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            synchronized(lock) {
                if (this@NotificationSocketManager.webSocket === webSocket) {
                    _messages.tryEmit(text)
                }
            }
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            // Server meminta koneksi ditutup: balas penutupan agar handshake selesai.
            webSocket.close(code, reason)
            synchronized(lock) {
                if (this@NotificationSocketManager.webSocket === webSocket) {
                    this@NotificationSocketManager.webSocket = null
                    _status.value = SocketStatus.DISCONNECTED
                }
            }
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            synchronized(lock) {
                if (this@NotificationSocketManager.webSocket === webSocket) {
                    this@NotificationSocketManager.webSocket = null
                    _status.value = SocketStatus.DISCONNECTED
                }
            }
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            synchronized(lock) {
                if (this@NotificationSocketManager.webSocket === webSocket) {
                    this@NotificationSocketManager.webSocket = null
                    _status.value = SocketStatus.ERROR
                }
            }
        }
    }

    companion object {
        // Server echo publik (WebSocket Secure). Jika tidak dapat diakses dari jaringan
        // Anda, ganti dengan alamat echo alternatif dari dosen, misalnya:
        //   wss://echo.websocket.org  (server ini mengirim 1 pesan sambutan saat terhubung)
        const val SERVER_URL = "wss://ws.postman-echo.com/raw"
    }
}
