package com.sentuh.dsv2.data.remote.pusher

import android.util.Log
import com.pusher.client.Pusher
import com.pusher.client.PusherOptions
import com.pusher.client.connection.ConnectionEventListener
import com.pusher.client.connection.ConnectionState
import com.pusher.client.connection.ConnectionStateChange
import com.sentuh.dsv2.data.utils.SourceUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

/**
 * @author riezky maisyar
 */

class AndroidPusherConnectSource(
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {

    fun getDataFromServer(idDevice: String) = flow {
        val options = PusherOptions()
        options.setCluster("ap1")
        val client = Pusher(SourceUtils.PUSHER_APP_KEY, options)
        val channelName = "device-channel.$idDevice"

        var channel = client.getChannel(channelName)

        channel?.let {
            client.connect(object : ConnectionEventListener {
                override fun onConnectionStateChange(change: ConnectionStateChange?) {
                    Log.i(
                        "AndroidPusher", "Pusher State changed from "
                                + change?.previousState +
                                " to " + change?.currentState
                    )
                }

                override fun onError(message: String?, code: String?, e: Exception?) {
                    Log.i(
                        "AndroidPusher",
                        """
                            There was a problem connecting with Pusher ! code: $code
                            message: $message Exception: $e
                        """.trimIndent()
                    )
                }

            }, ConnectionState.ALL)
        }

        channel = client.subscribe(channelName)

        channel.bind(DEVICE_EVENT) { event ->
            Log.i("AndroidPusher", "Received event with data: ${event?.data}")
            scope.launch {
                emit(event?.data.toString())
            }
        }
    }

    companion object {
        private const val DEVICE_EVENT = "device-event"
    }

}