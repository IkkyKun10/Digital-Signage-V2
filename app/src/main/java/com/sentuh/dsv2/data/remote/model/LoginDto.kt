package com.sentuh.dsv2.data.remote.model

import com.sentuh.dsv2.data.local.entity.model.LoginEntity
import com.sentuh.dsv2.data.local.entity.model.RoleEntity
import com.sentuh.dsv2.data.local.entity.model.UserEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class LoginDto(

    @SerialName("message")
    val message: String? = null,

    @SerialName("user")
    val user: User? = null,

    @SerialName("status")
    val status: Boolean? = null,

    @SerialName("token")
    val token: String? = null
) {
    fun toEntity() : LoginEntity = LoginEntity(
        message = message,
        user = user?.toEntity(),
        status = status,
        token = token,
    )
}

@Serializable
data class User(

    @SerialName("role")
    val role: Role? = null,

    @SerialName("company_id")
    val companyId: String? = null,

    @SerialName("divisi_id")
    val divisiId: String? = null,

    @SerialName("group_name")
    val groupName: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("avatar")
    val avatar: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null,

    @SerialName("role_akses")
    val roleAkses: String? = null,

    @SerialName("role_id")
    val roleId: Int? = null,

    @SerialName("group_id")
    val groupId: String? = null,

    @SerialName("company_name")
    val companyName: String? = null,

    @SerialName("name")
    val name: String? = null,

    @SerialName("status_user")
    val statusUser: String? = null,

    @SerialName("id")
    val id: Int? = null,

    @SerialName("email")
    val email: String? = null,

    @SerialName("username")
    val username: String? = null,

    @SerialName("city_id")
    val cityId: String? = null,

    @SerialName("status")
    val status: String? = null
) {
    fun toEntity() : UserEntity {
        return UserEntity(
            role = role?.toEntity(),
            companyId = companyId,
            divisiId = divisiId,
            groupName = groupName,
            createdAt = createdAt,
            avatar = avatar,
            updatedAt = updatedAt,
            roleAkses = roleAkses,
            roleId = roleId,
            groupId = groupId,
            companyName = companyName,
            name = name,
            statusUser = statusUser,
            id = id,
            email = email,
            username = username,
            cityId = cityId,
            status = status,
        )
    }
}

@Serializable
data class Role(

    @SerialName("name")
    val name: String? = null,

    @SerialName("id")
    val id: Int? = null,

    @SerialName("guard_name")
    val guardName: String? = null
) {
    fun toEntity() : RoleEntity = RoleEntity(
        name = name,
        id = id,
        guardName = guardName
    )
}