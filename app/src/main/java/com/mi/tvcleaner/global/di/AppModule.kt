package com.mi.tvcleaner.global.di

import com.mi.tvcleaner.global.data.repository.AppStorageRepositoryImpl
import com.mi.tvcleaner.global.domain.repository.AppStorageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindAppStorageRepository(
        impl: AppStorageRepositoryImpl,
    ): AppStorageRepository
}
