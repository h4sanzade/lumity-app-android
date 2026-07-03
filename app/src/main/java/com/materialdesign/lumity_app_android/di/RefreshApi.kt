package com.materialdesign.lumity_app_android.di

import javax.inject.Qualifier

/** The [com.materialdesign.lumity_app_android.data.remote.AuthApi] instance built from a plain
 * OkHttpClient (no auth interceptor/authenticator) - used only inside
 * [com.materialdesign.lumity_app_android.data.remote.AuthAuthenticator] to avoid recursing back
 * into itself while refreshing. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshApi
