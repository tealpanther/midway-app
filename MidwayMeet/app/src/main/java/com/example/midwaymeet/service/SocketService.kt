package com.example.midwaymeet.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.example.midwaymeet.model.LocationData
import io.socket.client.IO
import io.socket.client.Socket
import org.json.JSONObject
import kotlinx.coroutines.*

class SocketService : Service() {
    
    private var socket: Socket? = null
    private val scope = CoroutineScope(Dispatchers.IO)
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onCreate() {
        super.onCreate()
        connectSocket()
    }
    
    private fun connectSocket() {
        scope.launch {
            try {
                val options = IO.Options()
                options.forceNew = true
                options.reconnection = true
                
                socket = IO.socket("http://your-server-url:3000", options)
                
                socket?.on(Socket.EVENT_CONNECT) {
                    // Socket connected
                }?.on("midpoint_update") { args ->
                    // Handle midpoint updates from server
                    val data = args[0] as JSONObject
                    val midpoint = LocationData(
                        data.getDouble("latitude"),
                        data.getDouble("longitude")
                    )
                    // Broadcast to activity
                    sendBroadcast(
                        Intent("MIDPOINT_UPDATE").apply {
                            putExtra("midpoint", midpoint)
                        }
                    )
                }?.on(Socket.EVENT_DISCONNECT) {
                    // Socket disconnected
                }
                
                socket?.connect()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun joinSession(sessionId: String, userId: String, userName: String) {
        socket?.emit("join_session", JSONObject().apply {
            put("sessionId", sessionId)
            put("userId", userId)
            put("userName", userName)
        })
    }
    
    fun updateLocation(sessionId: String, userId: String, location: LocationData) {
        socket?.emit("update_location", JSONObject().apply {
            put("sessionId", sessionId)
            put("userId", userId)
            put("location", JSONObject().apply {
                put("latitude", location.latitude)
                put("longitude", location.longitude)
            })
        })
    }
    
    override fun onDestroy() {
        super.onDestroy()
        socket?.disconnect()
        scope.cancel()
    }
}