package com.materialdesign.lumity_app_android.di

import com.materialdesign.lumity_app_android.data.local.EncryptedTokenStorage
import com.materialdesign.lumity_app_android.data.local.TokenStorage
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class StorageModule {

    @Binds
    @Singleton
    abstract fun bindTokenStorage(impl: EncryptedTokenStorage): TokenStorage
}
