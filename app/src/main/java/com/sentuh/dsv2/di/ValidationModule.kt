package com.sentuh.dsv2.di

import com.sentuh.dsv2.domain.use_case.validate.ValidateHostUrl
import com.sentuh.dsv2.domain.use_case.validate.ValidateInputIdContent
import com.sentuh.dsv2.domain.use_case.validate.ValidateInputIdDevice
import com.sentuh.dsv2.domain.use_case.validate.ValidatePassword
import com.sentuh.dsv2.domain.use_case.validate.ValidateRegistration
import com.sentuh.dsv2.domain.use_case.validate.ValidateUsernameOrEmail
import com.sentuh.dsv2.domain.use_case.validate.ValidateWebSocketUrl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ValidationModule {

    @Provides
    @Singleton
    fun provideValidateUsernameOrEmail(): ValidateUsernameOrEmail {
        return ValidateUsernameOrEmail()
    }

    @Provides
    @Singleton
    fun provideValidatePassword(): ValidatePassword {
        return ValidatePassword()
    }

    @Provides
    @Singleton
    fun provideValidateRegistration(): ValidateRegistration {
        return ValidateRegistration()
    }

    @Provides
    @Singleton
    fun provideValidateHostUrl(): ValidateHostUrl {
        return ValidateHostUrl()
    }

    @Provides
    @Singleton
    fun provideValidateWebSocketUrl(): ValidateWebSocketUrl {
        return ValidateWebSocketUrl()
    }

    @Provides
    @Singleton
    fun provideValidateInputIdDevice(): ValidateInputIdDevice {
        return ValidateInputIdDevice()
    }

    @Provides
    @Singleton
    fun provideValidateInputIdContent(): ValidateInputIdContent {
        return ValidateInputIdContent()
    }
}