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
    val avatar: String? = null,
    val cityId: String? = null,
    val company: CompanyEntity? = null,
    val companyId: String? = null,
    val companyName: String? = null,
    val createdAt: String? = null,
    val deletedAt: String? = null,
    val email: String? = null,
    val group: GroupEntity? = null,
    val groupId: String? = null,
    val groupName: String? = null,
    val id: Int? = null,
    val name: String? = null,
    val role: RoleEntity? = null,
    val roleAkses: String? = null,
    val roleId: String? = null,
    val status: String? = null,
    val statusUser: String? = null,
    val updatedAt: String? = null,
    val username: String? = null
)

data class RoleEntity(
    val createdAt: String? = null,
    val description: String? = null,
    val id: Int? = null,
    val isLeader: String? = null,
    val isSuperadmin: String? = null,
    val name: String? = null,
    val updatedAt: String? = null
) {
    fun toDomain() : Role {
        return Role(
            id = id,
            name = name,
            description = description,
            isLeader = isLeader,
            isSuperadmin = isSuperadmin,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}
