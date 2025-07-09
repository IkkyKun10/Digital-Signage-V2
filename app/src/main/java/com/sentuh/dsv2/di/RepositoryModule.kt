package com.sentuh.dsv2.di

import com.sentuh.dsv2.data.repository.DSignageRepositoryImpl
import com.sentuh.dsv2.domain.repository.DSignageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * @author riezky maisyar
 */

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDSignageRepository(
        dsSignageRepositoryImpl: DSignageRepositoryImpl
    ): DSignageRepository

}