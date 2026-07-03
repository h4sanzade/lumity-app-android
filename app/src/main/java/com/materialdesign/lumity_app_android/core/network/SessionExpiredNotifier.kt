package com.materialdesign.lumity_app_android.core.network

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Broadcasts a forced logout (refresh-token exchange failed) from
 * [com.materialdesign.lumity_app_android.data.remote.AuthAuthenticator], which runs on an
 * OkHttp thread with no direct route back to the UI. MainActivity observes this to pop back
 * to Welcome.
 */
@Singleton
class SessionExpiredNotifier @Inject constructor() {

    private val _events = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val events: SharedFlow<Unit> = _events

    fun notifySessionExpired() {
        _events.tryEmit(Unit)
    }
}
