package com.sentuh.dsv2.data.local.entity.model

data class LoginEntity(
    val user: UserEntity? = null,
    val message: String? = null,
    val token: String? = null,
    val status: Boolean? = null,
)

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
)
