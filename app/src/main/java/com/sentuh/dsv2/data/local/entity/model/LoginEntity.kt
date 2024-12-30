package com.sentuh.dsv2.data.local.entity.model

import com.sentuh.dsv2.domain.model.LoginDomain
import com.sentuh.dsv2.domain.model.Role

data class LoginEntity(
    val user: UserEntity? = null,
    val message: String? = null,
    val token: String? = null,
    val status: Boolean? = null,
) {
    fun toDomain() : LoginDomain {
        return LoginDomain(
            message = message,
            token = token,
            statusResponse = status,
            role = user?.role?.toDomain(),
            companyId = user?.companyId,
            divisiId = user?.divisiId,
            groupName = user?.groupName,
            createdAt = user?.createdAt,
            avatar = user?.avatar,
            updatedAt = user?.updatedAt,
            roleAkses = user?.roleAkses,
            roleId = user?.roleId,
            groupId = user?.groupId,
            companyName = user?.companyName,
            name = user?.name,
            statusUser = user?.statusUser,
            id = user?.id,
            email = user?.email,
            username = user?.username,
            cityId = user?.cityId,
            status = user?.status,
        )
    }
}

data class UserEntity(
    val role: RoleEntity? = null,
    val companyId: String? = null,
    val divisiId: String? = null,
    val groupName: String? = null,
    val createdAt: String? = null,
    val avatar: String? = null,
    val updatedAt: String? = null,
    val roleAkses: String? = null,
    val roleId: Int? = null,
    val groupId: String? = null,
    val companyName: String? = null,
    val name: String? = null,
    val statusUser: String? = null,
    val id: Int? = null,
    val email: String? = null,
    val username: String? = null,
    val cityId: String? = null,
    val status: String? = null
)

data class RoleEntity(
    val name: String? = null,
    val id: Int? = null,
    val guardName: String? = null
) {
    fun toDomain() : Role {
        return Role(
            name = name,
            id = id,
            guardName = guardName
        )
    }
}
