package com.sentuh.dsv2.data.remote.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import androidx.annotation.Keep
import com.sentuh.dsv2.data.local.entity.model.CompanyEntity
import com.sentuh.dsv2.data.local.entity.model.GroupEntity
import com.sentuh.dsv2.data.local.entity.model.LoginEntity
import com.sentuh.dsv2.data.local.entity.model.RoleEntity
import com.sentuh.dsv2.data.local.entity.model.UserEntity


/**
 * @author riezky maisyar
 */

@Keep
@Serializable
data class LoginDto(
    @SerialName("message")
    val message: String? = null,
    @SerialName("status")
    val status: Boolean? = null,
    @SerialName("token")
    val token: String? = null,
    @SerialName("user")
    val user: UserDto? = null
) {
    fun toEntity() : LoginEntity = LoginEntity(
        message = message,
        user = user?.toEntity(),
        status = status,
        token = token,
    )
}

@Keep
@Serializable
data class UserDto(
    @SerialName("avatar")
    val avatar: String? = null,
    @SerialName("city_id")
    val cityId: String? = null,
    @SerialName("company")
    val company: CompanyDto? = null,
    @SerialName("company_id")
    val companyId: String? = null,
    @SerialName("company_name")
    val companyName: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("deleted_at")
    val deletedAt: String? = null,
    @SerialName("email")
    val email: String? = null,
    @SerialName("group")
    val group: GroupDto? = null,
    @SerialName("group_id")
    val groupId: String? = null,
    @SerialName("group_name")
    val groupName: String? = null,
    @SerialName("id")
    val id: Int? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("role")
    val role: RoleDto? = null,
    @SerialName("role_akses")
    val roleAkses: String? = null,
    @SerialName("role_id")
    val roleId: String? = null,
    @SerialName("status")
    val status: String? = null,
    @SerialName("status_user")
    val statusUser: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    @SerialName("username")
    val username: String? = null
) {
    fun toEntity() : UserEntity {
        return UserEntity(
            role = role?.toEntity(),
            companyId = companyId,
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
            company = company?.toEntity(),
            group = group?.toEntity(),
        )
    }
}

@Keep
@Serializable
data class CompanyDto(
    @SerialName("about")
    val about: String? = null,

    @SerialName("address")
    val address: String? = null,

    @SerialName("city")
    val city: String? = null,

    @SerialName("country")
    val country: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("email")
    val email: String? = null,

    @SerialName("id")
    val id: Int? = null,

    @SerialName("name")
    val name: String? = null,

    @SerialName("phone")
    val phone: String? = null,

    @SerialName("type")
    val type: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null,

    @SerialName("website")
    val website: String? = null,

    @SerialName("zip_code")
    val zipCode: String? = null
) {
    fun toEntity() : CompanyEntity = CompanyEntity(
        id = id,
        name = name,
        about = about,
        address = address,
        city = city,
        country = country,
        createdAt = createdAt,
        email = email,
        phone = phone,
        type = type,
        updatedAt = updatedAt,
        website = website,
        zipCode = zipCode,
    )
}

@Keep
@Serializable
data class GroupDto(
    @SerialName("company_id")
    val companyId: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("created_by")
    val createdBy: String? = null,

    @SerialName("description")
    val description: String? = null,

    @SerialName("id")
    val id: Int? = null,

    @SerialName("name")
    val name: String? = null,

    @SerialName("parent_id")
    val parentId: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null,

    @SerialName("updated_by")
    val updatedBy: String? = null
) {
    fun toEntity() = GroupEntity(
        id = id,
        name = name,
        description = description,
        companyId = companyId,
        parentId = parentId,
        createdBy = createdBy,
        createdAt = createdAt,
        updatedBy = updatedBy,
        updatedAt = updatedAt,
    )
}

@Keep
@Serializable
data class RoleDto(
    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("description")
    val description: String? = null,

    @SerialName("id")
    val id: Int? = null,

    @SerialName("is_leader")
    val isLeader: String? = null,

    @SerialName("is_superadmin")
    val isSuperadmin: String? = null,

    @SerialName("name")
    val name: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
) {
    fun toEntity() : RoleEntity = RoleEntity(
        id = id,
        name = name,
        description = description,
        isLeader = isLeader,
        isSuperadmin = isSuperadmin,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}