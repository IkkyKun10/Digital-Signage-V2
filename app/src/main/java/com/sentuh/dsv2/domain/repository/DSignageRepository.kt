package com.sentuh.dsv2.domain.repository

import com.sentuh.dsv2.data.utils.Resource
import com.sentuh.dsv2.domain.model.LoginDomain
import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

interface DSignageRepository {
    fun login(username: String, password: String): Flow<Resource<LoginDomain>>
    fun registerDevice()
}