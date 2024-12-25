package com.sentuh.dsv2.data.repository

import com.sentuh.dsv2.data.utils.Resource
import com.sentuh.dsv2.domain.model.LoginDomain
import com.sentuh.dsv2.domain.repository.DSignageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

class DSignageRepositoryImpl @Inject constructor(

) : DSignageRepository {
    override fun login(username: String, password: String): Flow<Resource<LoginDomain>> {
        return emptyFlow()
    }

    override fun registerDevice() {
        TODO("Not yet implemented")
    }
}