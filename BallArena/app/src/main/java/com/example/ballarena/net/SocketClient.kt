package com.example.ballarena.net

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** 联机回调。单机模式下不触发。 */
interface SocketCallback {
    fun onOpen() {}
    fun onMessage(cmd: String, data: JSONObject) {}
    fun onClose(reason: String) {}
}

/**
 * 预留联机层：按原 H5 协议 { "cmd": ..., "data": ... } 收发 JSON。
 * 当前单机默认不建立连接；需要联机时调用 connect() 并传入服务端地址。
 */
class SocketClient(private val url: String) {

    private val client = OkHttpClient.Builder()
        .pingInterval(20, TimeUnit.SECONDS)
        .build()

    private var ws: WebSocket? = null

    fun connect(callback: SocketCallback) {
        val request = Request.Builder().url(url).build()
        ws = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) = callback.onOpen()

            override fun onMessage(webSocket: WebSocket, text: String) {
                runCatching {
                    val obj = JSONObject(text)
                    val cmd = obj.optString("cmd")
                    val data = obj.optJSONObject("data") ?: JSONObject()
                    callback.onMessage(cmd, data)
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) = callback.onClose(reason)
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) =
                callback.onClose(t.message ?: "failure")
        })
    }

    fun emit(cmd: String, data: JSONObject) {
        val payload = JSONObject().put("cmd", cmd).put("data", data)
        ws?.send(payload.toString())
    }

    fun close() {
        ws?.close(1000, "leave")
        ws = null
        client.dispatcher.executorService.shutdown()
    }
}
