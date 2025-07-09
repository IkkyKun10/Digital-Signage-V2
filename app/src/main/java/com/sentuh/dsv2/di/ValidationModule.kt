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

@Module
@InstallIn(ViewModelComponent::class)
object ValidationModule {

    @Provides
    fun provideValidateUsernameOrEmail(): ValidateUsernameOrEmail {
        return ValidateUsernameOrEmail()
    }

    @Provides
    fun provideValidatePassword(): ValidatePassword {
        return ValidatePassword()
    }

    @Provides
    fun provideValidateRegistration(): ValidateRegistration {
        return ValidateRegistration()
    }

    @Provides
    fun provideValidateHostUrl(): ValidateHostUrl {
        return ValidateHostUrl()
    }

    @Provides
    fun provideValidateWebSocketUrl(): ValidateWebSocketUrl {
        return ValidateWebSocketUrl()
    }

    @Provides
    fun provideValidateInputIdDevice(): ValidateInputIdDevice {
        return ValidateInputIdDevice()
    }

    @Provides
    fun provideValidateInputIdContent(): ValidateInputIdContent {
        return ValidateInputIdContent()
    }
}